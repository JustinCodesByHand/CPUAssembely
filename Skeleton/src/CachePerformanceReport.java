public class CachePerformanceReport {
    // Approximate baseline latency used when bypassing caches and reading DRAM directly
    private static final int MAIN_MEMORY_LATENCY = 300;

    // Configuration IDs
    private static final int NO_CACHE = 0;
    private static final int IC_PLUS_L2_INSTRUCTION_ONLY = 1;
    private static final int IC_PLUS_L2_INSTRUCTION_AND_DATA = 2;

    // Ordered list of modes to run for each workload so output is consistent
    private static final int[] MODES = {
        NO_CACHE,
        IC_PLUS_L2_INSTRUCTION_ONLY,
        IC_PLUS_L2_INSTRUCTION_AND_DATA
    };

    // Entry point for the report runner
    // Runs the three tests and prints cycle totals per cache mode
    public static void main(String[] args) {
        System.out.println("=== PRELOADING MEMORY ===");

        // Test 1: instruction-heavy loop pattern with no meaningful data traffic
        runSimpleLoopTest();
        // Test 2: contiguous data accesses (good spatial locality)
        runArraySumTest();
        // Test 3: pointer chasing through list nodes (weaker locality)
        runLinkedListTest();

        System.out.println("\n=== DONE ===");
    }

    // Workload 1: SUM INTEGERS NO MEMORY
    // Big picture: isolates instruction fetching behavior by repeatedly touching one tiny code region
    private static void runSimpleLoopTest() {
        System.out.println("\n=== SUM INTEGERS NO MEMORY TEST PROGRAM ===");

        for (int mode : MODES) {
            // Fresh memory for each mode so cycles are not polluted by previous cache state
            Memory mem = new Memory();
            preloadMemory(mem);

            L2Cache l2 = null;
            InstructionCache ic = null;

            // Cache wiring for this mode
            // NO_CACHE leaves both l2 and ic null
            // L2 modes build L2 and connect instruction cache to it
            if (mode == IC_PLUS_L2_INSTRUCTION_ONLY || mode == IC_PLUS_L2_INSTRUCTION_AND_DATA) {
                l2 = new L2Cache(mem);
                ic = new InstructionCache(mem, l2);
            }

            // totalCycles records simulated latency for this run
            int totalCycles = 0;
            // sum is correctness check value (should be 5050 for 1..100)
            int sum = 0;
            // out receives the fetched Word32 from cache/memory helper methods
            Word32 out = new Word32();

            for (int i = 1; i <= 100; i++) {
                // Simulate repeatedly executing an 8-instruction loop body
                // i % 8 keeps fetches inside a single 8-word line pattern
                int instructionAddress = i % 8;

                // Add instruction-fetch latency for this step
                totalCycles += readInstruction(mode, instructionAddress, mem, ic, out);

                // Arithmetic result for this synthetic workload
                sum += i;
            }

            System.out.println(modeName(mode) + " -> Sum=" + sum + ", Total Cycles=" + totalCycles);
        }
    }

    // Workload 2: SUM INTEGERS MEMORY
    // Big picture: reads 100 adjacent values to demonstrate spatial locality with data caching
    private static void runArraySumTest() {
        System.out.println("\n=== SUM INTEGERS MEMORY TEST PROGRAM ===");

        for (int mode : MODES) {
            // Fresh memory/cache state for fair mode-to-mode comparison
            Memory mem = new Memory();
            preloadMemory(mem);

            L2Cache l2 = null;
            InstructionCache ic = null;

            // L2-backed modes get both L2 and instruction cache
            if (mode == IC_PLUS_L2_INSTRUCTION_ONLY || mode == IC_PLUS_L2_INSTRUCTION_AND_DATA) {
                l2 = new L2Cache(mem);
                ic = new InstructionCache(mem, l2);
            }

            // Seed contiguous array values 1..100 at addresses 200..299
            for (int i = 0; i < 100; i++) {
                TestConverter.fromInt(200 + i, mem.address);
                TestConverter.fromInt(i + 1, mem.value);
                mem.write();
            }

            int totalCycles = 0;
            int sum = 0;
            Word32 out = new Word32();

            for (int i = 0; i < 100; i++) {
                // Simulate instruction fetches for loop/control flow
                totalCycles += readInstruction(mode, 32 + (i % 8), mem, ic, out);

                // Read array value from memory hierarchy and count its data latency
                totalCycles += readDataToOut(mode, 200 + i, mem, l2, out);

                // Convert loaded Word32 value to int and accumulate
                sum += TestConverter.toInt(out);
            }

            System.out.println(modeName(mode) + " -> Sum=" + sum + ", Total Cycles=" + totalCycles);
        }
    }

    // Workload 3: LINKED LIST
    // Big picture: pointer chasing causes less predictable/less local access than arrays
    private static void runLinkedListTest() {
        System.out.println("\n=== LINKED LIST TEST PROGRAM ===");

        for (int mode : MODES) {
            // Fresh setup per mode so we can compare totals directly
            Memory mem = new Memory();
            preloadMemory(mem);

            L2Cache l2 = null;
            InstructionCache ic = null;

            // L2-backed instruction path for non-NO_CACHE modes
            if (mode == IC_PLUS_L2_INSTRUCTION_ONLY || mode == IC_PLUS_L2_INSTRUCTION_AND_DATA) {
                l2 = new L2Cache(mem);
                ic = new InstructionCache(mem, l2);
            }

            // Node layout in memory: [value, nextPointer]
            // Nodes are spaced out by stride to reduce locality compared to array case
            int base = 100;
            int stride = 8;

            // Build 100-node list with values 1..100
            // Last node points to -1 as end marker
            for (int i = 0; i < 100; i++) {
                int nodeAddr = base + (i * stride);

                // Store node value
                TestConverter.fromInt(nodeAddr, mem.address);
                TestConverter.fromInt(i + 1, mem.value);
                mem.write();

                // Store next pointer
                TestConverter.fromInt(nodeAddr + 1, mem.address);
                if (i == 99) {
                    TestConverter.fromInt(-1, mem.value);
                } else {
                    TestConverter.fromInt(nodeAddr + stride, mem.value);
                }
                mem.write();
            }

            int totalCycles = 0;
            int sum = 0;
            // current points to the current node's base address
            int current = base;
            // step is only used to vary synthetic instruction addresses
            int step = 0;
            Word32 out = new Word32();

            // Traverse until sentinel -1 pointer
            while (current != -1) {
                // Simulate instruction fetch for node value read logic
                totalCycles += readInstruction(mode, 64 + (step % 8), mem, ic, out);

                // Read node value and count data latency
                totalCycles += readDataToOut(mode, current, mem, l2, out);
                sum += TestConverter.toInt(out);

                // Simulate instruction fetch for next-pointer read logic
                totalCycles += readInstruction(mode, 64 + ((step + 1) % 8), mem, ic, out);

                // Read next pointer, then advance traversal
                totalCycles += readDataToOut(mode, current + 1, mem, l2, out);
                current = TestConverter.toInt(out);
                step += 2;
            }

            System.out.println(modeName(mode) + " -> Sum=" + sum + ", Total Cycles=" + totalCycles);
        }
    }

    // Clears all 1000 memory slots to zero before each test mode run
    // This avoids accidental carry-over data between benchmarks
    private static void preloadMemory(Memory mem) {
        for (int i = 0; i < 1000; i++) {
            TestConverter.fromInt(i, mem.address);
            TestConverter.fromInt(0, mem.value);
            mem.write();
        }
    }

    // Simulates one instruction fetch
    // NO_CACHE path reads directly from memory and charges MAIN_MEMORY_LATENCY
    // Other modes route through InstructionCache and use cache-provided cycle cost
    private static int readInstruction(int mode, int address, Memory mem, InstructionCache ic, Word32 out) {
        if (mode == NO_CACHE) {
            TestConverter.fromInt(address, mem.address);
            mem.read();
            mem.value.copy(out);
            return MAIN_MEMORY_LATENCY;
        }
        return ic.readWord(address, out);
    }

    // Simulates one data load
    // Full data-cache mode uses L2 data read timing
    // Other modes bypass L2 data path and charge direct memory latency
    private static int readDataToOut(int mode, int address, Memory mem, L2Cache l2, Word32 out) {
        if (mode == IC_PLUS_L2_INSTRUCTION_AND_DATA) {
            return l2.readWordForData(address, out);
        }

        TestConverter.fromInt(address, mem.address);
        mem.read();
        mem.value.copy(out);
        return MAIN_MEMORY_LATENCY;
    }

    // Converts internal mode IDs to readable names used in printed report lines
    private static String modeName(int mode) {
        if (mode == NO_CACHE) {
            return "NO_CACHE";
        }
        if (mode == IC_PLUS_L2_INSTRUCTION_ONLY) {
            return "IC_PLUS_L2_INSTRUCTION_ONLY";
        }
        return "IC_PLUS_L2_INSTRUCTION_AND_DATA";
    }
}
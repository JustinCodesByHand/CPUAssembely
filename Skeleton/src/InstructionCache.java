public class InstructionCache {
    // One cache line holding 8 contiguous words: baseAddress ... baseAddress+7
    private static final int LINE_SIZE = 8;

    // Backing main memory used when this cache misses and no L2 is configured
    private final Memory memory;
    // Optional shared L2 cache used to service instruction-cache misses
    private final L2Cache l2Cache;
    // The single cached line: 8 continuious instruction words
    private final Word32[] lineWords = new Word32[LINE_SIZE];

    // Starting address of the currently cached 8-word line
    private int baseAddress;
    // True when lineWords/baseAddress contain a valid fetched line
    private boolean valid;

    public InstructionCache(Memory memory) {
        this(memory, null);
    }

    // Builds an instruction cache with optional L2 backing, allocates each word
    // in the single cache line, and marks the line invalid until first fill
    public InstructionCache(Memory memory, L2Cache l2Cache) {
        this.memory = memory;
        this.l2Cache = l2Cache;
        for (int i = 0; i < LINE_SIZE; i++) {
            lineWords[i] = new Word32();
        }
        baseAddress = 0;
        valid = false;
    }

    // Returns 10 on hit.
    // On miss: 350 with direct memory backing, 30/370 when backed by L2
    public int readWord(int address, Word32 destination) {
        // Hit: requested address is already covered by this 8-word line
        if (isHit(address)) {
            int offset = address - baseAddress;
            lineWords[offset].copy(destination);
            return 10;
        }

        // Miss: fetch the aligned 8-word block containing this address
        int alignedBaseAddress = alignAddressToLine(address);
        int missCycles;
        if (l2Cache == null) {
            // No L2 path: instruction cache check (10) + memory line fill (340) = 350
            fillLineFromMemory(alignedBaseAddress);
            missCycles = 350;
        } else {
            // L2 path: ask L2 for the aligned line, then copy into this cache
            Word32[] l2Line = createScratchLine();
            int l2Cycles = l2Cache.readLineForInstruction(alignedBaseAddress, l2Line);
            copyLine(l2Line, lineWords);
            baseAddress = alignedBaseAddress;
            valid = true;
            // 10 to check instruction cache + (20 hit or 360 miss) from L2
            missCycles = 10 + l2Cycles;
        }

        int offset = address - baseAddress;
        lineWords[offset].copy(destination);
        return missCycles;
    }

    private boolean isHit(int address) {
        // Valid line and address falls inside [baseAddress, baseAddress + 7]
        return valid
            && address >= baseAddress
            && address < baseAddress + LINE_SIZE;
    }

    private int alignAddressToLine(int address) {
        // Round down to the first address of the 8-word block
        return address - (address % LINE_SIZE);
    }

    private void fillLineFromMemory(int alignedBaseAddress) {
        baseAddress = alignedBaseAddress;
        valid = true;
        // Fill this line with 8 contiguous words from memory
        for (int i = 0; i < LINE_SIZE; i++) {
            writeIntToWord32(baseAddress + i, memory.address);
            memory.read();
            memory.value.copy(lineWords[i]);
        }
    }

    // Creates a temporary 8-word buffer used when fetching a full line from L2
    private Word32[] createScratchLine() {
        Word32[] words = new Word32[LINE_SIZE];
        for (int i = 0; i < LINE_SIZE; i++) {
            words[i] = new Word32();
        }
        return words;
    }

    // Used after an L2 fetch to copy the full fetched line into this cache line
    private void copyLine(Word32[] source, Word32[] destination) {
        for (int i = 0; i < LINE_SIZE; i++) {
            source[i].copy(destination[i]);
        }
    }

    private void writeIntToWord32(int value, Word32 target) {
        for (int wordBitIndex = 31; wordBitIndex >= 0; wordBitIndex--) {
            int intBitIndex = 31 - wordBitIndex;
            boolean bitOn = ((value >>> intBitIndex) & 1) == 1;
            target.setBitN(wordBitIndex, new Bit(bitOn));
        }
    }
}
public class InstructionCache {
    private static final int LINE_SIZE = 8;

    private final Memory memory;
    private final L2Cache l2Cache;
    private final Word32[] lineWords = new Word32[LINE_SIZE];

    private int baseAddress;
    private boolean valid;

    public InstructionCache(Memory memory) {
        this(memory, null);
    }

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
    // On miss: 350 with direct memory backing, 30/370 when backed by L2.
    public int readWord(int address, Word32 destination) {
        if (isHit(address)) {
            int offset = address - baseAddress;
            lineWords[offset].copy(destination);
            return 10;
        }

        int alignedBaseAddress = alignAddressToLine(address);
        int missCycles;
        if (l2Cache == null) {
            fillLineFromMemory(alignedBaseAddress);
            missCycles = 350;
        } else {
            Word32[] l2Line = createScratchLine();
            int l2Cycles = l2Cache.readLineForInstruction(alignedBaseAddress, l2Line);
            copyLine(l2Line, lineWords);
            baseAddress = alignedBaseAddress;
            valid = true;
            missCycles = 10 + l2Cycles;
        }

        int offset = address - baseAddress;
        lineWords[offset].copy(destination);
        return missCycles;
    }

    private boolean isHit(int address) {
        return valid
            && address >= baseAddress
            && address < baseAddress + LINE_SIZE;
    }

    private int alignAddressToLine(int address) {
        return address - (address % LINE_SIZE);
    }

    private void fillLineFromMemory(int alignedBaseAddress) {
        baseAddress = alignedBaseAddress;
        valid = true;
        for (int i = 0; i < LINE_SIZE; i++) {
            writeIntToWord32(baseAddress + i, memory.address);
            memory.read();
            memory.value.copy(lineWords[i]);
        }
    }

    private Word32[] createScratchLine() {
        Word32[] words = new Word32[LINE_SIZE];
        for (int i = 0; i < LINE_SIZE; i++) {
            words[i] = new Word32();
        }
        return words;
    }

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
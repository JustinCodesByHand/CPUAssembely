public class L2Cache {
    // L2 has 4 lines, each line stores 8 contiguous words
    private static final int LINE_SIZE = 8;
    private static final int LINE_COUNT = 4;

    private final Memory memory;
    private final CacheLine[] lines = new CacheLine[LINE_COUNT];
    // Simple round-robin replacement pointer across 4 lines
    private int nextReplacementIndex;

    public L2Cache(Memory memory) {
        this.memory = memory;
        for (int i = 0; i < LINE_COUNT; i++) {
            lines[i] = new CacheLine();
        }
    }

    // Returns 20 on hit, 360 on miss and fills destination line either way
    public int readLineForInstruction(int baseAddress, Word32[] destinationLine) {
        if (destinationLine.length < LINE_SIZE) {
            throw new IllegalArgumentException("destinationLine must hold at least 8 words");
        }

        // Hit: this aligned instruction block already exists in L2
        CacheLine hitLine = findLineForAddress(baseAddress);
        if (hitLine != null) {
            copyLine(hitLine.words, destinationLine);
            return 20;
        }

        // Miss: replace one line, fill from memory, then return that line
        CacheLine lineToReplace = lines[nextReplacementIndex];
        nextReplacementIndex = (nextReplacementIndex + 1) % LINE_COUNT;
        int alignedBaseAddress = alignAddressToLine(baseAddress);
        fillLineFromMemory(alignedBaseAddress, lineToReplace);
        copyLine(lineToReplace.words, destinationLine);
        return 360;
    }

    // Returns 20 on hit, 360 on miss
    public int readWordForData(int address, Word32 destination) {
        // Hit: word is in an existing cached line
        CacheLine hitLine = findLineForAddress(address);
        if (hitLine != null) {
            int offset = address - hitLine.baseAddress;
            hitLine.words[offset].copy(destination);
            return 20;
        }

        // Miss: pull the full 8-word block into L2, then read target word
        CacheLine lineToReplace = lines[nextReplacementIndex];
        nextReplacementIndex = (nextReplacementIndex + 1) % LINE_COUNT;
        int alignedBaseAddress = alignAddressToLine(address);
        fillLineFromMemory(alignedBaseAddress, lineToReplace);

        int offset = address - lineToReplace.baseAddress;
        lineToReplace.words[offset].copy(destination);
        return 360;
    }

    // Write-through policy: always updates DRAM, cache updated when line is present/allocated
    // Returns 20 on hit, 360 on miss
    public int writeWordForData(int address, Word32 source) {
        int cycles;
        CacheLine line = findLineForAddress(address);
        if (line == null) {
            // Miss: allocate/fill line first, then write cached copy and DRAM copy
            line = lines[nextReplacementIndex];
            nextReplacementIndex = (nextReplacementIndex + 1) % LINE_COUNT;
            int alignedBaseAddress = alignAddressToLine(address);
            fillLineFromMemory(alignedBaseAddress, line);
            cycles = 360;
        } else {
            // Hit: update line in place and still write through to DRAM
            cycles = 20;
        }

        int offset = address - line.baseAddress;
        source.copy(line.words[offset]);

        writeIntToWord32(address, memory.address);
        source.copy(memory.value);
        memory.write();
        return cycles;
    }

    private CacheLine findLineForAddress(int address) {
        // Any line containing this address range is treated as a hit
        for (CacheLine line : lines) {
            if (line.valid
                && address >= line.baseAddress
                && address < line.baseAddress + LINE_SIZE) {
                return line;
            }
        }
        return null;
    }

    private int alignAddressToLine(int address) {
        // Round down to the start of the 8-word cache block
        return address - (address % LINE_SIZE);
    }

    // Loads one aligned 8-word block from main memory into the target cache line
    private void fillLineFromMemory(int baseAddress, CacheLine targetLine) {
        targetLine.baseAddress = baseAddress;
        targetLine.valid = true;
        // Memory transfer is block-based: fetch 8 contiguous words
        for (int i = 0; i < LINE_SIZE; i++) {
            writeIntToWord32(baseAddress + i, memory.address);
            memory.read();
            memory.value.copy(targetLine.words[i]);
        }
    }

    // Copies a full cache line word-by-word from source buffer to destination buffer
    private void copyLine(Word32[] source, Word32[] destination) {
        for (int i = 0; i < LINE_SIZE; i++) {
            source[i].copy(destination[i]);
        }
    }

    // Reused Helper Function
    private void writeIntToWord32(int value, Word32 target) {
        for (int wordBitIndex = 31; wordBitIndex >= 0; wordBitIndex--) {
            int intBitIndex = 31 - wordBitIndex;
            boolean bitOn = ((value >>> intBitIndex) & 1) == 1;
            target.setBitN(wordBitIndex, new Bit(bitOn));
        }
    }

    private static class CacheLine {
        private final Word32[] words = new Word32[LINE_SIZE];
        // Base address of this line's block
        private int baseAddress;
        // false means line is empty/invalid and cannot hit
        private boolean valid;

        private CacheLine() {
            for (int i = 0; i < LINE_SIZE; i++) {
                words[i] = new Word32();
            }
            baseAddress = 0;
            valid = false;
        }
    }
}
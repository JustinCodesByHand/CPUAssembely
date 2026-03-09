public class Memory {
    public Word32 address = new Word32();
    public Word32 value = new Word32();

    private final Word32[] dram = new Word32[1000];

    public Memory() {
        // dram is declared as an array of 1000 Word32 slots, but each slot starts as null
        // this loop fills every slot with a fresh Word32 (all bits set to 0)
        for (int i = 0; i < 1000; i++) {
            dram[i] = new Word32();
        }
    }

    // Converts the address Word32 to an unsigned integer in the range 0-999
    // Reads the 10 least-significant bits (bits 22-31, with bit 31 = LSB)
    public int addressAsInt() {
        int addressValue = 0;
        int placeValue = 1; // bit 31 is worth 1, bit 30 is worth 2, bit 29 is worth 4 ...
        for (int addressIndex = 0; addressIndex < 10; addressIndex++) {
            Bit b = new Bit(false);
            // read from bit 31 (LSB) leftward toward bit 22 
            address.getBitN(31 - addressIndex, b);
            // if this bit is 1, add its place value to the total
            if (b.getValue()) {
                addressValue += placeValue;
            }
            placeValue = placeValue * 2; // each bit to the left is worth twice as much
        }
        return addressValue;
    }

    // Copies the Word32 at dram[address] into value
    public void read() {
        int address = addressAsInt();
        dram[address].copy(value);
    }

    // Copies value into dram[address]
    public void write() {
        int address = addressAsInt();
        value.copy(dram[address]);
    }

    // Loads an array of 32-character binary strings into memory starting at address 0
    // Throws IllegalArgumentException if any string is not exactly 32 characters
    public void load(String[] data) {
        for (int memoryAddress = 0; memoryAddress < data.length; memoryAddress++) {
            String binaryString = data[memoryAddress];
            if (binaryString.length() != 32) {
                throw new IllegalArgumentException(
                    "Invalid data at index " + memoryAddress + ": expected 32 chars, got " + binaryString.length());
            }
            // loop through all 32 characters in the binary string
            for (int bitIndex = 0; bitIndex < 32; bitIndex++) {
                char bitChar = binaryString.charAt(bitIndex);
                // convert the '0'/'1' character to a Bit and store it in the correct position of this Word32
                // bitChar == '1' evaluates to true or false, which becomes the Bit's value
                dram[memoryAddress].setBitN(bitIndex, new Bit(bitChar == '1'));
            }
        }
    }
}

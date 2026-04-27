public class Adder {
    public static void subtract(Word32 basedBitArray, Word32 subtractingBitArray, Word32 result) {
        // Turn into a negative value by inverting and adding 1
        // Then add to basedBitArray
        //  invert Subtracting array

        Word32 negativeValue = new Word32();
        subtractingBitArray.not(negativeValue);

        // create a word with a value of 1
        Word32 addOne = new Word32();
        addOne.setBitN(31, new Bit(true));
        // add 1 to the inverted value (two's complement)
        Word32 finalNegative = new Word32();
        add(negativeValue, addOne, finalNegative);
        // add the negative value to the base value
        add(basedBitArray, finalNegative, result);
    }

    public static void add(Word32 basedBitArray, Word32 opperandBitArray, Word32 resultingBitArray) {
        // Constants for 0 and 1
        Bit zero = new Bit(false);
        Bit one = new Bit(true);

        // first block 31 to 24
        // The first carry-in is always 0 for the LSB
        Bit carry = rippleAdd8(basedBitArray, opperandBitArray, 31, zero, resultingBitArray);

        // Loop 3 times for the remaining 24 bits in 8-bit chunks
        for (int i = 1; i < 4; i++) {
            int startBit = 31 - (i * 8);

            // Assume incoming carry is 0
            Word32 zeroCarryResult = new Word32();
            Bit zeroAssumedCarryOut = rippleAdd8(basedBitArray, opperandBitArray, startBit, zero, zeroCarryResult);

            // Assume incoming carry is 1
            Word32 oneCarryResult = new Word32();
            Bit oneAssumedCarryOut = rippleAdd8(basedBitArray, opperandBitArray, startBit, one, oneCarryResult);
            
            // MUX
            // If the actual carry from the previous block is 1, pick Option B.
            // Otherwise, pick Option A.
            if (carry.getValue()) { 
                copyBlock(oneCarryResult, resultingBitArray, startBit); // Copy the 8 bits from carry = 1
                carry = oneAssumedCarryOut;                     // The new carry is from the "carry = 1" calculation
            } else {
                copyBlock(zeroCarryResult, resultingBitArray, startBit); // Copy the 8 bits from the "carry = 0" result
                carry = zeroAssumedCarryOut;                     // The new carry is from the "carry = 0" calculation
            }
        }
    }

    // Helper to copy an 8-bit block from a source word to a destination word
    private static void copyBlock(Word32 source, Word32 dest, int startBit) {
        for (int i = 0; i < 8; i++) {
            int index = startBit - i;
            Bit b = new Bit(false);
            source.getBitN(index, b);
            dest.setBitN(index, b);
        }
    }

    // Helper: Adds 8 bits, starting at startBit and moving left.
    // Returns the final Carry-Out after the 8th bit.
    private static Bit rippleAdd8(Word32 basedBitArray, Word32 opperandBitArray, int startBit, Bit carryIn, Word32 result) {
        Bit carry = carryIn;

        // Loop 8 times for 8 bits
        for (int i = 0; i < 8; i++) {
            // move from right (31) to left (0)
            int index = startBit - i;

            Bit bitA = new Bit(false);
            basedBitArray.getBitN(index, bitA);

            Bit bitB = new Bit(false);
            opperandBitArray.getBitN(index, bitB);

            Bit sum = new Bit(false);

            // The carry flows from the current bit to the next
            carry = carryOutVal(bitA, bitB, carry, sum);

            result.setBitN(index, sum);
        }

        return carry;
    }

    private static Bit carryOutVal(Bit a, Bit b, Bit carryIn, Bit sum) {

        //SUM = A XOR B XOR carryIn
        Bit a_XOR_b = new Bit(false);
        a.xor(b, a_XOR_b);
        a_XOR_b.xor(carryIn, sum);

        // CARRYOUT = (a AND b) OR ( (a XOR b) AND carryIn )
        // first part: (a AND b)
        Bit a_AND_B = new Bit(false);
        a.and(b, a_AND_B);

        // second part: (a_XOR_b) AND carryIn
        Bit a_XOR_b_AND_carryIn = new Bit(false);
        a_XOR_b.and(carryIn, a_XOR_b_AND_carryIn);

        // Final Cout: term1 OR term2
        Bit carryOut = new Bit(false);
        a_AND_B.or(a_XOR_b_AND_carryIn, carryOut);

        return carryOut; // return carry to be used as next carryIn
    }
}

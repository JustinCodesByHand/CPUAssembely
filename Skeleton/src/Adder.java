public class Adder {
    public static void subtract(Word32 a, Word32 b, Word32 result) {
        Word32 negativeB = new Word32();

        // 1. Manually Invert B (Safety measure)
        for(int i=0; i<32; i++) {
            Bit val = new Bit(false);
            b.getBitN(i, val);
            negativeB.setBitN(i, new Bit(!val.getValue()));
        }

        // 2. Add 1 to complete Two's Complement
        Word32 one = new Word32();
        TestConverter.fromInt(1, one);
        add(negativeB, one, negativeB);

        // 3. Perform A + (-B)
        add(a, negativeB, result);
    }

    public static void add(Word32 a, Word32 b, Word32 result) {
        Bit zero = new Bit(false);
        Bit one = new Bit(true);

        // Block 1 (LSB)
        Bit carry = rippleAdd8(a, b, 31, zero, result);

        // Blocks 2, 3, 4
        for (int i = 1; i < 4; i++) {
            int startBit = 31 - (i * 8);

            Word32 temp0 = new Word32();
            Bit carry0 = rippleAdd8(a, b, startBit, zero, temp0);

            Word32 temp1 = new Word32();
            Bit carry1 = rippleAdd8(a, b, startBit, one, temp1);

            if (carry.getValue()) {
                copyBlock(temp1, result, startBit);
                carry = carry1;
            } else {
                copyBlock(temp0, result, startBit);
                carry = carry0;
            }
        }
    }

    private static void copyBlock(Word32 source, Word32 dest, int startBit) {
        for (int i = 0; i < 8; i++) {
            int index = startBit - i;
            Bit b = new Bit(false);
            source.getBitN(index, b);
            dest.setBitN(index, new Bit(b.getValue())); // New Object Copy
        }
    }

    private static Bit rippleAdd8(Word32 a, Word32 b, int startBit, Bit cin, Word32 result) {
        Bit carry = cin;
        for (int i = 0; i < 8; i++) {
            int index = startBit - i;

            Bit bitA = new Bit(false);
            a.getBitN(index, bitA);

            Bit bitB = new Bit(false);
            b.getBitN(index, bitB);

            Bit sum = new Bit(false);
            carry = carryOutVal(bitA, bitB, carry, sum);

            result.setBitN(index, sum);
        }
        return carry;
    }

    private static Bit carryOutVal(Bit a, Bit b, Bit cin, Bit sum) {
        Bit halfSum = new Bit(false);
        a.xor(b, halfSum);
        halfSum.xor(cin, sum);

        Bit aAndB = new Bit(false);
        a.and(b, aAndB);

        Bit term2 = new Bit(false);
        halfSum.and(cin, term2);

        Bit cout = new Bit(false);
        aAndB.or(term2, cout);

        return cout;
    }
}
public class TestConverter {
    public static void fromInt(int value, Word32 result) {
        // 1. Handle Zero explicitly to clear the array
        if (value == 0) {
            for (int i = 0; i < 32; i++) {
                result.setBitN(i, new Bit(false));
            }
            return;
        }

        // 2. Handle Positive Numbers
        if (value > 0) {
            for (int i = 31; i >= 0; i--) {
                boolean isSet = (value % 2 != 0);
                result.setBitN(i, new Bit(isSet)); // New Object per bit
                value = value / 2;
            }
        }
        // 3. Handle Negative Numbers (Manual Two's Complement)
        else {
            int positiveValue = value * -1;

            // A. Get positive binary
            Word32 temp = new Word32();
            fromInt(positiveValue, temp);

            // B. Invert (Manual NOT to be safe)
            for (int i = 0; i < 32; i++) {
                Bit b = new Bit(false);
                temp.getBitN(i, b);
                // Flip the value
                result.setBitN(i, new Bit(!b.getValue()));
            }

            // C. Add 1
            Word32 one = new Word32();
            fromInt(1, one);
            Adder.add(result, one, result);
        }
    }

    public static int toInt(Word32 value) {
        Bit isNeg = new Bit(false);
        value.getBitN(0, isNeg);

        Word32 positive = new Word32();

        if (isNeg.getValue()) {
            // Negative: Invert and Add 1 to get magnitude
            // Manual Invert
            Word32 inverted = new Word32();
            for(int i=0; i<32; i++) {
                Bit b = new Bit(false);
                value.getBitN(i, b);
                inverted.setBitN(i, new Bit(!b.getValue()));
            }

            Word32 one = new Word32();
            fromInt(1, one);
            Adder.add(inverted, one, positive);
        } else {
            // Positive: Just copy
            for(int i=0; i<32; i++) {
                Bit b = new Bit(false);
                value.getBitN(i, b);
                positive.setBitN(i, new Bit(b.getValue()));
            }
        }

        int val = 1;
        int retVal = 0;
        for (int i = 31; i > 0; i--) {
            Bit cur = new Bit(false);
            positive.getBitN(i, cur);
            if (cur.getValue()) {
                retVal += val;
            }
            val *= 2;
        }
        return retVal * (isNeg.getValue() ? -1 : 1);
    }
}
public class Multiplier {
    public static void multiply(Word32 basedBitArray, Word32 multipliedByBitArray, Word32 result) {
        // Iterate through the bits of the multiplier 'multipliedByBitArray'
        // from LSB (31) to MSB (0)
        for(int i = 31; i >= 0; i--) {
            // calculate how much to shift 'basedBitArray'
            // index 31 touched on shift 0
            // index 0  touched on shift 31
            int shiftAmount = 31 - i;

            // check the bit at the current position in multipliedByBitArray
            Bit currentBit = new Bit(false);
            multipliedByBitArray.getBitN(i, currentBit);

            // if the bit is 1, add the shifted version of basedBitArray to the result
            if(currentBit.getValue()) {

                // create the shifted version of basedBitArray
                Word32 shiftedValue = new Word32();
                Shifter.LeftShift(basedBitArray, shiftAmount, shiftedValue);

                // add it to the running total
                // use a temp variable to hold the current total
                Word32 currentTotal = new Word32();
                result.copy(currentTotal); // copy current sum

                Adder.add(currentTotal, shiftedValue, result); // add new term
            }
        }
    }
}
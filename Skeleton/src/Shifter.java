public class Shifter {
    public static void LeftShift(Word32 source, int amount, Word32 result) {
        // For a 32-bit shift, only the lower 5 bits of the amount are relevant
        amount = amount % 32;
        //make a copy of the object to manipulate
        Word32 sourceLocal = new Word32();
        source.copy(sourceLocal);
        if(amount >= 16){
            Word32 shiftResult = new Word32();
            leftShiftN(sourceLocal, 16, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 16;
        }
        if(amount >= 8){
            Word32 shiftResult = new Word32();
            leftShiftN(sourceLocal, 8, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount -8;

        }
        if(amount >= 4){
            Word32 shiftResult = new Word32();
            leftShiftN(sourceLocal, 4, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 4;
        }
        if(amount >= 2){
            Word32 shiftResult = new Word32();
            leftShiftN(sourceLocal, 2, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 2;
        }
        if(amount >= 1){
            Word32 shiftResult = new Word32();
            leftShiftN(sourceLocal, 1, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 1;
        }
        sourceLocal.copy(result);
    }

    private static void leftShiftN(Word32 source, int count, Word32 result) {
        for (int i = 0; i < 32; i++) { //loop through all 32 bits

            int sourceIndex = i + count; //start reading values from the middle of source array +1 per loop
            if (sourceIndex <= 31) { // i + count may be > 32

                Bit sourceBit = new Bit(false);// init variable
                source.getBitN(sourceIndex, sourceBit); // extract the value at index I + count

                result.setBitN(i, sourceBit); // insert the extracted value at the beginning of the result
            } else {
                result.setBitN(i, new Bit(false)); //if sourceIndex>32 autofill with 0's
            }
        }
    }

    public static void RightShift(Word32 source, int amount, Word32 result) {
        // For a 32-bit shift, only the lower 5 bits of the amount are relevant
        amount = amount % 32;
        Word32 sourceLocal = new Word32();
        source.copy(sourceLocal);
        if(amount >= 16){
            Word32 shiftResult = new Word32();
            rightShiftN(sourceLocal, 16, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 16;
        }
        if(amount >= 8){
            Word32 shiftResult = new Word32();
            rightShiftN(sourceLocal, 8, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount -8;

        }
        if(amount >= 4){
            Word32 shiftResult = new Word32();
            rightShiftN(sourceLocal, 4, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 4;
        }
        if(amount >= 2){
            Word32 shiftResult = new Word32();
            rightShiftN(sourceLocal, 2, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 2;
        }
        if(amount >= 1){
            Word32 shiftResult = new Word32();
            rightShiftN(sourceLocal, 1, shiftResult);
            shiftResult.copy(sourceLocal);
            amount = amount - 1;
        }
        sourceLocal.copy(result);
    }

    private static void rightShiftN(Word32 source, int count, Word32 result){
        for(int i = 0; i < 32; i++){
            int sourceIndex = i - count;

            if(sourceIndex >= 0){
                Bit sourceBit = new Bit(false);
                source.getBitN(sourceIndex , sourceBit); // extract SourceBit value at SourceIndex

                result.setBitN(i, sourceBit);
            } else{
                result.setBitN(i, new Bit(false));
            }
        }

    }
}

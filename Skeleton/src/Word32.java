public class Word32 {

    private Bit[] arrayOfBits32= new Bit[32];

    public Word32() {
        for (int arrayIndex = 0; arrayIndex < arrayOfBits32.length; arrayIndex++){
            //set all bits to false by default
            arrayOfBits32[arrayIndex] = new Bit(false);
        }
    }

    public Word32(Bit[] inputArray ) { //the array taken in as an input
        for (int i =0; i < 32; i++){
            boolean bitValue = inputArray[i].getValue();
            this.arrayOfBits32[i] = new Bit(bitValue);
        }
    }

    public void getTopHalf(Word16 result) { // sets result = bits 0-15 of this word. use bit.assign
        for (int i = 0; i < 16; i++){
          boolean bitValue = this.arrayOfBits32[i].getValue();
            if (bitValue == true){
                result.arrayOfBits16[i].assign(Bit.boolValues.TRUE);
            }
            else {
                result.arrayOfBits16[i].assign(Bit.boolValues.FALSE);
            }
        }
    }

    public void getBottomHalf(Word16 result) { // sets result = bits 16-31 of this word. use bit.assign
        for (int i = 16; i < 32; i++){
            boolean bitValue = this.arrayOfBits32[i].getValue();
            if (bitValue == true){
                result.arrayOfBits16[i-16].assign(Bit.boolValues.TRUE);
            } //used -16 for 16bit array index access, since starting at 16 gives array out of bound error
            else {
                result.arrayOfBits16[i-16].assign(Bit.boolValues.FALSE);
            }
        }

    }

    public void copy(Word32 result) { // sets result's bit to be the same as this. use bit.assign
        // for i in array 32
        //bit value = get value
        //reasult.arrayof32[i].assign(bool value)
    }

    public boolean equals(Word32 other) {
        return false;
        // loop, getvalue, compare value
    }

    public static boolean equals(Word32 a, Word32 b) {
        return false;
    }

    public void getBitN(int n, Bit result) { // use bit.assign
        //assign value of bit to the reasult
        // if this.array[n = true]
        //assign reasult true
    }

    public void setBitN(int n, Bit source) { //  use bit.assign
        //if source.getvalue = true
        //assign value to this.array array at index n
        //
    }

    public void and(Word32 other, Word32 result) {
    }

    public static void and(Word32 a, Word32 b, Word32 result) {
    }

    public void or(Word32 other, Word32 result) {
    }

    public static void or(Word32 a, Word32 b, Word32 result) {
    }

    public void xor(Word32 other, Word32 result) {
    }

    public static void xor(Word32 a, Word32 b, Word32 result) {
    }

    public void not( Word32 result) {
    }

    public static void not(Word32 a, Word32 result) {
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        /* -- match this format
        for (Bit bit : bits) {
            sb.append(bit.toString());
            sb.append(",");
        }
         */
        return sb.toString();
    }
}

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
            else if(bitValue == false){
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
        for (int i = 0; i < 32; i++){
            boolean bitValue = this.arrayOfBits32[i].getValue();
            if (bitValue == true) {
                result.arrayOfBits32[i].assign(Bit.boolValues.TRUE);
            }
            else if(bitValue == false) {
                result.arrayOfBits32[i].assign(Bit.boolValues.FALSE);
            }
        }
    }

    public boolean equals(Word32 other) {
        return equals(this, other);

    }

    public static boolean equals(Word32 a, Word32 b) {
        for (int i = 0; i < 32; i++){
            boolean aValue = a.arrayOfBits32[i].getValue();
            boolean bValue = b.arrayOfBits32[i].getValue();
            if (aValue != bValue){
                return false;
            }
        }
        return true;
    }

    public void getBitN(int n, Bit result) { // use bit.assign
        //assign value of bit to the reasult
        // if this.array[n = true]
        //assign reasult true
        if (this.arrayOfBits32[n].getValue() == true){
            result.assign(Bit.boolValues.TRUE);
        }
        else {
            result.assign(Bit.boolValues.FALSE);
        }

    }

    public void setBitN(int n, Bit source) { //  use bit.assign
        //if source.getvalue = true
        //assign value to this.array array at index n
        //
        if (source.getValue() == true){
            this.arrayOfBits32[n].assign(Bit.boolValues.TRUE);
        }
        else {
            this.arrayOfBits32[n].assign(Bit.boolValues.FALSE);
        }
    }

    public void and(Word32 other, Word32 result) {
        and(this, other, result);
    }

    public static void and(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++){
            a.arrayOfBits32[i].
                    and(b.arrayOfBits32[i], result.arrayOfBits32[i]);
        }
    }

    public void or(Word32 other, Word32 result) {
        or(this, other, result);
    }

    public static void or(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++){
            a.arrayOfBits32[i].
                    or(b.arrayOfBits32[i], result.arrayOfBits32[i]);
        }
    }

    public void xor(Word32 other, Word32 result) {
        xor(this, other, result);
    }

    public static void xor(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++){
            a.arrayOfBits32[i].
                    xor(b.arrayOfBits32[i], result.arrayOfBits32[i]);
        }
    }

    public void not( Word32 result) {
        not(this, result);
    }

    public static void not(Word32 a, Word32 result) {
        for (int i = 0; i < 32; i++) {
            a.arrayOfBits32[i].
                    not(result.arrayOfBits32[i]);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (Bit bit : this.arrayOfBits32) {
            sb.append(bit.toString());
            sb.append(",");
        }
        return sb.toString();
    }
}

public class Word16 {

     Bit[] arrayOfBits16= new Bit[16];

    public Word16() { /*default local constructor that the input array gets copied into
                having 2 separate objects ensure that changes made to the outside array
                being copied into this one are not shared.
                 Thus, preventing the array from being changed mid-compilation which could break logic
                 $Creating a copy of the data to work with internally inside this class$  */
        for (int arrayIndex = 0; arrayIndex < arrayOfBits16.length; arrayIndex++){
            //set all bits to false by default
            arrayOfBits16[arrayIndex] = new Bit(false);
        }
    }

    public Word16(Bit[] inputArray) {
        //
         for (int i = 0; i < 16; i++){
            boolean bitValue = inputArray[i].getValue();
            this.arrayOfBits16[i] = new Bit(bitValue);
         }
    }

    public void copy(Word16 result) {
        // sets the values in "result" to be the same as the values in this instance;
        // use "bit.assign"
        for(int i = 0; i < arrayOfBits16.length; i++ ){
            boolean bitValue = arrayOfBits16[i].getValue();
            if(bitValue == true) {
                result.arrayOfBits16[i].assign(Bit.boolValues.TRUE);
            }
            else{
                result.arrayOfBits16[i].assign(Bit.boolValues.FALSE);
            }
        }
    }

    public void setBitN(int n, Bit source) {
        // sets the nth bit of this word to "source"
        if (source.getValue() == true){
            this.arrayOfBits16[n].assign(Bit.boolValues.TRUE);
        }
        else {
            this.arrayOfBits16[n].assign(Bit.boolValues.FALSE);
        }
    }

    public void getBitN(int n, Bit result) {
        // sets result to be the same value as the nth bit of this word
       if (this.arrayOfBits16[n].getValue() == true){
           result.assign(Bit.boolValues.TRUE);
       }
       else {
           result.assign(Bit.boolValues.FALSE);
       }
    }

    public boolean equals(Word16 other) { // is other equal to this
        return equals(this, other);
    }

    public static boolean equals(Word16 a, Word16 b) {
        for (int i = 0; i < 16; i++){
            boolean aValue = a.arrayOfBits16[i].getValue();
            boolean bValve = b.arrayOfBits16[i].getValue();
            if (aValue != bValve){
                return false;
            }
        }
        return true;
    }

    public void and(Word16 other, Word16 result) {
        and(this, other, result);
    }

    public static void and(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++){
            a.arrayOfBits16[i].
                    and(b.arrayOfBits16[i], result.arrayOfBits16[i]);
        }
    }

    public void or(Word16 other, Word16 result) {
        or(this, other, result);
    }

    public static void or(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++){
            a.arrayOfBits16[i].
                    or(b.arrayOfBits16[i], result.arrayOfBits16[i]);
        }
    }

    public void xor(Word16 other, Word16 result) {
        xor(this, other, result);
    }

    public static void xor(Word16 a, Word16 b, Word16 result) {
        for (int i = 0; i < 16; i++){
            a.arrayOfBits16[i].
                    xor(b.arrayOfBits16[i], result.arrayOfBits16[i]);
        }

    }

    public void not( Word16 result) {
        not(this, result);
    }

    public static void not(Word16 a, Word16 result) {
        for (int i = 0; i < 16; i++){
            a.arrayOfBits16[i].
                    not(result.arrayOfBits16[i]);
        }

    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (Bit bit : this.arrayOfBits16) {
            sb.append(bit.toString());
            sb.append(",");
        }
        return sb.toString();
    }
}
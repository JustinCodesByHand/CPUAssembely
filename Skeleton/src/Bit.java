public class Bit {
    //public enum boolValues { FALSE, TRUE }

    //instance var, holds bit boolean value
    private boolean bitValue;

    public Bit(boolean value) {
        bitValue = value;
    }

    public boolean getValue() {
        return bitValue;
    }

    public void assign(boolean value) {
        if (value == true){
            this.bitValue = true;
        }
        else { this.bitValue = false; }
    }

    public void and(Bit b2, Bit result) {
        Bit.and(this, b2, result);
    }

    public static void and(Bit b1, Bit b2, Bit result) {
        if (b1.getValue() == true){

            if (b2.getValue() == true){
                result.assign(true);
            } else {result.assign(false);}
        }
        if (b1.getValue() == false){
            result.assign(false);
        }
    }

    public void or(Bit b2, Bit result) {
        Bit.or(this, b2, result);
    }

    public static void or(Bit b1, Bit b2, Bit result) {
        if (b1.getValue() == true){
            result.assign(true);
        } else if (b2.getValue() == true) {
            result.assign(true);
        }
        else {
            result.assign(false);
        }

    }

    public void xor(Bit b2, Bit result) {
        Bit.xor(this, b2, result);
    }

    public static void xor(Bit b1, Bit b2, Bit result) {

        result.assign(false);

        // b1=true and b2=false
        if (b1.getValue() == true){
            if (b2.getValue() == false){
                result.assign(true);
            }
        }
        //b1=false and b2=true
        if (b1.getValue() == false){
            if (b2.getValue() == true){
                result.assign(true);
            }
        }


    }

    public static void not(Bit b2, Bit result) {
        if (b2.getValue() == true){
            result.assign(false);
        }
        /* this was a bug bc I was checking the same value
        twice that I had just assigned.
        first I made it false, then I checked if it was false again
        this made the block below always execute making the value true
        But it somehow passed all test cases!!!
        FIX: use else instead
        NOTE: never use dual if blocks, if else is available
        if (b2.getValue() == false){
            result.assign(true);
        }
         */
       else{
            result.assign(true);
        }
    }

    public void not(Bit result) {
        Bit.not(this, result);
    }

    public String toString() {
        if (getValue() == true){
            return "1";
        }
        //if bitValue != true return 0/false
        return "0";
    }
}

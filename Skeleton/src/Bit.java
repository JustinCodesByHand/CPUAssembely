public class Bit {
    public enum boolValues { FALSE, TRUE }

    //instance var, holds bit boolean value
    private boolean bitValue;

    public Bit(boolean value) {
        bitValue = value;
    }

    public boolean getValue() {
        return bitValue;
    }

    public void assign(boolValues value) {
        if (value == boolValues.TRUE){
            this.bitValue = true;
        }
        else { this.bitValue = false; }
    }

    public void and(Bit b2, Bit result) {
        Bit.and(this, b2, result);
    }

    public static void and(Bit b1, Bit b2, Bit result) {
        if (b1.bitValue == true){

            if (b2.bitValue == true){
                result.assign(boolValues.TRUE);
            } else {result.assign(boolValues.FALSE);}
        }
        if (b1.bitValue == false){
            result.assign(boolValues.FALSE);
        }
    }

    public void or(Bit b2, Bit result) {
    }

    public static void or(Bit b1, Bit b2, Bit result) {
    }

    public void xor(Bit b2, Bit result) {
    }

    public static void xor(Bit b1, Bit b2, Bit result) {
    }

    public static void not(Bit b2, Bit result) {
    }

    public void not(Bit result) {
    }

    public String toString() {
        if (bitValue == true){
            return "1";
        }
        //if bitValue != true return 0/false
        return "0";
    }
}

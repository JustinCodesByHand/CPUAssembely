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
        if (b1.getValue() == true){

            if (b2.getValue() == true){
                result.assign(boolValues.TRUE);
            } else {result.assign(boolValues.FALSE);}
        }
        if (b1.getValue() == false){
            result.assign(boolValues.FALSE);
        }
    }

    public void or(Bit b2, Bit result) {
        Bit.or(this, b2, result);
    }

    public static void or(Bit b1, Bit b2, Bit result) {
        if (b1.getValue() == true){
            result.assign(boolValues.TRUE);
        } else if (b2.getValue() == true) {
            result.assign(boolValues.TRUE);
        }
        else {
            result.assign(boolValues.FALSE);
        }

    }

    public void xor(Bit b2, Bit result) {
        Bit.xor(this, b2, result);
    }

    public static void xor(Bit b1, Bit b2, Bit result) {

        result.assign(boolValues.FALSE);

        // b1=true and b2=false
        if (b1.getValue() == true){
            if (b2.getValue() == false){
                result.assign(boolValues.TRUE);
            }
        }
        //b1=false and b2=true
        if (b1.getValue() == false){
            if (b2.getValue() == true){
                result.assign(boolValues.TRUE);
            }
        }


    }

    public static void not(Bit b2, Bit result) {
        if (b2.getValue() == true){
            result.assign(boolValues.FALSE);
        }
        if (b2.getValue() == false){
            result.assign(boolValues.TRUE);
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

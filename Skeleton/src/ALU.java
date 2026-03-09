public class ALU {
    public Word16 instruction = new Word16();
    public Word32 op1 = new Word32();
    public Word32 op2 = new Word32();
    public Word32 result = new Word32();
    public Bit less = new Bit(false);
    public Bit equal = new Bit(false);

    // The opcode is stored in bits 0-4 of the instruction Word16
    // Bit 0 is the most significant bit of the opcode, bit 4 is the least significant
    // reads each bit and builds up the integer value using a place value (16, 8, 4, 2, 1)
    private int getOpcode() {
        int opcode = 0;
        int placeValue = 16; // starts at 16 = index 0, then goes down to 1 = index 4
        for (int i = 0; i < 5; i++) {
            Bit b = new Bit(false);
            instruction.getBitN(i, b);
            // Binary place values are powers of 2: bit 0 = 16, bit 1 = 8, bit 2 = 4, bit 3 = 2, bit 4 = 1
            // If the bit is 1 (true), add its place value to the total
            // If the bit is 0 (false), add nothing
            if (b.getValue()) {
                opcode += placeValue;
            }
            placeValue = placeValue / 2; // next bit is worth half as much
        }
        return opcode;
    }

    // The shift amount comes from the last 5 bits of op2 (bits 31 down to 27)
    // Bit 31 is the least significant of those 5 bits, so its place value starts at 1
    private int getShiftAmount() {
        int amount = 0;
        int placeValue = 1; // starts at 2^0 (least significant bit)
        for (int i = 0; i < 5; i++) {
            Bit b = new Bit(false);
            // op2 holds the shift amount in its rightmost 5 bits (indices 31 down to 27)
            // i=0 reads bit 31 = 1, i=1 reads bit 30 = 2
            op2.getBitN(31 - i, b);
            // if this bit is 1, add its place value to the running total
            if (b.getValue()) {
                amount += placeValue;
            }
            placeValue = placeValue * 2; // each bit to the left is worth twice as much
        }
        return amount;
    }

    public void doInstruction() {
        int opcode = getOpcode();

        // Always reset the compare flags before each instruction
        less.assign(false);
        equal.assign(false);

        switch (opcode) {
            case 1:  // ADD: result = op1 + op2
                Adder.add(op1, op2, result);
                break;

            case 2:  // AND: result = op1 & op2 (bitwise)
                op1.and(op2, result);
                break;

            case 3:  // MULTIPLY: result = op1 * op2
                // Multiplier adds into its result, so start with a fresh zero word
                Word32 multiplyResult = new Word32();
                Multiplier.multiply(op1, op2, multiplyResult);
                multiplyResult.copy(result);
                break;

            case 4:  // LEFT SHIFT: result = op1 shifted left by op2
                Shifter.LeftShift(op1, getShiftAmount(), result);
                break;

            case 5:  // SUBTRACT: result = op1 - op2
                Adder.subtract(op1, op2, result);
                break;

            case 6:  // OR: result = op1 | op2 
                op1.or(op2, result);
                break;

            case 7:  // RIGHT SHIFT: result = op1 shifted right by op2
                Shifter.RightShift(op1, getShiftAmount(), result);
                break;

            case 11: // COMPARE: does not change result, only sets less/equal flags
                if (op1.equals(op2)) {
                    equal.assign(true);
                } else {
                    // Compute op1 - op2, if the answer is negative, op1 < op2
                    // In two's complement, a negative number has a 1 in bit 0 (the sign bit)
                    Word32 difference = new Word32();
                    Adder.subtract(op1, op2, difference);
                    Bit signBit = new Bit(false);
                    // bit 0 is the sign bit in a 32-bit two's complement number
                    // bit 0 = 0 means the number is positive (or zero)
                    // bit 0 = 1 means the number is negative
                    difference.getBitN(0, signBit);  //reads bit 0 of difference and stores result into signBit
                    if (signBit.getValue()) {
                        less.assign(true); // sign bit is 1, so the result was negative: op1 < op2
                    }
                }
                break;

            default:
                // Unrecognized opcodes default to addition
                Adder.add(op1, op2, result);
                break;
        }
    }
}

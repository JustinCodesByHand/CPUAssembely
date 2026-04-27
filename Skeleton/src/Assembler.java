import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;

public class Assembler {

    // maps every mnemonic name to its 5-bit opcode number
    private static final HashMap<String, Integer> OPCODES_DICTIONARY = new HashMap<>();
    // tracks which mnemonics use Format B (branch/call/return) instead of the normal 2-operand layout
    private static final HashSet<String> SINGULAR_INSTRUCTION = new HashSet<>();

    static {
        OPCODES_DICTIONARY.put("halt",       0);
        OPCODES_DICTIONARY.put("add",        1);
        OPCODES_DICTIONARY.put("and",        2);
        OPCODES_DICTIONARY.put("multiply",   3);
        OPCODES_DICTIONARY.put("leftshift",  4);
        OPCODES_DICTIONARY.put("subtract",   5);
        OPCODES_DICTIONARY.put("or",         6);
        OPCODES_DICTIONARY.put("rightshift", 7);
        OPCODES_DICTIONARY.put("syscall",    8);
        OPCODES_DICTIONARY.put("call",       9);
        OPCODES_DICTIONARY.put("return",    10);
        OPCODES_DICTIONARY.put("compare",   11);
        OPCODES_DICTIONARY.put("ble",       12);
        OPCODES_DICTIONARY.put("blt",       13);
        OPCODES_DICTIONARY.put("bge",       14);
        OPCODES_DICTIONARY.put("bgt",       15);
        OPCODES_DICTIONARY.put("beq",       16);
        OPCODES_DICTIONARY.put("bne",       17);
        OPCODES_DICTIONARY.put("load",      18);
        OPCODES_DICTIONARY.put("store",     19);
        OPCODES_DICTIONARY.put("copy",      20);

        SINGULAR_INSTRUCTION.add("syscall");
        SINGULAR_INSTRUCTION.add("call");
        SINGULAR_INSTRUCTION.add("return");
        SINGULAR_INSTRUCTION.add("ble");
        SINGULAR_INSTRUCTION.add("blt");
        SINGULAR_INSTRUCTION.add("bge");
        SINGULAR_INSTRUCTION.add("bgt");
        SINGULAR_INSTRUCTION.add("beq");
        SINGULAR_INSTRUCTION.add("bne");
    }

    // turns each assembly line into a 16-bit binary string
    // each result is only half a 32-bit word;call finalOutput() to pair them up
    public static String[] assemble(String[] input) {
        String[] binaryInstructionTokens = new String[input.length];
        for (int i = 0; i < input.length; i++) {
            binaryInstructionTokens[i] = assembleInstruction(input[i]);
        }
        return binaryInstructionTokens;
    }

    private static String assembleInstruction(String instruction) {
        // break the instruction string into words, then look up the opcode for the first word
        String[] instructionTokenList = instruction.split(" ");
        String opCode = instructionTokenList[0];
        int translatedOPCODE = OPCODES_DICTIONARY.get(opCode);

        // early-exit format detectors, each branch handles a simpler case and returns,
        // so only the full 2-operand Format A instructions fall through to the bottom

        // check 1: is this a branch, call, or return? those use Format B: [5-bit opcode][11-bit jump offset]
        if (SINGULAR_INSTRUCTION.contains(opCode)) {
            // grab the jump offset if one was given (e.g. "call 100"), otherwise default to 0
            int numericArgument = 0;
            if (instructionTokenList.length > 1) // "return" and "syscall" have no argument, so skip [1]
                numericArgument = Integer.parseInt(instructionTokenList[1]);
            return translatedtoBits(translatedOPCODE, 5) + translatedtoBits(numericArgument, 11);
        }

        // check 2 — fewer than 3 tokens means no operands were given (e.g. "halt")
        // just encode the opcode and pad the rest with zeros
        if (instructionTokenList.length < 3) {
            return translatedtoBits(translatedOPCODE, 5) + "00000000000";
        }

        String sourceToken = instructionTokenList[1]; // either a register like "r1" or a number like "15"
        String destToken   = instructionTokenList[2]; // always a destination register like "r7"

        // registers start with 'r' if the source token doesn't, it's a hardcoded number
        boolean sourceIsImmediate = !sourceToken.startsWith("r");
        int operand1;
        if (sourceIsImmediate)
            operand1 = Integer.parseInt(sourceToken);              // use the number as-is
        else
            operand1 = Integer.parseInt(sourceToken.substring(1)); // strip the 'r' to get the register index
        int operand2 = Integer.parseInt(destToken.substring(1)); // strip 'r' to get the destination register index

        // flagBit 
        // "1" means immediate mode
        // "0" means register mode 
        String flagBit  = sourceIsImmediate ? "1" : "0";
        String op1bits  = translatedtoBits(operand1, 5);  // source register index or immediate value
        String op2bits  = translatedtoBits(operand2, 5);  // destination register index
        return translatedtoBits(translatedOPCODE, 5) + flagBit + op1bits + op2bits;
    }

    // takes an integer and returns it as a zero-padded binary string of exactly 'width' bits
    // the bitmask trims it to the right number of bits, which also handles negatives correctly via two's-complement
    private static String translatedtoBits(int value, int width) {
        int mask = (1 << width) - 1;
        String bits = Integer.toBinaryString(value & mask);
        while (bits.length() < width) bits = "0" + bits;
        return bits;
    }

    public static String[] finalOutput(String[] input) {
        int numWords = (input.length + 1) / 2;
        String[] output = new String[numWords];
        for (int i = 0; i < numWords; i++) {
            String top = input[i * 2];
            String bottom = (i * 2 + 1 < input.length) ? input[i * 2 + 1] : "0000000000000000";
            output[i] = top + bottom;
        }
        return output;
    }
}

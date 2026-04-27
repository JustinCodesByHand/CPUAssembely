import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Processor {
    private static final int OPCODE_MULTIPLY = 3;
    private static final int CYCLES_ALU_STANDARD = 2;
    private static final int CYCLES_ALU_MULTIPLY = 10;

    // Shared instance of Memory that connects DRAM + address/value registers
    private Memory memoryObject;
    private InstructionCache instructionCache;
    private L2Cache l2Cache;
    public List<String> output = new LinkedList<>();

    // Registers 32 bits in each
    private Word32[] registerObjects = new Word32[32];
    private ALU alu = new ALU();   
     private int programCounter;
    private boolean isHalted;    
    private Word32 cachedWord = new Word32();
    private Word16 currentInstruction = new Word16();
    private Word32 op1 = new Word32();
    private Word32 op2 = new Word32();
    private Word32 result = new Word32();
    private Stack<Integer> callStack = new Stack<>();
    private int opcode;
    private int destinationRegister;
    private int branchOffset;
    private boolean branchTaken;
    private int currentClockCycle;

    public Processor(Memory input) {
        // Keep one shared memory object for the entire class
        memoryObject = input;
        l2Cache = new L2Cache(memoryObject);
        instructionCache = new InstructionCache(memoryObject, l2Cache);
        // This loop fills each register with an empty Word32() object
        for (int i = 0; i < 32; i++) {
            registerObjects[i] = new Word32();
        }
    }

    public void run() {
        // Core loop
        programCounter = 0;
        isHalted = false;
        currentClockCycle = 0;
        while (isHalted != true) {
            fetch();
            decode();
            execute();
            store();
        }
    }

    public int getCurrentClockCycle() {
        return currentClockCycle;
    }

    private int cyclesForAluOpcode(int aluOpcode) {
        if (aluOpcode == OPCODE_MULTIPLY) {
            return CYCLES_ALU_MULTIPLY;
        }
        return CYCLES_ALU_STANDARD;
    }

    private int extractBits(int startIndex, int readLength) {
        // Read a slice of bits from currentInstruction and return its integer value
        int value = 0;
        int convertingIndexValue = 1;
        for (int i = startIndex + readLength - 1; i >= startIndex; i--) {
            Bit b = new Bit(false);
            currentInstruction.getBitN(i, b);
            // We walk right to left, so convertingIndexValue tracks 1, 2, 4...
            if (b.getValue() == true) value += convertingIndexValue;
            convertingIndexValue *= 2;
        }
        return value;
    }

    private int signExtend(int value, int bits) {
        // interprets a small bit-field as signed and converts it to a normal Java int
        // Needed so 11-bit and 5-bit fields can become negative Java ints
        if ((value & (1 << (bits - 1))) != 0) {
            value -= (1 << bits);
        }
        return value;
    }

    private void writeIntToWord32(int value, Word32 target) {
        // Map Java int bit 0-31 onto Word32 index 31-0
        for (int wordBitIndex = 31; wordBitIndex >= 0; wordBitIndex--) {
            int intBitIndex = 31 - wordBitIndex;
            boolean bitOn = ((value >>> intBitIndex) & 1) == 1;
            target.setBitN(wordBitIndex, new Bit(bitOn));
        }
    }

    private int readIntFromWord32(Word32 source) {
        int value = 0;
        for (int wordBitIndex = 31; wordBitIndex >= 0; wordBitIndex--) {
            Bit bit = new Bit(false);
            source.getBitN(wordBitIndex, bit);
            if (bit.getValue()) {
                int intBitIndex = 31 - wordBitIndex;
                value |= (1 << intBitIndex);
            }
        }
        return value;
    }

    private void fetch() {
        // Memory is Word32-based, but instructions are Word16
        // So each memory read gives two instructions and we cache one half
        if (programCounter % 2 == 0) {
            // Even instruction slots fetch a new 32-bit word from the instruction cache.
            currentClockCycle += instructionCache.readWord(programCounter / 2, cachedWord);
            // Use Word32 helper to grab top 16 bits as current instruction
            cachedWord.getTopHalf(currentInstruction);
        } else {
            // On odd PC we consume the bottom half from the same cached word
            cachedWord.getBottomHalf(currentInstruction);
        }
    }

    private void decode() {
        // Decode instruction fields into control/operand values for later stages
        opcode = extractBits(0, 5);
        branchTaken = false;
        switch (opcode) {
            case 0: // halt
                break;
            case 8: // syscall
                branchOffset = extractBits(5, 11);
                break;
            case 9: // call
                // Call offset is a signed 11-bit value, so this keeps backward calls negative
                branchOffset = signExtend(extractBits(5, 11), 11);
                break;
            case 10: // return
                break;
            case 12: case 13: case 14: case 15: case 16: case 17: // branches
                // Branch offset is also signed 11-bit so jumps can go forward or backward
                branchOffset = signExtend(extractBits(5, 11), 11);
                break;
                
            default: // ALU ops (1-7, 11), load (18), store (19), copy (20)
                // Bit 5 chooses immediate vs register source
                Bit flagBit = new Bit(false);

                // Read bit 5 from the instruction into flagBit
                currentInstruction.getBitN(5, flagBit);

                // true means srcVal is an immediate number, false means srcVal is a register index
                boolean isImmediate = flagBit.getValue();
                // Bits 6-10 are the source field (either immediate value or source register id)
                int srcVal = extractBits(6, 5);

                // Bits 11-15 select destination register 
                destinationRegister = extractBits(11, 5);

                // DestinationRegister also serves as the first source register
                registerObjects[destinationRegister].copy(op1);
                if (isImmediate) {
                    // Immediate source is signed 5-bit, then converted to a full Word32 operand
                    writeIntToWord32(signExtend(srcVal, 5), op2);
                } else {
                    // Register copies source register bits directly into op2
                    registerObjects[srcVal].copy(op2);
                }
                break;
        }
    }

    private void execute() {
        // ALU, Adder, and Memory do the heavy lifting
        switch (opcode) {
            case 0: // halt
                isHalted = true;
                output.add("clock cycles:" + currentClockCycle);
                System.out.println("clock cycles:" + currentClockCycle);
                break;
            case 1: case 2: case 3: case 4: case 5: case 6: case 7: case 11: // ALU ops
                currentClockCycle += cyclesForAluOpcode(opcode);
                // ALU uses instruction/op1/op2 ports and writes result/flags
                currentInstruction.copy(alu.instruction);
                op1.copy(alu.op1);
                op2.copy(alu.op2);
                alu.doInstruction();
                alu.result.copy(result);
                break;
            case 8: // syscall
                if (branchOffset == 0) printReg(); //capture register snapshot
                else if (branchOffset == 1) printMem(); //capture memory snapshot
                break;
            case 9: // call - handled in store
                break;
            case 10: // return - handled in store
                break;
            case 12: // ble
                branchTaken = alu.less.getValue() || alu.equal.getValue();
                break;
            case 13: // blt
                branchTaken = alu.less.getValue();
                break;
            case 14: // bge
                branchTaken = !alu.less.getValue();
                break;
            case 15: // bgt
                branchTaken = !alu.less.getValue() && !alu.equal.getValue();
                break;
            case 16: // beq
                branchTaken = alu.equal.getValue();
                break;
            case 17: // bne
                branchTaken = !alu.equal.getValue();
                break;
            case 18: // load
                // Effective address is computed with Adder to match CPU arithmetic rules
                Adder.add(op1, op2, result);
                currentClockCycle += 2;
                int loadAddress = readIntFromWord32(result);
                currentClockCycle += l2Cache.readWordForData(loadAddress, result);
                break;
            case 19: // store
                // Write register value (op2) to memory location held in op1
                int storeAddress = readIntFromWord32(op1);
                currentClockCycle += l2Cache.writeWordForData(storeAddress, op2);
                break;
            case 20: // copy
                op2.copy(result);
                break;
        }
    }

    private void printReg() {
        // Syscall helper that exposes register state to output
        for (int i = 0; i < 32; i++) {
            var line = "r" + i + ":" + registerObjects[i].toString();
            output.add(line);
        }
    }

    private void printMem() {
        // Syscall helper that iterates through Memory using its address/value, with read(), prints to output
        for (int i = 0; i < 1000; i++) {
            Word32 value = new Word32();
            writeIntToWord32(i, memoryObject.address);
            memoryObject.read();
            memoryObject.value.copy(value);
            var line = i + ":" + value + "(" + readIntFromWord32(value) + ")";
            output.add(line);
        }
    }

    private void store() {
        // Write results back to registers, memory, and program counter as needed, then loop back to fetch the next instruction
        switch (opcode) {
            case 0: // halt
                return;
            case 1: case 2: case 3: case 4: case 5: case 6: case 7: // ALU result
                // ALU result goes back to destination register
                result.copy(registerObjects[destinationRegister]);
                break;
            case 11: // compare flags only, no register write
                break;
            case 8: // syscall
                break;
            case 9: // call
                // Save return location then jump
                callStack.push(programCounter + 1);
                programCounter = (programCounter / 2 + branchOffset) * 2;
                return;
            case 10: // return
                // Resume execution from the saved return location
                programCounter = callStack.pop();
                return;
            case 12: case 13: case 14: case 15: case 16: case 17: // branches
                if (branchTaken) {
                    // Branch offsets are instruction-based, so we convert through word to index math
                    programCounter = (programCounter / 2 + branchOffset) * 2;
                    return;
                }
                break;
            case 18: // load
                result.copy(registerObjects[destinationRegister]);
                break;
            case 19: // store  already written to memory
                break;
            case 20: // copy
                result.copy(registerObjects[destinationRegister]);
                break;
        }
        // Normal path goes to the next 16-bit instruction slot
        programCounter++;
    }
}
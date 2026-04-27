import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InstructionCacheTest {

    @Test
    void testDirectMemoryInstructionCacheLatencies() {
        Memory memory = new Memory();
        seedMemory(memory);
        InstructionCache cache = new InstructionCache(memory);
        Word32 readValue = new Word32();

        int missCycles = cache.readWord(3, readValue);
        assertEquals(350, missCycles);
        assertEquals(1003, TestConverter.toInt(readValue));

        int hitCycles = cache.readWord(4, readValue);
        assertEquals(10, hitCycles);
        assertEquals(1004, TestConverter.toInt(readValue));
    }

    @Test
    void testL2BackedInstructionCacheLatencies() {
        Memory memory = new Memory();
        seedMemory(memory);
        L2Cache l2 = new L2Cache(memory);
        InstructionCache cache = new InstructionCache(memory, l2);
        Word32 readValue = new Word32();

        int firstMissCycles = cache.readWord(0, readValue);
        assertEquals(370, firstMissCycles);
        assertEquals(1000, TestConverter.toInt(readValue));

        int sameLineHitCycles = cache.readWord(7, readValue);
        assertEquals(10, sameLineHitCycles);
        assertEquals(1007, TestConverter.toInt(readValue));

        int secondLineMissCycles = cache.readWord(8, readValue);
        assertEquals(370, secondLineMissCycles);
        assertEquals(1008, TestConverter.toInt(readValue));

        int l2HitIcMissCycles = cache.readWord(0, readValue);
        assertEquals(30, l2HitIcMissCycles);
        assertEquals(1000, TestConverter.toInt(readValue));
    }

    private void seedMemory(Memory memory) {
        for (int address = 0; address < 128; address++) {
            TestConverter.fromInt(address, memory.address);
            TestConverter.fromInt(address + 1000, memory.value);
            memory.write();
        }
    }
}
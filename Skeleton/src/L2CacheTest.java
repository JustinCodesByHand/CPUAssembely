import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class L2CacheTest {

    @Test
    void testDataReadLatency() {
        Memory memory = new Memory();
        seedMemory(memory);
        L2Cache l2 = new L2Cache(memory);
        Word32 readValue = new Word32();

        int missCycles = l2.readWordForData(25, readValue);
        assertEquals(360, missCycles);
        assertEquals(2025, TestConverter.toInt(readValue));

        int hitCycles = l2.readWordForData(27, readValue);
        assertEquals(20, hitCycles);
        assertEquals(2027, TestConverter.toInt(readValue));
    }

    @Test
    void testDataWriteThroughLatencyAndPersistence() {
        Memory memory = new Memory();
        seedMemory(memory);
        L2Cache l2 = new L2Cache(memory);
        Word32 writeValue = new Word32();
        Word32 readBack = new Word32();

        // Force a line into L2 so write to address 41 is a hit.
        l2.readWordForData(40, readBack);
        TestConverter.fromInt(9999, writeValue);
        int hitWriteCycles = l2.writeWordForData(41, writeValue);
        assertEquals(20, hitWriteCycles);

        TestConverter.fromInt(41, memory.address);
        memory.read();
        assertEquals(9999, TestConverter.toInt(memory.value));

        TestConverter.fromInt(7777, writeValue);
        int missWriteCycles = l2.writeWordForData(80, writeValue);
        assertEquals(360, missWriteCycles);

        TestConverter.fromInt(80, memory.address);
        memory.read();
        assertEquals(7777, TestConverter.toInt(memory.value));
    }

    private void seedMemory(Memory memory) {
        for (int address = 0; address < 128; address++) {
            TestConverter.fromInt(address, memory.address);
            TestConverter.fromInt(address + 2000, memory.value);
            memory.write();
        }
    }
}
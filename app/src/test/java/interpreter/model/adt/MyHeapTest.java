package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    private final IHeap heap = new MyHeap();

    @Test
    void allocateReturnsOneTwoThree() {
        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));
    }

    @Test
    void getAndUpdate() throws ADTException {
        int a = heap.allocate(new IntValue(10));
        heap.update(a, new IntValue(11));
        assertEquals(new IntValue(11), heap.get(a));
    }

    @Test
    void missingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.get(5));
        assertThrows(ADTException.class, () -> heap.update(5, new IntValue(1)));
    }
}
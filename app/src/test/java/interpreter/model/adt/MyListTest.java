package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
class MyListTest {
    private IList<Integer> list;

    @BeforeEach
    void setUp() {
        list = new MyList<>();
    }

    @Test
    void newListHasSizeZero() {
        assertEquals(0, list.size());
    }

    @Test
    void addIncreasesSizeAndGetReturnsElementsInOrder() throws ADTException {
        list.add(10);
        list.add(20);
        assertEquals(2, list.size());
        assertEquals(10, list.get(0));
        assertEquals(20, list.get(1));
    }
    @Test
    void toListKeepsTheInsertionOrder() {
        list.add(10);
        list.add(20);
        assertEquals(List.of(10, 20), list.toList());
    }
    @Test
    void getWithNegativeIndexThrows() {
        assertThrows(ADTException.class, () -> list.get(-1));
    }

    @Test
    void getWithIndexEqualToSizeThrows() {
        list.add(10);
        assertThrows(ADTException.class, () -> list.get(1));
    }
}
package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryTest {
    private IDictionary<String, Integer> dict;

    @BeforeEach
    void setUp() {
        dict = new MyDictionary<>();
    }

    @Test
    void putThenLookupReturnsValue() throws ADTException {
        dict.put("x", 5);
        assertTrue(dict.isDefined("x"));
        assertEquals(5, dict.lookup("x"));
    }

    @Test
    void isDefinedIsFalseForMissingKey() {
        assertFalse(dict.isDefined("x"));
    }

    @Test
    void updateChangesExistingValue() throws ADTException {
        dict.put("x", 5);
        dict.update("x", 7);
        assertEquals(7, dict.lookup("x"));
    }

    @Test
    void lookupOfMissingKeyThrows() {
        var ex = assertThrows(ADTException.class, () -> dict.lookup("x"));
        assertEquals("key x is not defined", ex.getMessage());
    }

    @Test
    void updateOfMissingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.update("x", 7));
        assertFalse(dict.isDefined("x"));
    }
}
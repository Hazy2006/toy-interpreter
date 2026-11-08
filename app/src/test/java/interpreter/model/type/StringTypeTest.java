package interpreter.model.type;

import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringTypeTest {
    @Test
    void defaultValueIsEmptyString() {
        assertEquals(new StringValue(""), new StringType().defaultValue());
    }

    @Test
    void stringValueHasStringType() {
        assertEquals(new StringType(), new StringValue("a").getType());
    }

    @Test
    void equalStringValuesAreEqualAndHaveTheSameHashCode() {
        StringValue first = new StringValue("test.in");
        StringValue second = new StringValue("test.in");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
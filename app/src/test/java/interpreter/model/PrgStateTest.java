package interpreter.model;

import interpreter.exceptions.ADTException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void ofPutsTheProgramOnTheStackAndStartsWithAnEmptyFileTable() throws ADTException {
        NopStmt program = new NopStmt();
        PrgState state = PrgState.of(program);
        assertEquals(program, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());
        assertTrue(state.getFileTable().toMap().isEmpty());
    }
}
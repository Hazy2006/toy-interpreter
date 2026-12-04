package interpreter.model;

import interpreter.exceptions.ADTException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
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
    @Test
    void idsAreDistinct() {
        PrgState a = PrgState.of(new NopStmt());
        PrgState b = PrgState.of(new NopStmt());
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void isNotCompletedUntilTheStackIsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());      // NopStmt is on the stack
        state.oneStep();                         // pops it
        assertFalse(state.isNotCompleted());
    }
    @Test
    void oneStepOnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();                         // the stack is now empty
        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }
}
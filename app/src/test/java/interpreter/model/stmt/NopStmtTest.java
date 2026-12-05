package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import static org.junit.jupiter.api.Assertions.*;

class NopStmtTest {
    @Test
    void changesNothing() throws MyException {
        PrgState state = TestStates.empty();
        new NopStmt().execute(state);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(0, state.getOut().size());
    }
    @Test
    void theOldStatementsCreateNoThread() throws MyException {
        PrgState state = TestStates.empty();
        assertTrue(new NopStmt().execute(state).isEmpty());
        assertTrue(new VarDeclStmt("v", new IntType()).execute(state).isEmpty());
        assertTrue(new AssignStmt("v", new ValueExp(new IntValue(1))).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VarExp("v")).execute(state).isEmpty());
    }
}

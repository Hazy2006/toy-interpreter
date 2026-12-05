package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    private PrgState parent;
    private PrgState child;

    @BeforeEach                                   // int v; v = 10; fork(v = 30)
    void setUp() throws MyException {
        parent = TestStates.empty();
        new VarDeclStmt("v", new IntType()).execute(parent);
        new AssignStmt("v", new ValueExp(new IntValue(10))).execute(parent);
        child = new ForkStmt(new AssignStmt("v", new ValueExp(new IntValue(30))))
                .execute(parent).orElseThrow();
    }

    @Test
    void theChildGetsANewIdAndOnlyTheForkedStatement() {
        assertNotEquals(parent.getId(), child.getId());
        assertTrue(parent.getExeStack().isEmpty());            // the parent's stack is unchanged
        assertFalse(child.getExeStack().isEmpty());
    }

    @Test
    void theChildsSymTableIsACopy() throws MyException {
        child.oneStep();                                       // v = 30, in the child only
        assertEquals(new IntValue(30), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
    }

    @Test
    void heapOutAndFileTableAreShared() {
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
    }
}
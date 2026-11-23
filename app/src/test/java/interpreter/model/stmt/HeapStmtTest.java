package interpreter.model.stmt;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapStmtTest {
    private PrgState state;

    @BeforeEach                                   // Ref int v
    void setUp() throws MyException {
        state = TestStates.empty();
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
    }

    private void runAll() throws MyException {    // runs the stack without the controller
        while (!state.getExeStack().isEmpty()) state.getExeStack().pop().execute(state);
    }

    // ---- new
    @Test
    void newAllocatesAtAddressOneAndUpdatesTheVariable() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newWithUndeclaredVariableThrows() {
        assertThrows(StatementException.class,
                () -> new NewStmt("x", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void newOnANonReferenceThrows() throws MyException {
        new VarDeclStmt("n", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new NewStmt("n", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void newWithAValueOfTheWrongTypeThrows() {
        assertThrows(StatementException.class,
                () -> new NewStmt("v", new ValueExp(new BoolValue(true))).execute(state));
    }

    // ---- rH
    @Test
    void readHeapReadsTheValue() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        var value = new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap());
        assertEquals(new IntValue(20), value);
    }

    @Test
    void readHeapOfANonReferenceThrows() {
        var exp = new ReadHeapExp(new ValueExp(new IntValue(1)));
        assertThrows(ExpressionException.class, () -> exp.eval(state.getSymTable(), state.getHeap()));
    }

    @Test
    void readHeapOfAnAddressNotInTheHeapThrows() {   // v is (0, int) = null
        var exp = new ReadHeapExp(new VarExp("v"));
        assertThrows(ExpressionException.class, () -> exp.eval(state.getSymTable(), state.getHeap()));
    }

    // ---- wH
    @Test
    void writeHeapChangesTheLocation() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void writeHeapOnANonReferenceThrows() throws MyException {
        new VarDeclStmt("n", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("n", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void writeHeapOnAnAddressNotInTheHeapThrows() {
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void writeHeapWithAValueOfTheWrongTypeThrows() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new BoolValue(true))).execute(state));
    }

    // ---- while: int n; int count; n = start; while (n > 0) (n = n - 1; count = count + 1)
    private int loopRuns(int start) throws MyException {
        new VarDeclStmt("n", new IntType()).execute(state);
        new VarDeclStmt("count", new IntType()).execute(state);
        new AssignStmt("n", new ValueExp(new IntValue(start))).execute(state);
        state.getExeStack().push(new WhileStmt(
                new RelationalExp(RelOp.GT, new VarExp("n"), new ValueExp(new IntValue(0))),
                new CompStmt(
                        new AssignStmt("n", new ArithExp(ArithOp.SUB, new VarExp("n"), new ValueExp(new IntValue(1)))),
                        new AssignStmt("count", new ArithExp(ArithOp.ADD, new VarExp("count"), new ValueExp(new IntValue(1)))))));
        runAll();
        return ((IntValue) state.getSymTable().lookup("count")).val();
    }

    @Test
    void whileRunsZeroTimes() throws MyException { assertEquals(0, loopRuns(0)); }

    @Test
    void whileRunsOnce() throws MyException { assertEquals(1, loopRuns(1)); }

    @Test
    void whileRunsSeveralTimes() throws MyException { assertEquals(5, loopRuns(5)); }

    @Test
    void whileWithANonBooleanConditionThrows() {
        var loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(state));
    }
}
package interpreter.model.stmt;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.LogicExp;
import interpreter.model.exp.LogicOp;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssignStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = TestStates.empty();
    }

    private static ValueExp num(int n) { return new ValueExp(new IntValue(n)); }

    @Test
    void assignsValueToDeclaredVariable() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        new AssignStmt("v", num(2)).execute(state);
        assertEquals(new IntValue(2), state.getSymTable().lookup("v"));
    }

    @Test
    void assignmentToUndeclaredVariableThrows() {
        var ex = assertThrows(StatementException.class,
                () -> new AssignStmt("y", num(3)).execute(state));
        assertEquals("variable y was not declared", ex.getMessage());
    }

    @Test
    void typeMismatchThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        var ex = assertThrows(StatementException.class,
                () -> new AssignStmt("x", new ValueExp(new BoolValue(true))).execute(state));
        assertEquals("declared type of variable x and type of the assigned expression do not match",
                ex.getMessage());
    }

    @Test
    void divisionByZeroInExpressionThrowsExpressionException() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);
        var exp = new ArithExp(ArithOp.DIV, num(10), new ArithExp(ArithOp.SUB, num(2), num(2)));
        var ex = assertThrows(ExpressionException.class, () -> new AssignStmt("x", exp).execute(state));
        assertEquals("division by zero", ex.getMessage());
    }

    @Test
    void nonBooleanOperandInExpressionThrowsExpressionException() throws MyException {
        new VarDeclStmt("b", new BoolType()).execute(state);
        var exp = new LogicExp(LogicOp.AND, num(1), new ValueExp(new BoolValue(true)));
        var ex = assertThrows(ExpressionException.class, () -> new AssignStmt("b", exp).execute(state));
        assertEquals("first operand is not a boolean", ex.getMessage());
    }
}

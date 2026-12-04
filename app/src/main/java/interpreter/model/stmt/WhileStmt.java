package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import java.util.Optional;
public record WhileStmt(IExp cond, IStmt body) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean condition)))
            throw new StatementException("while: condition " + cond + " is not a boolean");
        if (condition) {
            state.getExeStack().push(this);  // check again after the body
            state.getExeStack().push(body);  // the body runs first
        }
        return Optional.empty();
    }

    @Override public String toString() { return "(while (" + cond + ") " + body + ")"; }
}
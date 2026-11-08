package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.model.PrgState;

class TestStates {
    static PrgState empty() throws ADTException {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();
        return state;
    }
}
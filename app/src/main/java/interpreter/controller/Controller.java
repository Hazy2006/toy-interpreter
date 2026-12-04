package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;
import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        display(prg);
        while (prg.isNotCompleted()) {
            prg.oneStep();
            repo.logPrgStateExec(prg);                        // before the collection
            prg.getHeap().setContent(safeGarbageCollector(
                    getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(prg);                        // after the collection
            display(prg);
        }
    }

    private void display(PrgState state) {
        if (displayFlag) System.out.println(state);
    }
}

package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.RefValue;
import java.util.List;
import java.util.Map;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        try {
            new Controller(repo, false).allStep();   // display off
        } catch (InterruptedException e) {
            fail("the test was interrupted");
        }
        return state;
    }

    @Test
    void example1PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }
    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsZeroTwice() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
    }

    @Test
    void example5PrintsFive() throws MyException {
        PrgState state = run(Examples.EX5);
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }
    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }


    @Test
    void example6PrintsTheReferences() throws MyException {
        PrgState s = run(Examples.EX6);
        assertEquals(List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType()))),
                s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())), s.getHeap().getContent());
    }

    @Test
    void example7PrintsTwentyAndTwentyFive() throws MyException {
        assertEquals(List.of(new IntValue(20), new IntValue(25)), run(Examples.EX7).getOut().toList());
    }

    @Test
    void example8PrintsTwentyAndThirtyFive() throws MyException {
        PrgState s = run(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(30)), s.getHeap().getContent());
    }

    @Test
    void example9PrintsTwentyWithTheSafeCollector() throws MyException {
        assertEquals(List.of(new IntValue(20)), run(Examples.EX9).getOut().toList());
    }

    @Test
    void example10CountsDown() throws MyException {
        assertEquals(List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                run(Examples.EX10).getOut().toList());
    }

    @Test
    void example11GivesTheResultOfSection14() throws MyException {
        PrgState main = run(Examples.EX11);
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));   // the child's v = 32 is not seen here
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(List.of(new IntValue(10), new IntValue(30), new IntValue(32), new IntValue(30)),
                main.getOut().toList());
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws MyException {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();                                              // its stack is now empty
        var controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, completed)));
    }

    @Test
    void aLocationReachableOnlyFromAChildIsKept() throws MyException {
        // Ref int v; fork(new(v, 5); print(rH(v))); nop; nop; nop
        // the nops keep main alive, so the GC runs while both threads exist
        IStmt program = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new ForkStmt(new CompStmt(new NewStmt("v", new ValueExp(new IntValue(5))),
                        new PrintStmt(new ReadHeapExp(new VarExp("v"))))),
                        new CompStmt(new NopStmt(), new CompStmt(new NopStmt(), new NopStmt()))));
        assertEquals(List.of(new IntValue(5)), run(program).getOut().toList());
    }
}
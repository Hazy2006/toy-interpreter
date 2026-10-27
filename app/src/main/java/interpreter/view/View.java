package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;

import java.util.Scanner;

public class View {
    private final Scanner in = new Scanner(System.in);
    private IStmt selected;

    public void run() {
        while (true) {
            System.out.println("\n1. Select a program");
            System.out.println("2. Run the selected program");
            System.out.println("0. Exit");
            switch (readLine("Option: ")) {
                case "1" -> selectProgram();
                case "2" -> runSelected();
                case "0" -> { return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private void selectProgram() {
        for (int i = 0; i < Examples.ALL.size(); i++)
            System.out.println((i + 1) + ". " + Examples.ALL.get(i));
        try {
            int choice = Integer.parseInt(readLine("Program number: "));
            selected = Examples.ALL.get(choice - 1);
            System.out.println("Selected: " + selected);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("Invalid program number.");
        }
    }

    private void runSelected() {
        if (selected == null) {
            System.out.println("Select a program first.");
            return;
        }
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), selected);
        try {
            new Controller(new Repository(state), true).allStep();
        } catch (MyException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
}

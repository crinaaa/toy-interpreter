package interpreter;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.dictionary.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3,
                Examples.EX4, Examples.EX5, Examples.EX6, Examples.EX7,
                Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11,
                Examples.BAD1, Examples.BAD2);
        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit\n"));
        for (int i=0;i<programs.size();i++)
        {
            IStmt program = programs.get(i);
            try {
                program.typecheck(new MyDictionary<>());
            } catch (MyException e) {
                System.out.println("Example " + (i + 1) + " rejected by the type checker: "
                        + e.getMessage());
                continue;
            }
            var repo = new Repository(PrgState.of(program), "log" + (i+1) + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(i+1),program.toString(), controller));
        }
        menu.show();
    }
}

//send.setOnAction(e -> {
//        sent.setText("Sent: " + message.getText());
//        message.clear();
//        });

//add.setOnAction(e -> {
//String text = newTask.getText().strip();
//            if (!text.isEmpty() && !tasks.contains(text)) {
//        tasks.add(text);
//                newTask.clear();
//            }
//                    });
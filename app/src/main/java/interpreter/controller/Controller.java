package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.heap.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;
import static interpreter.controller.GarbageCollector.getAddrFromSymTable;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;

//    public Controller(IRepository repo)
//    {
//        this.repo = repo;
//        this.displayFlag = true;
//    }

    public Controller(IRepository repo, boolean displayFlag)
    {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void setDisplayFlag (boolean displayFlag)
    {
        this.displayFlag = displayFlag;
    }

    public boolean getDisplayFlag()
    {
        return this.displayFlag;
    }

    public IRepository getRepo()
    {
        return this.repo;
    }

    public void display(PrgState state)
    {
        if (displayFlag)
            System.out.println(state);
    }

//    public PrgState oneStep(PrgState state) throws MyException
//    {
//        var stack = state.getExeStack();
//        if (stack.isEmpty())
//            throw new MyException("program state is empty");
//        IStmt crtStmt = stack.pop();
//        return crtStmt.execute(state);
//    }

//    public void allStep() throws MyException
//    {
//        PrgState prg = repo.getPrgList().get(0);
//        repo.logPrgStateExec(prg);
//        //display(prg);
//        while (!prg.getExeStack().isEmpty())
//        {
//            prg.oneStep();
//            repo.logPrgStateExec(prg);
//
//            //added for this assignment
//            prg.getHeap().setContent(safeGarbageCollector(
//                    getAddrFromSymTable(prg.getSymTable().toMap().values()),
//                    prg.getHeap().getContent()
//            ));
//            repo.logPrgStateExec(prg);
//            display(prg);
//        }
//    }

    //added for A5

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList)
    {
        return inPrgList.stream().
                filter(PrgState::isNotCompleted)
                .collect(Collectors.toList()); //a mutable list
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg: prgList)
            repo.logPrgStateExec(prg);  //before the step

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList(); //create a callable for every thread so we can execute it and return a result

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList))
        {
            try {
                future.get().ifPresent(newPrgList::add);  //retrieve the result of the task
            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException me)
                    throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg: prgList) {
            repo.logPrgStateExec(prg);  //save the results of the executions and display them
            display(prg);
        }

        repo.setPrgList(prgList);
    }

    public void allStep()  throws MyException, InterruptedException
    {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty())
            {
                collectGarbage(prgList); //find reachable addresses
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        }
        finally {
            executor.shutdownNow();
        }
    }

    private void collectGarbage(List<PrgState> prgList)
    {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());

        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }
}


package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    private IStmt createEmptyStatement() {
        return state -> Optional.empty();
    }

    @Test
    void testForkCreatesChildProgramState() throws Exception {
        PrgState parent = PrgState.of(createEmptyStatement());

        ForkStmt forkStmt = new ForkStmt(createEmptyStatement());

        Optional<PrgState> result = forkStmt.execute(parent);

        assertTrue(result.isPresent());
    }

    @Test
    void testChildHasDifferentId() throws Exception {
        PrgState parent = PrgState.of(createEmptyStatement());

        ForkStmt forkStmt = new ForkStmt(createEmptyStatement());

        PrgState child = forkStmt.execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
    }

    @Test
    void testChildHasCopyOfSymbolTable() throws Exception {
        PrgState parent = PrgState.of(createEmptyStatement());

        parent.getSymTable().put("x", new IntValue(10));

        ForkStmt forkStmt = new ForkStmt(createEmptyStatement());

        PrgState child = forkStmt.execute(parent).orElseThrow();

        // the child initially has the same variable and value
        assertEquals(new IntValue(10), child.getSymTable().lookup("x"));

        // the sym tables are different objects
        assertNotSame(parent.getSymTable(), child.getSymTable());

        // updating the child's variable does not change the parent's
        child.getSymTable().update("x", new IntValue(20));

        assertEquals(new IntValue(10), parent.getSymTable().lookup("x"));
        assertEquals(new IntValue(20), child.getSymTable().lookup("x"));
    }

    @Test
    void testChildHasSeparateExecutionStack() throws Exception {
        PrgState parent = PrgState.of(createEmptyStatement());

        IStmt childStatement = createEmptyStatement();

        ForkStmt forkStmt = new ForkStmt(childStatement);

        PrgState child = forkStmt.execute(parent).orElseThrow();

        assertNotSame(parent.getExeStack(), child.getExeStack());

        assertEquals(1, child.getExeStack().size());
        assertSame(childStatement, child.getExeStack().top());
    }

    @Test
    void testChildSharesOtherStructuresWithParent() throws Exception {
        PrgState parent = PrgState.of(createEmptyStatement());

        ForkStmt forkStmt = new ForkStmt(createEmptyStatement());

        PrgState child = forkStmt.execute(parent).orElseThrow();

        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getHeap(), child.getHeap());
    }
}

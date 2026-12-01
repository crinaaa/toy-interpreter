package interpreter.model;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.IStmt;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    private IStmt createEmptyStatement() {
        return state -> Optional.empty();
    }

    @Test
    void testProgramStatesHaveDifferentIds()
    {
        PrgState state1 = PrgState.of(createEmptyStatement());
        PrgState state2 = PrgState.of(createEmptyStatement());

        assertNotEquals(state1.getId(), state2.getId());
    }

    @Test
    void testOneStepOnEmptyStackThrowsException() throws ADTException {
        PrgState state = PrgState.of(createEmptyStatement());
        state.getExeStack().pop();

        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void testOneStepExecutesStatement() throws Exception
    {
        AtomicBoolean executed = new AtomicBoolean(false);
        IStmt statement = programState -> {
            executed.set(true);
            return Optional.empty();
        };

        PrgState state = PrgState.of(statement);
        Optional<PrgState> result = state.oneStep();

        assertTrue(executed.get());
        assertTrue(result.isEmpty());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void testIsNotCompletedWithNonEmptyStack() {
        PrgState state = PrgState.of(createEmptyStatement());

        assertTrue(state.isNotCompleted());
    }

    @Test
    void testIsNotCompletedWithEmptyStack() throws ADTException {
        PrgState state = PrgState.of(createEmptyStatement());

        state.getExeStack().pop();

        assertFalse(state.isNotCompleted());
    }
}
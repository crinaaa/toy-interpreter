package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.dictionary.IDictionary;
import interpreter.model.adt.dictionary.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TypeCheckerTest {

    //helpers

    private static final IType INT = new IntType();
    private static final IType BOOL = new BoolType();
    private static final IType STRING = new StringType();
    private static final IType REF_INT = new RefType(new IntType());

    private static final IExp ONE = new ValueExp(new IntValue(1));
    private static final IExp TRUE = new ValueExp(new BoolValue(true));
    private static final IExp FILE = new ValueExp(new StringValue("test.in"));

    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    //env with one single variable declared
    private static IDictionary<String, IType> envWith(String name, IType type) throws MyException {
        IDictionary<String, IType> env = emptyEnv();
        env.put(name, type);
        return env;
    }

    private static void assertRejected(IExp exp, IDictionary<String, IType> env) {
        assertThrows(TypeCheckException.class, () -> exp.typecheck(env));
    }

    private static void assertRejected(IStmt stmt, IDictionary<String, IType> env) {
        assertThrows(TypeCheckException.class, () -> stmt.typecheck(env));
    }

    //expressions

    @Test
    void aValueHasItsOwnType() throws MyException {
        assertEquals(INT, ONE.typecheck(emptyEnv()));
        assertEquals(BOOL, TRUE.typecheck(emptyEnv()));
        assertEquals(STRING, FILE.typecheck(emptyEnv()));
    }

    @Test
    void aVariableHasItsDeclaredType() throws MyException {
        assertEquals(REF_INT, new VarExp("a").typecheck(envWith("a", REF_INT)));
    }

    @Test
    void anUndeclaredVariableIsRejected() {
        assertRejected(new VarExp("x"), emptyEnv());
    }

    @Test
    void arithmeticOnIntegersIsAnInteger() throws MyException {
        assertEquals(INT, new ArithExp(ArithOp.ADD, ONE, ONE).typecheck(emptyEnv()));
    }

    @Test
    void arithmeticOnANonIntegerIsRejected() {
        assertRejected(new ArithExp(ArithOp.ADD, TRUE, ONE), emptyEnv());
        assertRejected(new ArithExp(ArithOp.ADD, ONE, TRUE), emptyEnv());
    }

    @Test
    void logicOnBooleansIsABoolean() throws MyException {
        assertEquals(BOOL, new LogicExp(LogicOp.AND, TRUE, TRUE).typecheck(emptyEnv()));
    }

    @Test
    void logicOnANonBooleanIsRejected() {
        assertRejected(new LogicExp(LogicOp.AND, ONE, TRUE), emptyEnv());
        assertRejected(new LogicExp(LogicOp.AND, TRUE, ONE), emptyEnv());
    }

    @Test
    void aComparisonOfIntegersIsABoolean() throws MyException {
        assertEquals(BOOL, new RelationalExp(RelOp.LT, ONE, ONE).typecheck(emptyEnv()));
    }

    @Test
    void aComparisonOfANonIntegerIsRejected() {
        assertRejected(new RelationalExp(RelOp.EQ, TRUE, ONE), emptyEnv());
        assertRejected(new RelationalExp(RelOp.EQ, ONE, TRUE), emptyEnv());
    }

    @Test
    void readHeapGivesTheInnerType() throws MyException {
        IExp readA = new ReadHeapExp(new VarExp("a"));
        assertEquals(INT, readA.typecheck(envWith("a", REF_INT)));
        assertEquals(REF_INT, readA.typecheck(envWith("a", new RefType(REF_INT))));
    }

    @Test
    void readHeapOfANonReferenceIsRejected() throws MyException {
        assertRejected(new ReadHeapExp(new VarExp("v")), envWith("v", INT));
    }

    //simple statements

    @Test
    void aDeclarationAddsTheVariable() throws MyException {
        var after = new VarDeclStmt("v", INT).typecheck(emptyEnv());
        assertTrue(after.isDefined("v"));
        assertEquals(INT, after.lookup("v"));
    }

    @Test
    void aSecondDeclarationIsRejected() throws MyException {
        assertRejected(new VarDeclStmt("v", BOOL), envWith("v", INT));
    }

    @Test
    void anAssignmentOfTheRightTypeIsAccepted() throws MyException {
        var after = new AssignStmt("v", ONE).typecheck(envWith("v", INT));
        assertEquals(INT, after.lookup("v"));
    }

    @Test
    void anAssignmentOfTheWrongTypeIsRejected() throws MyException {
        assertRejected(new AssignStmt("v", TRUE), envWith("v", INT));
    }

    @Test
    void anAssignmentToAnUndeclaredVariableIsRejected() {
        assertRejected(new AssignStmt("v", ONE), emptyEnv());
    }

    @Test
    void theSecondStatementSeesTheDeclarationsOfTheFirst() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("v", INT), new AssignStmt("v", ONE));
        assertTrue(program.typecheck(emptyEnv()).isDefined("v"));
    }

    @Test
    void printAcceptsAnyTypeButNotAnIllTypedExpression() throws MyException {
        assertNotNull(new PrintStmt(ONE).typecheck(emptyEnv()));
        assertNotNull(new PrintStmt(TRUE).typecheck(emptyEnv()));
        assertRejected(new PrintStmt(new VarExp("x")), emptyEnv());
    }

    @Test
    void nopKeepsTheEnvironment() throws MyException {
        assertTrue(new NopStmt().typecheck(envWith("v", INT)).isDefined("v"));
    }

    //control statements (+scope)

    @Test
    void aNonBooleanConditionIsRejected() {
        assertRejected(new IfStmt(ONE, new NopStmt(), new NopStmt()), emptyEnv());
        assertRejected(new WhileStmt(ONE, new NopStmt()), emptyEnv());
    }

    @Test
    void anErrorInsideABranchOrBodyIsFound() {
        IStmt bad = new PrintStmt(new ArithExp(ArithOp.ADD, TRUE, ONE));
        assertRejected(new IfStmt(TRUE, bad, new NopStmt()), emptyEnv());
        assertRejected(new IfStmt(TRUE, new NopStmt(), bad), emptyEnv());
        assertRejected(new WhileStmt(TRUE, bad), emptyEnv());
        assertRejected(new ForkStmt(bad), emptyEnv());
    }

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() throws MyException {
        // both branches declare x: this also fails if they share one copy
        IStmt stmt = new IfStmt(TRUE, new VarDeclStmt("x", INT), new VarDeclStmt("x", INT));
        var after = stmt.typecheck(envWith("v", INT));
        assertFalse(after.isDefined("x"));
        assertTrue(after.isDefined("v"));
    }

    @Test
    void aVariableDeclaredInAWhileBodyIsUnknownAfterTheLoop() throws MyException {
        var after = new WhileStmt(TRUE, new VarDeclStmt("x", INT)).typecheck(envWith("v", INT));
        assertFalse(after.isDefined("x"));
        assertTrue(after.isDefined("v"));
    }

    @Test
    void aVariableDeclaredInAForkIsUnknownAfterIt() throws MyException {
        var after = new ForkStmt(new VarDeclStmt("x", INT)).typecheck(envWith("v", INT));
        assertFalse(after.isDefined("x"));
        assertTrue(after.isDefined("v"));
    }

    @Test
    void aForkSeesTheVariablesOfItsParent() throws MyException {
        assertNotNull(new ForkStmt(new AssignStmt("v", ONE)).typecheck(envWith("v", INT)));
    }

    //heap statements

    @Test
    void newAndWriteHeapOfTheRightTypeAreAccepted() throws MyException {
        assertNotNull(new NewStmt("a", ONE).typecheck(envWith("a", REF_INT)));
        assertNotNull(new WriteHeapStmt("a", ONE).typecheck(envWith("a", REF_INT)));
    }

    @Test
    void newIsRejected() throws MyException {
        assertRejected(new NewStmt("a", TRUE), envWith("a", REF_INT));  // wrong inner type
        assertRejected(new NewStmt("a", ONE), envWith("a", INT));       // not a reference
        assertRejected(new NewStmt("a", ONE), emptyEnv());              // not declared
    }

    @Test
    void writeHeapIsRejected() throws MyException {
        assertRejected(new WriteHeapStmt("a", TRUE), envWith("a", REF_INT));
        assertRejected(new WriteHeapStmt("a", ONE), envWith("a", INT));
        assertRejected(new WriteHeapStmt("a", ONE), emptyEnv());
    }

    //file statements

    @Test
    void fileStatementsOfTheRightTypeAreAccepted() throws MyException {
        assertNotNull(new OpenRFileStmt(FILE).typecheck(emptyEnv()));
        assertNotNull(new ReadFileStmt(FILE, "v").typecheck(envWith("v", INT)));
        assertNotNull(new CloseRFileStmt(FILE).typecheck(emptyEnv()));
    }

    @Test
    void openAndCloseOfANonStringAreRejected() {
        assertRejected(new OpenRFileStmt(ONE), emptyEnv());
        assertRejected(new CloseRFileStmt(ONE), emptyEnv());
    }

    @Test
    void readFileIsRejected() throws MyException {
        assertRejected(new ReadFileStmt(ONE, "v"), envWith("v", INT));      // not a string
        assertRejected(new ReadFileStmt(FILE, "v"), envWith("v", BOOL));    // not an int variable
        assertRejected(new ReadFileStmt(FILE, "v"), emptyEnv());            // not declared
    }

    //programs examples

    @Test
    void allExamplesAreWellTyped() throws MyException {
        var programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8,
                Examples.EX9, Examples.EX10, Examples.EX11);
        for (IStmt program : programs)
            program.typecheck(emptyEnv());      // must not throw
    }

    @Test
    void theIllTypedExamplesOfTheAssignmentAreRejected() {
        IStmt declV = new VarDeclStmt("v", INT);
        IExp v = new VarExp("v");

        // int v; v = true
        assertRejected(new CompStmt(declV, new AssignStmt("v", TRUE)), emptyEnv());

        // Ref int a; new(a, true)
        assertRejected(new CompStmt(new VarDeclStmt("a", REF_INT), new NewStmt("a", TRUE)), emptyEnv());

        // int v; while (v) print(v)
        assertRejected(new CompStmt(declV, new WhileStmt(v, new PrintStmt(v))), emptyEnv());

        // int v; print(rH(v))
        assertRejected(new CompStmt(declV, new PrintStmt(new ReadHeapExp(v))), emptyEnv());

        // bool c; c = true; (if c then int x else int x); print(x)
        assertRejected(new CompStmt(new VarDeclStmt("c", BOOL),
                new CompStmt(new AssignStmt("c", TRUE),
                        new CompStmt(new IfStmt(new VarExp("c"),
                                new VarDeclStmt("x", INT), new VarDeclStmt("x", INT)),
                                new PrintStmt(new VarExp("x"))))), emptyEnv());

        // int v; fork(int w); print(w)
        assertRejected(new CompStmt(declV,
                new CompStmt(new ForkStmt(new VarDeclStmt("w", INT)),
                        new PrintStmt(new VarExp("w")))), emptyEnv());

        // int v; (if (v < 1) then print(v) else print(true + 1))
        assertRejected(new CompStmt(declV,
                new IfStmt(new RelationalExp(RelOp.LT, v, ONE),
                        new PrintStmt(v),
                        new PrintStmt(new ArithExp(ArithOp.ADD, TRUE, ONE)))), emptyEnv());
    }
}

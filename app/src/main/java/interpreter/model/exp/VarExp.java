package interpreter.model.exp;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.dictionary.IDictionary;
import interpreter.model.adt.heap.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record VarExp(String id) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws ADTException {
        return symTable.lookup(id);
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id))
            throw new TypeCheckException("variable " + id + " is not declared");
        return typeEnv.lookup(id);
    }

    @Override
    public String toString()
    {
        return id;
    }
}

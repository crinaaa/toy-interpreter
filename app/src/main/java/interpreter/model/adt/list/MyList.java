package interpreter.model.adt.list;

import interpreter.exceptions.ADTException;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T>{
    private final List<T> list;

    public MyList()
    {
        this.list = new ArrayList<>();
    }

    @Override
    public synchronized void add(T element) {
        this.list.add(element);
    }

    @Override
    public synchronized T remove(int index) throws ADTException {
        if (index < 0 || index >= this.list.size())
            throw new ADTException("Index out of bounds!");
        return this.list.remove(index);
    }

    @Override
    public synchronized T get(int index) throws ADTException {
        if (index < 0 || index >= this.list.size())
            throw new ADTException("Index out of bounds!");
        return this.list.get(index);
    }

    @Override
    public synchronized int size() {
        return this.list.size();
    }

    @Override
    public synchronized String toString() {
        return this.list.toString();
    }

    @Override
    public synchronized List<T> toList() {
        return new ArrayList<>(this.list);
    }

    @Override
    public synchronized boolean isEmpty() {
        return this.list.isEmpty();
    }
}

package com.wafitz.pixelspacebase.levels;

import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TestCells<T> extends SparseArray<T> {
    private final HashMap<Integer, T> cells = new HashMap<>();

    @Override public T get(int cell) { return cells.get(cell); }
    @Override public void put(int cell, T value) { cells.put(cell, value); }
    @Override public List<T> values() { return new ArrayList<>(cells.values()); }
}

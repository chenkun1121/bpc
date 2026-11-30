package vppvwgc2d.bp_common;

import vppvwgc2d.common.Instance;

import java.util.ArrayList;


//多种列的模式
public class PoolColumn {
    Instance inst;
    public ArrayList<Column> columns;

    public PoolColumn(Instance inst) {
        // TODO Auto-generated constructor stub
        this.inst = inst;
        columns = new ArrayList<>();
    }

    public Column get(int index) {
        return columns.get(index);
    }

    public boolean contains(Column col) {
        return columns.contains(col);
    }

    public void add(Column column) {
        column.index = columns.size();
        columns.add(column);
    }

    public void add(ArrayList<Column> list) {
        for (Column col : list) {
            add(col);
        }
    }

    public int size() {
        return columns.size();
    }
}

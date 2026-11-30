package vppvwgc2d.bp_common;


import ilog.concert.IloNumVar;
import vppvwgc2d.bpc.LP;
import vppvwgc2d.bpc.SubsetRowCut;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;



//描述一个列，列的物品，体积，成本，对偶的rc，是否满足分支
public class    Column implements Comparable<Column> {
    //   public String name;
    public int[] items; // list of items
    transient public BitSet flag;

    public int w;   // weight
    public int v;   // volume
    public double cost;
    public double rc; // reduced cost
    transient public IloNumVar var;
    public int index;  // index in poolColumn

    public Column(Instance inst, int[] items) {
        // TODO Auto-generated constructor stub
        this.items = items;
        Arrays.sort(items);
        this.flag = inst.bitSet(items);
        this.w = inst.weight(items);
        this.v = inst.volume(items);
        this.cost = inst.cost(w, v);

        assert w <= inst.W && v <= inst.V : "Column() > Invalid column of weight " + w + "  volume " + v;
    }

    //items转化为list
    public ArrayList<Integer> getItemList() {
        ArrayList<Integer> list = new ArrayList<>(items.length);
        for (Integer item : items) list.add(item);
        return list;
    }

    public int numOfSameItems(ArrayList<Integer> list) {
        int cnt = 0;
        for (Integer e : list) {
            if (flag.get(e)) cnt++;
        }
        return cnt;
    }

    /**
     * compute the number of items used in both a and this column
     *
     * @param a - the set of input items
     * @return the number of items used in both column and a
     */
    public int numOfSameItems(int[] a) {
        int cnt = 0;
        for (int j : a) {
            if (flag.get(j)) ++cnt;
        }
        return cnt;
    }

    public int numOfSameItems(int a, int b, int c) {
        int cnt = 0;
        if (flag.get(a)) ++cnt;
        if (flag.get(b)) ++cnt;
        if (flag.get(c)) ++cnt;
        return cnt;
    }

//    public double compute_rc(Instance inst, double[] dual, PoolCut poolCut) {
//        rc = cost;
//        for (int item : items) {
//            rc -= dual[item];
//        }
//        int N = inst.N;
//        if (Global.BranchOnNumOfBins) {
//            rc -= dual[inst.N];
//            N += 1;
//        }
//        for (int i = 0; i < poolCut.size(); ++i) {
//            SubsetRowCut cut = poolCut.get(i);
//            int count = cut.count(items);
//            if (count >= 2) {
//                rc -= cut.dual;
//            }
//        }
//        return rc;
//    }



    /**
     * 计算列的对偶rc
     *
     * @param inst   实例
     * @param dual   对偶变量
     * @param cuts   剪枝约束
     * @return       对偶rc
     */
    public double compute_rc(Instance inst, double[] dual, ArrayList<SubsetRowCut> cuts) {
        rc = cost;
        for (int item : items) {
            rc -= dual[item];
        }
        int N = inst.N;
        if (Global.BranchOnNumOfBins) {
            rc -= dual[inst.N];
            N += 1;
        }
        for (int i = 0; i < cuts.size(); ++i) {
            SubsetRowCut srcut = cuts.get(i);
            int count = srcut.count(items);
            if (count >= 2) {
                rc -= srcut.dual;
            }
        }
        return rc;
    }

    /**
     * 检查列是否有效（不包含详细信息）
     *
     * @param node - LP节点
     * @return true表示有效，false表示无效
     */
    public boolean isValidwithoutInfo(LP node) {
        boolean va = true;
        for (int i = 0; i < node.agg.length; i++) {
            if (node.agg[i].length < 2) continue;
            int cnt = numOfSameItems(node.agg[i]);
            if (cnt > 0 && cnt < node.agg[i].length) {
                va = false;
                return va;
            }
        }

        for (int i = 0; i < node.cfc.length; i++) {
            if (!flag.get(i)) continue;
            int cnt = numOfSameItems(node.cfc[i]);
            if (cnt > 0) {
                va = false;
                return va;
            }
        }
        return va;
    }
    public void isValid(LP node) {
        for (int i = 0; i < node.agg.length; i++) {
            if (node.agg[i].length < 2) continue;
            int cnt = numOfSameItems(node.agg[i]);
            if (cnt > 0 && cnt < node.agg[i].length) {
                System.err.println(
                        "Column.isValid > " + items + " do not take all " + Arrays.toString(node.agg[i]) + " " + cnt);
            }
        }

        for (int i = 0; i < node.cfc.length; i++) {
            if (!flag.get(i)) continue;
            int cnt = numOfSameItems(node.cfc[i]);
            if (cnt > 0) {
                System.err.println("Column.isValid > " + items + " gets trouble in conflict " + Arrays.toString(
                        node.cfc[i]) + " to " + i + " " + cnt);
            }
        }
    }

    @Override
    public boolean equals(Object obj) {
        // TODO Auto-generated method stub
        Column col = (Column) obj;
        return Arrays.equals(this.items, col.items);
    }

    public String toLog() {
        return String.valueOf(items.length) + "\t" + Arrays.toString(items);
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        return "(" + w + "," + v + "," + cost + ")  " + Arrays.toString(items);
    }

    @Override
    public int compareTo(Column o) {
        // TODO Auto-generated method stub
        int m = Math.min(items.length, o.items.length);
        for (int i = 0; i < m; i++) {
            int a = items[i];
            int b = o.items[i];
            if (a != b)
                return a - b;
        }
        return items.length - o.items.length;
    }
}
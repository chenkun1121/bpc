package vppvwgc2d.bp_common;

import vppvwgc2d.bpc.LP;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;

import java.util.ArrayList;
import java.util.Collections;


//一个线性解
public class LPSol {
    Instance inst;
    public ArrayList<Column> clist;
    public ArrayList<Double> vlist; //表示一个列中的物品是否被选中
    public double num;  // number of columns used
    public double cost; // total cost of the packing solution

    public LPSol(Instance inst, ArrayList<Column> clist, ArrayList<Double> vlist) {
        // TODO Auto-generated constructor stub
        this.inst = inst;
        this.clist = clist;
        this.vlist = vlist;

        this.cost = 0;
        this.num = 0;
        for (int i = 0; i < clist.size(); i++) {
            cost += (clist.get(i).cost) * vlist.get(i);
            num += vlist.get(i);
        }
    }


    //可以改进，排序问题
    public void sort(){ // value decreasing
        for(int i = 0; i < vlist.size(); ++i){
            for(int j = i+1; j < vlist.size(); ++j ){
                if(vlist.get(i) < vlist.get(j)){
                    Collections.swap(vlist, i, j);
                    Collections.swap(clist, i, j);
                }
            }
        }
    }

    public void check(LP node) {
        for (Column col : clist) {
            col.isValid(node);
        }
    }

//    public double get_3(Integer a, Integer b, Integer c) {
//        double v = 0;
//        for (int i = 0; i < clist.size(); i++) {
//            Column col = clist.get(i);
//            if (col.items.contains(a)) {
//                if (col.items.contains(b)) {
//                    v += vlist.get(i);
//                } else if (col.items.contains(c)) {
//                    v += vlist.get(i);
//                }
//            } else if (col.items.contains(b) && col.items.contains(c)) {
//                v += vlist.get(i);
//            }
//        }
//        return v;
//    }

    //所有列中包括a与b物品的值；
    public double get_anb(Integer a, Integer b) {
        double v = 0;
        for (int i = 0; i < clist.size(); i++) {
            Column col = clist.get(i);
            //flag是一个BitSet，表示列中包含的物品
            if (col.flag.get(a) && col.flag.get(b)) {
                v += vlist.get(i);
            }
        }
        return v;
    }

    public boolean isIntegerFeasible() {
        for (double v : vlist) {
            if (Math.abs(v - 1) > Global.RC_EPS) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        StringBuilder sb = new StringBuilder();
        sb.append(clist.size()).append(" \r\n");
        for (int i = 0; i < vlist.size(); i++) {
            double v = vlist.get(i);
            Column col = clist.get(i);
            sb.append("column_").append(i + 1).append("\t ").append(col.toString()).append("\t ").append(v).append(
                    "\r\n");
        }
        return sb.toString();
    }

    public String toLogRecord() {
        StringBuilder sb = new StringBuilder();
        sb.append("\r\n#Cost: ").append(cost).append("\r\n");
        sb.append("# ").append(clist.size()).append(" \r\n");
        for (int i = 0; i < vlist.size(); i++) {
            double v = vlist.get(i);
            Column col = clist.get(i);
            sb.append("# column_").append(i + 1).append("  ").append(col.toString()).append("  ").append(v).append(
                    "\r\n");
        }
        return sb.toString();
    }

}

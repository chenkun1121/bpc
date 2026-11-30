package vppvwgc2d.bpc;

import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;
import vppvwgc2d.common.Pair;
import vppvwgc2d.common.Result;

import java.util.ArrayList;
import java.util.BitSet;

public class Branch {
    Instance inst;
    Result result;

    public Branch(Instance inst, Result result) {
        // TODO Auto-generated constructor stub
        this.inst = inst;
        this.result = result;
    }

    public ArrayList<LP> branch(LP parent) {
        long start = System.currentTimeMillis();
        if (Global.BranchOnNumOfBins && !Global.isInteger(parent.sol.num)) {
            int floor = (int) parent.sol.num;
            parent.children = new ArrayList<>();
            LP child1 = new LP(inst, parent, floor, true);         // case: numOfBins <= floor
            LP child2 = new LP(inst, parent, floor + 1, false); // case: numOfbins >= floor +1
            parent.children.add(child1);
            parent.children.add(child2);
        } else {
            // TODO: check whether agg[a] + agg[b] violates capacity W V
            double min = Integer.MAX_VALUE;
            Pair<Integer> best = null;
            BitSet tabu = new BitSet(inst.N);
            for (int b = 0; b < inst.N; b++) {
                if (b != parent.agg[b][parent.agg[b].length - 1]) continue;
                tabu.clear();
                for (int h = 0; h < parent.agg[b].length; ++h)
                    tabu.set(parent.agg[b][h]);
                for (int h = 0; h < parent.cfc[b].length; ++h)
                    tabu.set(parent.cfc[b][h]);
                for (int a = 0; a < b; ++a) {
                    if (tabu.get(a) || a != parent.agg[a][parent.agg[a].length - 1]) continue;
                    double v = parent.sol.get_anb(b, a);
                    double d = Math.abs(v - 0.5);
                    if (d < min) {
                        min = d;
                        best = new Pair<>(a, b);
                    }
                }
            }

            assert best != null;
            double v = parent.sol.get_anb(best.a, best.b);
            if (Global.isInteger(v)) {
                System.err.println("Branch: " + best.a + "  " + best.b + "  " + v + "  branching is not fractional..");
            }

            parent.children = new ArrayList<>();
            LP child1 = new LP(inst, parent, best.a, best.b, false);
            LP child2 = new LP(inst, parent, best.a, best.b, true);
            parent.children.add(child1);
            parent.children.add(child2);

        }
        result.time_br += 0.001 * (System.currentTimeMillis() - start);
        return parent.children;

    }

//    public ArrayList<LP> branch(LP parent) {
//        long start = System.currentTimeMillis();
//
//        if (Global.BranchOnNumOfBins && !Global.isInteger(parent.sol.num)) {
//            int floor = (int) parent.sol.num;
////            int floor = Global.floor(parent.sol.num);
//            parent.children = new ArrayList<>();
//            LP child1 = new LP(inst, parent, floor, true);         // case: numOfBins <= floor
//            LP child2 = new LP(inst, parent, floor + 1, false); // case: numOfbins >= floor +1
//            parent.children.add(child1);
//            parent.children.add(child2);
//        } else {
////			double min = Integer.MAX_VALUE;
//            double max = Global.RC_EPS;
//            Pair<Integer> best = null;
//            BitSet tabu = new BitSet(inst.N);
//            for (int b = 0; b < inst.N; b++) {
//                if (b != parent.agg[b][parent.agg[b].length - 1]) continue;
//                tabu.clear();
//                for (int h = 0; h < parent.agg[b].length; ++h)
//                    tabu.set(parent.agg[b][h]);
//                for (int h = 0; h < parent.cfc[b].length; ++h)
//                    tabu.set(parent.cfc[b][h]);
//                for (int a = 0; a < b; ++a) {
//                    if (tabu.get(a) || a != parent.agg[a][parent.agg[a].length - 1]) continue;
//                    double v = parent.sol.get_anb(b, a);
//                    // double d = Math.abs(v - 0.5);
//                    double cost = 0;
//                    for (Column col : parent.sol.clist) {
//                        if (col.flag.get(a) && col.flag.get(b)) {
//                            cost += col.cost;
//                        }
//                    }
//                    double d = (0.5 - Math.abs(v - 0.5)) * cost;
////					if (d < min) {
////						min = d;
//                    if (d > max) {
//                        max = d;
//                        best = new Pair<>(a, b);
//                    }
////					else if (d == min) {
////						if (y2 - x1 < best.b - best.a) {
////							best = new Pair<Integer>(x1, y2);
////						}
////					}
//                }
//            }
//
//            assert best != null;
//            double v = parent.sol.get_anb(best.a, best.b);
//            if (Global.isInteger(v)) {
//                System.err.println("Branch: " + best.a + "  " + best.b + "  " + v + "  branching is not fractional..");
//            }
//
//            parent.children = new ArrayList<>();
//            LP child1 = new LP(inst, parent, best.a, best.b, false);
//            LP child2 = new LP(inst, parent, best.a, best.b, true);
//            parent.children.add(child1);
//            parent.children.add(child2);
//
//        }
//        result.time_br += System.currentTimeMillis() - start;
//        return parent.children;
//
//    }

}

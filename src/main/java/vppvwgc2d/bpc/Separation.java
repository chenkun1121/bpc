package vppvwgc2d.bpc;

import vppvwgc2d.bp_common.Column;
import vppvwgc2d.bp_common.LPSol;
import vppvwgc2d.common.Instance;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;


// Sepration of subset row cuts
public class Separation {
    Instance inst;
    int maxNumCuts = 8;
    double minViolation = 0.1;
    double timeOnCutSeparation;

    public Separation(Instance inst) {
        this.inst = inst;
    }

    private int key(int a, int b){
        assert a < b : "Separation.key: a < b vioated";
        return (a << 16) + b;
    }

    public ArrayList<SubsetRowCut> generateCuts(LPSol sol) {
        long start = System.currentTimeMillis();
        sol.sort();
        HashMap<Integer, Integer> ab2index = new HashMap<>();
        ArrayList<SubsetRowCut> cuts = new ArrayList<>();
        for(int i = 0; i < sol.clist.size(); ++i){
            Column col = sol.clist.get(i);
            for(int h1 = 0; h1 < col.items.length; ++h1){
                int a = col.items[h1];
                for(int h2 = h1 +1; h2 <col.items.length; ++h2){
                    int b = col.items[h2];
                    int key = key(a,b);
                    if(!ab2index.containsKey(key)){
                        ab2index.put(key, i);
                    }
                }
            }
        }
        double lbViolation = minViolation;
        for(int i = 0; i < sol.clist.size(); ++i){
            Column col = sol.clist.get(i);
            for(int h1 = 0; h1 < col.items.length; ++h1){
                int x = col.items[h1];
                for(int h2 = h1 +1; h2 <col.items.length; ++h2){
                    int y = col.items[h2];
                    int xy = key(x,y);
                    if(ab2index.get(xy) != i) continue;
                    for(int z = 0; z < inst.N; ++z){
                        if(z == x || z == y) continue;
                        int a = z < x ? z : x;
                        int b = z < x ? x : (z < y ? z : y);
                        int c = z > y ? z : y;   
                        int ac = key(a,c);
                        int bc = key(b,c);
                        if(!ab2index.containsKey(ac) || !ab2index.containsKey(bc)) continue;
                        if(ab2index.get(ac) < i || ab2index.get(bc) < i) continue;
                        double violation = -1.0;
                        for (int j = i; j < sol.clist.size(); ++j) {
                            if (sol.clist.get(j).numOfSameItems(a, b, c) >= 2) {
                                violation += sol.vlist.get(j);
                            }
                        }
                        if(violation >= lbViolation){
                            lbViolation = violation;
                            SubsetRowCut cut = new SubsetRowCut(a,b,c);
                            cuts.add(0, cut);
                            if(cuts.size() > maxNumCuts) {
                                cuts.remove(cuts.size() - 1);
                            }
                        }
                    }
                }
            }
        }

        timeOnCutSeparation += 0.001 * (System.currentTimeMillis() - start);
        return cuts;
    }

    public ArrayList<SubsetRowCut> solve(LP lp) {
        long start = System.currentTimeMillis();
        double _cost = 0;
        double _vio = 0;
        SubsetRowCut best = null;
        for (int a = 0; a + 2 < inst.N; ++a) {  // todo: improve
            for (int b = a + 1; b + 1 < inst.N; ++b) {
                for (int c = b + 1; c < inst.N; ++c) {
                    double sum = 0;
                    double cost = 0;
                    for (int i = 0; i < lp.sol.clist.size(); ++i) {
                        if (lp.sol.clist.get(i).numOfSameItems(a, b, c) >= 2) {
                            Column col = lp.sol.clist.get(i);
                            double x = lp.sol.vlist.get(i);
                            sum += x;
                            cost += col.cost;
                        }
                    }
                    double violation = sum - 1;
                    cost = cost * violation;
                    if (violation > minViolation) {
                        if (cost > _cost) {
//                        minViolation = violation;
                            _cost = cost;
                            best = new SubsetRowCut(a, b, c);
                        }
                    }
                }
            }
        }
        ArrayList<SubsetRowCut> list = new ArrayList<>();
        if (best != null) {
            list.add(best);
            //		System.out.println("Root > separate cut " + best.Triplet + "\t" + _vio + "\t" + _cost + "\t" + lp.lb);
        }
        timeOnCutSeparation += 0.001 * (System.currentTimeMillis() - start);
        return list;
    }

}

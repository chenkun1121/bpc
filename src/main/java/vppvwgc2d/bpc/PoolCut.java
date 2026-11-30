package vppvwgc2d.bpc;

import vppvwgc2d.common.*;

import java.util.*;

/**
 * Pool of SubsetRowCuts
 */
public class PoolCut {
    Instance inst;
    ArrayList<SubsetRowCut> cuts;
    HashMap<Long, Integer> cut2index;

    public PoolCut(Instance inst) {
        this.inst = inst;
        this.cuts = new ArrayList<>();
        this.cut2index = new HashMap<>();
    }

    public int size() {
        return cuts.size();
    }

    private long key(SubsetRowCut cut) {
        long a = cut.triplet.get(0);
        long b = cut.triplet.get(1);
        long c = cut.triplet.get(2);
        long key = (a << 32) + (b << 16) + c;
        return key;
    }

    public void add(SubsetRowCut cut) {
        cut.index = cuts.size();
        cuts.add(cut);

        cut2index.put(key(cut), cut.index);
    }

    public SubsetRowCut get(int index) {
        return cuts.get(index);
    }

    public int indexOf(SubsetRowCut cut) {
        return cut2index.getOrDefault(key(cut), -1);
    }

    // public void indexOf(int a, int b, int c){
    //     if(a > b){ // ensure a <= b
    //         int t = a;
    //         a = b;
    //         b = t;
    //     }
    //     if(b > c) { // ensure b <= c
    //         int t = b;
    //         b = c;
    //         c = t;
    //     }
    //     long key = (a << 32) + (b << 16) + c;
    //      return cut2index.getOrDefault(key, -1);
    // }
}

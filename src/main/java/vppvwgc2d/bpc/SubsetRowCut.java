package vppvwgc2d.bpc;

import ilog.concert.IloRange;
import vppvwgc2d.bp_common.LPSol;

import java.util.ArrayList;
import java.util.BitSet;

public class SubsetRowCut {
    public ArrayList<Integer> triplet;
    transient BitSet bitset;
    int index;
    transient IloRange range;
    public double dual; // dual value
    int lastColumnIndex;

    transient double violation; // violation when separated for the first time

    public SubsetRowCut(int a, int b, int c) {
        assert a < b && b < c : "SubsetRowCut: a,b,c NOT in order";
        this.index = -1;
        this.triplet = new ArrayList<>();
        this.triplet.add(a);
        this.triplet.add(b);
        this.triplet.add(c);
        this.bitset = new BitSet();
        bitset.set(a);
        bitset.set(b);
        bitset.set(c);
    }

    public boolean contains(int item) {
        return bitset.get(item);
    }

    public int count(int[] items) {
        int c = 0;
        for (int item : items) {
            if (bitset.get(item)) ++c;
        }
        return c;
    }

    public double violation(LPSol sol) {
        double violation = -1.0;
        for (int i = 0; i < sol.clist.size(); ++i) {
            if (count(sol.clist.get(i).items) >= 2) {
                violation += sol.vlist.get(i);
            }
        }
        return violation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SubsetRowCut that = (SubsetRowCut) o;
        return triplet.get(0).equals(that.triplet.get(0)) && triplet.get(1).equals(that.triplet.get(1)) && triplet.get(
                2).equals(that.triplet.get(2));
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        return triplet.toString();
    }
}

package vppvwgc2d.bpc;

import vppvwgc2d.common.Instance;

import java.util.Arrays;
import java.util.BitSet;

class Label implements Comparable<Label> {
    transient Label parent;
    int cur;
    int[] items;
    int w;
    int v;
    double rc;
    double rcItems; // = - \sum_{i \in Q(L)} \pi_i
    double rcCuts; //  = - \sum_{k \in T, N_k(L) >= 2} \eta_k

    boolean dominated;
    double lb;
    int[] counter;

    private BitSet itemBitSet = null;
    private BitSet incompatibleCandiate = null;

    public Label(Instance inst, Label parent, int w, int v, double rcItems, double rcCuts, int cur, int[] items,
                 int[] counter) {
        // TODO Auto-generated constructor stub
        this.parent = parent;
        this.w = w;
        this.v = v;

        this.items = items;
        this.rcItems = rcItems;
        this.rcCuts = rcCuts;
        this.rc = inst.cost(w, v) + rcItems + rcCuts;
        this.cur = cur;
        this.dominated = false;
        this.counter = counter;
        this.lb = -Integer.MAX_VALUE;
    }

    public boolean hasCandidate(Instance inst, LP lp) {
        BitSet f = (BitSet) getIncompatible(inst, lp).clone();
        return f.cardinality() + cur < inst.N;
    }

    public BitSet getItemBitSet() {
        if (itemBitSet == null) {
            itemBitSet = new BitSet();
            for (int i : items) {
                itemBitSet.set(i);
            }
        }
        return itemBitSet;
    }

    public BitSet getIncompatible(Instance inst, LP lp) {
        if (incompatibleCandiate == null) {
            if (parent == null) {
                incompatibleCandiate = (BitSet) lp.getIncompatible(cur).clone();
                incompatibleCandiate.or(getItemBitSet());
                incompatibleCandiate.andNot(inst.mask[cur]);
            } else {
                incompatibleCandiate = (BitSet) parent.getIncompatible(inst, lp).clone();
                incompatibleCandiate.or(lp.getIncompatible(cur));
                incompatibleCandiate.or(getItemBitSet());
                incompatibleCandiate.andNot(inst.mask[cur]);
            }
        }
        return incompatibleCandiate;
    }

    @Override
    public int compareTo(Label o) {
        // TODO Auto-generated method stub

        if (lb != o.lb) {
            return lb - o.lb < 0 ? -1 : 1;
        }
        if (rc != o.rc) {
            return rc - o.rc < 0 ? -1 : 1;
        } else if (w != o.w) {
            return w - o.w < 0 ? -1 : 1;
        } else if (v != o.v) {
            return v - o.v < 0 ? -1 : 1;
        }

        return 0;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        return Arrays.toString(items) + " " + w + " " + v + " " + rc;
    }
}

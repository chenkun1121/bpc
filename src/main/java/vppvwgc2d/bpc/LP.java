package vppvwgc2d.bpc;

import vppvwgc2d.bp_common.LPSol;
import vppvwgc2d.common.Instance;

import java.util.*;

/**
 * The subproblem at a node in the branch-and-bound tree
 */
public class LP {
    public static int cnt;

    public LP parent;
    ArrayList<LP> children;
    public int no;      // index of the node
    public double lb;   // lower bound of the subtree at the node

    public ArrayList<String> last_branch;
    public int[][] agg; // aggregate items
    public int[][] cfc; // items in conflicts
    public ArrayList<SubsetRowCut> inheritedCuts; // cuts from parent and grandparent nodes
    public ArrayList<SubsetRowCut> cuts;
    public int na; // branching on number of bins: na is the lower bound
    public int nb; // branching on number of bins: nb is the upper bound

    public LPSol sol;
    public int n_lp;


    private HashMap<Integer, BitSet> incompatible; // 与 i 禁止同箱的有效物品集合（BitSet 形式，供定价子问题使用）

    public LP() {
        // TODO Auto-generated constructor stub
        this.no = LP.cnt++;
        this.inheritedCuts = new ArrayList<>();
    }

    public LP(Instance inst, LP parent, int n, boolean isUb) {
        this.parent = parent;
        this.no = LP.cnt++;
        this.lb = parent.lb;
        this.nb = isUb ? n : parent.nb;
        this.na = isUb ? parent.na : n;

        this.inheritedCuts = new ArrayList<>(parent.inheritedCuts);
        for(SubsetRowCut cut: parent.cuts){
            if(!inheritedCuts.contains(cut)){
                inheritedCuts.add(cut);
            }
        }
        this.cuts = new ArrayList<>();
        this.last_branch = new ArrayList<>(parent.last_branch);
        this.agg = new int[inst.N][inst.N];
        this.cfc = new int[inst.N][inst.N];
        for (int i = 0; i < inst.N; i++) {
            agg[i] = parent.agg[i];
            cfc[i] = parent.cfc[i];
        }
    }

    public LP(Instance inst, LP parent, int a, int b, boolean anb) {
        this.parent = parent;
        this.no = LP.cnt++;
        this.na = parent.na;
        this.nb = parent.nb;
        this.cuts = new ArrayList<>();
        this.inheritedCuts = new ArrayList<>(parent.inheritedCuts);
        for(SubsetRowCut cut: parent.cuts){
            if(!inheritedCuts.contains(cut)){
                inheritedCuts.add(cut);
            }
        }

        this.lb = parent.lb;
        this.last_branch = new ArrayList<>(parent.last_branch);
        this.agg = new int[inst.N][inst.N];
        this.cfc = new int[inst.N][inst.N];
        for (int i = 0; i < inst.N; i++) {
            agg[i] = parent.agg[i];
            cfc[i] = parent.cfc[i];
        }
        if (a > b) { // ensure a<=b
            int tmp = b;
            b = a;
            a = tmp;
        }
        if (anb) {
            if (last_branch.contains(a + "+" + b)) {
                System.err.println("Node(): Duplicated branching constraint");
            }
            this.last_branch.add(0, a + "+" + b);
            agg[a] = new int[parent.agg[a].length + parent.agg[b].length];
            int s = 0;
            int i = 0;
            int j = 0;
            while (i < parent.agg[a].length && j < parent.agg[b].length) {
                if (parent.agg[a][i] <= parent.agg[b][j]) {
                    agg[a][s++] = parent.agg[a][i];
                    if (parent.agg[a][i] == parent.agg[b][j]) {
                        j++;
                    }
                    i++;
                } else {
                    agg[a][s++] = parent.agg[b][j++];
                }
            }
            while (i < parent.agg[a].length) {
                agg[a][s++] = parent.agg[a][i++];
            }
            while (j < parent.agg[b].length) {
                agg[a][s++] = parent.agg[b][j++];
            }
            if (s < agg[a].length) {
                agg[a] = Arrays.copyOf(agg[a], s);
            }
            for (int h = 0; h < agg[a].length; h++)
                agg[agg[a][h]] = agg[a];

        } else {
            if (last_branch.contains(a + "|" + b)) {
                System.err.println("Node() Duplicated branching constraint");
            }
            this.last_branch.add(0, a + "|" + b);
            cfc[a] = Arrays.copyOf(parent.cfc[a], parent.cfc[a].length + 1);
            cfc[b] = Arrays.copyOf(parent.cfc[b], parent.cfc[b].length + 1);
            cfc[a][parent.cfc[a].length] = b;
            cfc[b][parent.cfc[b].length] = a;
            Arrays.sort(cfc[a]);
            Arrays.sort(cfc[b]);
        }

        // update cuts, remove invalid cuts
        if(anb){
            for(int c: agg[a]){
                if( c == a || c == b) continue;
                for(int i = 0; i < inheritedCuts.size(); ++i){ // remove triplet (a,b,c) or (a,c,b)
                    SubsetRowCut cut = inheritedCuts.get(i);
                    if(cut.contains(a) && cut.contains(b) && cut.contains(c)){
                        inheritedCuts.remove(i); break;
                    }
                }
            }
        }else{
            for(int c: cfc[a]){
                if(c == b) continue;
                boolean clique = false;
                for(int _c: cfc[b]){
                    if(_c == c) {
                        clique = true; 
                        break;
                    }
                }
                if(clique){
                    for(int i = 0; i < inheritedCuts.size(); ++i){ // remove triplet (a,b,c) or (a,c,b)
                        SubsetRowCut cut = inheritedCuts.get(i);
                        if(cut.contains(a) && cut.contains(b) && cut.contains(c)){
                            inheritedCuts.remove(i); break;
                        }
                    }
                }
            }   
        }
    }

    public boolean isRootNode() {
        return no == 0;
    }

    /**
     * get the incompatible items of i
     *
     * @param i
     * @return the bitset of incompatible items of i
     */
    public BitSet getIncompatible(int i) {
        Integer item = agg[i][0];
        if (incompatible == null || !incompatible.containsKey(item)) {
            if (incompatible == null) {
                incompatible = new HashMap<>();
            }
            int N = agg.length;
            BitSet bitSet = new BitSet(N);
            for (int a : agg[i]) {
                HashSet<Integer> set = incompatibleItems(a);
                for (int b : set) {
                    bitSet.set(b);
                }
            }
            incompatible.put(item, bitSet);
        }
        return incompatible.get(item);
    }

    /**
     * get the list of items which are incompatible with the input item
     *
     * @param item
     * @return the list of incompatible items
     */
    public HashSet<Integer> incompatibleItems(int item) {
        HashSet<Integer> set = new HashSet<>();
        for (int c : cfc[item]) {
            if (agg[c].length == 1) set.add(agg[c][0]);
            else {
                for (int d : agg[c]) {
                    set.add(d);
                }
            }
        }
        return set;
    }

}

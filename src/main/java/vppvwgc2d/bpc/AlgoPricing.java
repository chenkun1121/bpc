package vppvwgc2d.bpc;

import ilog.concert.IloException;
import vppvwgc2d.bp_common.Column;
import vppvwgc2d.bp_common.PoolColumn;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;
import vppvwgc2d.common.Result;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.PriorityQueue;

public class AlgoPricing {
    Instance inst;
    PoolColumn poolColumn;
    LP node;
    Result result;
//    int[][] aggCounter; // counter for each AggItem
    ArrayList<Integer> indexOfActiveCut;

    double f;
    double ub = -Global.RC_EPS;
    double[] dual; // dual values of master problem
    ArrayList<Column> nc;
    int[] wSortedIndex;
    int[] vSortedIndex;
    int[] wvSortedIndex;

    ArrayList<ArrayList<Label>> state;
    ArrayList<ArrayList<Label>> FWstate;
    ArrayList<ArrayList<Label>> BWstate;
    int[] counter; // update label
    double sr_dual; // update label
    int bPoint; // break point
    PriorityQueue<Label> FWque = new PriorityQueue<>();
    PriorityQueue<Label> BWque = new PriorityQueue<>();

    int[] aggTabuforBW;
    double[] binCost;

    boolean debugNow = false;

    public AlgoPricing(Instance inst, PoolColumn poolColumn, Result result) {
        this.inst = inst;
        this.poolColumn = poolColumn;
        this.result = result;
//        this.aggCounter = new int[inst.N][];
        this.indexOfActiveCut = new ArrayList<>();

        this.bPoint = inst.N / 2;
        this.nc = new ArrayList<>();
        //	this.z = new double[inst.N + 1];
        this.binCost = new double[inst.N];
        this.state = new ArrayList<>();
        for (int i = 0; i < inst.N; ++i) {
            this.state.add(new ArrayList<>());
        }
        this.aggTabuforBW = new int[inst.N];
//        this.counter = new int[poolCut.pool.size()];
        this.FWstate = new ArrayList<>();
        for (int i = 0; i < bPoint; ++i) {
//		for (int i = 0; i < inst.N ; ++i) {
            this.FWstate.add(new ArrayList<>());
        }

        this.BWstate = new ArrayList<>();
        for (int i = 0; i < inst.N; ++i) {
            this.BWstate.add(new ArrayList<>());
        }
    }

    public void set(LP node) {
        this.node = node;
//        for (int i = 0; i < inst.N; ++i) {
//            if (i == node.agg[i][0]) {
//                if (aggCounter[i] == null || aggCounter[i].length != poolCut.pool.size()) {
//                    aggCounter[i] = new int[poolCut.pool.size()];
//                }
//                for (int k = 0; k < poolCut.pool.size(); ++k) {
//                    aggCounter[i][k] = poolCut.pool.get(k).count(node.agg[i]);
//                }
//            }
//        }
    }


//    public ArrayList<Column> BiRootsolve(double[] dual) throws IloException {
//        long start = System.currentTimeMillis();
////		Global.num_PPsolve = Global.num_PPsolve + 1;
//
//        f = Global.BranchOnNumOfBins ? -dual[inst.N] : 0;
//        this.dual = dual;
//        nc.clear();
//        ub = -Global.RC_EPS;
//
//
//        for (int i = 0; i < bPoint; ++i) {
//            FWstate.get(i).clear();
//        }
//
//        for (int i = 0; i < inst.N; ++i) {
//            BWstate.get(i).clear();
//        }
//
//        for (int i = 0; i < inst.N; ++i) {
//            if (node.agg[i][0] != i)
//                continue;
//
////            ArrayList<Integer> bin = new ArrayList<>();
//            int[] bin = Arrays.copyOf(node.agg[i], node.agg[i].length);
//            int w = inst.weight(node.agg[i]);
//            int v = inst.volume(node.agg[i]);
//            double dc = f;
//            for (int s = 0; s < node.agg[i].length; s++) {
//                int mate = node.agg[i][s];
//                dc -= dual[mate];
//            }
//            int cur = i;
//
//            int size = poolCut.pool.size();
//            int[] nT = new int[size];
//            double sr_d = 0;
//            for (int k = 0; k < size; ++k) {
//                SubsetRowCut cut = poolCut.pool.get(k);
//                nT[k] = cut.count(bin);
//                if (nT[k] >= 2) {
//                    sr_d -= cut.dual;
//                }
//            }
//
//            Label base = new Label(inst, null, w, v, dc, sr_d, cur, bin, nT);
//
//            if (base.cur < bPoint) {
//                FWque.add(base);
//                FWstate.get(i).add(base);
////					BWstate.get(i).add(base);
//            } else {
//                BWque.add(base);
//                BWstate.get(i).add(base);
//            }
//
//            if (base.rc <= ub) {
//                ub = base.rc;
//                if (base.rc < -1.0e-7) {
//
//                    addColumn(base.items, base.rc);
//                }
//            }
//
//        }
//
//
//        while (FWque.size() > 0) {
//            Label FWlab = FWque.poll();
//            if (FWlab.cur == bPoint - 1 || FWlab.dominated)
//                continue;
//
//            FWRootextend(FWlab);   // backward extension
//        }
//        while (BWque.size() > 0) {
//            Label Blab = BWque.poll();
//
//            if (Blab.dominated)
//                continue;
//            int cur = Blab.cur;
//
//            //join
//            if (cur < bPoint) {
////            if(FWstate.get(cur).size() > 0) {
//                for (int i = 0; i < FWstate.get(cur).size(); ++i) {
//                    Label Flab = FWstate.get(cur).get(i);
//                    if (Flab.items.length <= 1)
//                        continue;
//                    if (Blab.w + Flab.w - inst.w[cur] <= inst.W && Blab.v + Flab.v - inst.v[cur] <= inst.V) {
////                        ArrayList<Integer> r = JoinRoute(Flab, Blab);
//                        int[] r = JoinItemSet(Flab, Blab);
//                        Column col = new Column(inst, r);
//                        col.compute_rc(inst, dual, poolCut);
//                        double rc = col.rc;
//                        if (rc <= ub) {
//                            ub = rc;
//                            addColumn(r, rc);
//                        }
//                    }
//                }
//            } else {
//
//                BWRootextend(Blab);   // backward extension
//            }
//        }
//        result.time_col += 0.001 * (System.currentTimeMillis() - start);
//        return nc;
//    }

    public void FWRootextend(Label start) {

        for (int t = start.cur + 1; t < bPoint; ++t) {
            int cur = t;
            int total_w = start.w + inst.w[cur];
            int total_v = start.v + inst.v[cur];

            if (total_w <= inst.W && total_v <= inst.V) {
//                if (Global.pp_short) {
//                    if (start.w >= 10 && start.w <= 70 && (total_w - start.w) >= 10 && (total_w - start.w) <= 70 && total_w >= 80) {
//                        continue;
//                    }
//
//                    if (start.w >= 70 && (total_w - start.w) >= 10) {
//                        continue;
//                    }
//                    if (start.w >= 10 && (total_w - start.w) >= 70) {
//                        continue;
//                    }
//                }

                double dc = start.rcItems;
                dc -= dual[cur];
                int[] bin = Arrays.copyOf(start.items, start.items.length + 1);
                bin[bin.length - 1] = cur;
                computeCounterRcCuts(start, node.agg[cur]);
                double sr_d = computeRcCuts(start, node.agg[cur]);
                int[] nTrip = computeCounter(start, node.agg[cur]);
                Label label = new Label(inst, start, total_w, total_v, dc, sr_d, cur, bin, nTrip);
                result.num_label++;

                if (FWRootisDominatedconvex(label) == false) {


                    FWstate.get(cur).add(label);


                    if (label.rc <= ub) {
                        ub = label.rc;
                        if (label.rc < -1.0e-8)
                            addColumn(label.items, label.rc);
                    }
                    if (label.cur < bPoint - 1)
                        FWque.add(label);
                }
            }
        }

    }

    public void BWRootextend(Label Blab) throws IloException {
        ArrayList<Integer> arr = new ArrayList<>();
        arr.add(38);
//		for (int t = 0 ; t <= Blab.cur - 1; t++) {
        for (int t = Blab.cur - 1; t >= 0; t--) {

            int total_w = Blab.w + inst.w[t];
            int total_v = Blab.v + inst.v[t];

            if (total_w <= inst.W && total_v <= inst.V) {
                if (Global.pp_short) {
                    if (Blab.w >= 10 && Blab.w <= 70 && (total_w - Blab.w) >= 10 && (total_w - Blab.w) <= 70 && total_w >= 80) {
                        continue;
                    }

                    if (Blab.w >= 70 && (total_w - Blab.w) >= 10) {
                        continue;
                    }
                    if (Blab.w >= 10 && (total_w - Blab.w) >= 70) {
                        continue;
                    }
                }


//                HashSet<Integer> bin = new HashSet<>(Blab.bin);
//                bin.add(t);
                int[] bin = Arrays.copyOf(Blab.items, Blab.items.length + 1);
                bin[bin.length - 1] = t;
                double dc = Blab.rcItems;

                dc -= dual[t];

                computeCounterRcCuts(Blab, node.agg[t]);
                double sr_d = computeRcCuts(Blab, node.agg[t]);
                int[] nTrip = computeCounter(Blab, node.agg[t]);
                Label label = new Label(inst, Blab, total_w, total_v, dc, sr_d, t, bin, nTrip);
                result.num_label++;

                if (label.cur >= bPoint) {
                    if (BWRootisDominatedconvex(label) == false) {

                        BWstate.get(label.cur).add(label);

                        if (label.rc <= ub) {
                            ub = label.rc;
                            if (label.rc < -1.0e-8)
                                addColumn(label.items, label.rc);
                        }

                        BWque.add(label);

                    }
                } else {
                    if (label.rc <= ub) {
                        ub = label.rc;
                        if (label.rc < -1.0e-8)
                            addColumn(label.items, label.rc);
                    }
                    BWque.add(label);
                }
            }
        }

    }

//    public ArrayList<Column> Bisolve(double[] dual) throws IloException {
//        long start = System.currentTimeMillis();
////		Global.num_PPsolve = Global.num_PPsolve + 1;
//        f = Global.BranchOnNumOfBins ? -dual[inst.N] : 0;
////		if (Global.goal_cut)
////			f -= dual[inst.N + 1];
//        this.dual = dual;
//
//        nc.clear();
//        for (int i = 0; i < inst.N; i++) {
//            aggTabuforBW[i] = 0;
//        }
//
//        ub = -1.0e-5; // new setting
//
//
//        for (int i = 0; i < bPoint; ++i) {
//
//            FWstate.get(i).clear();
//        }
//
//        for (int i = 0; i < inst.N; ++i) {
//            BWstate.get(i).clear();
//        }
//
//        for (int i = 0; i < inst.N; ++i) {
//            if (node.agg[i][0] != i)
//                continue;
//
//            int[] bin = Arrays.copyOf(node.agg[i], node.agg[i].length);
//            int w = inst.weight(node.agg[i]);
//            int v = inst.volume(node.agg[i]);
//            double dc = f;
//            for (int s = 0; s < node.agg[i].length; s++) {
//                int mate = node.agg[i][s];
//                dc -= dual[mate];
//                if (mate > i) {
//                    aggTabuforBW[mate] = 1;
//                }
//            }
//            int cur = i;
//
//            int size = poolCut.pool.size();
//            int[] nT = new int[size];
//            double sr_d = 0;
//            for (int k = 0; k < size; ++k) {
//                SubsetRowCut cut = poolCut.pool.get(k);
//                nT[k] = cut.count(bin);
//                if (nT[k] >= 2) {
//                    sr_d -= cut.dual;
//                }
//            }
//
//            Label base = new Label(inst, null, w, v, dc, sr_d, cur, bin, nT);
//            if (base.cur < bPoint) {
//                FWque.add(base);
//                FWstate.get(i).add(base);
//                BWstate.get(i).add(base);
//            } else {
//                BWque.add(base);
//                BWstate.get(i).add(base);
//            }
//
//
//            if (base.rc <= ub) {
//                ub = base.rc;
//                if (base.rc < -1.0e-7) {
//                    addColumn(base.items, base.rc);
//                }
//            }
//        }
//
//
//        while (FWque.size() > 0) {
//            Label FWlab = FWque.poll();
//
//            if (FWlab.cur == bPoint - 1 || FWlab.dominated)
//                continue;
//            FWbranchextend(FWlab);   // backward extension
//        }
//        while (BWque.size() > 0) {
//            Label Blab = BWque.poll();
//            ArrayList<Integer> aw = new ArrayList<Integer>();
//            aw.add(35);
//
//            if (Blab.dominated)
//                continue;
//            int cur = Blab.cur;
//
//
//            if (cur < bPoint) {   //join
//                //         if ( cur < bPoint) {
////            if(FWstate.get(cur).size() > 0) {
//                for (int i = 0; i < FWstate.get(cur).size(); ++i) {
//                    Label Flab = FWstate.get(cur).get(i);
//
//                    if (Flab.items.length <= 1)
//                        continue;
//                    boolean isSingleAgg = true;
//                    for (int a : Flab.items) {
//                        if (isSingleAgg) {
//                            for (int b : Blab.items) {
//                                if (a == b) {
//                                    isSingleAgg = false;
//                                    break;
//                                }
//                            }
//                        }
////                        if (Blab.bin.contains(item) == false) {
////                            isSingleAgg = false;
////                            break;
////                        }
//                    }
////                    for (int m = 0; m < Flab.bin.size(); ++m) {
////                        if (Blab.bin.contains(Flab.bin.get(m)) == false) {
////                            isSingleAgg = false;
////                            break;
////                        }
////                    }
//                    if (isSingleAgg)
//                        continue;
//                    if (checkConflict(Flab, Blab) == false)
//                        continue;
//                    int t_w = Blab.w + Flab.w;
//                    int t_v = Blab.v + Flab.v;
//                    for (int ij = 0; ij < node.agg[cur].length; ij++) {
//                        t_w -= inst.w[node.agg[cur][ij]];
//                        t_v -= inst.v[node.agg[cur][ij]];
//                    }
//                    if (t_w <= inst.W && t_v <= inst.V) {
//                        int[] r = JoinItemSet(Flab, Blab);
////                        ArrayList<Integer> r = JoinRoute(Flab, Blab);
//
//                        Column col = new Column(inst, r);
//                        col.compute_rc(inst, dual, poolCut);
//
//
//                        double rc = col.rc;
//                        if (rc <= ub) {
//                            ub = rc;
//                            if (rc < -1.0e-8) {
//
//
//                                addColumn(r, rc);
//                            }
//                        }
//                    }
//                }
//            } else {
//                BWbranchextend(Blab);   // backward extension
//            }
//        }
//        result.time_col += 0.001 * (System.currentTimeMillis() - start);
//        return nc;
//    }

//    public double Join_com_sr_d(ArrayList<Integer> bin) {
//        double sr_d = 0;
//        for (int k = 0; k < poolCut.pool.size(); ++k) {
//            SubsetRowCut srcut = poolCut.pool.get(k);
//            int count = 0;
//            for (int t = 0; t < bin.size(); ++t) {
//                if (srcut.Triplet.contains(bin.get(t))) {
//                    count += 1;
//                }
//            }
//            if (count >= 2) {
//                sr_d -= dual[inst.N + 1 + k];
//            }
//        }
//        return sr_d;
//    }

    public int[] JoinItemSet(Label f, Label b) {
        BitSet s = new BitSet(inst.N);
        Label x = f;
        while (x != null) {
            s.or(x.getItemBitSet());
            x = x.parent;
        }
        x = b;
        while (x != null) {
            s.or(x.getItemBitSet());
            x = x.parent;
        }
        int[] items = new int[s.size()];
        int i = s.nextSetBit(0);
        int j = 0;
        while (i < inst.N && i > -1) {
            items[j++] = i;
            i = s.nextSetBit(i + 1);
        }
        return items;
    }

    public ArrayList<Integer> JoinRoute(Label flb, Label blb) {
        ArrayList<Integer> r = new ArrayList<Integer>();
        Label ft = flb;
        while (ft != null) {
            r.add(0, ft.cur);
            if (node.agg[ft.cur].length > 1) {
                for (int y = 0; y < node.agg[ft.cur].length; ++y) {
                    if (node.agg[ft.cur][y] != ft.cur) {
                        r.add(node.agg[ft.cur][y]);
                    }
                }
            }
            ft = ft.parent;
        }

        ft = blb.parent;
        while (ft != null) {
            r.add(ft.cur);
            if (node.agg[ft.cur].length > 1) {
                for (int y = 0; y < node.agg[ft.cur].length; ++y) {
                    if (node.agg[ft.cur][y] != ft.cur) {
                        r.add(node.agg[ft.cur][y]);
                    }
                }
            }
            ft = ft.parent;
        }

        return r;
    }

    public boolean checkConflict(Label l1, Label l2) {
//        for (int i = 0; i < l1.bin.size(); ++i) {
//            Integer itemL = l1.bin.get(i);
        for (int itemL : l1.items) {
//			if(i < bPoint || aggTabuforBW[i] == 1) {
//			if(i < bPoint ) {
            if (inst.overlap(node.cfc[itemL], l2.items)) return false;
//            for (int j = 0; j < lp.cfc[itemL].length; ++j) {
//                if (l2.bin.contains(lp.cfc[itemL][j])) {
//                    return false;
//                }
//            }
            //	}
        }
        return true;
    }

    public boolean FWisDominatedconvex(Label x) { // w
        result.num_dom_dp_check++;
        long start = System.currentTimeMillis();
        ArrayList<Label> front = FWstate.get(x.cur);
        if (front.size() < 1) {
            result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
            return false;
        }
        for (int m = 0; m < front.size(); ++m) {
            Label lab = front.get(m);
            double p1;
            double p2;
            if (Global.pp_convex) {
                p1 = Math.min(inst.cost(x.w, x.w) - inst.cost(lab.w, lab.w),
                        inst.cost(x.v, x.v) - inst.cost(lab.v, lab.v));
                p2 = Math.min(inst.cost(lab.w, lab.w) - inst.cost(x.w, x.w),
                        inst.cost(lab.v, lab.v) - inst.cost(x.v, x.v));
            } else {
                p1 = inst.cost(x.w, x.v) - inst.cost(lab.w, lab.v);
                p2 = inst.cost(lab.w, lab.v) - inst.cost(x.w, x.v);
            }

            if (Global.pp_convex) {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByConvexRule1(lab, x)
                        && istabu_dominance(lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (((lab.w >= x.w && lab.v >= x.v && dominatedByConvexRule1(x, lab)
                        && istabu_dominance(x, lab)))) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            } else {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByConvexRule1(lab, x)
                        && istabu_dominance(lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (((lab.w >= x.w && lab.v >= x.v && dominatedByFirstRule1(x, lab) && istabu_dominance(x,
                        lab)))) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            }
        }
//        front.add(x);
        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
        return false;

    }

    public boolean FWRootisDominatedconvex(Label x) { // w
        result.num_dom_dp_check++;
        long start = System.currentTimeMillis();
        ArrayList<Label> front = FWstate.get(x.cur);
        if (front.size() < 1) {
            result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
            return false;
        }
        for (int m = 0; m < front.size(); ++m) {
            Label lab = front.get(m);

            double p1;
            double p2;
            if (Global.pp_convex) {
                p1 = Math.min(inst.cost(x.w, x.w) - inst.cost(lab.w, lab.w),
                        inst.cost(x.v, x.v) - inst.cost(lab.v, lab.v));
                p2 = Math.min(inst.cost(lab.w, lab.w) - inst.cost(x.w, x.w),
                        inst.cost(lab.v, lab.v) - inst.cost(x.v, x.v));
            } else {
                p1 = inst.cost(x.w, x.v) - inst.cost(lab.w, lab.v);
                p2 = inst.cost(lab.w, lab.v) - inst.cost(x.w, x.v);
            }
            double b = p2 + lab.rcItems - x.rcItems;


            if (Global.pp_convex) {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByConvexRule1(lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (((lab.w >= x.w && lab.v >= x.v && dominatedByConvexRule1(x, lab)))) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            } else {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByFirstRule1(lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (((lab.w >= x.w && lab.v >= x.v && dominatedByFirstRule1(x, lab)))) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            }
        }
        //     front.add(x);
        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
        return false;

    }

    public void FWbranchextend(Label start) throws IloException {


        for (int t = start.cur + 1; t < bPoint; ++t) {

            if (node.agg[t][0] != t) // the agg[t] items do not need to extend
                continue;
            if (isTabu(start, t))
                continue;

            int cur = t;
            int[] agg = node.agg[cur];
            int total_w = start.w + inst.weight(agg);
            int total_v = start.v + inst.volume(agg);
            if (total_w <= inst.W && total_v <= inst.V) {
//                if (Global.pp_short) {
//                    if (start.w >= 10 && start.w <= 70 && (total_w - start.w) >= 10 && (total_w - start.w) <= 70 && total_w >= 80) {
//                        continue;
//                    }
//                    if (start.w >= 70 && (total_w - start.w) >= 10) {
//                        continue;
//                    }
//                    if (start.w >= 10 && (total_w - start.w) >= 70) {
//                        continue;
//                    }
//                }

                int[] bin = new int[start.items.length + agg.length];
                System.arraycopy(start.items, 0, bin, 0, start.items.length);
                System.arraycopy(agg, 0, bin, start.items.length, agg.length);
                double dc = start.rcItems;
                for (int i = 0; i < node.agg[cur].length; ++i) {
                    int mate = node.agg[cur][i];
                    dc -= dual[mate];
                }

                computeCounterRcCuts(start, node.agg[cur]);
                double sr_d = computeRcCuts(start, node.agg[cur]);
                int[] nTrip = computeCounter(start, node.agg[cur]);
                Label label = new Label(inst, start, total_w, total_v, dc, sr_d, cur, bin, nTrip);
                result.num_label++;

                if (FWisDominatedconvex(label) == false) {

                    FWstate.get(cur).add(label);
                    if (label.cur < bPoint - 1) {
                        FWque.add(label);
                    }

                    if (label.rc <= ub) {
                        ub = label.rc;
                        if (label.rc < -1.0e-8) {
                            addColumn(label.items, label.rc);
                        }
                    }

                }
            }
        }

    }


    public void BWbranchextend(Label Blab) throws IloException {


        for (int t = Blab.cur - 1; t >= 0; t--) {
            if (node.agg[t][0] != t) // the agg[t] items do not need to extend
                continue;
            if (isTabu(Blab, t))
                continue;

            if (aggTabuforBW[t] == 1)
                continue;

            int[] agg = node.agg[t];
            int total_w = Blab.w + inst.weight(agg);
            int total_v = Blab.v + inst.volume(agg);

            if (total_w <= inst.W && total_v <= inst.V) {
                if (Global.pp_short) {
                    if (Blab.w >= 10 && Blab.w <= 70 && (total_w - Blab.w) >= 10 && (total_w - Blab.w) <= 70 && total_w >= 80) {
                        continue;
                    }

                    if (Blab.w >= 70 && (total_w - Blab.w) >= 10) {
                        continue;
                    }
                    if (Blab.w >= 10 && (total_w - Blab.w) >= 70) {
                        continue;
                    }
                }

                int[] bin = new int[Blab.items.length + agg.length];
                System.arraycopy(Blab.items, 0, bin, 0, Blab.items.length);
                System.arraycopy(agg, 0, bin, Blab.items.length, agg.length);

//                HashSet<Integer> bin = new HashSet<>(Blab.bin);
                double dc = Blab.rcItems;

                for (int i = 0; i < node.agg[t].length; ++i) {
                    int mate = node.agg[t][i];
                    dc -= dual[mate];
//                    bin.add(mate);
                }

                computeCounterRcCuts(Blab, node.agg[t]);
                double sr_d = computeRcCuts(Blab, node.agg[t]);
                int[] nTrip = computeCounter(Blab, node.agg[t]);
                Label label = new Label(inst, Blab, total_w, total_v, dc, sr_d, t, bin, nTrip);
                result.num_label++;

                if (label.cur >= bPoint) {
                    if (BWbranchisDominatedconvex(label) == false) {
                        BWstate.get(label.cur).add(label);
                        if (label.rc <= ub) {
                            ub = label.rc;
                            if (label.rc < -1.0e-8)
                                addColumn(label.items, label.rc);
                        }
                        BWque.add(label);

                    }
                } else {
                    if (label.rc <= ub) {
                        ub = label.rc;
                        if (label.rc < -1.0e-8)
                            addColumn(label.items, label.rc);
                    }
                    BWque.add(label);
                }

            }
        }

    }

    public boolean BWbranchisDominatedconvex(Label x) { // w

        result.num_dom_dp_check++;
        long start = System.currentTimeMillis();
        ArrayList<Label> front = BWstate.get(x.cur);
        if (front.size() < 1) {
            result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
            return false;
        }
        for (int m = 0; m < front.size(); ++m) {
            Label lab = front.get(m);

            double p1;
            double p2;
            if (Global.pp_convex) {
                p1 = Math.min(inst.cost(x.w, x.w) - inst.cost(lab.w, lab.w),
                        inst.cost(x.v, x.v) - inst.cost(lab.v, lab.v));
                p2 = Math.min(inst.cost(lab.w, lab.w) - inst.cost(x.w, x.w),
                        inst.cost(lab.v, lab.v) - inst.cost(x.v, x.v));
            } else {
                p1 = inst.cost(x.w, x.v) - inst.cost(lab.w, lab.v);
                p2 = inst.cost(lab.w, lab.v) - inst.cost(x.w, x.v);
            }


            if (Global.pp_convex) {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByConvexRule1(lab, x)
                        && BWtabu_dominance(x.cur, lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (lab.w >= x.w && lab.v >= x.v && dominatedByConvexRule1(x, lab)
                        && BWtabu_dominance(x.cur, x, lab)) {

                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            } else {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByFirstRule1(lab, x)
                        && BWtabu_dominance(x.cur, lab, x)) {

                    result.num_dom_label++;
                    return true;
                } else if (lab.w >= x.w && lab.v >= x.v && dominatedByFirstRule1(x, lab) && BWtabu_dominance(x.cur, x,
                        lab)) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            }
        }
//	    front.add(x);
        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
        return false;
    }

    public boolean BWRootisDominatedconvex(Label x) { // w

        result.num_dom_dp_check++;
        long start = System.currentTimeMillis();
        ArrayList<Label> front = BWstate.get(x.cur);
        if (front.size() < 1) {
            result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
            return false;
        }
        for (int m = 0; m < front.size(); ++m) {
            Label lab = front.get(m);
            double p1;
            double p2;
            if (Global.pp_convex) {
                p1 = Math.min(inst.cost(x.w, x.w) - inst.cost(lab.w, lab.w),
                        inst.cost(x.v, x.v) - inst.cost(lab.v, lab.v));
                p2 = Math.min(inst.cost(lab.w, lab.w) - inst.cost(x.w, x.w),
                        inst.cost(lab.v, lab.v) - inst.cost(x.v, x.v));
            } else {
                p1 = inst.cost(x.w, x.v) - inst.cost(lab.w, lab.v);
                p2 = inst.cost(lab.w, lab.v) - inst.cost(x.w, x.v);
            }

            if (Global.pp_convex) {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByConvexRule1(lab, x)
                ) {
                    result.num_dom_label++;
                    return true;
                } else if (lab.w >= x.w && lab.v >= x.v && dominatedByConvexRule1(x, lab)
                ) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            } else {
                if (lab.w <= x.w && lab.v <= x.v && dominatedByFirstRule1(lab, x)) {
                    result.num_dom_label++;
                    return true;
                } else if (lab.w >= x.w && lab.v >= x.v && dominatedByFirstRule1(x, lab)) {
                    result.num_dom_label++;
                    lab.dominated = true;
                    front.remove(m);
                    --m;
                }
            }
        }
//	    front.add(x);
        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
        return false;
    }


    public void computeCounterRcCuts(Label x, int[] agg) {
        sr_dual = x.rcCuts;
        counter = Arrays.copyOf(x.counter, x.counter.length);

        for (int k = 0; k < node.cuts.size(); ++k) {
            SubsetRowCut cut = node.cuts.get(k);
            int c = cut.count(agg);
            if (c > 0) {
                if (counter[k] <= 1 && counter[k] + c >= 2) {
                    sr_dual -= cut.dual;
                }
                counter[k] += c;
            }
        }
    }

    private double computeRcCuts(Label x, int[] agg) {
        double rcCuts = x.rcCuts;
        for (int k = 0; k < node.cuts.size(); ++k) {
            SubsetRowCut cut = node.cuts.get(k);
            if (agg.length == 1) {
                if (cut.contains(agg[0]) && x.counter[k] == 1) {
                    rcCuts -= cut.dual;
                }
            } else {
                int count = cut.count(agg);
                if ((count >= 1 && x.counter[k] == 1) || (count >= 2 && x.counter[k] == 0)) {
                    rcCuts -= cut.dual;
                }
            }
        }
        return rcCuts;
    }

    private int[] computeCounter(Label x, int[] agg) {
        int[] counter = Arrays.copyOf(x.counter, x.counter.length);
        for (int k = 0; k < node.cuts.size(); ++k) {
            if (counter[k] == 3) continue;
            SubsetRowCut srcut = node.cuts.get(k);
            int c = srcut.count(agg);
            counter[k] += c;
            assert counter[k] <= 3 : "Invalid counter value!";
        }
        return counter;
    }

    private Label generateLabel(Label start, int i) {
        Label x = null;
        int[] agg = node.agg[i];
        int w = start.w + inst.weight(agg);
        int v = start.v + inst.volume(agg);
        if (w <= inst.W && v <= inst.V) {
            int[] items = new int[start.items.length + agg.length];
            System.arraycopy(start.items, 0, items, 0, start.items.length);
            System.arraycopy(agg, 0, items, start.items.length, agg.length);
            double rcItems = start.rcItems - inst.accumulate(agg, dual);
            double rcCuts = computeRcCuts(start, agg);
            int[] counter = computeCounter(start, agg);
            x = new Label(inst, start, w, v, rcItems, rcCuts, i, items, counter);
            result.num_label++;
        }
        assert i == agg[0] : "item is not the first of an aggItem!";
        return x;
    }

    public void addColumn(int[] items, double reducedCost) {
        Column col = new Column(inst, items);
        col.compute_rc(inst, dual, node.cuts);
        if (Global.DEBUG && Math.abs(col.rc - reducedCost) > Global.RC_EPS) {
            System.err.println("Pricing.addColumn @node " + node.no + " > reduced cost error " + Global.toJson(col) + " " + reducedCost + " " + Math.abs(
                            col.rc - reducedCost));
            System.out.println("dual="+Arrays.toString(dual));
            // System.exit(-1);
        }
        if (nc.contains(col) || poolColumn.contains(col)) {
            if (Global.DEBUG) {
                System.err.println("Pricing.addColumn > Column existsed " + Global.toJson(col));
            }
            nc.add(0, col);
        } else {
            nc.add(0, col);
            while (nc.size() > Global.NewCOLS)
                nc.remove(nc.size() - 1); // dele
        }
    }


//    public double compute_FWlb(Label label) {
//        double[] uw = new double[inst.W - label.w + 1];
//        uw[0] = label.rc;
//        double[] uv = new double[inst.V - label.v + 1];
//        uv[0] = label.rc;
//        for (int w = label.w + 1; w <= inst.W; w++) {
//            double ddw = compute_lbFWDw(label, w);
////            double Fw = inst.cost[w] + ddw;
//            double Fw = inst.cost(w, label.v) + ddw;
//            if (Fw < 0)
//                uw[w - label.w] = Fw;
//        }
//        double lb = Global.FindMin(uw);
//        return lb;
//    }
//    public double compute_BWlb(Label label) {
//        double[] uw = new double[inst.W - label.w + 1];
//        uw[0] = label.rc;
//        double[] uv = new double[inst.V - label.v + 1];
//        uv[0] = label.rc;
//        for (int w = label.w + 1; w <= inst.W; w++) {
//            double ddw = compute_lbBWDw(label, w);
////            double Fw = inst.cost[w] + ddw;
//            double Fw = inst.cost(w, label.v) + ddw;
//            if (Fw < 0)
//                uw[w - label.w] = Fw;
//        }
//        double lb = Global.FindMin(uw);
//        return lb;
//    }

//    public double compute_lb(Label label) {
//        
//        return -Double.MAX_VALUE;
//    }


//    public double compute_lbFWDw(Label label, int W) {
//        double lb = label.dc;
//        int ww = label.w;
//        int vv = label.v;
//        int M = inst.N - label.cur - 1;
//        double[] u = new double[M];
//        for (int h = 0; h + label.cur + 1 < inst.N; h++) {
//            int item = h + label.cur + 1;
////            if (label.tabu[item] == 1)
////                continue;
//            if (ww + inst.w[item] <= W && vv + inst.v[item] <= inst.V) {
//                u[h] = (-dual[item]) / inst.w[item];
//            }
//        }
//        ArrayList<Integer> ind = Global.sort_Index_negative(u);
//        for (Integer e : ind) {
//            int item = e + label.cur + 1;
//            if (u[e] >= 0)
//                break;
//            if (ww + inst.w[item] <= W) {
//                lb += -dual[item];
//                ww += inst.w[item];
//            } else if (ww < W) {
//                double f = (W - ww) / inst.w[item];
//                lb += f * (-dual[item]);
//                break;
//            }
//        }
//
//        return lb;
//    }

//    public double compute_lbBWDw(Label label, int W) {
//        double lb = label.dc;
//        int ww = label.w;
//        int vv = label.v;
//        int M = label.cur  ;
//        double[] u = new double[M];
//        for (int h = label.cur - 1; h >=0; h--) {
//           int item = h ;
////           if (label.tabu[item] == 1)
////                continue;
////          if (aggTabuforBW[item] == 1)
////                continue;
//           if (ww + inst.w[item] <= W && vv + inst.v[item] <= inst.V) {
//            	
//                u[h] = (-dual[item]) / inst.w[item];
//            }
//        }
//        ArrayList<Integer> ind = Global.sort_Index_negative(u);
//        for (Integer e : ind) {
//            int item = e ;
//            if (u[e] >= 0)
//                break;
//            if (ww + inst.w[item] <= W) {
//                lb += -dual[item];
//                ww += inst.w[item];
//            } else if (ww < W) {
//                double f = (W - ww) / inst.w[item];
//                lb += f * (-dual[item]);
//                break;
//            }
//        }
//        return lb;
//    }


    public void sortItems() {
        // sorted by unit dual value per weight
        double[] u = new double[inst.N];
        for (int i = 0; i < inst.N; ++i) {
            if (node.agg[i][0] == i) {
                int[] agg = node.agg[i];
                u[i] = -1.0 * inst.accumulate(agg, dual) / inst.weight(agg);
            }
        }
        wSortedIndex = Global.sortIndex(u);

        // sorted by unit dual value per volume
        for (int i = 0; i < inst.N; ++i) {
            if (node.agg[i][0] == i) {
                int[] agg = node.agg[i];
                u[i] = -1.0 * inst.accumulate(agg, dual) / inst.volume(agg);
            }
        }
        vSortedIndex = Global.sortIndex(u);

        for (int i = 0; i < inst.N; ++i) {
            if (node.agg[i][0] == i) {
                int[] agg = node.agg[i];
                u[i] = -1.0 * inst.accumulate(agg, dual) / (inst.weight(agg) + inst.volume(agg));
            }
        }
        wvSortedIndex = Global.sortIndex(u);
//        for (int i = 0; i < inst.N; ++i) {
//            System.out.println(i + "  " + wSortedIndex[i] + "  "+ u[wSortedIndex[i]]);
//        }
    }

    public ArrayList<Column> solve(double[] dual) {
        long start = System.currentTimeMillis();
        if (Global.DEBUG && node.no == Global.debugAtNode) {
            System.out.println("start pricing for node " + Global.debugAtNode);
        }
        this.dual = dual;
        indexOfActiveCut.clear();
        for (int k = 0; k < node.cuts.size(); ++k) {
            if (node.cuts.get(k).dual <= -Global.RC_EPS) {
                indexOfActiveCut.add(k);
            }
        }

        f = Global.BranchOnNumOfBins ? -dual[inst.N] : 0;
        nc.clear();
        ub = -Global.RC_EPS;
        PriorityQueue<Label> que = new PriorityQueue<>();
        sortItems();

        for (int i = 0; i < inst.N; ++i) { // generate initial labels
            state.get(i).clear();
            if (node.agg[i][0] != i) continue;

            int[] agg = node.agg[i];
            int[] items = Arrays.copyOf(agg, agg.length);
            int w = inst.weight(agg);
            int v = inst.volume(agg);
            double rcItems = f - inst.accumulate(agg, dual);

            int size = node.cuts.size();
            int[] counter = new int[size];
            double rcCuts = 0;
            for (int k = 0; k < size; ++k) {
                SubsetRowCut cut = node.cuts.get(k);
                counter[k] = cut.count(items);
                if (counter[k] >= 2) {
                    rcCuts -= cut.dual;
                }
            }
            Label base = new Label(inst, null, w, v, rcItems, rcCuts, i, items, counter);
            state.get(i).add(base);
            que.add(base);

            if (base.rc <= ub && base.items.length >= 2) {
                ub = base.rc;
                addColumn(base.items, base.rc);
            }
        }

        while (que.size() > 0 && !earlyReturn()) {
            Label x = que.poll();
            if (x.dominated && canExtend(x)) continue;
            ArrayList<Label> list = extend(x);
            que.addAll(list);
        }
        result.time_col += 0.001 * (System.currentTimeMillis() - start);
        return nc;
    }

    boolean canExtend(Label x) {
        return x.w + inst.w_min <= inst.W && x.v + inst.v_min <= inst.V && x.cur + 1 < inst.N && x.hasCandidate(inst,
                node);
    }

    boolean earlyReturn() {
        boolean rule1 = nc.size() > Global.NewCOLS / 3 && nc.get(Global.NewCOLS / 3).rc < -4.0;
        boolean rule2 = nc.size() > Global.NewCOLS / 2 && nc.get(Global.NewCOLS / 2).rc < -0.5;
        boolean rule3 = nc.size() > Global.NewCOLS && nc.get(nc.size() - 1).rc < -0.1;
        return rule1 || rule2 || rule3;
    }

    ArrayList<Label> extend(Label start) {
        long startTime = System.currentTimeMillis();
        ArrayList<Label> list = new ArrayList<>();
        BitSet incompatible = start.getIncompatible(inst, node);
        for (int i = start.cur + 1; i < inst.N; ++i) {
            if (node.agg[i][0] != i || incompatible.get(i)) continue;
            Label x = generateLabel(start, i);
            if (x != null) {
                if (canExtend(x)) {
                    if (!pruneByLb(x)) {
                        if (!isDominatedByOther(x)) {
                            dominatesOther(x);
                            state.get(i).add(x);
                            list.add(x);
                        }
                    }
                }
                if (x.rc <= ub) {
                    ub = x.rc;
                    addColumn(x.items, x.rc);
                }

               if (Global.DEBUG && node.no == Global.debugAtNode) {
                   BitSet b = x.getItemBitSet();
                   if (b.get(8) && b.get(44)  && x.items.length == 2 ) {
                       debugNow = true;
                       Label x1 = generateLabel(x, 103);
                    //    Label x2 = generateLabel(x1, 18);
                       System.out.println(inst.frontUnitcost[x.w] + "\t" + inst.frontUnitcost[x.v]);
                       System.out.println(inst.frontUnitcost[x1.w] + "\t" + inst.frontUnitcost[x1.v]);
                    //    System.out.println(inst.frontUnitcost[x2.w] + "\t" + inst.frontUnitcost[x2.v]);
                       pruneByLb(x);
                       pruneByLb(x1);
                    //    pruneByLb(x2);
                       System.out.println(x + "\tdominated=" + x.dominated + "\tcanExtend=" + canExtend(x) +
                               "\tpruned=" + pruneByLb(x));
                    debugNow = false;
                   }
               }
            }
        }

        result.time_pp_extend += 0.001 * (System.currentTimeMillis() - startTime);
        return list;
    }

    public boolean pruneByLb(Label x) {
        long start = System.currentTimeMillis();
        x.lb = computeLBw(x);
//        x.lb = fkpw(x.cur, 0, inst.W - x.w, x.rc);
        boolean pruned = x.lb + Global.RC_EPS >= ub;
        if (!pruned) {
            double lbv = inst.withVolumetricWeight ? computeLBv(x) : computeLbByVolume(x);
            if (lbv > x.lb) {
                x.lb = lbv;
                pruned = x.lb + Global.RC_EPS >= ub;
            }
        }
        if (!pruned) {
            double lbwv = computeLBwv(x);
            if (lbwv > x.lb) {
                x.lb = lbwv;
                pruned = x.lb + Global.RC_EPS >= ub;
            }
        }
        if (pruned) result.num_prune_lb++;
        result.time_pp_lb += 0.001 * (System.currentTimeMillis() - start);
        return pruned;
    }

    final double computeLBw(Label x) {
        double lb = x.rc;
        double unitcost = inst.withVolumetricWeight ? inst.frontUnitcost[Math.max(x.w, x.v)]: inst.frontUnitcost[x.w];
        int u = x.w;
        BitSet incompatible = x.getIncompatible(inst, node);
        for (int i = 0; i < wSortedIndex.length && u < inst.W; ++i) {
            int item = wSortedIndex[i];
            if (item > x.cur && !incompatible.get(item)) {
                int[] agg = node.agg[item];
                int occupy = inst.weight(agg);
                double acc = -inst.accumulate(agg, dual);
                double p = acc / occupy;
                if(inst.withVolumetricWeight && x.w < x.v && u < x.v) {
                    if (p > -Global.RC_EPS) break;
                    if(lb + p * (inst.W - u) + Global.RC_EPS >= ub) {
                        lb = ub + 1.0;
                        break;
                    }
                    int fraction = Math.min(x.v - u, occupy);
                    lb += p * fraction;
                    occupy -= fraction;
                    u += fraction;
                }
                if(occupy > 0) { // note: NO else here!
                    p = unitcost + p;
                    if(p > -Global.RC_EPS) break;
                    if(lb + p * (inst.W -u) + Global.RC_EPS >= ub){
                        lb = ub + 1.0;
                        break;
                    }
                    int fraction = Math.min(inst.W - u, occupy);
                    lb += p * fraction;
                    u += fraction;
                }
            }
        }
        if (debugNow ) {
            System.out.println(Global.toJson(x) + "\tdominated=" + x.dominated + "\tcanExtend=" + canExtend(x) +
                        "\tpruned=" + lb + " ? " + ub + "  computeLbw");
        }
        return lb;
    }

    final double fkpw(int cur, int i, int capacity, double lb) {
        if (capacity == 0 || i == wSortedIndex.length || inst.accumulate(node.agg[wSortedIndex[i]],
                dual) <= Global.RC_EPS) return lb;
        else if (wSortedIndex[i] <= cur) return fkpw(cur, i + 1, capacity, lb);
        else if (lb - inst.accumulate(node.agg[wSortedIndex[i]], dual) * capacity / inst.weight(
                node.agg[wSortedIndex[i]]) + Global.RC_EPS >= ub) return ub + 1.0;
        else if (capacity < inst.weight(node.agg[wSortedIndex[i]])) return fkpw(cur, i + 1, 0,
                lb - inst.accumulate(node.agg[wSortedIndex[i]], dual) * capacity / inst.weight(
                        node.agg[wSortedIndex[i]]));
        else return fkpw(cur, i + 1, capacity - inst.weight(
                    node.agg[wSortedIndex[i]]), lb - inst.accumulate(node.agg[wSortedIndex[i]], dual));
    }

    /**
     * compute lower bound using volume capacity for 2dvpp with volumetric weight
     */
    final double computeLBv(Label x) {
        double lb = x.rc;
        double unitcost = inst.withVolumetricWeight ? inst.frontUnitcost[Math.max(x.w, x.v)]: inst.frontUnitcost[x.w];
        int u = x.v;
        BitSet incompatible = x.getIncompatible(inst, node);
        if(debugNow) System.out.println(Arrays.toString(vSortedIndex));
        for (int i = 0; i < vSortedIndex.length && u < inst.V; ++i) {
            int item = vSortedIndex[i];
            if(debugNow) System.out.println(u + " " + x.w + "  " + x.v + "  " + item );
            if (item > x.cur && !incompatible.get(item)) {
                int[] agg = node.agg[item];
                int occupy = inst.volume(agg);
                double acc = -inst.accumulate(agg, dual);
                double p = acc / occupy;
                if(debugNow) System.out.println(u + " " + x.w + "  " + x.v + "  " + item  + "  " + occupy+"  " + lb);
                if(inst.withVolumetricWeight && x.v < x.w && u < x.w) {
                    if(debugNow) System.out.println(u + " " + x.w + "  " + x.v + "  " + item+ "  " + Math.min(x.w - u, occupy) + "  " + p + "  " + lb);
                    if (p > -Global.RC_EPS) break;
                    if(lb + p * (inst.V - u) + Global.RC_EPS >= ub) {
                        lb = ub + 1.0;
                        break;
                    }
                    int fraction = Math.min(x.w - u, occupy);
                    lb += p * fraction;
                    occupy -= fraction;
                    u += fraction;
                }
                if(occupy > 0) { // note: NO else here!
                    p = unitcost + p;
                    if(debugNow) System.out.println(u + " " + x.w + "  " + x.v + "  " + item+ "  " + Math.min(inst.V - u, occupy) + "  " + p + "  " + lb);
                    if(p > -Global.RC_EPS) break;
                    if(lb + p * (inst.V - u) + Global.RC_EPS >= ub){
                        lb = ub + 1.0;
                        break;
                    }
                    int fraction = Math.min(inst.V - u, occupy);
                    lb += p * fraction;
                    u += fraction;
                }
            }
        }
        if (debugNow) {
            System.out.println(Global.toJson(x) + "\tdominated=" + x.dominated + "\tcanExtend=" + canExtend(x) +
                        "\tpruned=" + lb + " ? " + ub + "  computeLbv");
        }
        return lb;
    }

    /**
     * compute lower bound using volume capacity for 2dvpp with/without volumetric weight
     */
    final double computeLbByVolume(Label x) {
        double lb = x.rc;
        int capacity = inst.V - x.v;
        BitSet incompatible = x.getIncompatible(inst, node);
        for (int i = 0; i < vSortedIndex.length && capacity > 0; ++i) {
            int item = vSortedIndex[i];
            if (item > x.cur && !incompatible.get(item)) {
                int[] agg = node.agg[item];
                int occupy = inst.volume(agg);
                double acc = -inst.accumulate(agg, dual);
                if (acc + Global.RC_EPS >= 0) break;
                if (lb + acc / occupy * capacity + Global.RC_EPS >= ub) {
                    lb = ub + 1.0;
                    break;
                }
                if (capacity >= occupy) {
                    lb += acc;
                    capacity -= occupy;
                } else {
                    lb += acc * capacity / occupy;
                    capacity = 0;
                }
            }
        }
        if (debugNow) {
            System.out.println(Global.toJson(x) + "\tdominated=" + x.dominated + "\tcanExtend=" + canExtend(x) +
                        "\tpruned=" + lb + " ? " + ub + "  computeLbByVolume");
        }
        return lb;
    }

    final double computeLBwv(Label x) {
        double lb = x.rc;
        int capacity = inst.W + inst.V - x.w - x.v;
        BitSet incompatible = x.getIncompatible(inst, node);
        for (int i = 0; i < wvSortedIndex.length && capacity > 0; ++i) {
            int item = wvSortedIndex[i];
            if (item > x.cur && !incompatible.get(item)) {
                int[] agg = node.agg[item];
                int occupy = inst.weight(agg) + inst.volume(agg);
                double acc = -inst.accumulate(agg, dual);
                if (acc + Global.RC_EPS >= 0) break;
                if (lb + acc / occupy * capacity + Global.RC_EPS >= ub) {
                    lb = ub + 1.0;
                    break;
                }
                if (capacity >= occupy) {
                    lb += acc;
                    capacity -= occupy;
                } else {
                    lb += acc * capacity / occupy;
                    capacity = 0;
                }
            }
        }
        // if (debugNow) {
        //     System.out.println(Global.toJson(x) + "\tdominated=" + x.dominated + "\tcanExtend=" + canExtend(x) +
        //                 "\tpruned=" + lb + " ? " + ub + "  computeLbwv");
            
        // }
        return lb;
    }

    public boolean istabu_dominance(Label x, Label y) {
        if (node.isRootNode()) return true;

        BitSet a = (BitSet) x.getIncompatible(inst, node).clone();
        BitSet b = y.getIncompatible(inst, node);
        a.andNot(b);
        if (a.cardinality() == 0) return true;
        else return false;
    }

    public Boolean isTabu(Label start, int t) {
        boolean tabu = false;
        for (int m : start.items) {
            if (t == m) {
                tabu = true;
                break;
            }
            for (int j = 0; j < node.cfc[m].length; j++) {
                int item = node.cfc[m][j];
                if (t == item) {
                    tabu = true;
                    break;
                }
                for (int k = 0; k < node.agg[item].length; k++) {
                    if (t == node.agg[item][k]) {
                        tabu = true;
                        break;
                    }
                }
            }
        }
        return tabu;
    }

    public boolean BWtabu_dominance(int cur, Label x, Label y) {
        for (int i = cur - 1; i >= bPoint; --i) {
            if (aggTabuforBW[i] == 1)
                continue;
            if (isTabu(x, i) && isTabu(y, i) == false)
                return false;
        }
        return true;
    }


    /**
     * check the first dominance rule, which considers no convex property
     * \sum_{j \in Q(L_1)} \pi_j + \sum_{k \in T, N_k(L_1)\geq 2} \eta_k +  \sum_{k \in T, N_k(L_1)=1, N_k(L_2) \in \{0,2\}} \eta_k
     * \geq \sum_{j \in Q(L_2)} \pi_j + \sum_{k \in T, N_k(L_2)\geq 2} \eta_k
     *
     * @param x
     * @param y
     * @return true if x dominates y, false otherwise.
     */
    public boolean dominatedByFirstRule1(Label x, Label y) {
        double lhs = (-x.rcItems) - (-y.rcItems) + (-x.rcCuts) - (-y.rcCuts);
        for (int k : indexOfActiveCut) {
            if (x.counter[k] == 1 && (y.counter[k] == 0 || y.counter[k] == 2)) {
                lhs += node.cuts.get(k).dual;
            }
        }
        return lhs + Global.RC_EPS >= 0;
    }

    /**
     * check exactly the first dominance rule, for all possible N_k(Q_0)=1
     * \sum_{k \in T, N_k(L_1) \geq 2} \eta_k - \sum_{k \in T, N_k(L_2)\geq 2} \eta_k
     * + \sum_{k \in T, N_k(L_1)=1, N_k(L_2) \in \{0,2\}, N_k(Q_0)=1} \eta_k
     * - \sum_{k \in T, N_k(L_2)=1, N_k(L_1) \in \{0,2\}, N_k(Q_0)=1} \eta_k\geq 0, \quad \forall Q_0
     *
     * @param x
     * @param y
     * @return true if x dominates y, false otherwise.
     */
//    public boolean dominatedByFirstRule2(Label x, Label y) {
//        double fixed = x.rcItems - y.rcItems;
//        for (int k = 0; k <node.cuts.size(); ++k) {
//            if (x.counter[k] >= 2) fixed += node.cuts.get(k).dual;
//            if (y.counter[k] >= 2) fixed -= node.cuts.get(k).dual;
//        }
//        boolean dominated = true;
//        BitSet incompatible = x.getIncompatible(inst, node);
//        for (int i = x.cur + 1; i < inst.N && dominated; ++i) {
//            if (node.agg[i][0] != i || incompatible.get(i)) continue;
//            int[] agg = node.agg[i];
//            int w = x.w + inst.weight(agg);
//            int v = x.v + inst.volume(agg);
//            if (w <= inst.W && v <= inst.V) {
//                double part = 0;
//                for (int k = 0; k < node.cuts.size(); ++k) {
//                    if (aggCounter[i][k] == 1 && x.counter[k] == 1 && (y.counter[k] == 0 || y.counter[k] == 2)) {
//                        part += node.cuts.get(k).dual;
//                    }
//                }
//                if (fixed + part + Global.RC_EPS <= 0) {
//                    dominated = false;
//                }
//            }
//        }
//        return dominated;
//    }

    /**
     * check the first dominance rule, which considers no convex property
     * \sum_{j \in Q(L_1)} \pi_j + \sum_{k \in T, N_k(L_1)\geq 2} \eta_k +  \sum_{k \in T, N_k(L_1)=1, N_k(L_2) \in \{0,2\}} \eta_k
     * \geq \sum_{j \in Q(L_2)} \pi_j + \sum_{k \in T, N_k(L_2)\geq 2} \eta_k
     *
     * @param x
     * @param y
     * @return true if x dominates y, false otherwise.
     */
    public boolean dominatedByConvexRule1(Label x, Label y) {
        double p1 = inst.withVolumetricWeight ? Math.min(inst.cost(y.w) - inst.cost(x.w), inst.cost(y.v) - inst.cost(x.v))
                        : inst.cost(y.w) - inst.cost(x.w);
        double lhs = p1 + (-x.rcItems) - (-y.rcItems) + (-x.rcCuts) - (-y.rcCuts);
        for (int k : indexOfActiveCut) {
            if (x.counter[k] == 1 && (y.counter[k] == 0 || y.counter[k] == 2)) {
                lhs += node.cuts.get(k).dual;
            }
        }
        return lhs + Global.RC_EPS >= 0;
    }

    /**
     * Whether label is dominated by any existing label
     *
     * @param y a given label
     * @return is dominated or not
     */
    public boolean isDominatedByOther(Label y) {
        long start = System.currentTimeMillis();

        // 0, 6, 9, 15, 19, 21
    //    BitSet yBitSet = y.getItemBitSet();
    //    boolean debug = Global.DEBUG && node.no == Global.debugAtNode &&
    //            yBitSet.get(0) && yBitSet.get(6) && yBitSet.get(9) && yBitSet.get(15) && yBitSet.get(19);

        result.num_dom_dp_check++;
        ArrayList<Label> front = state.get(y.cur);
        for (Label x : front) {
            if (x.w <= y.w && x.v <= y.v) {
                boolean convex = inst.withVolumetricWeight ? inst.convex(Math.min(x.w, x.v)) : inst.convex(x.w);
                if (convex) {
                    if (istabu_dominance(x, y) && dominatedByConvexRule1(x, y)) {
//                        if (debug) {
//                            System.out.println(convex + "\t" + x.getItemBitSet() + "\t" + x.getIncompatible(inst, node));
//                            Label x2 = generateLabel(x, 21);
//                            Label y2 = generateLabel(y, 21);
//                            System.out.println(Global.toJson(x));
//                            System.out.println(Global.toJson(y));
//                            System.out.println(Global.toJson(x2));
//                            System.out.println(Global.toJson(y2));

//                             // for(SubsetRowCut cut: node.cuts){
//                             //     System.out.println(Global.toJson(cut));
//                             // }
// //
//                            double p1 = Math.min(inst.cost(y.w) - inst.cost(x.w), inst.cost(y.v) - inst.cost(x.v));
//                            double lhs = p1 + (-x.rcItems) - (-y.rcItems) + (-x.rcCuts) - (-y.rcCuts);
//                            System.out.println(p1 + "\t" + (lhs - p1));
//                            for (int k : indexOfActiveCut) {
//                                SubsetRowCut cut = node.cuts.get(k);
//                                System.out.println(Global.toJson(cut));
//                                if (x.counter[k] == 1 && (y.counter[k] == 0 || y.counter[k] == 2)) {
//                                    lhs += node.cuts.get(k).dual;
//                                    System.out.println(k + "  " + x.counter[k] + "  " + y.counter[k] + "  " + Global.toJson(cut));
//                                }
//                            }
//                        }

                        result.num_dom_label++;
                        y.dominated = true;
                        return true;
                    }
                } else {
                    if (istabu_dominance(x, y) && dominatedByFirstRule1(x, y)) {
                        result.num_dom_label++;
                        y.dominated = true;
                        return true;
                    }

                }
            }
        }

        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
        return false;
    }

    public void dominatesOther(Label x) {
        long start = System.currentTimeMillis();
        result.num_dom_dp_check++;
        ArrayList<Label> front = state.get(x.cur);
        for (int i = 0; i < front.size(); ++i) {
            Label y = front.get(i);
            if (x.w <= y.w && x.v <= y.v) {
                boolean convex = inst.withVolumetricWeight ? inst.convex(Math.min(x.w, x.v)) : inst.convex(x.w);
                if (convex) {
                    if (istabu_dominance(x, y) && dominatedByConvexRule1(x, y)) {
                        result.num_dom_label++;
                        y.dominated = true;
                        front.remove(i);
                        --i;
                    }
                } else {
                    if (istabu_dominance(x, y) && dominatedByFirstRule1(x, y)) {
                        result.num_dom_label++;
                        y.dominated = true;
                        front.remove(i);
                        --i;
                    }
                }
            }
        }
        result.time_dominance += 0.001 * (System.currentTimeMillis() - start);
    }
}


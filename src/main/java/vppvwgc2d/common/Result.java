package vppvwgc2d.common;

import vppvwgc2d.heuristic.Sol;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Result {
    Date date;
    public String filename;
    String instname;
    String setname;
    int numItems;
    int W;
    int V;
    boolean withVolumetricWeight;

    //算法配置
    String algoName;
    double algoTimeLimit;
    boolean algoAllowBranchOnNumBins;
    boolean algoAllowCuts;
    boolean algoAllowLabelDominance;
    boolean algoAllowBidirectionalPricing;

    public double gap; //当前上下界的差距
    public double ub; //上界
    public double ub_construct;
    public double ub_root;
    public double lb;
    public double lb_root;

    transient private long start;
    double time;
    public double time_ffd;
    public double time_root;
    public double time_node_h;
    public double time_lp;
    public double time_col;
    public double time_br;
    public double time_rmp_add;
    public double time_dominance;
    public double time_pp_lb;
    public double time_pp_extend;

    public long num_node_ex; // examined nodes
    public long num_node_rm; // remained nodes in tree
    public long num_lp;
    public long num_col;
    public long num_label;
    public long num_dom_label;
    public long num_dom_dp_check;
    public long num_prune_lb;
    public long num_srcut;

    public Sol best;

    public Result(Instance inst) {
        // TODO Auto-generated constructor stub
        this.instname = inst.instname;
        this.setname = inst.setname;
        this.numItems = inst.N;
        this.W = inst.W;
        this.V = inst.V;
        this.withVolumetricWeight = inst.withVolumetricWeight;

        this.algoName = Global.algo;
        this.algoTimeLimit = Global.timeLim;
        this.algoAllowBranchOnNumBins = Global.BranchOnNumOfBins;
        this.algoAllowCuts = Global.allowCuts;
        this.algoAllowBidirectionalPricing = Global.pp_bidir;
        this.algoAllowLabelDominance = Global.dom_dp;
        this.date = new Date();

        this.lb = 0;
        this.ub = Integer.MAX_VALUE;
        this.start = System.currentTimeMillis();
    }

    public double time() {
        time = 0.001 * (System.currentTimeMillis() - start);
        return time;
    }

    public String tillNow() {
        return String.format("%.2fs", 0.001 * (System.currentTimeMillis() - start));
    }

    public String log() {
        gap = (ub - lb) / lb;
        time = 0.001 * (System.currentTimeMillis() - start);
        String s = String.format("%4d %3d %3d %.6f %.2f %.2f%% | %.2fs %.2fs %.2fs %.2fs %.2fs %.2fs | %4d %4d %4d " +
                        "%4d %4d %4d",
                num_node_ex, num_node_rm, num_srcut, lb, ub, 100 * gap, time, time_lp,
                time_rmp_add, time_col, time_node_h, time_br, num_srcut, num_lp, num_col, num_label, num_dom_label,
                num_prune_lb);
        return s;
    }

    public String csvRecord() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append(sdf.format(date)).append(",").append(filename).append(",").append(instname).append(",").append(
                setname).append(
                ",").append(numItems).append(",").append(withVolumetricWeight);
        sb.append(",").append(algoName).append(",").append(algoTimeLimit).append(",").append(
                algoAllowBranchOnNumBins).append(",").append(algoAllowCuts).append(",").append(
                algoAllowBidirectionalPricing).append(",").append(
                algoAllowLabelDominance);
        sb.append(",").append(gap).append(",").append(ub).append(",").append(lb).append(",").append(ub_root).append(
                ",").append(lb_root);
        sb.append(",").append(time).append(",").append(time_root).append(",").append(time_node_h).append(",").append(
                time_lp).append(",").append(time_col).append(",").append(time_br).append(",").append(
                time_rmp_add).append(",").append(time_dominance).append(",").append(time_pp_lb).append(",").append(
                time_pp_extend);
        sb.append(",").append(num_node_ex).append(",").append(num_node_rm).append(",").append(num_lp).append(
                ",").append(num_col).append(",").append(num_label).append(",").append(num_dom_label).append(",").append(
                num_dom_dp_check).append(",").append(num_prune_lb).append(",").append(num_srcut);

        return sb.toString();
    }
}

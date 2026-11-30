package vppvwgc2d.bpc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ilog.concert.IloException;
import ilog.concert.IloNumVar;
import vppvwgc2d.bp_common.Column;
import vppvwgc2d.bp_common.LPSol;
import vppvwgc2d.bp_common.PoolColumn;
import vppvwgc2d.common.*;
import vppvwgc2d.heuristic.Bin;
import vppvwgc2d.heuristic.Heuristic;
import vppvwgc2d.heuristic.Sol;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;

public class BranchAndBoundAlgo {
    Instance inst;
    ArrayList<LP> tree;
    Master rmp;
    AlgoPricing pp;
    PoolColumn poolColumn;
    PoolCut poolCut;
    Heuristic heuristic;
    Branch br;

    LP root;
    public Result res;


    public BranchAndBoundAlgo(Instance inst) throws IloException {
        // TODO Auto-generated constructor stub
        this.inst = inst;
        this.res = new Result(inst);
        this.tree = new ArrayList<>();
        this.heuristic = new Heuristic(inst, res);
        this.poolColumn = new PoolColumn(inst);
        this.poolCut = new PoolCut(inst);
        this.rmp = new Master(inst, poolColumn, poolCut, res);
        this.pp = new AlgoPricing(inst, poolColumn, res);
        this.br = new Branch(inst, res);

        res.filename = inst.problemId() + "_" + inst.instname + "_bpc.json";
    }

    public void initial() throws IloException {
        res.lb = root.lb;
        res.best = heuristic.construct();
        res.ub_construct = res.ub = res.best.cost;

        ArrayList<Column> cols = new ArrayList<>();
        for (Bin bin : res.best.bins) {
            Column col = new Column(inst, bin.getItemArray());
            cols.add(col);
        }
        // add basic unit columns
        for (int i = 0; i < inst.N; i++) {
            int[] items = new int[1];
            items[0] = i;
            Column col = new Column(inst, items);
            if (!cols.contains(col))
                cols.add(col);
        }
        rmp.addColumns(cols);
    }

    public LP createRoot() {
        LP.cnt = 0;
        LP root = new LP();
        root.cfc = new int[inst.N][0];
        root.agg = new int[inst.N][1];
        for (int i = 0; i < inst.N; i++) {
            root.agg[i][0] = i;
        }
        root.last_branch = new ArrayList<>();
        root.cuts = new ArrayList<>();
        root.na = 1;
        root.nb = inst.N;
        int ww = 0;
        int vv = 0;
        for (int i = 0; i < inst.N; i++) {
            ww += inst.w[i];
            vv += inst.v[i];
        }
        double d = Math.max(1.0 * ww / inst.W, 1.0 * vv / inst.V);
        root.na = Global.ceil(d);
        return root;
    }

    public void solve_root() throws Exception {
        root = createRoot();
        initial();
        System.out.println("Root > \t" + res.lb + "  " + res.ub + "\t" + root.na + "  " + root.nb);
        boolean feasible = Global.allowCuts ? solveNodeByCutColumnGeneration(root) : solveNodeByColumnGeneration(root);
        if (feasible) {
            res.lb_root = res.lb = root.lb;
            res.time_root = res.time();
            if (!root.sol.isIntegerFeasible()) {
                Sol sol = heuristic.solve(root.sol);
                if (sol.cost < res.ub) { // update the ub
                    res.best = sol;
                    res.ub = res.best.cost;
                }
                store(root);
            } else {
                System.out.println("Root: optimal!");
                res.best = heuristic.getIntegerSol(root.sol);
                res.lb = res.ub = res.best.cost;
            }
        }
        res.ub_root = res.ub;
        res.time_root = res.time();
        System.out.println("Root > \t" + res.lb + "  " + res.ub + "\t" + root.na + "  " + root.nb);
        printlog(root);
    }

    public void solve() throws Exception {
        solve_root();
        while (tree.size() > 0 && res.lb + Global.OPT_EPS < res.ub && res.time() < Global.timeLim) {
            LP parent = tree.remove(0);
            br.branch(parent);
            solveChildren(parent);
            updateBound(parent);
            printlog(parent.children);
        }
        String status = res.lb + Global.OPT_EPS > res.ub ? "Optimal" : "Feasible";
        System.out.println(status + " " + res.lb + "  " + res.ub + " \t" + LP.cnt + " " + res.time_lp + " "
                + res.time_col + "  " + res.time() + "s" + " " + res.num_label);
//        System.out.println(res.toString());
//        System.out.println(pp.cntlb);

    }

    public void solveChildren(LP parent) throws Exception {
        for (int i = 0; i < parent.children.size(); i++) {
            LP child = parent.children.get(i);
//            boolean feasible = Global.allowCuts && res.num_srcut <= inst.N * inst.N ? solveNodeByCutColumnGeneration(
//                    child) : solveNodeByColumnGeneration(child);
            boolean feasible = Global.allowCuts ? solveNodeByCutColumnGeneration(child) : solveNodeByColumnGeneration(                    child);

            if (feasible) {
                if (child.lb + Global.OPT_EPS < res.ub) {
                    child.sol.check(child); // check the validity
                    if (!child.sol.isIntegerFeasible()) {
                        Sol sol = heuristic.solve(child.sol);
                        if (sol != null && sol.cost < res.ub) { // update the ub
                            res.best = sol;
                            res.ub = res.best.cost;
                        }
                        store(child);
                    } else {
                        if (child.sol.cost < res.ub) {
                            res.best = heuristic.getIntegerSol(child.sol);
                            res.ub = res.best.cost;
                        }
                    }
                    // printlog(child);
                }
                checkInvalidLb(parent, child);
            } else {
                parent.children.remove(i);
                i--;
            }
        }
    }

    public void updateBound(LP parent) {
        while (parent != null) {
            if (parent.children.size() > 0) {
                parent.lb = Integer.MAX_VALUE;
            }
            for (LP child : parent.children)
                parent.lb = Math.min(parent.lb, child.lb);
            parent = parent.parent;
        }
        res.lb = root.lb;
    }

    public boolean solveNodeByCutColumnGeneration(LP node) throws IloException {
//        System.out.println("solveNodeByCutColumnGeneration node " + node.no);
        rmp.set(node);
        pp.set(node);
        boolean feasible = columnGeneration(node);
        if (!feasible) { // execute bigM
            if (Global.BranchOnNumOfBins && node.parent != null && node.nb != node.parent.nb) {
                feasible = bigM(node);
                if (!feasible) {
                    System.err.println("Solve node " + node.no + ": bigM failed => problem infeasible");
                } else {
                    System.out.println("Solve node " + node.no + ": Column generation recovered after BigM");
                    feasible = columnGeneration(node);
                }
            }
        }
        if (feasible && Global.allowCuts) {
            Separation separation = new Separation(inst); // subset row cut
            ArrayList<SubsetRowCut> inheritCuts = new ArrayList<>(node.inheritedCuts);
            ArrayList<SubsetRowCut> cuts = new ArrayList<>();
            if (inheritCuts.size() < 1) {
                // cuts = separation.solve(node);
                cuts = separation.generateCuts(node.sol);
            } else {
                LPSol sol = rmp.getSol();
                for (int i = 0; i < inheritCuts.size(); ++i) {
                    SubsetRowCut cut = inheritCuts.get(i);
                    if (cut.violation(sol) > Global.RC_EPS) {
                        cuts.add(cut);
                        inheritCuts.remove(i);
                        --i;
                    }
                }
            }
            while (cuts.size() > 0) {
                rmp.addCuts(cuts);
                columnGeneration(node);
                if(Global.DEBUG && node.isRootNode()) {          
                    System.out.println("Cutting > nCuts=" + res.num_srcut + " timeOnCutSeparation="+separation.timeOnCutSeparation
                        + "  lb=" + rmp.getObjValue()
                        +" cut[0]=" + Global.toJson(cuts.get(0)));
                    // for (SubsetRowCut cut : cuts){
                    //     System.out.println("SubsetRow Cut " + Global.toJson(cut)+ "\r\n" + cut.range.toString()                    );
                    // }
                }
//                
                cuts.clear();
                if(inheritCuts.size() >  0) {
                    LPSol sol = rmp.getSol();
                    for (int i = 0; i < inheritCuts.size(); ++i) {
                        SubsetRowCut cut = inheritCuts.get(i);
                        if (cut.violation(sol) > Global.RC_EPS) {
                            cuts.add(cut);
                            inheritCuts.remove(i);
                            --i;
                        }
                    }
                }
                if (cuts.size() < 1 && node.no < 1024) {
                    // cuts = separation.solve(node);
                    cuts = separation.generateCuts(node.sol);
                }
            }

            if (Global.DEBUG) solveNodeWithDebug(node);
        }
        return feasible;
    }

    public boolean solveNodeByColumnGeneration(LP node) throws IloException {
        rmp.set(node);
        pp.set(node);
        boolean feasible = columnGeneration(node);
        if (!feasible) {
            if (Global.BranchOnNumOfBins && node.parent != null && node.nb != node.parent.nb) {
                feasible = bigM(node);
                if (!feasible) {
                    System.err.println("@SolveNode: bigM failed!");
                } else {
                    System.out.println("@SolveNode: Column generation recovered after BigM");
                    feasible = columnGeneration(node);
                    if (Global.DEBUG) solveNodeWithDebug(node);
                }
            }
        }
        return feasible;
    }

    public boolean columnGeneration(LP node) throws IloException {
        if (!rmp.solve()) return false;

        double[] dual = rmp.getDualValues();
        ArrayList<Column> list = pp.solve(dual);
        while (list.size() > 0) {
            rmp.addColumns(list);
            rmp.solve();
            dual = rmp.getDualValues();
            list = pp.solve(dual);
            if (Global.DEBUG && node.isRootNode()) { // log at root node in debug mode
                double lb = rmp.getObjValue();
                System.out.printf("lb=%.4f  %2d  %.6f  %4d %4d %4d  ub=%.4f\tt=%.2f  %.2f  %.2f%n", lb,
                        list.size(), (list.size() > 0 ? list.get(0).rc : 0.0), res.num_label, res.num_dom_label,
                        res.num_prune_lb, res.ub, res.time(), res.time_dominance, res.time_pp_lb);
            }
        }
        node.sol = rmp.getSol();
        node.lb = node.sol.cost;

        return true;
    }

    public boolean bigM(LP node) throws IloException {
        IloNumVar slack = rmp.addSlackToCardinality();
        boolean feasible = rmp.solve();
        if (!feasible) {
            System.err.println("BigM at node " + node.no + ": renderBFS failed => problem infeasible");
        } else {
            double m = rmp.cplex.getValue(slack);
            double[] dual = rmp.getDualValues();
            ArrayList<Column> list = pp.solve(dual);
            while (list.size() > 0 && m > Global.RC_EPS) {
                // return if slack value is zero; column generation might not be done
                rmp.addColumns(list);
                rmp.solve();
                m = rmp.cplex.getValue(slack);
                dual = rmp.getDualValues();
                list = pp.solve(dual);
            }
            if (m > Global.RC_EPS) {
                System.err.println("BigM at node " + node.no + ": renderBFS failed, slack = " + m);
                feasible = false;
            }
        }
        rmp.delSlack(slack);
        return feasible;
    }

    private void solveNodeWithDebug(LP node) {
        if (Global.DEBUG && node.no == Global.debugAtNode) {
            try {
                double[] dual = rmp.getDualValues();
                ArrayList<Column> cols = InstanceReader.read01Cols(new File("col01.txt"), inst);
                for (Column col : cols) {
                    col.isValid(node);
                    col.compute_rc(inst, dual, node.cuts);
                    if (col.rc < -Global.RC_EPS) {
                        System.err.println("Column " + col + " reduced cost is negative " + col.rc);
                    }
                }
                ArrayList<Column> list = pp.solve(dual);
                for (Column a : list) {
                    System.out.println(a);
                }
                System.exit(-1);
            } catch (FileNotFoundException | IloException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    /***
     * Store node to branch-and-bound tree
     *  - lb first search strategy
     * @param node
     */
    public void store(LP node) {
        int L = 0;
        int H = tree.size();
        while (L < H) {
            LP l = tree.get(L);
            if (node.lb <= l.lb) {
                break;
            }
            LP h = tree.get(H - 1);
            if (node.lb >= h.lb) {
                L = H;
                break;
            }
            int M = (L + H) / 2;
            LP m = tree.get(M);
            if (node.lb < m.lb) {
                H = M;
            } else if (node.lb > m.lb) {
                L = M + 1;
            } else {
                L = M;
                break;
            }
        }
        tree.add(L, node);
        while (tree.size() > 0 && tree.get(tree.size() - 1).lb + Global.OPT_EPS > res.ub) {
            tree.remove(tree.size() - 1);
        }
    }

    // public void store(LP node) {
    // tree.add(0, node);
    // }

    public void printlog(ArrayList<LP> children) {
        res.num_node_ex = LP.cnt - tree.size();
        res.num_node_rm = tree.size();
//        int N = 1;
        int N = 10;
        if (inst.N <= 16)
            N = 1000;
        else if (inst.N <= 64)
            N = 100;
        if (res.num_node_ex % N == 0
//                || Global.DEBUG
        ) {
            StringBuilder sb = new StringBuilder();
            sb.append(res.log());
            for (LP child : children) {
                sb.append(String.format(" | %2d %4d  %.6f", child.cuts.size(), child.n_lp, child.lb));
//                	sb.append(String.format(" | %.6f %3d [%d, %d] ", child.lb, child.n_lp, child.na, child.nb));
//                sb.append("\t" + child.last_branch);
            }
            System.out.println(sb);
        }
    }

    public void printlog(LP node) {
        res.num_node_ex = LP.cnt - tree.size();
        res.num_node_rm = tree.size();
        int N = 1;
       if (inst.N <= 16)
           N = 1000;
       else if (inst.N <= 64)
           N = 100;
        if (res.num_node_ex % N == 0 || Global.DEBUG) {
            String sb = res.log() +
                    String.format(" | %2d %4d  %.6f", node.cuts.size(), node.n_lp, node.lb);
            System.out.println(sb);
        }
    }

    public void log(File log_dir) {
        res.num_node_ex = LP.cnt - tree.size();
        res.num_node_rm = tree.size();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        LOG.start(log_dir, res.filename, false);
        LOG.writeln(gson.toJson(res));
        LOG.end();

        LOG.start(new File(Global.result_csv), true);
        LOG.writeln(res.csvRecord());
        LOG.end();
    }

    public void checkInvalidLb(LP parent, LP child) throws Exception {
        if (child.lb + 1.0e-5 < parent.lb || child.lb + 1.0e-5 < res.lb) {
            System.out.println(child.lb + " " + parent.lb);
            System.err.println("debug: node's lb < parent'lb");

            ArrayList<Column> c1 = new ArrayList<>(child.sol.clist);
            ArrayList<Column> c2 = new ArrayList<>(parent.sol.clist);
            c1.removeAll(c2);

            LOG.start(new File("col01.txt"), false);
            LOG.writeln("" + c1.size());
            for (Column col : c1)
                LOG.writeln(col.toLog());
            LOG.end();

            Gson gson = new GsonBuilder().create();
            for (SubsetRowCut cut : parent.cuts)
                System.out.println("SubsetRow Cuts of parent " + gson.toJson(cut));
            for (SubsetRowCut cut : child.cuts)
                System.out.println("SubsetRow Cut of child " + gson.toJson(cut));

            throw new Exception("childInvalidLb > child.lb < lb : " + " " + " child.no: " + child.no + " parent.no: "
                    + parent.no + " child.lb: " + child.lb + " parent.lb: " + parent.lb + " lb: " + res.lb);
        }
    }
}

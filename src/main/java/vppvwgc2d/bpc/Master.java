package vppvwgc2d.bpc;

import ilog.concert.*;
import ilog.cplex.IloCplex;
import vppvwgc2d.bp_common.Column;
import vppvwgc2d.bp_common.LPSol;
import vppvwgc2d.bp_common.PoolColumn;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;
import vppvwgc2d.common.Result;

import java.util.ArrayList;

public class Master {
    Instance inst;
    PoolColumn poolColumn;
    PoolCut poolCut;
    Result result;

    IloCplex cplex;
    IloObjective obj;
    IloRange[] rng;
    IloRange cardinality; // branching constraint
    double[] dual; // dual of basic constraints
    LP node;

    ArrayList<SubsetRowCut> currentActiveCuts;

    public Master(Instance inst, PoolColumn poolColumn, PoolCut poolCut, Result result) throws IloException {
        this.inst = inst;
        this.poolColumn = poolColumn;
        this.poolCut = poolCut;
        this.currentActiveCuts = new ArrayList<>();

        this.result = result;
        this.cplex = new IloCplex();
        cplex.setOut(null);
        cplex.setWarning(null);
        cplex.setParam(IloCplex.IntParam.Threads, 1);
        cplex.setParam(IloCplex.IntParam.RandomSeed, Global.seed);
//        cplex.setParam(IloCplex.IntParam.RootAlgorithm, IloCplex.Algorithm.Primal);
        buildModel();
    }

    public void buildModel() throws IloException {
        this.obj = cplex.addMinimize();
        this.rng = Global.BranchOnNumOfBins ? new IloRange[inst.N + 1] : new IloRange[inst.N];
        for (int i = 0; i < inst.N; i++) {
            rng[i] = cplex.addRange(1, Double.MAX_VALUE);
        }
        if (Global.BranchOnNumOfBins) { // br2 branch on num of bins
            cardinality = cplex.addRange(0, Double.MAX_VALUE);
            rng[inst.N] = cardinality;
        }
    }

    public void set(LP node) throws IloException {
        long start = System.currentTimeMillis();
        this.node = node;

        for (Column col : poolColumn.columns) {
            if (!col.isValidwithoutInfo(node)) {
                if (col.var.getUB() > 0)
                    col.var.setUB(0);
            } else {
                if (col.var.getUB() < Integer.MAX_VALUE)
                    col.var.setUB(Integer.MAX_VALUE);
            }
        }
        if (Global.BranchOnNumOfBins) {
            cardinality.setBounds(node.na, node.nb);
        }

        if (currentActiveCuts.size() > 0) {
            for (SubsetRowCut cut : currentActiveCuts) {
                cplex.remove(cut.range);
            }
            currentActiveCuts.clear();
        }

        result.time_rmp_add += 0.001 * (System.currentTimeMillis() - start);
    }

    public void exportLP() throws IloException {
        cplex.exportModel(node.no + ".lp");
    }

    public boolean solve() throws IloException {
        long start = System.currentTimeMillis();
        node.n_lp++;
        result.num_lp++;
//		if(node.no == 0)
//		    cplex.exportModel(inst.instname + ".lp");
        if (cplex.solve()) {
            result.time_lp += 0.001 * (System.currentTimeMillis() - start);
            // cplex.writeSolution("sol.xml");
            // cplex.writeBasis("basis.xml");
            return true;
        }
        result.time_lp += 0.001 * (System.currentTimeMillis() - start);
        return false;
    }

    public double[] getDualValues() throws IloException {
        dual = cplex.getDuals(rng);
        for (SubsetRowCut cut : node.cuts) {
            cut.dual = cplex.getDual(cut.range);
        }
//        for (SubsetRowCut cut : poolCut.pool) {
//            cut.dual = cplex.getDual(cut.range);
//        }
        return dual;
    }

    public void addCuts(ArrayList<SubsetRowCut> cuts) throws IloException {
        for (SubsetRowCut cut : cuts) {
            int index = poolCut.indexOf(cut);
//            int index = poolCut.cuts.indexOf(cut);
            if (index == -1) { // new cut which is not separated before
                IloLinearNumExpr expr = cplex.linearNumExpr();
                for (Column column : poolColumn.columns) {
                    int count = cut.count(column.items);
                    if (count >= 2) {
                        expr.addTerm(1.0, column.var);
                    }
                }
                cut.lastColumnIndex = poolColumn.columns.size() - 1;
                cut.range = cplex.addLe(expr, 1.0);
                cut.index = poolCut.size();
                node.cuts.add(cut);
                poolCut.add(cut);
                currentActiveCuts.add(cut);
            } else {  // cut in poolCut
                // update coefficient of new columns
                cut = poolCut.cuts.get(index);
                IloLinearNumExpr expr = (IloLinearNumExpr) cut.range.getExpr();
                for (int i = cut.lastColumnIndex + 1; i < poolColumn.size(); ++i) {
                    Column col = poolColumn.get(i);
                    if (cut.count(col.items) >= 2) {
                        expr.addTerm(col.var, 1);
                    }
                }
                cut.lastColumnIndex = poolColumn.size() - 1;
                cut.range.setExpr(expr);
                cplex.add(cut.range);
                currentActiveCuts.add(cut);
                node.cuts.add(cut);

//                String s1 = cut.range.toString();
//                IloLinearNumExpr expr2 = cplex.linearNumExpr();
//                for (int i = 0; i < poolColumn.columns.size(); ++i) {
//                    Column col = poolColumn.get(i);
//                    if (cut.count(col.items) >= 2) {
//                        expr2.addTerm(col.var, 1);
//                    }
//                }
//                IloRange range = cplex.le(expr2, 1);
//                assert s1.equals(range.toString()) : Global.toJson(
//                        cut) + "\r\n" + s1.toString() + "\r\n" + range.toString();
            }
        }
        result.num_srcut = poolCut.size();
    }

    public IloNumVar addSlackToCardinality() throws IloException {
        double coefficient = inst.cost(inst.W, inst.V) * inst.N;
        IloColumn col = cplex.column(obj, coefficient);
        col = col.and(cplex.column(cardinality, -1)); // cardinality with a linear coefficient of -1
        IloNumVar var = cplex.numVar(col, 0, Integer.MAX_VALUE, "slack");// 0 and inf are the bounds of var
        return var;
    }

    public void delSlack(IloNumVar slack) throws IloException {
        cplex.delete(slack);
    }

    public void addColumns(ArrayList<Column> list) throws IloException {
        long start = System.currentTimeMillis();

        for (Column col : list) {
            if (Global.DEBUG && poolColumn.contains(col)) {
                //  cplex.exportModel("bug.lp");
                // cplex.writeSolution("bug.xml");
                int index = poolColumn.columns.indexOf(col);
                Column l2 = poolColumn.columns.get(index);
                double rc2 = cplex.getReducedCost(l2.var);
                System.err.println("Master.addColumns(): column existed " + Global.toJson(col) + "\t" + rc2);
                System.exit(-1);
            }
        }

        for (Column col : list) {
            poolColumn.add(col); // add columns to pool
            double cost = col.cost;
            IloColumn column = cplex.column(obj, cost);

            for (Integer e : col.items) {
                column = column.and(cplex.column(rng[e], 1));
            }

            if (Global.BranchOnNumOfBins) {
                column = column.and(cplex.column(cardinality, 1)); // update constraint of branching on numOfItems
            }

            for (SubsetRowCut cut : currentActiveCuts) {
                if (cut.count(col.items) >= 2) {
                    column = column.and(cplex.column(cut.range, 1));
                }
                cut.lastColumnIndex = col.index;
            }

            col.var = cplex.numVar(column, 0, Integer.MAX_VALUE, "x" + col.index);
            result.num_col++;
        }
        result.time_rmp_add += 0.001 * (System.currentTimeMillis() - start);
    }

    public LPSol getSol() throws IloException {
        ArrayList<Column> clist = new ArrayList<>();
        ArrayList<Double> vlist = new ArrayList<>();
        for (Column col : poolColumn.columns) {
            if (col.var.getUB() > Global.RC_EPS) {
                double d = cplex.getValue(col.var);
                if (d > Global.RC_EPS) {
                    clist.add(col);
                    vlist.add(d);
                }
            }
        }

        LPSol s = new LPSol(inst, clist, vlist);
        if (Global.DEBUG) {
            if (!Global.alert(Math.abs(s.cost - cplex.getObjValue()) < Global.RC_EPS,
                    "sol.cost != cplex optimal value\t" + s.cost + "  " + cplex.getObjValue())) {
                double d = s.cost - cplex.getObjValue();
                System.err.println(d);
            }
        }
        return s;
    }

    public double getObjValue() throws IloException {
        // TODO Auto-generated method stub
        return cplex.getObjValue();
    }

}

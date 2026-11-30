package vppvwgc2d;

import ilog.concert.IloException;
import vppvwgc2d.bpc.BranchAndBoundAlgo;
import vppvwgc2d.common.*;
import vppvwgc2d.heuristic.Heuristic;
import vppvwgc2d.heuristic.Sol;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Random;

public class Main {

    public static void main(String[] args) throws IOException, IloException {
        // TODO Auto-generated method stub
        Global.algo = "bpc";
        Global.data_dirname = "../data";
        Global.timeLim = 300;
        Global.seed = 3;
        Global.rnd = new Random(Global.seed);
        Global.NewCOLS = 24;
        Global.RC_EPS = 1.0e-7;
        Global.OPT_EPS = 0.01 - Global.RC_EPS;

        // Global.pp_short = false;
        // Global.pp_bidir = false; //bidirectional DP
        Global.allowCuts = true;
//        Global.root_cut = false;
        Global.MIP_cplex = false;
        Global.BranchOnNumOfBins = true;
        Global.DEBUG = true;
        Global.debugAtNode = -1;

       String problemType = Global.problem2dvppgc;
        // String problemType = Global.problem2dvppvwgc;
        boolean teston = true;
//        String prefix = "A-25";
        // String prefix = "debug-A-25-7";
       String prefix = "rand128-3-9";
    //    String prefix = "rand512-3-0";
//        String prefix = "optB-2000";
//        String prefix = "randA-500-2";

        if (args.length > 0) {
            Global.DEBUG = false;
            switch (args.length) {
                case 8:
                    Global.pp_short = Integer.parseInt(args[7]) != 0;
                case 7:
                    Global.pp_bidir = Integer.parseInt(args[6]) != 0;
                case 6:
                    Global.pp_convex = Integer.parseInt(args[5]) != 0;
                case 5:
                    Global.MIP_cplex = Integer.parseInt(args[4]) != 0;
                case 4:
                    Global.allowCuts = Integer.parseInt(args[3]) != 0;
                case 3:
                    Global.BranchOnNumOfBins = Integer.parseInt(args[2]) != 0;
                case 2:
                    prefix = args[1];
                    teston = true;
                case 1:
                    Global.timeLim = Double.parseDouble(args[0]);
            }
        }
        Global.result_dirname = Global.DEBUG ? "../result_test" : "../result";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Global.result_csv = Global.result_dirname + "/result_bpc" + (teston ? "_" + prefix : "") + "_" + sdf.format(
                new Date()) + ".csv";
        csvTitle();

        System.out.println("bpc v1.0 >");

        File result_dir = new File(Global.result_dirname);
        if (!result_dir.isDirectory())
            result_dir.mkdir();
        File method_dir = new File(result_dir, Global.algo);
        if (!method_dir.isDirectory())
            method_dir.mkdir();

        System.out.println(Global.data_dirname);
        ArrayList<File> list = InstanceReader.query(teston, prefix);
        Collections.sort(list);

        double sum = 0;
        for (File file : list) {
            Instance inst = InstanceReader.readAnInstance(file);
            inst.prepare(problemType);
            System.out.println("\n" + inst.instname + "  " + problemType + "  " + inst.N + "  "
                    + inst.W + "  " + inst.V + "  " + inst.u_min);

//            sum += heuristic(inst);
            sum += branchAndPrice(inst, method_dir);
        }
        System.out.println("\r\nSum of solutions for subset " + prefix + "* = " + sum);
    }

    public static double branchAndPrice(Instance inst, File method_dir) {
        double ub = Integer.MAX_VALUE;
        try {
            System.out.println("BnP >");
            BranchAndBoundAlgo bp = new BranchAndBoundAlgo(inst);
            bp.solve();
            ub = bp.res.ub;
            bp.log(method_dir);
            System.gc();
        } catch (Exception e) {
            LOG.start(method_dir, inst.instname + "_e.log", true);
            LOG.writeln("\r\n" + Global.curTime());
            LOG.writeln("Failed to solve " + inst.instname);
            LOG.writeln(e.toString());
            LOG.end();
            e.printStackTrace();
        }
        return ub;
    }

    public static double heuristic(Instance inst) {
        Heuristic h = new Heuristic(inst, new Result(inst));
        Sol s = h.construct();
        s.check(inst);
        if (inst.hasKnownOptimalSolution()) {
            boolean optimal = Math.abs(inst.optCost - s.cost) <= Global.RC_EPS;
            String status = optimal ? "Optimal" : "";
            System.out.println("heuristic > " + s.cost + "  " + inst.optCost + "  " + status);
        }
        return s.cost;
    }

    public static void csvTitle() {
        LOG.start(new File(Global.result_csv), false);
        StringBuilder sb = new StringBuilder();
        sb.append("date,filename,instname,setname,numItems,withVolumetricWeight");
        sb.append(",algoName,algoTimeLimit,algoAllowBranchOnNumBins,algoAllowCuts,algoAllowBidirectionalPricing," +
                "algoAllowLabelDominance");
        sb.append(",gap,ub,lb,ub_root,lb_root");
        sb.append(",time,time_root,time_node_h,time_lp,time_col,time_br,time_rmp_add,time_dominance,time_pp_lb," +
                "time_pp_extend");

        sb.append(",num_node_ex,num_node_rm,num_lp,num_col,num_lable,num_dom_lable,num_dom_dp_check,num_prune_lb," +
                "num_cut");
        LOG.writeln(sb.toString());
        LOG.end();
    }
}

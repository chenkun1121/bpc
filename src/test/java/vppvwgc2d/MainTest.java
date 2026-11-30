package vppvwgc2d;

import org.junit.jupiter.api.Test;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;
import vppvwgc2d.common.InstanceReader;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    HashMap<String, Double> map;

    public void test2dvppgcRand128() {
        map = new HashMap<>();
        map.put("rand128-1-0", 1158.9);
        map.put("rand128-1-1", 1004.8);
        map.put("rand128-1-2", 1113.2);
        map.put("rand128-1-3", 1149.5);
        map.put("rand128-1-4", 1069.8);
        map.put("rand128-1-5", 1061.3);
//        map.put("rand128-1-6", 1052.8);
//        map.put("rand128-1-7", 1119.5);
//        map.put("rand128-1-8", 1154.4);
//        map.put("rand128-1-9", 1189.3);
//        map.put("rand128-2-0", 924.8);
//        map.put("rand128-2-1", 1060.0);
//        map.put("rand128-2-2", 1152.4);
//        map.put("rand128-2-3", 1280.0);
//        map.put("rand128-2-4", 1048.0);
//        map.put("rand128-2-5", 899.7);
//        map.put("rand128-2-6", 891.1);
//        map.put("rand128-2-7", 1116.0);
//        map.put("rand128-2-8", 1068.8);
//        map.put("rand128-2-9", 1164.0);
//        map.put("rand128-3-0", 1160.8);
//        map.put("rand128-3-1", 1104.0);
//        map.put("rand128-3-2", 1440.0);
//        map.put("rand128-3-3", 1264.0);
//        map.put("rand128-3-4", 1740.8);
//        map.put("rand128-3-5", 1254.4);
//        map.put("rand128-3-6", 656.0);
//        map.put("rand128-3-7", 1296.0);
//        map.put("rand128-3-8", 1161.6);
        map.put("rand128-3-9", 621.8);
    }

    @Test
    void branchAndPrice() throws FileNotFoundException {
        Global.algo = "Branch_and_price";
        Global.data_dirname = "../data";
        Global.result_dirname = "../result_test";
        Global.timeLim = 600 * 1000;
        Global.seed = 3;
        Global.NewCOLS = 60;
        Global.RC_EPS = 1.0e-7;
        Global.OPT_EPS = 0.01 - Global.RC_EPS;

        File result_dir = new File(Global.result_dirname);
        if (!result_dir.isDirectory())
            result_dir.mkdir();
        File method_dir = new File(result_dir, Global.algo);
        if (!method_dir.isDirectory())
            method_dir.mkdir();

        Global.pp_convex = false;           // bug if pp_convex = true TODO: debug
//        Global.goal_cut = false;
        Global.allowCuts = false;
//        Global.root_cut = false;
        Global.MIP_cplex = false;
        Global.BranchOnNumOfBins = true;
        Global.DEBUG = false;

        String problemType = Global.problem2dvppgc;
        boolean teston = true;

        test2dvppgcRand128();
        for (String prefix : map.keySet()) {
            File file = InstanceReader.query(teston, prefix).get(0);
            Instance inst = InstanceReader.readAnInstance(file);
            inst.prepare(problemType);
            System.out.println("\n" + inst.instname + "  " + problemType + "  " + inst.N + "  "
                    + inst.W + "  " + inst.V + "  " + inst.u_min);

            double ub = Main.branchAndPrice(inst, method_dir);
            assertEquals(map.get(prefix), ub, Global.OPT_EPS);
        }
    }
}
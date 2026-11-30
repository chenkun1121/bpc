package vppvwgc2d.heuristic;

import vppvwgc2d.common.Instance;

import java.util.ArrayList;
import java.util.Collections;


//一个解，包括成本和箱子使用
public class Sol {
    public double cost;
    public ArrayList<Bin> bins;

    public Sol(Instance inst, ArrayList<Bin> bins) {
        // TODO Auto-generated constructor stub
        this.bins = new ArrayList<>();
        this.cost = 0;

        for (Bin bin : bins) {
            if (bin.nonEmpty()) {
                this.bins.add(new Bin(inst, bin));
                cost += inst.cost(bin.weight, bin.volume);
            }
        }
    }

    public void computeCost(Instance inst) {
        Collections.sort(bins);
        while (bins.get(bins.size() - 1).isEmpty())
            bins.remove(bins.size() - 1);
        cost = 0;
        for (Bin pack : bins) {
            cost += inst.cost(pack.weight, pack.volume);
        }
    }

    public ArrayList<Integer> getRandomSeq() {
        ArrayList<Integer> list = new ArrayList<>();
        for (Bin bin : bins) {
            list.addAll(bin.getRandomList());
        }
        return list;
    }

    //判断这个解是否是一个可行解，检查每个物品是否被正确打包
    public void check(Instance inst) {
        int[] occurrence = new int[inst.N];
        for (Bin bin : bins) {
            bin.check(inst);
            for (int i : bin.items) {
                occurrence[i] += 1;
            }
        }
        for (int i = 0; i < inst.N; ++i) {
            assert occurrence[i] == 1 : "item " + i + " is NOT correctly packed!";
        }
    }

//    @Override
//    public String toString() {
//        // TODO Auto-generated method stub
//        StringBuilder sb = new StringBuilder();
//        sb.append("# cost = ").append(cost).append("\r\n");
//        for (int i = 0; i < bins.size(); i++) {
//            Bin bin = bins.get(i);
//            sb.append(String.format("# Bin %2d: (%3d, %3d, %f)  ", (i + 1), bin.weight,
//                    bin.volume, bin.cost(inst))).append(bin.items).append("\r\n");
//        }
//        return sb.toString();
//    }
}

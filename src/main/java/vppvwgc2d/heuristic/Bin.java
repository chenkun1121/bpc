package vppvwgc2d.heuristic;

import vppvwgc2d.bp_common.Column;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;

import java.util.ArrayList;
import java.util.Collections;

//表示一个装箱，物品和重量
public class Bin implements Comparable<Bin> {
    transient int W;    //最大重量
    transient int V;  //最大体积
    public ArrayList<Integer> items;//存的是物品的标号，
    int weight;
    int volume;

    //相关评分
    transient double fw; // fitness
    transient double fv; //

    public Bin(Instance inst, Bin bin) {
        this.W = bin.W;
        this.V = bin.V;
        this.items = new ArrayList<>(bin.items);
        this.weight = bin.weight;
        this.volume = bin.volume;
        calFitness(inst);
    }

    //空箱构造
    public Bin(Instance inst, int W, int V) {
        // TODO Auto-generated constructor stub
        this.W = W;
        this.V = V;
        this.items = new ArrayList<>();
        calFitness(inst);
    }


    //把一个column放入一个bin中
    public Bin(Instance inst, Column col) {
        // TODO Auto-generated constructor stub
        this.W = inst.W;
        this.V = inst.V;
        this.items = new ArrayList<>(col.getItemList());
        this.weight = col.w;
        this.volume = col.v;
        calFitness(inst);
        if (Global.DEBUG && !feasible()) {
            System.err.println("Bin(inst, col): invalid column (" + weight + "  " + volume + ")");
        }
    }

    public double cost(Instance inst) {
        return inst.cost(weight, volume);
    }


    public boolean feasible() {
        return weight <= W && volume <= V;
    }

    public boolean isEmpty() {
        return items.size() < 1;
    }

    public boolean nonEmpty() {return items.size() > 0;}

    //判断这个箱子是否还能放入该物品
    public boolean canPack(int w, int v) {
        return weight + w <= W && volume + v <= V;
    }


    //物品转换为int数组
    public int[] getItemArray() {
        int[] arr = new int[items.size()];
        for (int i = 0; i < items.size(); ++i) {
            arr[i] = items.get(i);
        }
        return arr;
    }


    //随机打乱的列表
    public ArrayList<Integer> getRandomList() {
        ArrayList<Integer> list = new ArrayList<>(items);
        Collections.shuffle(list, Global.rnd);
        return list;
    }

    //第pos个物品被替换
    public void set(Instance inst, int pos, Integer item) {
        Integer e = items.get(pos);
        weight -= inst.w[e];
        volume -= inst.v[e];
        items.set(pos, item);
        weight += inst.w[item];
        volume += inst.v[item];
        calFitness(inst);
    }

    //添加一个物品
    public void add(Instance inst, Integer item) {
        items.add(item);
        weight += inst.w[item];
        volume += inst.v[item];
        calFitness(inst);
    }

    //删除一个物品
    public void del(Instance inst, int k) {
        Integer item = items.remove(k);
        weight -= inst.w[item];
        volume -= inst.v[item];
        calFitness(inst);
    }

    //是否考虑体积权重的fitness计算，评分
    public void calFitness(Instance inst) {
        if (inst.withVolumetricWeight) {
            //Fitness w
            if (weight <= inst.u_min || inst.u_min == inst.W) {
                fw = 1.0 * (inst.u_min - weight) / inst.u_min;
            } else {
                fw = 1.0 * (weight - inst.u_min) / (inst.W - inst.u_min);
            }

            //Fitness v
            if (volume <= inst.u_min || inst.u_min == inst.V) {
                fv = 1.0 * (inst.u_min - volume) / inst.u_min;
            } else {
                fv = 1.0 * (volume - inst.u_min) / (inst.V - inst.u_min);
            }
        } else { // without volumetric weight
            if (weight <= inst.u_min || inst.u_min == inst.W)
                fw = 1.0 * (inst.u_min - weight) / inst.u_min;
            else
                fw = 1.0 * (weight - inst.u_min) / (inst.W - inst.u_min);
            fv = 1.0 * (inst.V - volume) / inst.V;
        }
    }

//    public boolean pack(Integer item, int w, int v) {
//        if (canPack(w, v)) {
//            items.add(item);
//            weight += w;
//            volume += v;
//            return true;
//        }
//        return false;
//    }



    public void check(Instance inst) {
        int w = 0, v = 0;
        for (int i : items) {
            w += inst.w[i];
            v += inst.v[i];
        }
        assert w == weight && v == volume && feasible() : " Bin Invalid!";
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        return weight + "  " + volume + " " + items;
    }

    @Override
    public int compareTo(Bin o) {
        // TODO Auto-generated method stub
        if (Math.abs(fw - o.fw) > Global.RC_EPS)
            return fw - o.fw < 0 ? -1 : 1;
        if (Math.abs(fv - o.fv) > Global.RC_EPS)
            return fv - o.fv < 0 ? -1 : 1;
        if (items.size() != o.items.size())
            return items.size() - o.items.size();
        int s = items.size();
        for (int i = 0; i < s; i++) {
            int a = items.get(i);
            int b = o.items.get(i);
            if (a != b)
                return a - b;
        }
        return 0;
    }
}

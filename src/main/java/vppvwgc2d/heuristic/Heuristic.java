package vppvwgc2d.heuristic;

import vppvwgc2d.bp_common.Column;
import vppvwgc2d.bp_common.LPSol;
import vppvwgc2d.common.Global;
import vppvwgc2d.common.Instance;
import vppvwgc2d.common.Result;

import java.util.ArrayList;
import java.util.Collections;


//把物品分到尽量少，或尽量便宜的箱子里
public class Heuristic {
    Instance inst;
    Result res;
    int maxNonImproving;

    double timeOnDecoder;
    double timeOnRelocate;
    double timeOnExchange;
    double timeOnShuffleShake;
    double timeOnMutate;

    public Heuristic(Instance inst, Result res) {
        // TODO Auto-generated constructor stub
        this.inst = inst;
        this.res = res;
        this.maxNonImproving = (int) Math.sqrt(inst.N + 1);
    }

    //降序
    public ArrayList<Integer> sortByValueDecreasing(int[] d) {
        ArrayList<Integer> ind = Global.sort_Index(d);
        Collections.reverse(ind);
//        for (int i = 0; i < d.length; ++i) {
//            int item = ind.get(i);
//            System.out.println(item + "  " + d[item]);
//        }
        return ind;
    }


    //根据物品的重量或体积对物品进行排序，返回排序后的索引列表，降序
    public ArrayList<Integer> sort() {
        int[] value = new int[inst.N];
        for (int i = 0; i < value.length; ++i) {
            if (inst.withVolumetricWeight) {
                value[i] = Math.max(inst.w[i], inst.v[i]); // MaxOfWightAndVolume Decreasing
            } else {
                value[i] = inst.w[i];
//            value[i] = inst.w[i] + inst.v[i];  // SumOfWightAndVolume Decreasing
            }
        }
        return sortByValueDecreasing(value);
    }

    //执行一次装箱，生成初始解，从小到大装箱，返回装箱结果
    public Sol greedy() {
        ArrayList<Bin> bins = new ArrayList<>();
        ArrayList<Integer> ind = sort();
        for (Integer i : ind) {
            int w = inst.w[i], v = inst.v[i];
            //单独放一个箱子装这个物品的成本
            double minInsertionCost = inst.cost(w, v);
            int binId = -1;
            for (int j = 0; j < bins.size(); ++j) {
                Bin bin = bins.get(j);
                if (bin.canPack(w, v)) {
                    double insertionCost = inst.cost(bin.weight + w, bin.volume + v) - inst.cost(bin.weight,
                            bin.volume);
                    if (insertionCost < minInsertionCost) {
                        minInsertionCost = insertionCost;
                        binId = j;
                    }
                }
            }

            if (binId >= 0) {
                bins.get(binId).add(inst, i);
//                bins.get(binId).pack(i, w, v);
            } else {
                Bin bin = new Bin(inst, inst.W, inst.V);
//                bin.pack(i, w, v);
                bin.add(inst, i);
                bins.add(bin);
            }
        }
        return new Sol(inst, bins);
    }

    //按照c中物品的顺序进行贪心装箱，返回装箱后的物品顺序
    public ArrayList<Integer> greedy(ArrayList<Integer> c) {
        ArrayList<Bin> bins = new ArrayList<>();
        for (Integer i : c) {
            int w = inst.w[i], v = inst.v[i];
            double minInsertionCost = inst.cost(w, v);
            int binId = -1;
            for (int j = 0; j < bins.size(); ++j) {
                Bin bin = bins.get(j);
                if (bin.canPack(w, v)) {
                    double insertionCost = inst.cost(bin.weight + w, bin.volume + v) - inst.cost(bin.weight,
                            bin.volume);
                    if (insertionCost < minInsertionCost) {
                        minInsertionCost = insertionCost;
                        binId = j;
                    }
                }
            }

            //判断这个箱子是否存在
            if (binId >= 0) {
//                bins.get(binId).pack(i, w, v);
                bins.get(binId).add(inst, i);
            } else {
                Bin bin = new Bin(inst, inst.W, inst.V);
//                bin.pack(i, w, v);
                bin.add(inst, i);
                bins.add(bin);
            }
        }

        ArrayList<Integer> list = new ArrayList<>();
        for (Bin bin : bins) {
            list.addAll(bin.getRandomList());
        }
        return list;
    }

    //构造一个解的流程
    public Sol construct() {
        long start = System.currentTimeMillis();
        Sol sol = greedy(); // 生成初始解
        System.out.println("construct > " + sol.cost + "\t" + res.tillNow());
        sol = iteratedLocalSearch(sol);
        System.out.println("ILS       > " + sol.cost + "\t" + res.tillNow()
                + String.format("  %.2f  %.2f  %.2f  %.2f  %.2f", timeOnDecoder, timeOnRelocate, timeOnExchange
                , timeOnShuffleShake, timeOnMutate));

        res.time_ffd = 0.001*(System.currentTimeMillis() - start);
        if (Global.DEBUG) sol.check(inst);
        return sol;
    }


    //根据LP解构造一个整数解
    public Sol getIntegerSol(LPSol s) {
        ArrayList<Bin> bins = new ArrayList<>();
        for (int i = 0; i < s.clist.size(); i++) {
            if (s.vlist.get(i) + Global.RC_EPS > 1) {
                Column col = s.clist.get(i);
                Bin bin = new Bin(inst, col);
                bins.add(bin);
            }
        }
        Sol sol = new Sol(inst, bins);
        if (Global.DEBUG) sol.check(inst);
        return sol;
    }

    //
    public Sol solve(LPSol s) {
        long start = System.currentTimeMillis();

        ArrayList<Integer> seq = new ArrayList<>();
        int[] oc = new int[inst.N];
        for (int i = 0; i < s.clist.size(); i++) {
            if (s.vlist.get(i) > 0.5 + Global.RC_EPS) {
                Column col = s.clist.get(i);
                seq.addAll(col.getItemList());
                for (Integer e : col.items)
                    oc[e]++;
            }
        }
        ArrayList<Integer> list = new ArrayList<>();
        for (int i = 0; i < oc.length; ++i) {
            if (oc[i] == 0) {
                list.add(i);
            }
        }
        Collections.shuffle(list, Global.rnd);
        list = greedy(list);
        seq.addAll(list);
        Sol sol = shortestPath(seq);
        sol = iteratedLocalSearch(sol);
        if (Global.DEBUG) sol.check(inst);

        res.time_node_h +=0.001*( System.currentTimeMillis() - start);
        return sol;
    }


    //迭代求解
    public Sol iteratedLocalSearch(Sol A) {
        int nonImproving = 0;
        Sol best = new Sol(inst, A.bins);
        while (nonImproving < maxNonImproving) {
            Sol B = localSearch(A);
            if (B.cost < best.cost) {
                best = B;
                nonImproving = 0;
            } else {
                nonImproving++;
            }
            A = mutate(best);
        }
        return best;
    }

    public Sol localSearch(Sol s1) {
        boolean impr = true;
        double val = s1.cost;
        Sol s2 = shuffleShake(s1);
        while (impr) {
            impr = false;
            relocate(s2);
            while (s2.cost < val) {
                val = s2.cost;
                impr = true;
                s2 = shuffleShake(s2);
                relocate(s2);
            }

            s2 = shuffleShake(s2);
            exchange(s2);
            while (s2.cost < val) {
                val = s2.cost;
                impr = true;
                s2 = shuffleShake(s2);
                exchange(s2);
            }
        }
        return s2;
    }


    //随机扰动，生成一个新的解
    public Sol mutate(Sol a) {
        long start = System.currentTimeMillis();
        ArrayList<Bin> packs = new ArrayList<>(a.bins);
        ArrayList<Integer> s = new ArrayList<>();
        int n = (int) (a.bins.size() * 0.74) + Global.rnd.nextInt(Math.max(1, (int) (a.bins.size() * 0.24)));
//        int n = (int) (a.bins.size() * 0.6) + Global.rnd.nextInt((int) (a.bins.size() * 0.1) + 1);
        for (int h = 0; h < n; ) {
            for (int i = 0; i < packs.size(); i++) {
                Bin pack = packs.get(i);
                double p = Global.rnd.nextDouble();
                double u = (1 - 0.8 * pack.fw) * (1 - 0.4 * pack.fv);
//                 double u = (1 - 0.5 * pack.fw) * (1 - 0.5 * pack.fv);
                if (p < u) {
                    s.addAll(pack.getRandomList());
                    h++;
                    packs.remove(i);
                    i--;
                }
                if (h >= n)
                    break;
            }
        }

        ArrayList<Integer> list = new ArrayList<>();
        for (Bin pack : packs)
            list.addAll(pack.items);
        Collections.shuffle(list, Global.rnd);
        list = greedy(list); //
        s.addAll(list);
         Sol sol = shortestPath(s);//
        timeOnMutate += 0.001 * (System.currentTimeMillis() - start);
        return sol;
    }



    //随机扰动，生成一个新的解
    public Sol shuffleShake(Sol A) {
        long start = System.currentTimeMillis();
        ArrayList<Bin> bins = new ArrayList<>(A.bins);
        Collections.shuffle(bins, Global.rnd);
        ArrayList<Integer> seq = new ArrayList<>();
        for (Bin bin : bins) {
            seq.addAll(bin.getRandomList());
        }

        Sol B = shortestPath(seq);
        assert B.cost <= A.cost + Global.RC_EPS : A.cost + "  " + B.cost;
        timeOnShuffleShake += 0.001 * (System.currentTimeMillis() - start);
        return B;
    }


    //将A中的一个箱子的物品转到其他箱子
    public void relocate(Sol A) {
        long start = System.currentTimeMillis();
        Collections.sort(A.bins);
        for (int i = 0; i < A.bins.size() - 1; i++) {
            Bin a = A.bins.get(i);
            if (!inst.withVolumetricWeight && (a.fw == 0 || a.fv == 0)) continue;
            for (int j = A.bins.size() - 1; j > i; j--) {
                Bin b = A.bins.get(j);
                for (int k = 0; k < b.items.size(); k++) {
                    Integer item = b.items.get(k);
                    int w = inst.w[item];
                    int v = inst.v[item];
                    if (a.weight + w <= inst.W && a.volume + v <= inst.V) {
//                        if (inst.cost[a.weight + w] + inst.cost[b.weight - w] <
//                                inst.cost[a.weight] + inst.cost[b.weight]) {
                        if (inst.unitcost(a.weight + w, a.volume + v) <= inst.unitcost(a.weight,
                                a.volume)) {
                            a.add(inst, item);
                            b.del(inst, k);
                            k--;
                        }
                    }

                }
            }
        }

        A.computeCost(inst);
        timeOnRelocate += 0.001 * (System.currentTimeMillis() - start);
    }


    //箱子的物品进行交换，前一个箱子和后面所有的箱子，箱子里面的所有的物品判断是否相互交换
    public void exchange(Sol A) {
        long start = System.currentTimeMillis();
        Collections.sort(A.bins);
        for (int i1 = 0; i1 < A.bins.size() - 1; ++i1) {
            Bin a = A.bins.get(i1);
            if (!inst.withVolumetricWeight && a.fw <= 0) continue;
            for (int i2 = A.bins.size() - 1; i2 >= i1 + 1; --i2) {
                Bin b = A.bins.get(i2);
                for (int j1 = 0; j1 < a.items.size(); ++j1) {
                    Integer x = a.items.get(j1);
                    int w1 = inst.w[x];
                    int v1 = inst.v[x];
                    for (int j2 = 0; j2 < b.items.size(); ++j2) {
                        Integer y = b.items.get(j2);
                        int w2 = inst.w[y];
                        int v2 = inst.v[y];
                        int ww1 = a.weight - w1 + w2;
                        int vv1 = a.volume - v1 + v2;
                        int ww2 = b.weight + w1 - w2;
                        int vv2 = b.volume + v1 - v2;
                        if (ww1 <= inst.W && vv1 <= inst.V
                                && ww2 <= inst.W && vv2 <= inst.V) {
//                            if(inst.cost(ww1,vv1) + inst.cost(ww2,vv2) <inst.cost(a.weight,a.volume) + inst.cost(a.weight,b.volume)){
                            if (inst.unitcost(ww1, vv1) < inst.unitcost(a.weight, a.volume) || (inst.unitcost(ww1,
                                    vv1) == inst.unitcost(a.weight, a.volume) && (w1 < w2 || v1 < v2))) {
                                a.set(inst, j1, y);
                                b.set(inst, j2, x);
                                x = y;
                                w1 = w2;
                                v1 = v2;
                            }
                        }
                    }
                }
            }
        }
        A.computeCost(inst);
        timeOnExchange += 0.001 * (System.currentTimeMillis() - start);
    }


    //分割成多箱，最短路径算法，动态规划
    public Sol shortestPath(ArrayList<Integer> list) {//list存的是物品的索引，按照顺序装箱
        // 1. initial distance matrix
        long start = System.currentTimeMillis();
        int N = list.size();
        //startAt[i]表示以第i个物品结尾，能被装入的最早的物品的索引，也就是最左端点
        int[] startAt = new int[N];
        //d[i][j]表示从第i个物品开始，连续装入j+1个物品的成本，每一行的j数量并不是一样的，保证箱子的容量是满足的
        double[][] d = new double[N][];
        for (int i = 0; i < N; i++) {
            startAt[i] = i;
        }
        for (int i = 0; i < N; i++) {
            int weight = 0;
            int volume = 0;
            //存放每个箱子装入物品后的成本
            ArrayList<Double> dlist = new ArrayList<>();
            for (int j = i; j < N; j++) {
                Integer item = list.get(j);
                //能够被装入的物品j，不保证成本的最小
                if (weight + inst.w[item] <= inst.W && volume + inst.v[item] <= inst.V) {
                    weight += inst.w[item];
                    volume += inst.v[item];
//                    dlist.add(inst.cost[weight]);
                    dlist.add(inst.cost(weight, volume));
                    startAt[j] = Math.min(startAt[j], i);//更新最左端点，j可以被装入，计算当前的i和前面的i的最小值，保证最左端点是最小的
                } else {
                    break;
                }
            }
            //将dlist转化为二维数组d[i][j]，表示从第i个物品开始，连续装入j+1个物品的成本
            d[i] = new double[dlist.size()];
            for (int j = 0; j < dlist.size(); j++)
                d[i][j] = dlist.get(j);
        }

        // 2. partition
        //表示处理前面i个物品的最优解，dist[i]表示前i个物品的最优解的成本
        double[] dist = new double[N]; // the shortest distance to reach i
        Path[] paths = new Path[N];
        paths[0] = new Path(null, 0, 0);
        dist[0] = d[0][0];

        for (int j = 1; j < N; j++) {
            dist[j] = j >= d[0].length ? Integer.MAX_VALUE : d[0][j];
            int x = -1;
            //对于每一个j，找到最优的i，使得dist[i] + d[i+1][j-i-1]最小，也就是说每一个j都可以被分割成前i个物品的最优解和从i+1到j的物品的成本之和，找到最小的那个i
            for (int i = startAt[j] > 0 ? startAt[j] - 1 : 0; i < j; i++) {
                if (dist[i] + d[i + 1][j - i - 1] < dist[j]) {
                    dist[j] = dist[i] + d[i + 1][j - i - 1];
                    x = i;
                }
            }
            /**
             * 获取的x就是装箱策略，先装到x，然后再装x+1到j的物品
             * 对于每一个x也有自己最优的选择，一直回溯到0，形成一条路径
             * @param list 物品列表
             * @return 装箱结果
             */
            if (x >= 0) {
                paths[j] = new Path(paths[x], x + 1, j);
            } else {
                paths[j] = new Path(null, 0, j);
            }
        }
        timeOnDecoder += 0.001 * (System.currentTimeMillis() - start);
        Sol sol = new Sol(inst, paths[N - 1].getBins(list));
        return sol;
    }

    //路径类，动态规划记录，辅助类
    //一个path表示从from到to的物品被装入一个箱子，last表示前一个箱子装入的物品的路径
    class Path {
        Path last;
        int from;
        int to;

        public Path(Path last, int from, int to) {
            // TODO Auto-generated constructor stub
            this.last = last;
            this.from = from;
            this.to = to;
        }

        /**
         * 根据路径信息获取装箱结果
         * @param c 物品列表
         * @return 装箱结果
         */
        public ArrayList<Bin> getBins(ArrayList<Integer> c) {
            ArrayList<Bin> bins = new ArrayList<>();
            Path path = this;
            //向前回溯
            while (path != null) {
                Bin bin = new Bin(inst, inst.W, inst.V);
                for (int i = path.from; i <= path.to; i++) {
                    int item = c.get(i);
//                    bin.pack(item, inst.w[item], inst.v[item]);
                    bin.add(inst, item);
                }
                bins.add(bin);
                path = path.last;
            }
            return bins;
        }
    }
}

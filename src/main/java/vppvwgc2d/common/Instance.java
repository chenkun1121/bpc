package vppvwgc2d.common;

import java.util.*;


//描述一个实例
public class Instance {
    public String instname; //实例名
    public String setname;  //数据集名
    public int optBin;
    public double optCost;
    public boolean withVolumetricWeight; // 1 yes; 0 no 考虑体积成本

    public String cf_type;  //成本函数类型
    private double[] cost;  // 表示重量/体积对应的成本，cost[u]表示计费重量为u的成本，索引是重量
    private double[] unitcost;
    public int u_min;   // the maximum chargeable weight with minimum unit cost 单位最小成本的最大计费重量

    public int W;
    public int V;
    public int N; // number of items
    public int[] w; // w - weight
    public int[] v; // v - volume; u = max(w, v) - chargeable weight
    public int w_min;
    public int v_min;

    //表示物品的最小重量和最小体积


    public boolean[][] convex; // the cost function is convex on interval [a,b]，凸区间
    public double[] frontUnitcost; //表示当前位置到达后续位置的最小边际单位成本

    public BitSet[] mask;

    //构造函数，初始化实例
    public Instance(String instname, String setname, int optBin, double optCost, int W, int V, String cf_type,
                    int u_min, double[] c, int N, int[] w, int[] v) {
        this.instname = instname;
        this.setname = setname;
        this.optBin = optBin;
        this.optCost = optCost;
        this.W = W;
        this.V = V;

        this.cf_type = cf_type;
        this.u_min = u_min;

        this.cost = c;
        this.N = N;
        this.w = w;
        this.v = v;

        this.mask = new BitSet[N];
        for (int i = 0; i < N; ++i) {
            mask[i] = new BitSet(N);
            mask[i].set(i);
            if (i >= 1) {
                mask[i].or(mask[i - 1]);
            }
        }
    }

    //给u_min，w_min，v_min赋值，计算unitcost，convex，frontUnitcost
    public void prepare(String problemType) {

        Global.rnd = new Random(Global.seed);
        this.withVolumetricWeight = problemType.equals(Global.problem2dvppvwgc);

        double umin = Integer.MAX_VALUE;
        this.u_min = -1;
        this.unitcost = new double[cost.length];
        for (int u = 1; u < cost.length; ++u) {
            unitcost[u] = cost[u] / u;
            double ucost = unitcost(u);
            if (ucost <= umin + Global.RC_EPS) { // compute the maximum u with minimum unit cost
                umin = ucost;
                this.u_min = u;
            }
        }

        this.w_min = w[0];
        this.v_min = v[0];
        for (int i = 1; i < N; ++i) {
            w_min = Math.min(w_min, w[i]);
            v_min = Math.min(v_min, v[i]);
        }
//        System.out.println("u_min=" + u_min + "  " + umin);

        //判断cost函数是否是凸函数，计算convex[a][b]，表示cost在区间[a,b]上是凸的
        setConvex();
        // 计算前向边际成本，最小的边际成本
        calculateFrontUnitcost();
    }

    private void calculateFrontUnitcost(){
        int U = unitcost.length;
        this.frontUnitcost = new double[U];
        for(int u = 1; u + 1 < U; ++u){
            frontUnitcost[u] = Integer.MAX_VALUE;
            for(int x = u +1; x < U; ++x){
                double unit = 1.0 * (cost[x] - cost[u]) / (x-u);//边际成本
                if(unit < frontUnitcost[u]){
                    frontUnitcost[u] = unit;
                }
            }
        }
    }

    /**
     * compute whether the cost function is ``discrete convex`` on interval [a, b]
     * 离散凸函数，二阶差分，多阶差分
     */
    private void setConvex() {
        int U = Math.max(W, V);
        convex = new boolean[U + 1][U + 1];

        for (int a = 0; a <= U; ++a)
            convex[a][a] = true;
        for (int a = 0; a < U; ++a)
            convex[a][a + 1] = true;
        for (int a = 0; a + 2 <= U; ++a) {
            int b = a + 2;
            convex[a][b] = (cost[a + 1] + cost[a + 1] <= Global.RC_EPS + cost[a] + cost[b]);
        }
        for (int d = 3; d < U; ++d) {
            for (int a = 0; a < U && a + d <= U; ++a) {
                int b = a + d;
                convex[a][b] = convex(a, b - 1) && convex(a + 1, b);
            }
        }

//        System.out.println("cost = " + Arrays.toString(cost));
//        for (int i = 0; i <= U; ++i) {
//            System.out.println("convex[" + i + "] = " + Arrays.toString(convex[i]));
//        }
    }

    public boolean convex(int a) {

        return convex(a, Math.max(W, V));
    }

    public boolean convex(int a, int b) {
        assert a < b : String.format("must be a < b, but have a = %d and b = %d ", a, b);
        return convex[a][b];
    }

    public String problemId() {
        return withVolumetricWeight ? "2dvppgcvw" : "2dvppgc";
    }

    public double unitcost(int u) {
        assert 0 < u && u < cost.length : "invalid u = " + u;
        return cost[u] / u;
    }


    public double unitcost(int w, int v) {
        if (!withVolumetricWeight || w >= v) {
            return unitcost[w];
        } else { // case: problemType == Global.problem2dvppvwgc && w < v
            return unitcost[v];
        }
    }

    public double cost(int w) {
        assert w <= W : "Invalid input " + w;
        return cost[w];
    }

    public double cost(int w, int v) {
        if (!withVolumetricWeight || w >= v) {
            assert w <= W : "Invalid input " + w;
            return cost[w];
        } else { // case: problemType == Global.problem2dvppvwgc && w < v
            return cost[v];
        }
    }

    public boolean overlap(int[] a, int[] b) {
        Arrays.sort(a);
        Arrays.sort(b);
        boolean hasSameItem = false;
        for (int i = 0, j = 0; i < a.length && j < b.length && !hasSameItem; ) {
            if (a[i] == b[j]) hasSameItem = true;
            else if (a[i] > b[j]) ++j;
            else if (a[i] < b[j]) ++i;
        }
        return hasSameItem;
    }

    public double accumulate(int[] agg, double[] value) {
        if (agg.length == 1) return value[agg[0]];
        else {
            double sum = 0;
            for (int item : agg) {
                sum += value[item];
            }
            return sum;
        }
    }

    public int weight(int[] agg) {
        if (agg.length == 1) return w[agg[0]];
        else {
            int weight = 0;
            for (int item : agg) {
                weight += w[item];
            }
            return weight;
        }
    }

    public int volume(int[] agg) {
        if (agg.length == 1) return v[agg[0]];
        else {
            int volume = 0;
            for (int item : agg) {
                volume += v[item];
            }
            return volume;
        }
    }

    public int weight(Collection<Integer> list) {
        int weight = 0;
        for (int i : list) {
            weight += w[i];
        }
        return weight;
    }

    public int volume(Collection<Integer> list) {
        int volume = 0;
        for (int i : list) {
            volume += v[i];
        }
        return volume;
    }

    //标记物品索引是否存在
    public BitSet bitSet(int[] items) {
        BitSet b = new BitSet();
        for (int i : items) {
            b.set(i);
        }
        return b;
    }

    public boolean hasKnownOptimalSolution() {
        return !withVolumetricWeight && optCost > 0;
    }

//    public ArrayList<Integer> getWeghtLimits(int S) {
//        // get the best S weights whose unitprice is least
//        ArrayList<Pos> pList = new ArrayList<Pos>();
//        for (int i = 0; i < ucost.length; i++)
//            pList.add(new Pos(i, ucost[i]));
//        Collections.sort(pList);
//
//        ArrayList<Integer> WLs = new ArrayList<Integer>();
//        for (int i = 0; i < S; i++) {
//            Pos p = pList.remove(0);
//            WLs.add(new Integer(p.pos));
//        }
//        return WLs;
//    }
	
	/*public void BuildMask() {
		m_mask = new long[N + 1];
		long x = 1;
		for(int i = 0; i <= N; i++) {
			m_mask[i] = x;
			if( i== 63){
				x =1;
			}else{
				x <<= 1;
			}
		}
	}*/

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        String s = "instname: " + instname + "\r\n";
        s += "setname: " + setname + "\r\n";
        s += "optBin: " + optBin + "\r\n";
        s += "optCost: " + optCost + "\r\n";
        s += "cf_type: " + cf_type + "\r\n";
        s += "nItems: " + N + "\r\n";
        return s;
    }

    public String toKeyString() {
        String s = "instname: " + instname + "\r\n";
        s += "setname: " + setname + "\r\n";
        s += "nItems: " + N + "\r\n";
        return s;
    }
}
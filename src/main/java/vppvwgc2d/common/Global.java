package vppvwgc2d.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Random;

public class Global {
    //全局变量
    public static String data_dirname = "./data";//数据文件所在目录
    public static String result_dirname = "./result";//结果文件所在目录
    public static String result_csv = "./result.csv"; // 结束汇总csv文件路径
    public static double timeLim = 3600; // 时间限制
    public static int seed = 3; // 随机数种子
    public static Random rnd = new Random(seed);
    public static double RC_EPS = 1.0e-7; // Tolerance; CPLEX default tolerance
    public static double OPT_EPS = 1 - 1.0e-5;

    public static Gson gson = new GsonBuilder().create();

    // problem type
    public static String problem2dvppgc = "2DVPPGC";
    public static String problem2dvppvwgc = "2DVPPVWGC";

    // basic
    public static String algo = "BranchPrice"; //算法名称
    public static boolean DEBUG = true;
    public static int debugAtNode = -1; //指定在某个节点debug

    // Parameters in Branch and Price
    public static int NewCOLS = 32; //每次生成或加入的新列数
    public static int Ncols = 1280; //列的总数上限
    public static boolean BranchOnNumOfBins = false; //是否按"箱子数/箱体数"进行分支
    public static boolean allowCuts = false; //是否允许使用切割平面
    
    public static boolean MIP_cplex = false; // 是否使用cplex
    public static boolean dom_dp = false; //是否启用某种动态规划
    public static boolean pp_convex = false; //是否启用凸性约束
    public static boolean pp_bidir = false; // 是否使用双向动态规划
    public static boolean pp_short = false; // 是否使用短路优化

    /**
     * Convert an object to JSON string.
     * @param o the object to convert
     * @return the JSON string
     */
    public static String toJson(Object o) {
        return gson.toJson(o);
    }



    //向下取整，如果d与最近的整数的差小于RC_EPS，则将d设为最近的整数
    public static int floor(double d) {
        if (Math.abs(d - Math.round(d)) < RC_EPS) {
            d = Math.round(d);
        }
        return (int) Math.floor(d);
    }

     //向上取整
    public static int ceil(double d) {
        /**
         * to use this method, you must expect d is a double value. warning that
         * Conf.ceil(n/t), where n and t are both Integer variable. You should
         * use Conf.ceil(1.0 * n / t);
         */
        if (Math.abs(d - Math.round(d)) < RC_EPS) {
            d = Math.round(d);
        }
        return (int) Math.ceil(d);
    }

    //返回整数值，但是类型是浮点数
    public static double refine(double d) {
        if (Math.abs(d - Math.round(d)) < RC_EPS) {
            d = Math.round(d);
        }
        return d;
    }

    public static String percentageToString(double a) {
        return String.format("%f%%", 100 * a);
    }

    public static String curTime() {
        return new Date().toString();
    }

    public static long getRemainTime(long timeLimit, long start) {
        return Math.max(0, start + timeLimit - System.currentTimeMillis());
    }

    public static int toInteger(double d) {
        int i = (int) Math.round(d);
        if (Math.abs(d - i) <= Global.RC_EPS) {
            return i;
        } else {
            System.out.println("Not an Integer!");
            return (int) d;
        }
    }

    public static int[] toIntegers(double[] D) {
        int[] A = new int[D.length];
        for (int i = 0; i < D.length; i++) {
            A[i] = (int) Math.round(D[i]);
            if (Math.abs(A[i] - D[i]) > Global.RC_EPS) {
                System.out.println("Not an Integer!");
            }
        }
        return A;
    }

    public static boolean alert(boolean b, String statement) {
        if (b == false) {
            System.err.println(statement + ": False");
        }
        return b;
    }


    //判断是否是整数值
    public static boolean isInteger(double d) {
        /**
         * to check whether the float number if equal to an integer
         */
        if (Math.abs(d - Math.round(d)) <= Global.RC_EPS) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean areIntegers(double[] d) {
        /**
         * to check whether the float number if equal to an integer
         */
        for (int i = 0; i < d.length; i++) {
            if (Math.abs(d[i] - Math.round(d[i])) > Global.RC_EPS)
                return false;
        }
        return true;
    }

    public static double[] toDoubleArray(int[] value) {
        double[] d = new double[value.length];
        for (int i = 0; i < value.length; i++)
            d[i] = value[i];
        return d;
    }

    public static ArrayList<Integer> sort_Index(ArrayList<Integer> ind, double[] d) {
        ArrayList<Element> p = new ArrayList<Element>();
        for (int i = 0; i < ind.size(); i++) {
            int s = ind.get(i);
            p.add(new Element(s, d[s]));
        }
        Collections.sort(p);
        ArrayList<Integer> sortedIndex = new ArrayList<Integer>();
        for (int i = 0; i < p.size(); i++) {
            sortedIndex.add(p.get(i).ind);
        }
        return sortedIndex;
    }

    public static ArrayList<Integer> sort_Index_negative(double[] d) {
        ArrayList<Element> p = new ArrayList<Element>();
        for (int i = 0; i < d.length; i++) {
            if (d[i] + RC_EPS < 0) {
                p.add(new Element(i, d[i]));
            }
        }
        Collections.sort(p);
        ArrayList<Integer> sortedIndex = new ArrayList<Integer>();
        for (int i = 0; i < p.size(); i++) {
            sortedIndex.add(p.get(i).ind);
        }
        return sortedIndex;
    }

    //排序

    public static int[] sortIndex(double[] d) {
        int N = d.length;
        int[] sortedIndex = new int[N];
        ArrayList<Element> p = new ArrayList<>(N);
        for (int i = 0; i < N; i++)
            p.add(new Element(i, d[i]));
        //按照value升序排序
        Collections.sort(p);
        for (int i = 0; i < N; ++i) {
            sortedIndex[i] = p.get(i).ind;
        }
        return sortedIndex;
    }

    //按照value升序排序
    public static ArrayList<Integer> sort_Index(double[] d) {
        ArrayList<Element> p = new ArrayList<Element>();
        for (int i = 0; i < d.length; i++)
            p.add(new Element(i, d[i]));
        Collections.sort(p);
        ArrayList<Integer> sortedIndex = new ArrayList<Integer>();
        for (int i = 0; i < p.size(); i++) {
            sortedIndex.add(p.get(i).ind);
        }
        return sortedIndex;
    }


    public static double FindMin(double[] u) {
        double min = Double.MAX_VALUE;
        for (int i = 0; i < u.length; i++) {
            if (min > u[i])
                min = u[i];
        }
        return min;
    }


    //对数组进行排序，升序排序
    public static ArrayList<Integer> sort_Index(int[] d) {
        ArrayList<Element> p = new ArrayList<Element>();
        for (int i = 0; i < d.length; i++)
            p.add(new Element(i, d[i]));
        Collections.sort(p);
        ArrayList<Integer> sortedIndex = new ArrayList<Integer>();
        for (int i = 0; i < p.size(); i++) {
            sortedIndex.add(p.get(i).ind);
        }
        return sortedIndex;
    }

//    public static int[] sort_Index(int[] d) {
//        ArrayList<Element> p = new ArrayList<Element>();
//        for (int i = 0; i < d.length; i++)
//            p.add(new Element(i, d[i]));
//        Collections.sort(p);
//        int[] sortedIndex = new int[d.length];
//        for (int i = 0; i < p.size(); i++) {
//            sortedIndex[i] = p.get(i).ind;
//        }
//        return sortedIndex;
//    }



    // 元素类
    static class Element implements Comparable<Element> {
        int ind;
        double value;

        public Element(int ind, double value) {
            // TODO Auto-generated constructor stub
            this.ind = ind;
            this.value = value;
        }

        @Override
        public int compareTo(Element e) {
            // TODO Auto-generated method stub
            if (this.value < e.value)
                return -1;
            else if (this.value > e.value)
                return 1;
            else
                return 0;
        }

        @Override
        public String toString() {
            // TODO Auto-generated method stub
            return "(" + ind + "," + value + ")";
        }
    }

    public <T extends Comparable<? super T>> void add(ArrayList<T> oList, T o) {
        for (int i = 0; i < oList.size(); i++)
            if (oList.get(i).equals(o)) {
                oList.remove(i);
                i--;
            }

        int L = 0;
        int H = oList.size();
        while (L < H) {
            // T l = oList.get(L);
            // if (o.compareTo(l) < 0) {
            // break;
            // }
            // T h = oList.get(H - 1);
            // if (o.compareTo(h) > 0) {
            // L = H;
            // break;
            // }
            int M = (L + H) / 2;
            T m = oList.get(M);
            int c = o.compareTo(m);
            if (c < 0) {
                H = M;
            } else if (c > 0) {
                L = M + 1;
            } else {
                L = M;
                break;
            }
        }
        oList.add(L, o);
    }

}

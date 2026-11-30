package vppvwgc2d.common;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import vppvwgc2d.bp_common.Column;


public class InstanceReader {

    //从数据源处返回有效的文件，前缀名过滤
    public static ArrayList<File> query(boolean teston, String prefix) {
        ArrayList<File> validList = new ArrayList<>();
        File data_dir = new File(Global.data_dirname);
        ArrayList<File> folderlist = new ArrayList<>();
        folderlist.add(data_dir);
        while (folderlist.size() > 0) {
            File folder = folderlist.remove(0);
            if (folder.exists()) {
                if (folder.isDirectory()) {
                    String[] filenames = folder.list();
                    assert filenames != null;
                    for (String fn : filenames) {
                        File file = new File(folder, fn);
                        folderlist.add(file);
                    }
                } else {
                    if (teston && !folder.getName().startsWith(prefix))
                        continue;
                    validList.add(folder);
                }
            }
        }
        return validList;
    }


    //读取一个实例文件，返回一个Instance对象
    public static Instance readAnInstance(File file) throws FileNotFoundException {
        Scanner cin = new Scanner(file);
        cin.next();
        String name = cin.next();
        cin.next();
        String set = cin.next();
        cin.next();
        int optBin = cin.nextInt();
        cin.next();
        double optCost = cin.nextDouble();

        cin.next();
        cin.next();
        int W = cin.nextInt();
        cin.next();
        int V = cin.nextInt();
//        int L = Math.max(W, V);

        cin.next();
        cin.next();
        String type = cin.next();
        cin.next();
        int min_u_at = cin.nextInt();
        int n = cin.nextInt() + 1;
        double[] c = new double[n];
//        double[] cc = new double[N];
        for (int i = 0; i < n; i++) {
            cin.next();
            c[i] = cin.nextDouble();
//            c[i] = (int) (cc[i] * 10);
//			if (i < N/2) {
//				c[i] = 1;
//			}else {
//				c[i] = 2;
//			}

        }

        String str = cin.next();
//        System.out.println(str + "\t" + file.getName());
        int I = cin.nextInt();
//        int m = I / 2 + 1;
        int[] w = new int[I];
        int[] v = new int[I];
        for (int i = 0; i < I; i++) {
            cin.next();
            w[i] = cin.nextInt();
            v[i] = cin.nextInt();
        }
        cin.close();
        return new Instance(name, set, optBin, optCost, W, V, type, min_u_at, c, I, w, v);
    }


    //读取01列文件，返回一个Column对象列表
    public static ArrayList<Column> read01Cols(File file,
                                               Instance inst) throws FileNotFoundException {
        ArrayList<Column> clist = new ArrayList<Column>();
        Scanner cin = new Scanner(file);
        int n = cin.nextInt();
        cin.nextLine();
        for (int i = 0; i < n; i++) {
            String line = cin.nextLine();
            line = line.replaceAll(",|\\[|\\]", " "); // replace ',' '[' ']' by space
            String[] words = line.split("\\s+");
            int m = Integer.parseInt(words[0]);
            int[] a = new int[m];
            for (int h = 0; h < m; h++) {
                a[h] = Integer.parseInt(words[1 + h]);
            }
            Column col = new Column(inst, a);
            clist.add(col);
        }
        cin.close();
        return clist;

    }

}

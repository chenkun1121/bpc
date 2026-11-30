package vppvwgc2d.bp_common;

import java.util.ArrayList;
import java.util.Collections;

import vppvwgc2d.common.Instance;

public class AggItem {
    public int s;
    public ArrayList<Integer> list;
    public int weight;
    public int volume;

    public AggItem() {
        // TODO Auto-generated constructor stub
        list = new ArrayList<>();
        weight = volume = 0;
    }

    public AggItem(AggItem q) {
        this.s = q.s;
        this.list = new ArrayList<>(q.list);
        this.weight = q.weight;
        this.volume = q.volume;
    }

    public void merge(Instance inst, AggItem q) {
        for (Integer e : q.list) {
            if (!list.contains(e)) {
                list.add(e);
                weight += inst.w[e];
                volume += inst.v[e];
            }
        }
    }

    public void add(Instance inst, Integer a) {
        if (!list.contains(a)) {
            list.add(a);
            weight += inst.w[a];
            volume += inst.v[a];
        }

        Collections.sort(list);
        s = list.get(0);
    }

    public void add(Instance inst, Integer a, Integer b) {
        if (!list.contains(a)) {
            list.add(a);
            weight += inst.w[a];
            volume += inst.v[a];
        }
        if (!list.contains(b)) {
            list.add(b);
            weight += inst.w[b];
            volume += inst.v[b];
        }

        Collections.sort(list);
        s = list.get(0);
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        // return list.toString() + " " + weight + " " + volume;
        return list.toString();
    }
}

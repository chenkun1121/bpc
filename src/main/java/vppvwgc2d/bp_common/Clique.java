package vppvwgc2d.bp_common;

import java.util.ArrayList;

public class Clique {
	public ArrayList<Integer> list;

	public Clique() {
		// TODO Auto-generated constructor stub
		list = new ArrayList<>();
	}

	public Clique(Clique q) {
		this.list = new ArrayList<>(q.list);
	}

	public int count(ArrayList<Integer> l1) {
		int cnt = 0;
		for (Integer g : l1) {
			if (list.contains(g))
				cnt++;
		}
		return cnt;
	}

	public boolean add(int[][] c, Integer a, Integer b) {
		if (list.size() < 1) {
			list.add(a);
			list.add(b);
			return true;
		} else if (list.contains(a)) {
			if (list.contains(b)) {
				return true;
			} else {
				boolean f = true;
				for (Integer e : list) {
					if (c[e][b] == 0) {
						f = false;
						break;
					}
				}
				if (f) {
					list.add(b);
					return true;
				} else {
					return false;
				}
			}
		} else if (list.contains(b)) {
			boolean f = true;
			for (Integer e : list) {
				if (c[e][a] == 0) {
					f = false;
					break;
				}
			}
			if (f) {
				list.add(a);
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return list.toString();
	}
}

package vppvwgc2d.common;


public class Pair<T> {
    public T a;
    public T b;

    public double value;

    public Pair(T i, T k) {
        // TODO Auto-generated constructor stub
        this.a = i;
        this.b = k;
    }

    public boolean equals(Pair<T> obj) {
        // TODO Auto-generated method stub
//		Pair<T> obj = (Pair<T>) o;
        return this.a == obj.a && this.b == obj.b;
    }

    public String toAnbString() {
        return a + "+" + b;
    }

    public String toAobString() {
        return a + "|" + b;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        return "(" + a + "," + b + ")";
    }
}


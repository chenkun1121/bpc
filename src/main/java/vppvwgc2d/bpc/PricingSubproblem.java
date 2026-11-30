package vppvwgc2d.bpc;

import vppvwgc2d.common.Instance;

import java.util.ArrayList;

public class PricingSubproblem {
    Instance inst;
    ArrayList<SubsetRowCut> cutPool;
    LP lp;
    double[] dual;
}

package com.nuist.dungeon;

public enum Grade {
    E('E', 6, 9, 1, 2, 3, 6),
    D('D', 8, 13, 2, 3, 5, 9),
    C('C', 12, 18, 3, 4, 7, 12),
    B('B', 16, 24, 4, 5, 10, 16),
    A('A', 22, 32, 5, 7, 14, 22),
    S('S', 30, 50, 7, 10, 20, 35);

    final char symbol;
    final int hpMin, hpMax;
    final int atkMin, atkMax;
    final int expMin, expMax;

    Grade(char symbol, int hpMin, int hpMax, int atkMin, int atkMax, int expMin, int expMax) {
        this.symbol = symbol;
        this.hpMin = hpMin;
        this.hpMax = hpMax;
        this.atkMin = atkMin;
        this.atkMax = atkMax;
        this.expMin = expMin;
        this.expMax = expMax;
    }

}

package com.example.reticmod;

import java.util.function.IntUnaryOperator;

/** Morph + pattern genetics for the reticulated python. */
public final class ReticGenetics {
    // color ids: 0 normal, 1 tiger, 2 albino, 3 golden child, 4 super tiger, 5 platinum,
    //            6 anthrax, 7 sunfire, 8 motley, 9 lavender albino, 10 jaguar
    public static final String[] COLOR_NAMES = {"Normal", "Tiger", "Albino", "Golden Child", "Super Tiger", "Platinum",
            "Anthrax", "Sunfire", "Motley", "Lavender Albino", "Jaguar"};
    public static final String[] COLOR_FILES = {"normal", "tiger", "albino", "golden_child", "super_tiger", "platinum",
            "anthrax", "sunfire", "motley", "lavender_albino", "jaguar"};
    // pattern ids: 0 normal, 1 pied, 2 kalatoa (the dark, ringed-spot locality)
    public static final String[] PATTERN_NAMES = {"", "Pied ", "Kalatoa "};
    public static final String[] PATTERN_FILES = {"normal", "pied", "kalatoa"};
    public static final int MAX_COLOR = COLOR_NAMES.length - 1;
    public static final int MAX_PATTERN = PATTERN_FILES.length - 1;

    private ReticGenetics() {}

    public static int clampColor(int c) {
        return Math.max(0, Math.min(MAX_COLOR, c));
    }

    public static int clampPattern(int p) {
        return Math.max(0, Math.min(MAX_PATTERN, p));
    }

    /** Special pairings (order does not matter). Returns -1 if the pair has none. */
    private static int combo(int a, int b) {
        if (is(a, b, 1, 1)) return 4;      // tiger x tiger -> super tiger
        if (is(a, b, 3, 1)) return 7;      // golden child x tiger -> sunfire
        if (is(a, b, 2, 5)) return 9;      // albino x platinum -> lavender albino
        if (is(a, b, 1, 6)) return 10;     // tiger x anthrax -> jaguar
        if (is(a, b, 0, 8)) return 8;      // normal x motley -> motley
        return -1;
    }

    private static boolean is(int a, int b, int x, int y) {
        return (a == x && b == y) || (a == y && b == x);
    }

    /** rng.applyAsInt(n) must return a random int in [0, n). */
    public static int mixColor(int a, int b, IntUnaryOperator rng) {
        a = clampColor(a);
        b = clampColor(b);
        int roll = rng.applyAsInt(100);
        if (roll < 5) {
            return rng.applyAsInt(MAX_COLOR + 1);          // rare random mutation
        }
        int special = combo(a, b);
        if (special >= 0 && roll < 35) {
            return special;
        }
        if (a == b && roll < 90) {
            return a;
        }
        return rng.applyAsInt(2) == 0 ? a : b;
    }

    public static int mixPattern(int a, int b, IntUnaryOperator rng) {
        a = clampPattern(a);
        b = clampPattern(b);
        if (a == b) {
            return a;
        }
        int roll = rng.applyAsInt(100);
        if (roll < 3) {
            return rng.applyAsInt(MAX_PATTERN + 1);
        }
        return rng.applyAsInt(2) == 0 ? a : b;
    }

    /** Weighted morph for wild spawns. */
    public static int wildColor(IntUnaryOperator rng) {
        int r = rng.applyAsInt(100);
        if (r < 66) return 0;
        if (r < 75) return 1;
        if (r < 80) return 3;
        if (r < 84) return 6;
        if (r < 87) return 8;
        if (r < 89) return 10;
        if (r < 91) return 2;
        if (r < 93) return 7;
        if (r < 95) return 5;
        if (r < 97) return 9;
        return 4;
    }

    public static int wildPattern(IntUnaryOperator rng) {
        int r = rng.applyAsInt(100);
        if (r < 4) return 2;   // kalatoa
        if (r < 8) return 1;   // pied
        return 0;
    }

    public static String speciesName(int color, int pattern) {
        return COLOR_NAMES[clampColor(color)] + " " + PATTERN_NAMES[clampPattern(pattern)] + "Reticulated Python";
    }
}

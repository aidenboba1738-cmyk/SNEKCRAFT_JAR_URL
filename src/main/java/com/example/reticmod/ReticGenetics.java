package com.example.reticmod;

import java.util.function.IntUnaryOperator;

/** Morph + pattern genetics for the reticulated python. */
public final class ReticGenetics {
    // color ids: 0 normal, 1 tiger, 2 albino, 3 golden child, 4 super tiger, 5 platinum,
    //            6 anthrax, 7 sunfire, 8 motley, 9 lavender albino, 10 jaguar,
    //            11 blond, 12 phantom, 13 mosaic, 14 ghost, 15 highway, 16 golden dream, 17 candy, 18 mocha,
    //            19 caramel albino, 20 tiger albino, 21 copper, 22 pewter, 23 citrus, 24 nuclear tiger,
    //            25 super motley, 26 genetic stripe, 27 lemon blast, 28 midnight, 29 cinnamon
    public static final String[] COLOR_NAMES = {"Normal", "Tiger", "Albino", "Golden Child", "Super Tiger", "Platinum",
            "Anthrax", "Sunfire", "Motley", "Lavender Albino", "Jaguar",
            "Blond", "Phantom", "Mosaic", "Ghost", "Highway", "Golden Dream", "Candy", "Mocha",
            "Caramel Albino", "Tiger Albino", "Copper", "Pewter", "Citrus", "Nuclear Tiger",
            "Super Motley", "Genetic Stripe", "Lemon Blast", "Midnight", "Cinnamon"};
    public static final String[] COLOR_FILES = {"normal", "tiger", "albino", "golden_child", "super_tiger", "platinum",
            "anthrax", "sunfire", "motley", "lavender_albino", "jaguar",
            "blond", "phantom", "mosaic", "ghost", "highway", "golden_dream", "candy", "mocha",
            "caramel_albino", "tiger_albino", "copper", "pewter", "citrus", "nuclear_tiger",
            "super_motley", "genetic_stripe", "lemon_blast", "midnight", "cinnamon"};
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
        if (is(a, b, 0, 3)) return 11;     // normal x golden child -> blond
        if (is(a, b, 5, 6)) return 12;     // platinum x anthrax -> phantom
        if (is(a, b, 8, 1)) return 13;     // motley x tiger -> mosaic
        if (is(a, b, 5, 5)) return 14;     // platinum x platinum -> ghost
        if (is(a, b, 1, 10)) return 15;    // tiger x jaguar -> highway
        if (is(a, b, 3, 2)) return 16;     // golden child x albino -> golden dream
        if (is(a, b, 2, 7)) return 17;     // albino x sunfire -> candy
        if (is(a, b, 6, 0)) return 18;     // anthrax x normal -> mocha
        if (is(a, b, 2, 0)) return 19;     // albino x normal -> caramel albino
        if (is(a, b, 2, 1)) return 20;     // albino x tiger -> tiger albino
        if (is(a, b, 7, 0)) return 21;     // sunfire x normal -> copper
        if (is(a, b, 5, 0)) return 22;     // platinum x normal -> pewter
        if (is(a, b, 11, 5)) return 23;    // blond x platinum -> citrus
        if (is(a, b, 4, 7)) return 24;     // super tiger x sunfire -> nuclear tiger
        if (is(a, b, 8, 8)) return 25;     // motley x motley -> super motley
        if (is(a, b, 15, 0)) return 26;    // highway x normal -> genetic stripe
        if (is(a, b, 11, 2)) return 27;    // blond x albino -> lemon blast
        if (is(a, b, 6, 12)) return 28;    // anthrax x phantom -> midnight
        if (is(a, b, 18, 7)) return 29;    // mocha x sunfire -> cinnamon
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

    // wild spawn weights, indexed by color id (sums to 100)
    private static final int[] WILD_WEIGHTS = {
            51, 8, 2, 4, 1, 2, 3, 2, 2, 1,     // normal, tiger, albino, golden child, super tiger, platinum, anthrax, sunfire, motley, lavender
            2, 2, 1, 2, 1, 1, 1, 1, 2, 1,      // jaguar, blond, phantom, mosaic, ghost, highway, golden dream, candy, mocha, caramel
            1, 1, 1, 1, 1, 1, 1, 1, 1, 1};     // tiger albino, copper, pewter, citrus, nuclear tiger, super motley, genetic stripe, lemon blast, midnight, cinnamon

    /** Weighted morph for wild spawns. */
    public static int wildColor(IntUnaryOperator rng) {
        int total = 0;
        for (int w : WILD_WEIGHTS) {
            total += w;
        }
        int r = rng.applyAsInt(total);
        for (int i = 0; i < WILD_WEIGHTS.length; i++) {
            r -= WILD_WEIGHTS[i];
            if (r < 0) {
                return i;
            }
        }
        return 0;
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

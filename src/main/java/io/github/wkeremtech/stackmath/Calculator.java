package io.github.wkeremtech.stackmath;

import java.util.Locale;

/** Reads one line from left to right, the usual way: brackets, powers, times and divide, plus and minus. */
public final class Calculator {
    /** {@code key} names the message, {@code detail} the part that was not understood. */
    public static final class Problem extends RuntimeException {
        public final String key;
        public final String detail;

        Problem(String key, String detail) {
            super(key + " " + detail);
            this.key = key;
            this.detail = detail;
        }
    }

    public static final int STACK = 64;
    public static final int BOX = 27 * STACK;
    public static final int CHEST = 54 * STACK;
    private static final int DEEPEST = 100;

    private final String text;
    private final double last;
    private int at;
    private int depth;

    private Calculator(String text, double last) {
        this.text = text;
        this.last = last;
    }

    public static double solve(String text, double last) {
        Calculator calculator = new Calculator(text.toLowerCase(Locale.ROOT).replace('×', '*').replace('÷', '/').replace(',', '.'), last);
        double value = calculator.sum();
        if (calculator.peek() != 0) throw new Problem("bad", calculator.text.substring(calculator.at));
        if (!Double.isFinite(value) || Math.abs(value) > 1e15) throw new Problem("big", "");
        return value;
    }

    /** Without a tail of zeros or of rounding errors. */
    public static String show(double value) {
        double rounded = Math.round(value * 10000) / 10000.0;
        return rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded);
    }

    private char peek() {
        while (at < text.length() && text.charAt(at) == ' ') at++;
        return at < text.length() ? text.charAt(at) : 0;
    }

    private boolean take(char c) {
        if (peek() != c) return false;
        at++;
        return true;
    }

    private double sum() {
        double value = product();
        while (true) {
            if (take('+')) value += product();
            else if (take('-')) value -= product();
            else return value;
        }
    }

    private double product() {
        double value = signed();
        while (true) {
            if (take('*') || take('x')) value *= signed();
            else if (take('/')) value = divide(value, signed(), false);
            else if (take('%')) value = divide(value, signed(), true);
            else return value;
        }
    }

    private static double divide(double a, double b, boolean rest) {
        if (b == 0) throw new Problem("zero", "");
        return rest ? a % b : a / b;
    }

    private double signed() {
        if (++depth > DEEPEST) throw new Problem("big", "");
        try {
            if (take('-')) return -signed();
            if (take('+')) return signed();
            double value = units();
            // From right to left: 2^3^2 is 2^9.
            return take('^') ? Math.pow(value, signed()) : value;
        } finally {
            depth--;
        }
    }

    private double units() {
        double value = atom();
        while (true) {
            if (take('s')) value *= STACK;
            else if (take('b')) value *= BOX;
            else if (take('c')) value *= CHEST;
            else if (take('k')) value *= 1000;
            else return value;
        }
    }

    private double atom() {
        if (take('(')) {
            double value = sum();
            if (!take(')')) throw new Problem("open", "");
            return value;
        }
        peek();
        if (text.startsWith("ans", at)) {
            at += 3;
            return last;
        }
        int start = at;
        while (at < text.length() && (Character.isDigit(text.charAt(at)) || text.charAt(at) == '.')) at++;
        try {
            return Double.parseDouble(text.substring(start, at));
        } catch (NumberFormatException e) {
            throw new Problem("bad", start < text.length() ? text.substring(start) : "...");
        }
    }
}

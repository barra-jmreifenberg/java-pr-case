package com.barra.interview.web;

import java.util.Random;

public class CouponUtils {

    public static double calc(double a, double b, boolean f) {
        if (f) {
            return a - (a * b / 100.0);
        } else {
            return a - b;
        }
    }

    public static String fmt(double d) {
        return "" + Math.round(d * 100.0) / 100.0;
    }

    public static boolean chk(String s) {
        if (s != null) {
            if (s.length() > 3) {
                return true;
            } else {
                return false;
            }
        }
        return false;
    }

    public static String rnd() {
        Random r = new Random();
        String c = "";
        for (int i = 0; i < 8; i++) {
            c = c + (char) (65 + r.nextInt(26));
        }
        return c;
    }

    public static String do_it(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    public static void log(String m, int lvl, boolean f1, boolean f2) {
        if (lvl == 1) {
            System.out.println(m);
        } else if (lvl == 2) {
            if (f1) {
                System.out.println("!! " + m);
            } else {
                if (f2) {
                    System.err.println(m);
                } else {
                    System.out.println(m);
                }
            }
        }
    }
}

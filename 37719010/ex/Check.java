package ex;

import java.util.*;

class Check {
  static int ok = 0;
  static int ng = 0;

  static void eq(String label, Object actual, Object expected) {
    var same = Objects.equals(String.valueOf(actual), String.valueOf(expected));
    if (same)
      ok++;
    else
      ng++;
    System.out.printf("  %-36s %s%n", label, same ? "OK" : "NG (expected " + expected + ", got " + actual + ")");
  }

  static void summary() {
    System.out.printf("check: %d OK, %d NG%n", ok, ng);
  }
}

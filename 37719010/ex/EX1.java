package ex;

import java.util.*;

import game.*;
import search.*;

public class EX1 {
  public static void main(String[] args) {
    run(Problems.STUDENT_ID);
  }

  static void run(String id) {
    var leaves = Problems.leavesOf(id);
    System.out.println("my tree (STUDENT_ID " + id + ")");
    System.out.println("leaves from the left: " + Arrays.toString(leaves));

    System.out.println();
    System.out.println("== example tree: alpha-beta, children from the left");
    var s = run(TreeNode.example());
    System.out.println("check");
    Check.eq("trace", String.join(" | ", s.trace), String.join(" | ", EXPECTED));
    Check.eq("root value", s.value, 4);
    Check.eq("best child", s.search.best, "C");
    Check.eq("leaves evaluated", s.search.leaves, 8);

    System.out.println();
    System.out.println("== my tree: alpha-beta, children from the left");
    run(TreeNode.of(leaves));
    Check.summary();
  }

  record Run(Search search, int value, List<String> trace) {
  }

  static Run run(Position root) {
    var depth = new HashMap<String, Integer>();
    var nodes = new HashMap<String, Position>();
    collect(root, 3, depth, nodes);
    var s = new Search();
    s.trace = new ArrayList<>();
    var v = s.search(root, 3);
    System.out.println("node (alpha, beta) returned   [min-max value]");
    for (var line : s.trace) {
      var name = line.split(" ")[0];
      var m = new Search();
      m.cut = false;
      var mm = m.search(nodes.get(name), depth.get(name));
      System.out.printf("%-24s [%s]%n", line, Trace.text(mm));
    }
    System.out.printf("root value %s, best child %s, leaves evaluated %d (of 12)%n", Trace.text(v), s.best, s.leaves);
    return new Run(s, v, s.trace);
  }

  static final List<String> EXPECTED = List.of(
      "E (-inf, +inf) -2", "F (-inf, -2) -1", "B (-inf, +inf) -2",
      "G (-2, +inf) 4", "H (-2, 4) 4", "C (-2, +inf) 4",
      "I (4, +inf) 4", "D (4, +inf) 4", "A (-inf, +inf) 4");

  static void collect(Position x, int d, Map<String, Integer> depth, Map<String, Position> nodes) {
    if (x.isTerminal())
      return;
    depth.put(x.key(), d);
    nodes.put(x.key(), x);
    for (var c : x.children())
      collect(c, d - 1, depth, nodes);
  }
}

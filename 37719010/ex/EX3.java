package ex;

import java.util.*;
import java.util.function.*;

import game.*;
import search.*;

public class EX3 {
  record Run(Search search, int value) {
    int move() {
      return this.search.best == null ? -1 : ((Board) this.search.best).lastMove();
    }
  }

  static Run once(Board b, int d, boolean table) {
    var s = new Search();
    s.table = table;
    return new Run(s, s.search(b, d));
  }

  static Run iterative(Board b, int d, boolean tableValue) {
    var s = new Search();
    s.table = true;
    s.tableValue = tableValue;
    return new Run(s, s.iterative(b, d));
  }

  public static void main(String[] args) {
    run(Problems.STUDENT_ID);
  }

  static void run(String id) {
    System.out.println("== initial position (o to move), number order");
    System.out.printf("%5s %8s %8s %10s %10s %8s %6s%n", "depth", "ab", "ab+TT", "ID+TT(mv)", "ID+TT", "TT size", "value");
    long[][] expected = { { 5, 2838, 1802, 2313, 1942, 404 }, { 7, 11923, 4363, 6394, 4990, 1083 } };
    for (var e : expected) {
      var d = (int) e[0];
      var a = once(Board.START, d, false);
      var t = once(Board.START, d, true);
      var m = iterative(Board.START, d, false);
      var f = iterative(Board.START, d, true);
      System.out.printf("%5d %8d %8d %10d %10d %8d %6s%n", d, a.search().nodes, t.search().nodes, m.search().nodes,
          f.search().nodes, f.search().tt.size(), Trace.text(f.value()));
      Check.eq("d=" + d + " alpha-beta nodes", a.search().nodes, e[1]);
      Check.eq("d=" + d + " alpha-beta + TT nodes", t.search().nodes, e[2]);
      Check.eq("d=" + d + " ID + TT (best move) nodes", m.search().nodes, e[3]);
      Check.eq("d=" + d + " ID + TT nodes", f.search().nodes, e[4]);
      Check.eq("d=" + d + " TT size", f.search().tt.size(), e[5]);
      Check.eq("d=" + d + " values", a.value() + " " + t.value() + " " + m.value() + " " + f.value(), "38 38 38 38");
    }

    var list = Problems.of(id);
    System.out.println();
    System.out.println("== my 20 positions, searched to the end, number order");
    System.out.printf("%-4s %-9s %5s %8s %8s %8s%n", "name", "position", "value", "ab", "ab+TT", "ID+TT");
    long sa = 0, st = 0, sf = 0;
    for (var i = 0; i < list.size(); i++) {
      var b = list.get(i);
      var d = b.empties();
      var a = once(b, d, false);
      var t = once(b, d, true);
      var f = iterative(b, d, true);
      System.out.printf("%-4s %-9s %5s %8d %8d %8d%n", Problems.name(i), b.key(), Trace.text(a.value()),
          a.search().nodes, t.search().nodes, f.search().nodes);
      sa += a.search().nodes;
      st += t.search().nodes;
      sf += f.search().nodes;
    }
    System.out.printf("%-4s %-9s %5s %8d %8d %8d%n", "sum", "", "", sa, st, sf);

    System.out.println();
    System.out.println("== removing one rule at a time (my 20 positions, ID + TT, static order)");
    System.out.printf("%-12s %14s %13s %10s%n", "removed", "value changed", "move changed", "nodes");
    var rules = new LinkedHashMap<String, Consumer<Search>>();
    rules.put("(none)", s -> {
    });
    rules.put("window", s -> s.window = Position.INF + 1);
    rules.put("staticOrder", s -> s.staticOrder = false);
    rules.put("tableMove", s -> s.tableMove = false);
    rules.put("checkDepth", s -> s.checkDepth = false);
    rules.put("checkKind", s -> s.checkKind = false);
    var base = new ArrayList<Run>();
    for (var rule : rules.entrySet()) {
      int vc = 0, mc = 0;
      long nodes = 0;
      for (var i = 0; i < list.size(); i++) {
        var b = list.get(i);
        var s = new Search();
        s.table = true;
        s.staticOrder = true;
        rule.getValue().accept(s);
        var r = new Run(s, s.iterative(b, b.empties()));
        if (base.size() < list.size())
          base.add(r);
        if (r.value() != base.get(i).value())
          vc++;
        if (r.move() != base.get(i).move())
          mc++;
        nodes += s.nodes;
      }
      System.out.printf("%-12s %14d %13d %10d%n", rule.getKey(), vc, mc, nodes);
    }
    Check.summary();
  }
}

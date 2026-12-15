package ex;

import game.*;
import search.*;

public class EX2 {
  record Run(Search search, int value) {
    int move() {
      return this.search.best == null ? -1 : ((Board) this.search.best).lastMove();
    }
  }

  static Run run(Board b, int d, boolean cut, boolean staticOrder) {
    var s = new Search();
    s.cut = cut;
    s.staticOrder = staticOrder;
    var v = s.search(b, d);
    return new Run(s, v);
  }

  public static void main(String[] args) {
    run(Problems.STUDENT_ID);
  }

  static void run(String id) {
    System.out.println("== initial position (o to move), values from o's view");
    System.out.printf("%5s %9s %9s %9s %6s %5s%n", "depth", "min-max", "ab-num", "ab-stat", "value", "move");
    long[][] expected = { { 5, 18730, 2838, 654 }, { 7, 221626, 11923, 1798 } };
    for (var e : expected) {
      var d = (int) e[0];
      var m = run(Board.START, d, false, false);
      var n = run(Board.START, d, true, false);
      var t = run(Board.START, d, true, true);
      System.out.printf("%5d %9d %9d %9d %6s %5d%n", d, m.search().nodes, n.search().nodes, t.search().nodes,
          Trace.text(n.value()), n.move());
      Check.eq("d=" + d + " min-max nodes", m.search().nodes, e[1]);
      Check.eq("d=" + d + " alpha-beta (number) nodes", n.search().nodes, e[2]);
      Check.eq("d=" + d + " alpha-beta (static) nodes", t.search().nodes, e[3]);
      Check.eq("d=" + d + " values", m.value() + " " + n.value() + " " + t.value(), "38 38 38");
      Check.eq("d=" + d + " moves", m.move() + " " + n.move() + " " + t.move(), "4 4 4");
    }

    System.out.println();
    System.out.println("== my 20 positions, searched to the end (depth = empty cells), values from o's view");
    System.out.printf("%-4s %-9s %4s %5s %5s %6s %6s %9s %9s %9s%n", "name", "position", "turn", "depth", "value",
        "m-num", "m-stat", "min-max", "ab-num", "ab-stat");
    long sm = 0, sn = 0, st = 0;
    var list = Problems.of(id);
    for (var i = 0; i < list.size(); i++) {
      var b = list.get(i);
      var d = b.empties();
      var m = run(b, d, false, false);
      var n = run(b, d, true, false);
      var t = run(b, d, true, true);
      System.out.printf("%-4s %-9s %4s %5d %5s %6d %6d %9d %9d %9d%n", Problems.name(i), b.key(), b.moverName(), d,
          Trace.text(n.value()), n.move(), t.move(), m.search().nodes, n.search().nodes, t.search().nodes);
      sm += m.search().nodes;
      sn += n.search().nodes;
      st += t.search().nodes;
    }
    System.out.printf("%-4s %-9s %4s %5s %5s %6s %6s %9d %9d %9d%n", "sum", "", "", "", "", "", "", sm, sn, st);
    Check.summary();
  }
}

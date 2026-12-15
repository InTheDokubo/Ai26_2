package ex;

import java.util.*;

import game.*;
import search.*;

public class EX4 {
  static Result fromMover(Board b, int value) {
    var v = value * b.mover();
    return v >= Position.INF ? Result.WIN : v <= -Position.INF ? Result.LOSS : Result.DRAW;
  }

  static long nonTerminal(Board b) {
    return new Reachable().positions(b).stream().filter(x -> !x.isTerminal()).count();
  }

  public static void main(String[] args) {
    run(Problems.STUDENT_ID);
  }

  static void run(String id) {
    System.out.println("== positions reachable from the initial position (breadth-first, no goal)");
    var all = new Reachable().positions(Board.START);
    var terminals = all.stream().filter(Board::isTerminal).count();
    var tree = new Reachable();
    tree.closed = false;
    var nodes = tree.positions(Board.START).size();
    System.out.printf("with C: %d positions (terminal %d), without C: %d nodes%n", all.size(), terminals, nodes);
    Check.eq("positions (with C)", all.size(), 5478);
    Check.eq("terminal positions", terminals, 958);
    Check.eq("nodes (without C)", nodes, 549946);

    var r = new Retrograde();
    var result = r.solve(all);
    var count = new EnumMap<Result, Integer>(Result.class);
    for (var x : all)
      count.merge(result.get(x.key()), 1, Integer::sum);
    System.out.println();
    var left = all.stream().filter(x -> !x.isTerminal() && result.get(x.key()) == Result.DRAW).count();
    var wins = all.stream().filter(x -> !x.isTerminal() && result.get(x.key()) == Result.WIN).count();
    var losses = all.stream().filter(x -> !x.isTerminal() && result.get(x.key()) == Result.LOSS).count();
    System.out.println("== retrograde analysis (results from the side to move)");
    System.out.printf("S %d, T %d, U at first %d, W %d, L %d, U at the end %d (passes %d)%n", all.size(), terminals,
        all.size() - terminals, wins, losses, left, r.passes);
    Check.eq("W / L", wins + " " + losses, "2836 632");
    System.out.printf("WIN %d, LOSS %d, DRAW %d, initial position %s%n", count.get(Result.WIN),
        count.get(Result.LOSS), count.get(Result.DRAW), result.get(Board.START.key()));
    Check.eq("U at the end", left, 1052);
    Check.eq("WIN / LOSS / DRAW", count.get(Result.WIN) + " " + count.get(Result.LOSS) + " " + count.get(Result.DRAW),
        "2836 1574 1068");
    Check.eq("initial position", result.get(Board.START.key()), Result.DRAW);

    var w = new Win();
    System.out.println();
    System.out.println("== WIN of lecture 9 (true if the side to move can win)");
    System.out.printf("initial position: %s (calls %d)%n", w.win(Board.START), w.calls);

    var list = Problems.of(id);
    System.out.println();
    System.out.println("== my 20 positions (results from the side to move)");
    System.out.printf("%-4s %-9s %4s %10s %10s %6s%n", "name", "position", "turn", "retrograde", "alpha-beta", "WIN");
    for (var i = 0; i < list.size(); i++) {
      var b = list.get(i);
      var s = new Search();
      var v = s.search(b, b.empties());
      System.out.printf("%-4s %-9s %4s %10s %10s %6s%n", Problems.name(i), b.key(), b.moverName(),
          result.get(b.key()), fromMover(b, v), new Win().win(b));
    }

    System.out.println();
    System.out.println("== alpha-beta + TT to the end (number order): positions recorded in the table");
    System.out.printf("%-8s %-9s %9s %12s%n", "name", "position", "recorded", "reachable");
    var s0 = new Search();
    s0.table = true;
    s0.search(Board.START, 9);
    System.out.printf("%-8s %-9s %9d %12d%n", "initial", Board.START.key(), s0.tt.size(), nonTerminal(Board.START));
    Check.eq("initial position: recorded", s0.tt.size(), 1964);
    long sr = 0, sa = 0;
    for (var i = 0; i < list.size(); i++) {
      var b = list.get(i);
      var s = new Search();
      s.table = true;
      s.search(b, b.empties());
      var n = nonTerminal(b);
      System.out.printf("%-8s %-9s %9d %12d%n", Problems.name(i), b.key(), s.tt.size(), n);
      sr += s.tt.size();
      sa += n;
    }
    System.out.printf("%-8s %-9s %9d %12d%n", "sum", "", sr, sa);
    Check.summary();
  }
}

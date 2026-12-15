package game;

import java.util.*;

public final class Board implements Position {
  public static final Board START = new Board(new int[9], -1);

  static final int[][] LINES = {
      { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 },
      { 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 },
      { 0, 4, 8 }, { 2, 4, 6 } };

  private final int[] cells;
  private final int lastMove;

  private Board(int[] cells, int lastMove) {
    this.cells = cells;
    this.lastMove = lastMove;
  }

  public static Board parse(String key) {
    if (key.length() != 9)
      throw new IllegalArgumentException(key);
    var cells = new int[9];
    for (var i = 0; i < 9; i++)
      cells[i] = switch (key.charAt(i)) {
        case 'o' -> 1;
        case 'x' -> -1;
        case '.' -> 0;
        default -> throw new IllegalArgumentException(key);
      };
    return new Board(cells, -1);
  }

  public int stones() {
    var n = 0;
    for (var c : this.cells)
      if (c != 0)
        n++;
    return n;
  }

  public int empties() {
    return 9 - stones();
  }

  public int mover() {
    return stones() % 2 == 0 ? 1 : -1;
  }

  public String moverName() {
    return mover() == 1 ? "o" : "x";
  }

  public int lastMove() {
    return this.lastMove;
  }

  public Board play(int i) {
    if (this.cells[i] != 0 || isTerminal())
      throw new IllegalArgumentException(key() + " " + i);
    var next = this.cells.clone();
    next[i] = mover();
    return new Board(next, i);
  }

  @Override
  public boolean isMax() {
    return mover() == 1;
  }

  @Override
  public List<Position> children() {
    var list = new ArrayList<Position>();
    if (isTerminal())
      return list;
    for (var i = 0; i < 9; i++)
      if (this.cells[i] == 0)
        list.add(play(i));
    return list;
  }

  public int winner() {
    for (var line : LINES) {
      var s = this.cells[line[0]] + this.cells[line[1]] + this.cells[line[2]];
      if (s == 3)
        return 1;
      if (s == -3)
        return -1;
    }
    return 0;
  }

  @Override
  public boolean isTerminal() {
    return winner() != 0 || stones() == 9;
  }

  public Result result() {
    if (!isTerminal())
      throw new IllegalStateException("not terminal: " + key());
    return winner() != 0 ? Result.LOSS : Result.DRAW;
  }

  @Override
  public int value() {
    var w = winner();
    if (w != 0)
      return w * INF;
    if (stones() == 9)
      return 0;
    int a1 = 0, a2 = 0, b1 = 0, b2 = 0;
    for (var line : LINES) {
      int x = this.cells[line[0]], y = this.cells[line[1]], z = this.cells[line[2]];
      if (x * y * z != 0)
        continue;
      switch (x + y + z) {
        case 2 -> a2++;
        case 1 -> a1++;
        case -1 -> b1++;
        case -2 -> b2++;
        default -> {
        }
      }
    }
    return -63 * b2 + 31 * a2 - 15 * b1 + 7 * a1;
  }

  @Override
  public String key() {
    var sb = new StringBuilder();
    for (var c : this.cells)
      sb.append(c == 1 ? 'o' : c == -1 ? 'x' : '.');
    return sb.toString();
  }

  @Override
  public String toString() {
    var k = key();
    return k.substring(0, 3) + "\n" + k.substring(3, 6) + "\n" + k.substring(6, 9);
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof Board b && Arrays.equals(this.cells, b.cells);
  }

  @Override
  public int hashCode() {
    return Arrays.hashCode(this.cells);
  }
}

package game;

import java.util.*;

public final class TreeNode implements Position {
  private final String name;
  private final boolean max;
  private final List<Position> children;
  private final int value;

  private TreeNode(String name, boolean max, List<Position> children, int value) {
    this.name = name;
    this.max = max;
    this.children = children;
    this.value = value;
  }

  static TreeNode leaf(String name, boolean max, int value) {
    return new TreeNode(name, max, List.of(), value);
  }

  static TreeNode node(String name, boolean max, Position... children) {
    return new TreeNode(name, max, List.of(children), 0);
  }

  public static TreeNode example() {
    return of(-2, -4, -1, 2, 4, -5, 4, 1, 3, -1, 1, 5);
  }

  public static TreeNode of(int... v) {
    if (v.length != 12)
      throw new IllegalArgumentException("12 leaf values are needed");
    var leaves = "KLMNOPQRSTUV";
    var mids = "EFGHIJ";
    var mins = "BCD";
    var b = new Position[3];
    for (var i = 0; i < 3; i++) {
      var e = new Position[2];
      for (var j = 0; j < 2; j++) {
        var k = 2 * (2 * i + j);
        e[j] = node(String.valueOf(mids.charAt(2 * i + j)), true,
            leaf(String.valueOf(leaves.charAt(k)), false, v[k]),
            leaf(String.valueOf(leaves.charAt(k + 1)), false, v[k + 1]));
      }
      b[i] = node(String.valueOf(mins.charAt(i)), false, e);
    }
    return node("A", true, b);
  }

  @Override
  public boolean isMax() {
    return this.max;
  }

  @Override
  public boolean isTerminal() {
    return this.children.isEmpty();
  }

  @Override
  public List<Position> children() {
    return this.children;
  }

  @Override
  public int value() {
    if (!isTerminal())
      throw new IllegalStateException("no static value: " + this.name);
    return this.value;
  }

  @Override
  public String key() {
    return this.name;
  }

  @Override
  public String toString() {
    return this.name;
  }
}

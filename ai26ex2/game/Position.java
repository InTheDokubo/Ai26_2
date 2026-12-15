package game;

import java.util.*;

public interface Position {
  int INF = 1000;

  boolean isMax();

  boolean isTerminal();

  List<Position> children();

  int value();

  String key();
}

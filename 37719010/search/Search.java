package search;

import java.util.*;

import game.*;

public class Search {
  public boolean cut = true;
  public boolean staticOrder = false;
  public boolean table = false;
  public boolean tableMove = true;
  public boolean tableValue = true;
  public boolean checkDepth = true;
  public boolean checkKind = true;
  public int window = Position.INF;

  public long nodes = 0;
  public long leaves = 0;
  public List<String> trace = null;
  public final Map<String, Entry> tt = new HashMap<>();
  public Position best = null;

  public int search(Position x, int d) {
    throw new UnsupportedOperationException("Search.search is not written yet");
  }

  public int iterative(Position x, int d) {
    throw new UnsupportedOperationException("Search.iterative is not written yet");
  }

  public int alphaBeta(Position x, int d, int alpha, int beta) {
    throw new UnsupportedOperationException("Search.alphaBeta is not written yet");
  }

  public List<Position> order(Position x, Entry e) {
    throw new UnsupportedOperationException("Search.order is not written yet");
  }
}

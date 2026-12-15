package game;

public class Trace {
  public static String line(Position x, int alpha, int beta, int v) {
    return String.format("%s (%s, %s) %s", x.key(), text(alpha), text(beta), text(v));
  }

  public static String text(int v) {
    if (v >= Position.INF)
      return v == Position.INF ? "+inf" : "+inf+" + (v - Position.INF);
    if (v <= -Position.INF)
      return v == -Position.INF ? "-inf" : "-inf-" + (-Position.INF - v);
    return String.valueOf(v);
  }
}

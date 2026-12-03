package com.qualcomm.robotcore.util;

public final class Range {
  private Range() {}

  public static double clip(double number, double min, double max) {
    return Math.max(min, Math.min(max, number));
  }

  public static int clip(int number, int min, int max) {
    return Math.max(min, Math.min(max, number));
  }

  public static double scale(double n, double x1, double x2, double y1, double y2) {
    return y1 + (n - x1) * (y2 - y1) / (x2 - x1);
  }
}

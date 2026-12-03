package com.qualcomm.robotcore.util;

public class ElapsedTime {
  private long debut = System.nanoTime();

  public void reset() {
    debut = System.nanoTime();
  }

  public double seconds() {
    return (System.nanoTime() - debut) / 1e9;
  }

  public double milliseconds() {
    return (System.nanoTime() - debut) / 1e6;
  }

  public double time() {
    return seconds();
  }
}

package org.firstinspires.ftc.robotcore.external.navigation;

/** Unités de distance (sous-ensemble du SDK FTC). */
public enum DistanceUnit {
  METER(1), CM(0.01), MM(0.001), INCH(0.0254);

  private final double metres;

  DistanceUnit(double metres) {
    this.metres = metres;
  }

  /** Convertit des mètres dans cette unité. */
  public double fromMeters(double m) {
    return m / metres;
  }

  /** Convertit une valeur de cette unité en mètres. */
  public double toMeters(double v) {
    return v * metres;
  }
}

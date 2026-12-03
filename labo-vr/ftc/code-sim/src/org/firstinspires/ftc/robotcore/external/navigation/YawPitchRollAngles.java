package org.firstinspires.ftc.robotcore.external.navigation;

public class YawPitchRollAngles {
  private final double lacet, tangage, roulis; // en degrés

  public YawPitchRollAngles(AngleUnit unit, double yaw, double pitch, double roll, long acquisitionTime) {
    double k = unit == AngleUnit.DEGREES ? 1 : Math.toDegrees(1);
    lacet = yaw * k;
    tangage = pitch * k;
    roulis = roll * k;
  }

  public double getYaw(AngleUnit unit) {
    return unit.fromDegrees(lacet);
  }

  public double getPitch(AngleUnit unit) {
    return unit.fromDegrees(tangage);
  }

  public double getRoll(AngleUnit unit) {
    return unit.fromDegrees(roulis);
  }
}

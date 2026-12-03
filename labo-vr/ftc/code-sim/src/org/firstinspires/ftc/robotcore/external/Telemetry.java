package org.firstinspires.ftc.robotcore.external;

/** Les lignes affichées sur le Driver Station (ici : dans la page du simulateur). */
public interface Telemetry {
  interface Item {}

  Item addData(String caption, Object value);

  Item addData(String caption, String format, Object... args);

  void addLine(String lineCaption);

  void addLine();

  void clear();

  /** Envoie les lignes ajoutées depuis le dernier update(). */
  boolean update();
}

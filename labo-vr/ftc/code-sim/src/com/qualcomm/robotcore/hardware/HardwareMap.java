package com.qualcomm.robotcore.hardware;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Les appareils du robot, par nom. Les noms sont ceux de la « configuration » choisie sur le Driver
 * Station. Dans le simulateur, la configuration est fixe : voir labo/Simulateur.java.
 */
public class HardwareMap {
  private final Map<String, HardwareDevice> appareils = new LinkedHashMap<>();
  public final DeviceMapping<DcMotor> dcMotor = new DeviceMapping<>(this, DcMotor.class);
  public final DeviceMapping<Servo> servo = new DeviceMapping<>(this, Servo.class);

  public static class DeviceMapping<T> {
    private final HardwareMap carte;
    private final Class<T> classe;

    DeviceMapping(HardwareMap carte, Class<T> classe) {
      this.carte = carte;
      this.classe = classe;
    }

    public T get(String deviceName) {
      return carte.get(classe, deviceName);
    }
  }

  public void put(String deviceName, HardwareDevice device) {
    appareils.put(deviceName, device);
  }

  public <T> T get(Class<? extends T> classOrInterface, String deviceName) {
    HardwareDevice d = appareils.get(deviceName);
    if (d == null || !classOrInterface.isInstance(d)) {
      throw new IllegalArgumentException(
          "Pas d'appareil nommé \"" + deviceName + "\" de type " + classOrInterface.getSimpleName()
              + ". Appareils de la configuration : " + appareils.keySet());
    }
    return classOrInterface.cast(d);
  }
}

package com.qualcomm.robotcore.hardware;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

  /** Tous les appareils d'un type, dans l'ordre de la configuration. */
  public <T> List<T> getAll(Class<? extends T> classOrInterface) {
    List<T> l = new ArrayList<>();
    for (HardwareDevice d : appareils.values()) if (classOrInterface.isInstance(d)) l.add(classOrInterface.cast(d));
    return l;
  }

  /** Les noms sous lesquels un appareil est dans la configuration. */
  public Set<String> getNamesOf(HardwareDevice device) {
    Set<String> noms = new LinkedHashSet<>();
    for (Map.Entry<String, HardwareDevice> e : appareils.entrySet()) if (e.getValue() == device) noms.add(e.getKey());
    return noms;
  }
}

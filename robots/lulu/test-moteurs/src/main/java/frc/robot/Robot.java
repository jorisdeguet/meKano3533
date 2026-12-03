package frc.robot;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

/**
 * Test de Lulu : un bouton = un moteur.
 *
 * Maintenir le bouton N (1 à 8) fait tourner le moteur N à VITESSE.
 * Maintenir en plus le bouton 9 ou 10 inverse le sens.
 * Robot désactivé : rien ne tourne, mais chaque contrôleur publie
 * firmware, tension, température et position. Ça prouve qu'il répond sur le CAN.
 *
 * ROBOT SUR CALES. Aucune config n'est sauvegardée dans les contrôleurs (kNoPersistParameters).
 */
public class Robot extends TimedRobot {
    private static final double VITESSE = 0.10;      // 10 % de la puissance
    private static final int LIMITE_COURANT_A = 20;  // limite basse pour le test

    private record Moteur(String nom, int canId, boolean flex) {}

    // Bouton 1..8 -> index 0..7. IDs repris du code 2026 de Lulu.
    private static final Moteur[] MOTEURS = {
        new Moteur("1 propulsion arrière gauche", 1, true),
        new Moteur("2 propulsion arrière droite", 2, true),
        new Moteur("3 propulsion avant droite", 3, true),
        new Moteur("4 propulsion avant gauche", 4, true),
        new Moteur("5 orientation arrière gauche", 5, false),
        new Moteur("6 orientation arrière droite", 6, false),
        new Moteur("7 orientation avant droite", 7, false),
        new Moteur("8 orientation avant gauche", 8, false),
    };

    private final SparkBase[] sparks = new SparkBase[MOTEURS.length];
    private final GenericHID manette = new GenericHID(0);

    public Robot() {
        for (int i = 0; i < MOTEURS.length; i++) {
            Moteur m = MOTEURS[i];
            if (m.flex()) {
                SparkFlex s = new SparkFlex(m.canId(), MotorType.kBrushless);
                SparkFlexConfig c = new SparkFlexConfig();
                c.smartCurrentLimit(LIMITE_COURANT_A).idleMode(IdleMode.kBrake);
                s.configure(c, ResetMode.kNoResetSafeParameters, PersistMode.kNoPersistParameters);
                sparks[i] = s;
            } else {
                SparkMax s = new SparkMax(m.canId(), MotorType.kBrushless);
                SparkMaxConfig c = new SparkMaxConfig();
                c.smartCurrentLimit(LIMITE_COURANT_A).idleMode(IdleMode.kBrake);
                s.configure(c, ResetMode.kNoResetSafeParameters, PersistMode.kNoPersistParameters);
                sparks[i] = s;
            }
        }
        SmartDashboard.putNumber("Test/Vitesse", VITESSE);
    }

    @Override
    public void robotPeriodic() {
        for (int i = 0; i < sparks.length; i++) {
            SparkBase s = sparks[i];
            String k = "Test/" + MOTEURS[i].nom() + "/";
            SmartDashboard.putString(k + "Firmware", s.getFirmwareString());
            SmartDashboard.putNumber(k + "Tension bus V", s.getBusVoltage());
            SmartDashboard.putNumber(k + "Température C", s.getMotorTemperature());
            SmartDashboard.putNumber(k + "Courant A", s.getOutputCurrent());
            SmartDashboard.putNumber(k + "Sortie", s.getAppliedOutput());
            SmartDashboard.putNumber(k + "Position tours", s.getEncoder().getPosition());
            SmartDashboard.putNumber(k + "Vitesse tr/min", s.getEncoder().getVelocity());
            SmartDashboard.putBoolean(k + "Défaut actif", s.hasActiveFault());
            SmartDashboard.putString(k + "Dernière erreur", s.getLastError().name());
        }
        StringBuilder boutons = new StringBuilder();
        for (int b = 1; b <= manette.getButtonCount(); b++) {
            if (manette.getRawButton(b)) boutons.append(b).append(' ');
        }
        SmartDashboard.putString("Test/Boutons appuyés", boutons.toString().trim());
    }

    @Override
    public void teleopPeriodic() {
        double v = Math.min(Math.abs(SmartDashboard.getNumber("Test/Vitesse", VITESSE)), 0.30); // jamais plus de 30 %
        boolean inverse = manette.getRawButton(9) || manette.getRawButton(10);
        for (int i = 0; i < sparks.length; i++) {
            boolean appuye = i + 1 <= manette.getButtonCount() && manette.getRawButton(i + 1);
            sparks[i].set(appuye ? (inverse ? -v : v) : 0.0);
        }
    }

    @Override
    public void disabledInit() {
        for (SparkBase s : sparks) s.set(0.0);
    }
}

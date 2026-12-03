package com.qualcomm.robotcore.hardware;

/**
 * Une manette, comme sur le Driver Station. Attention : left_stick_y et right_stick_y sont
 * NÉGATIFS quand on pousse le stick vers le haut.
 */
public class Gamepad {
  public volatile float left_stick_x, left_stick_y, right_stick_x, right_stick_y;
  public volatile float left_trigger, right_trigger;
  public volatile boolean dpad_up, dpad_down, dpad_left, dpad_right;
  public volatile boolean a, b, x, y;
  public volatile boolean left_bumper, right_bumper;
  public volatile boolean left_stick_button, right_stick_button;
  public volatile boolean start, back, guide;
}

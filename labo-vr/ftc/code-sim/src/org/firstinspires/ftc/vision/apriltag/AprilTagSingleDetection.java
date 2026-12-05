package org.firstinspires.ftc.vision.apriltag;

import org.opencv.core.Point;

/** SDK 12 : un tag seul (par opposition aux « grappes » de tags, absentes du simulateur). */
public class AprilTagSingleDetection extends AprilTagDetection {
  public AprilTagSingleDetection(int id, AprilTagMetadata metadata, AprilTagPoseFtc ftcPose, Point center, long t) {
    super(id, metadata, ftcPose, center, t);
  }
}

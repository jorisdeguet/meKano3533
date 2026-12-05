package org.firstinspires.ftc.vision.apriltag;

import org.opencv.core.Point;

/** Un tag vu par la caméra. ftcPose et metadata sont null si le tag n'est pas dans la liste du code. */
public class AprilTagDetection {
  public final int id;
  public final AprilTagMetadata metadata;
  public final AprilTagPoseFtc ftcPose;
  public final Point center;
  public final long frameAcquisitionNanoTime;

  public AprilTagDetection(int id, AprilTagMetadata metadata, AprilTagPoseFtc ftcPose, Point center, long t) {
    this.id = id;
    this.metadata = metadata;
    this.ftcPose = ftcPose;
    this.center = center;
    this.frameAcquisitionNanoTime = t;
  }
}

package org.erling.elingcraft.alg.cbc;

import org.erling.elingcraft.data.rec.EulerAngles;

public class Normalization {

    public static double normalize_yaw(double target,double current , boolean isFlip) {

        double error = current-target;
        if(isFlip) error = -error;
        error = (error+180)%360-180;
        return error ;
    }

    public static double normalize_yaw(double target,double current,double shipCurrent, boolean isFlip) {
        double error = current-target;
        if(isFlip) error = -error;
        error = (error-shipCurrent+180)%360-180;
        return error ;

    }

    public static double normalize_pitch(double target,double current , boolean isFlip) {
        double error = current-target;
        if(isFlip) error = -error;
        error = (error + 90)%180 - 90;
        return error ;
    }

     public static double normalize_pitch(double target,double current,double shipCurrent, boolean isFlip) {
        double error = current-target;
        if(isFlip) error = -error;
        error = (error-shipCurrent+90)%180 - 90;
        return error ;
    }

}

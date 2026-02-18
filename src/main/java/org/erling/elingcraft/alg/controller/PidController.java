package org.erling.elingcraft.alg.controller;

public class PidController {

    private  double kp=0.0;
    private  double ki=0.0;
    private  double kd=0.0;

    private  double lastError=0;
    private  double integral=0;
    private  long lastTime=0;


    public double ki() {
        return ki;
    }

    public double kp() {
        return kp;
    }

    public double kd() {
        return kd;
    }

    public double lastError() {
        return lastError;
    }

    public double integral() {
        return integral;
    }

    public long lastTime() {
        return lastTime;
    }

    public PidController setLastError(double lastError) {
        this.lastError = lastError;
        return this;
    }

    public PidController setIntegral(double integral) {
        this.integral = integral;
        return this;
    }

    public  PidController setLastTime(long lastTime) {
        this.lastTime = lastTime;
        return this;
    }

    public PidController setKp(double kp) {
        this.kp = kp;
        return this;
    }

    public PidController setKi(double ki) {
        this.ki = ki;
        return this;
    }

    public PidController setKd(double kd) {
        this.kd = kd;
        return this;
    }

    public double process(double error){
        long currentTime = System.currentTimeMillis();
        double dt = 0.01; // 默认时间间隔
        if (lastTime != 0) {
            dt = (currentTime - lastTime) / 1000.0; // 转换为秒
            dt = Math.min(Math.max(dt, 0.001), 0.1);
        }
        // PID计算
        // 1. 比例项
        double proportional = kp * error;
        // 2. 积分项
        integral += ki  * dt;
        // 积分限幅（防止积分过大）
        double integralLimit = 50.0; // 积分最大值
        integral = Math.max(Math.min(integral, integralLimit), -integralLimit);
        double _integral = ki * integral;
        // 3. 微分项
        double derivative = 0;
        if (lastTime > 0 && dt > 0.001) {
            derivative = kd * (error - lastError) / dt;
        }


        lastError = error;
        lastTime = currentTime;

        return proportional + _integral + derivative;
    }



}

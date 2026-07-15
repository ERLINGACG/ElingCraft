package com.erling.erlingcraft.peripheral.motor

fun getMotorAngle(jointMotorPeripheral: JointMotorPeripheral): Double {
   return jointMotorPeripheral.motor().currentAngle();
}

fun setMotorAngle(jointMotorPeripheral: JointMotorPeripheral, angle: Double) {
    jointMotorPeripheral.motor().setTarget(angle);
}

fun setMotorLock(jointMotorPeripheral: JointMotorPeripheral, lock: Boolean) {
    jointMotorPeripheral.motor().setLockRequested(lock);
}

fun setMotorAngleMode(jointMotorPeripheral: JointMotorPeripheral, enabled: Boolean) {
    jointMotorPeripheral.motor().setAngleMode(enabled);
}

fun getMotorAngle(revoluteMotorPeripheral: RevoluteMotorPeripheral): Double {
    return revoluteMotorPeripheral.motor().currentAngle();
}

fun setMotorAngle(revoluteMotorPeripheral: RevoluteMotorPeripheral, angle: Double) {
    revoluteMotorPeripheral.motor().setTarget(angle);
}

fun setMotorLock(revoluteMotorPeripheral: RevoluteMotorPeripheral, lock: Boolean) {
    revoluteMotorPeripheral.motor().setLockRequested(lock);
}

fun setMotorAngleMode(revoluteMotorPeripheral: RevoluteMotorPeripheral, enabled: Boolean) {
    revoluteMotorPeripheral.motor().setAngleMode(enabled);
}

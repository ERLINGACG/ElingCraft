package com.erling.erlingcraft.ccapi.info

import dan200.computercraft.api.lua.IComputerSystem
import dev.ryanhcode.sable.Sable
import dev.ryanhcode.sable.sublevel.SubLevel


fun getShipPos(computer: IComputerSystem): Map<String, Any> {
    val helper = Sable.HELPER
    val level =computer.level
    val blockPos= computer.position
    val subLevel = helper.getContaining(level, blockPos) ?: return mapOf(
        "x" to blockPos.x.toDouble(),
        "y" to blockPos.y.toDouble(),
        "z" to blockPos.z.toDouble()
    )
    val subPos=subLevel.logicalPose().position()
    return mapOf(
        "x" to subPos.x,
        "y" to subPos.y,
        "z" to subPos.z
    )
}

fun getSubLevelInfo(computer: IComputerSystem): Map<String, Any> {

    val helper = Sable.HELPER
    val level =computer.level
    val blockPos= computer.position
    val subLevel = helper.getContaining(level, blockPos) ?: return mapOf(
        "yaw" to 0.0,
        "pitch" to 0.0,
        "roll" to 0.0
    )
    return getSubLevelInfo(subLevel)
}

fun getSubLevelInfo(subLevel: SubLevel): Map<String, Any> {
    val quat = subLevel.logicalPose().orientation()

    val x = quat.x
    val y = quat.y
    val z = quat.z
    val w = quat.w

    val yaw = Math.atan2(2.0 * (w * y + x * z), 1.0 - 2.0 * (y * y + z * z))
    val pitch = Math.asin(2.0 * (w * x - y * z))
    val roll = Math.atan2(2.0 * (w * z + x * y), 1.0 - 2.0 * (x * x + y * y))

    val yawDeg = Math.toDegrees(yaw)
    val pitchDeg = Math.toDegrees(pitch)
    val rollDeg = Math.toDegrees(roll)

    return mapOf(
        "yaw" to yawDeg,
        "pitch" to pitchDeg,
        "roll" to rollDeg,
        "quat" to mapOf(
            "x" to x,
            "y" to y,
            "z" to z,
            "w" to w
        )
    )
}

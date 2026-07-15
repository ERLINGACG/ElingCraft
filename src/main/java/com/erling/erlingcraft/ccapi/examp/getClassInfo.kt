package com.erling.erlingcraft.ccapi.examp

import dan200.computercraft.api.lua.IComputerSystem
import net.minecraft.world.level.Level


fun getPos(subLevel: Any): DoubleArray {

    // subLevel.logicalPose()
    val logicalPoseMethod = subLevel.javaClass.getMethod("logicalPose")
    val pose = logicalPoseMethod.invoke(subLevel)


    // pose.position()
    val positionMethod = pose.javaClass.getMethod("position")
    val vec = positionMethod.invoke(pose)

    val xMethod = vec.javaClass.getMethod("x")
    val yMethod = vec.javaClass.getMethod("y")
    val zMethod = vec.javaClass.getMethod("z")
    val x = xMethod.invoke(vec) as Double
    val y = yMethod.invoke(vec) as Double
    val z = zMethod.invoke(vec) as Double

    return doubleArrayOf(x, y, z)
}

fun getCurrentSubLevel(computerSystem: IComputerSystem): Any? {
    val level = computerSystem.level
    val pos = computerSystem.position
    val chunkX = pos.x shr 4
    val chunkZ = pos.z shr 4

    return try {
        val sableClass = Class.forName("dev.ryanhcode.sable.Sable")
        val helperField = sableClass.getDeclaredField("HELPER")
        helperField.isAccessible = true
        val helper = helperField.get(null)

        // 调用 getContaining(Level, int, int)
        val method = helper.javaClass.getDeclaredMethod("getContaining", Level::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
        method.isAccessible = true
        return method.invoke(helper, level, chunkX, chunkZ)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getSubLevelInfo(subLevel: Any): DoubleArray {
    val poseMethod = subLevel.javaClass.getMethod("logicalPose")
    val pose = poseMethod.invoke(subLevel)
    val orientationField = pose.javaClass.getDeclaredField("orientation")
    orientationField.isAccessible = true
    val quat = orientationField.get(pose)

    val x = quat.javaClass.getMethod("x").invoke(quat) as Double
    val y = quat.javaClass.getMethod("y").invoke(quat) as Double
    val z = quat.javaClass.getMethod("z").invoke(quat) as Double
    val w = quat.javaClass.getMethod("w").invoke(quat) as Double

    // YXZ 顺序 (Yaw绕Y, Pitch绕X, Roll绕Z)
    val yaw = Math.atan2(2.0 * (w * y + x * z), 1.0 - 2.0 * (y * y + z * z))
    val pitch = Math.asin(2.0 * (w * x - y * z))
    val roll = Math.atan2(2.0 * (w * z + x * y), 1.0 - 2.0 * (x * x + y * y))

    // 转换为度数
    val yawDeg = Math.toDegrees(yaw)
    val pitchDeg = Math.toDegrees(pitch)
    val rollDeg = Math.toDegrees(roll)

    println("yaw=$yawDeg, pitch=$pitchDeg, roll=$rollDeg")  // 观察
    return doubleArrayOf(rollDeg, pitchDeg, yawDeg)  // 保持 [roll, pitch, yaw] 顺序
}
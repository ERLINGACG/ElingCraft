package com.erling.erlingcraft.ccapi.scan

import com.erling.erlingcraft.ccapi.info.getSubLevelInfo
import com.erling.erlingcraft.ccapi.info.getShipPos
import dan200.computercraft.api.lua.IComputerSystem
import dev.ryanhcode.sable.Sable
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.AABB
import kotlin.collections.forEach


data class  ObjData(
    val dist: Double,
    val data: Map<String, Any>
)

fun getShips(computer: IComputerSystem, radius: Double): List<Map<String, Any>> {

    val pos = getShipPos(computer)
    val x = pos["x"] as Double
    val y = pos["y"] as Double
    val z = pos["z"] as Double
    val boundingBox = dev.ryanhcode.sable.companion.math.BoundingBox3d(
        x - radius,
        y - radius,
        z - radius,
        x + radius,
        y + radius,
        z + radius
    )

    val ships= Sable.HELPER.getAllIntersecting(computer.level, boundingBox)
    val distSqMap= mutableListOf<ObjData>()
    ships.forEach {
        val shipPos = it.logicalPose().position()
        val subLevelInfo = getSubLevelInfo(it)
        val distSq = (shipPos.x - x) * (shipPos.x - x) + (shipPos.y - y) * (shipPos.y - y) +
                     (shipPos.z - z) * (shipPos.z - z)

                distSqMap.add(
                    ObjData(distSq,
                        mapOf(
                            "x" to shipPos.x,
                            "y" to shipPos.y,
                            "z" to shipPos.z,
                            "yaw"   to subLevelInfo["yaw"] as Double,
                            "pitch" to subLevelInfo["pitch"] as Double,
                            "roll"  to subLevelInfo ["roll"] as Double,
                            "quat"  to subLevelInfo ["quat"] as Map<*, *>,
                            "uuid" to it.uniqueId.toString(),
                            "name" to it.name.toString(),
                            "isRemove" to it.isRemoved,
                            "distSq" to distSq
                        )
                    )
                )
    }
    distSqMap.sortBy { it.dist }
    val list = distSqMap.map { it.data }
    return list
}

fun getEntitiesForDetail(computer: IComputerSystem, radius: Double): List<Map<String, Any>> {
    val pos = getShipPos(computer)
    val x = pos["x"] as Double
    val y = pos["y"] as Double
    val z = pos["z"] as Double
    val aabb = AABB(
        x - radius, y - radius, z - radius,
        x + radius, y + radius, z + radius)

    val entities = computer.level.getEntities(null,aabb)
    val distSqMap= mutableListOf<ObjData>()
    entities.forEach {
        val entityPos = it.position()
        val distSq = (entityPos.x - x) * (entityPos.x - x) + (entityPos.y - y) * (entityPos.y - y) +
                     (entityPos.z - z) * (entityPos.z - z)
        if(it.type != EntityType.ITEM) {
            distSqMap.add(ObjData(distSq,
                mapOf(
                    "x" to it.position().x,
                    "y" to it.position().y,
                    "z" to it.position().z,

                    "type" to it.type.toString(),
                    "uuid" to it.uuid.toString(),
                    "name" to it.name.toString(),
                    "isRemove" to it.isRemoved,

                    "vx" to it.deltaMovement.x,
                    "vy" to it.deltaMovement.y,
                    "vz" to it.deltaMovement.z,

                    "xRot" to it.xRot,
                    "yRot" to it.yRot,

                    "eyeY" to it.eyeY,
                    )
                )
            )
        }

    }
    distSqMap.sortBy { it.dist }
    val list = distSqMap.map { it.data }
    return list
}


fun getEntitiesForSimple(computer: IComputerSystem, radius: Double): List<Map<String, Any>> {
    val pos = getShipPos(computer)
    val x = pos["x"] as Double
    val y = pos["y"] as Double
    val z = pos["z"] as Double
    val aabb = AABB(
        x - radius, y - radius, z - radius,
        x + radius, y + radius, z + radius)

    val entities = computer.level.getEntities(null,aabb)
    val list = mutableListOf<Map<String, Any>>()
    entities.forEach {
        if(it.type != EntityType.ITEM) {
                list.add(mapOf(
                    "x" to it.position().x,
                    "y" to it.position().y,
                    "z" to it.position().z,

                    "type" to it.type.toString(),
                    "uuid" to it.uuid.toString(),
                    "name" to it.name.toString(),
                    "isRemove" to it.isRemoved,

                    "vx" to it.deltaMovement.x,
                    "vy" to it.deltaMovement.y,
                    "vz" to it.deltaMovement.z,

                    "xRot" to it.xRot,
                    "yRot" to it.yRot,

                    "eyeY" to it.eyeY,
                    "aabb" to doubleArrayOf(
                        it.boundingBox.minX, it.boundingBox.maxX,
                        it.boundingBox.minY, it.boundingBox.maxY,
                        it.boundingBox.minZ, it.boundingBox.maxZ
                    )
                )
            )
        }
    }
    return list
}

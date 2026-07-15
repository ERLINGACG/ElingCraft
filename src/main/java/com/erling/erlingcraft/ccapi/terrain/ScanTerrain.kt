package com.erling.erlingcraft.ccapi.terrain

import dan200.computercraft.api.lua.IComputerSystem
import dan200.computercraft.api.lua.LuaException
import dev.ryanhcode.sable.Sable
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.Level

private const val MAX_HEIGHT_MAP_AREA = 16384  // 128x128
private const val MAX_SCAN_RADIUS = 32.0
private const val SYNC_LIMIT = 50000           // max iterations before splitting to async

// ── Scan context (sublevel-aware) ────────────────────────────────────────

private data class ScanContext(
    val level: Level,
    val originX: Double,
    val originY: Double,
    val originZ: Double
)

private fun resolveScanContext(computer: IComputerSystem): ScanContext {
    val level = computer.level
    val subLevel = Sable.HELPER.getContaining(level, computer.position)
    if (subLevel != null) {
        val shipPos = subLevel.logicalPose().position()
        return ScanContext(subLevel.level, shipPos.x, shipPos.y, shipPos.z)
    }
    val pos = computer.position
    return ScanContext(level, 0.0, 0.0, 0.0)
}

// ── Pending scan state (stored on ScanTerrain.pendingScan) ──────────────

data class PendingScan(
    val type: String,               // "heightmap" | "radius"
    val columns: List<Any>,         // remaining columns (Col or P)
    val positions: MutableList<Map<String, Any>>,
    val stats: MutableMap<String, Int>,
    val mPos: BlockPos.MutableBlockPos,
    val maxY: Int,
    val minY: Int,
    // For radius scans — sortable data list
    val dataList: MutableList<ObjData>?
)

// ── Work items ───────────────────────────────────────────────────────────

private data class Col(val wx: Int, val wz: Int)
private data class P(val x: Int, val y: Int, val z: Int, val distSq: Double)
data class ObjData(val dist: Double, val data: Map<String, Any>)

// ── scanHeightMap ────────────────────────────────────────────────────────

fun scanHeightMap(
    computer: IComputerSystem,
    api: Any,                        // ScanTerrain instance
    x1: Int, z1: Int, x2: Int, z2: Int
): Map<String, Any> {
    val minX = minOf(x1, x2); val maxX = maxOf(x1, x2)
    val minZ = minOf(z1, z2); val maxZ = maxOf(z1, z2)
    val area = (maxX - minX + 1) * (maxZ - minZ + 1)
    if (area > MAX_HEIGHT_MAP_AREA)
        throw LuaException("scan area too large: $area columns (max $MAX_HEIGHT_MAP_AREA)")

    val ctx = resolveScanContext(computer)
    val offsetX = ctx.originX.toInt()
    val offsetZ = ctx.originZ.toInt()
    val minY = ctx.level.minBuildHeight
    val maxY = ctx.level.maxBuildHeight - 1

    // Build column list
    val columns = mutableListOf<Col>()
    for (x in minX..maxX) for (z in minZ..maxZ) columns.add(Col(x + offsetX, z + offsetZ))

    val mPos = BlockPos.MutableBlockPos()
    val positions = mutableListOf<Map<String, Any>>()
    val stats = mutableMapOf<String, Int>()

    return scanHeightMapChunked(ctx, columns, mPos, minY, maxY, positions, stats, api)
}

// ── scanRadius ───────────────────────────────────────────────────────────

fun scanRadius(
    computer: IComputerSystem,
    api: Any,
    radius: Double
): Map<String, Any> {
    if (radius > MAX_SCAN_RADIUS) throw LuaException("radius too large: $radius (max $MAX_SCAN_RADIUS)")
    if (radius <= 0) throw LuaException("radius must be positive: $radius")

    val ctx = resolveScanContext(computer)
    val compPos = computer.position
    val centerX = ctx.originX + compPos.x
    val centerY = ctx.originY + compPos.y
    val centerZ = ctx.originZ + compPos.z

    val intR = radius.toInt()
    val rSq = radius * radius
    val yMin = maxOf(ctx.level.minBuildHeight, centerY.toInt() - intR)
    val yMax = minOf(ctx.level.maxBuildHeight - 1, centerY.toInt() + intR)

    // Build point list
    val points = mutableListOf<P>()
    for (x in (centerX.toInt() - intR)..(centerX.toInt() + intR)) {
        val dx = x - centerX
        for (y in yMin..yMax) {
            val dy = y - centerY
            for (z in (centerZ.toInt() - intR)..(centerZ.toInt() + intR)) {
                val dz = z - centerZ
                val dsq = dx * dx + dy * dy + dz * dz
                if (dsq <= rSq) points.add(P(x, y, z, dsq))
            }
        }
    }

    val mPos = BlockPos.MutableBlockPos()
    val dataList = mutableListOf<ObjData>()
    val stats = mutableMapOf<String, Int>()

    return scanRadiusChunked(ctx, points, mPos, dataList, stats, api)
}

// ── Chunked iteration: heightmap ─────────────────────────────────────────

private fun scanHeightMapChunked(
    ctx: ScanContext,
    columns: List<Col>,
    mPos: BlockPos.MutableBlockPos,
    minY: Int, maxY: Int,
    positions: MutableList<Map<String, Any>>,
    stats: MutableMap<String, Int>,
    api: Any
): Map<String, Any> {
    val deadline = System.nanoTime() / 1_000_000_000.0 + 2.0  // 2s fast path

    for ((idx, col) in columns.withIndex()) {
        if (idx >= SYNC_LIMIT || (idx > 0 && (idx and 4095) == 0 && System.nanoTime() / 1_000_000_000.0 > deadline)) {
            // Save state for continuation
            val pending = PendingScan("heightmap", columns.subList(idx, columns.size) as List<Any>,
                positions, stats, mPos, maxY, minY, null)
            setPending(api, pending)
            return mapOf("_partial" to true, "_remaining" to (columns.size - idx),
                "positions" to positions, "stats" to stats)
        }
        for (y in maxY downTo minY) {
            mPos.set(col.wx, y, col.wz)
            val state = ctx.level.getBlockState(mPos)
            if (!state.isAir) {
                val bt = BuiltInRegistries.BLOCK.getKey(state.block).toString()
                positions.add(mapOf("x" to col.wx, "z" to col.wz, "y" to y, "block_type" to bt))
                stats[bt] = (stats[bt] ?: 0) + 1
                break
            }
        }
    }
    clearPending(api)
    return mapOf("positions" to positions, "stats" to stats)
}

// ── Chunked iteration: radius ────────────────────────────────────────────

private fun scanRadiusChunked(
    ctx: ScanContext,
    points: List<P>,
    mPos: BlockPos.MutableBlockPos,
    dataList: MutableList<ObjData>,
    stats: MutableMap<String, Int>,
    api: Any
): Map<String, Any> {
    val deadline = System.nanoTime() / 1_000_000_000.0 + 2.0

    for ((idx, p) in points.withIndex()) {
        if (idx >= SYNC_LIMIT || (idx > 0 && (idx and 4095) == 0 && System.nanoTime() / 1_000_000_000.0 > deadline)) {
            val pending = PendingScan("radius", points.subList(idx, points.size) as List<Any>,
                mutableListOf(), stats, mPos, 0, 0, dataList)
            setPending(api, pending)
            // Return sorted so far
            dataList.sortBy { it.dist }
            return mapOf("_partial" to true, "_remaining" to (points.size - idx),
                "positions" to dataList.map { it.data }, "stats" to stats)
        }
        mPos.set(p.x, p.y, p.z)
        val state = ctx.level.getBlockState(mPos)
        if (state.isAir) continue
        val bt = BuiltInRegistries.BLOCK.getKey(state.block).toString()
        val dist = kotlin.math.sqrt(p.distSq)
        dataList.add(ObjData(dist, mapOf(
            "x" to p.x, "y" to p.y, "z" to p.z, "block_type" to bt, "dist" to dist)))
        stats[bt] = (stats[bt] ?: 0) + 1
    }

    clearPending(api)
    dataList.sortBy { it.dist }
    return mapOf("positions" to dataList.map { it.data }, "stats" to stats)
}

// ── Continuation ─────────────────────────────────────────────────────────

fun continueScan(computer: IComputerSystem, api: Any): Map<String, Any> {
    val pending = getPending(api) ?: return mapOf("error" to "no pending scan")

    val ctx = resolveScanContext(computer)

    return when (pending.type) {
        "heightmap" -> {
            val cols = pending.columns.filterIsInstance<Col>()
            scanHeightMapChunked(ctx, cols, pending.mPos, pending.minY, pending.maxY,
                pending.positions, pending.stats, api)
        }
        "radius" -> {
            val pts = pending.columns.filterIsInstance<P>()
            scanRadiusChunked(ctx, pts, pending.mPos, pending.dataList!!, pending.stats, api)
        }
        else -> mapOf("error" to "unknown pending type: ${pending.type}")
    }
}

// ── Pending state access via reflection (no Java dependency) ─────────────

private fun setPending(api: Any, pending: PendingScan) {
    try { api.javaClass.getDeclaredField("pendingScan").set(api, pending) } catch (_: Exception) {}
}
private fun getPending(api: Any): PendingScan? {
    return try { api.javaClass.getDeclaredField("pendingScan").get(api) as? PendingScan } catch (_: Exception) { null }
}
private fun clearPending(api: Any) {
    try { api.javaClass.getDeclaredField("pendingScan").set(api, null) } catch (_: Exception) {}
}
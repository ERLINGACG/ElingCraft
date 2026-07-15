package com.erling.erlingcraft.peripheral.proxy

import com.erling.erlingcraft.block_entity.ProxyBlockEntity
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.peripheral.IPeripheral

fun getPeripheral(proxyBlockEntity: ProxyBlockEntity,name: String): IPeripheral {
    return proxyBlockEntity.peripherals[name] ?: throw LuaException("Proxy Target not found")
}

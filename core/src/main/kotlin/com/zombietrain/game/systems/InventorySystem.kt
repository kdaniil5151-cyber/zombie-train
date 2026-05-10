package com.zombietrain.game.systems

/**
 * Система инвентаря (4 основных слота + рюкзаки)
 */
class InventorySystem {
    // Основной инвентарь - 4 слота (карманы)
    val mainSlots = Array(4) { SlotItem() }
    
    // Рюкзаки
    val backpackSlots = mutableListOf<Backpack>()
    
    fun addItem(item: SlotItem): Boolean {
        // Пытаемся добавить в основной инвентарь
        for (slot in mainSlots) {
            if (slot.isEmpty()) {
                slot.item = item
                return true
            }
        }
        
        // Если не поместилось, пытаемся добавить в рюкзак
        for (backpack in backpackSlots) {
            if (backpack.addItem(item)) {
                return true
            }
        }
        
        return false
    }
    
    fun getInventorySize(): Int {
        return mainSlots.size + backpackSlots.sumOf { it.slots.size }
    }
    
    fun moveItem(from: Pair<Int, Int>, to: Pair<Int, Int>) {
        // from.first = 0 для основного инвентаря, 1+ для рюкзаков
        // from.second = индекс слота
    }
}

/**
 * Класс рюкзака с переменным размером
 */
class Backpack(val size: Int) {
    val slots = Array(size) { SlotItem() }
    
    fun addItem(item: SlotItem): Boolean {
        for (slot in slots) {
            if (slot.isEmpty()) {
                slot.item = item
                return true
            }
        }
        return false
    }
    
    fun isFull(): Boolean {
        return slots.all { !it.isEmpty() }
    }
}

/**
 * Элемент слота инвентаря
 */
class SlotItem {
    var item: Weapon? = null
    var quantity = 1
    
    fun isEmpty(): Boolean {
        return item == null
    }
}

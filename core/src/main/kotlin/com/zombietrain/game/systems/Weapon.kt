package com.zombietrain.game.systems

import com.zombietrain.game.entity.Player
import com.zombietrain.game.entity.Zombie

/**
 * Система оружия
 */
data class Weapon(
    val name: String,
    val damage: Float,
    val ammo: Int,
    val fireRate: Float
) {
    var currentAmmo = ammo
    
    fun use(player: Player, zombies: List<Zombie>) {
        if (currentAmmo <= 0) return
        
        // Наносим урон близлежащим зомби
        for (zombie in zombies) {
            if (player.distanceTo(zombie) < 150f) {
                zombie.takeDamage(damage)
            }
        }
        
        currentAmmo--
    }
    
    fun reload(amount: Int) {
        currentAmmo = (currentAmmo + amount).coerceAtMost(ammo)
    }
    
    fun canUse(): Boolean {
        return currentAmmo > 0
    }
}

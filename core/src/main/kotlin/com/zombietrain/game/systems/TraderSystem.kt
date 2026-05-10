package com.zombietrain.game.systems

import com.zombietrain.game.entity.Player
import com.zombietrain.game.entity.Wagon

/**
 * Система торговца - появляется каждые 5 вагонов
 */
class TraderSystem {
    private var currentTrader: Trader? = null
    
    fun spawnTrader(wagon: Wagon) {
        wagon.hasTrader = true
        currentTrader = Trader()
    }
    
    fun openTrade(player: Player, inventory: InventorySystem) {
        if (currentTrader == null) return
        
        // Открываем торговый интерфейс
        currentTrader?.showTrade(player, inventory)
    }
}

/**
 * Класс торговца (как в Minecraft)
 */
class Trader {
    private val tradeOffers = mutableListOf<TradeOffer>()
    
    init {
        // Инициализируем торговые предложения
        tradeOffers.add(TradeOffer(
            playerItem = "Medkit",
            playerQuantity = 1,
            traderItem = Weapon("Пистолет", 15f, 100, 0.5f),
            traderQuantity = 1
        ))
        
        tradeOffers.add(TradeOffer(
            playerItem = "Gold Coin",
            playerQuantity = 5,
            traderItem = Weapon("Дробовик", 30f, 20, 1.5f),
            traderQuantity = 1
        ))
    }
    
    fun showTrade(player: Player, inventory: InventorySystem) {
        // Показываем торговые предложения
        for ((index, offer) in tradeOffers.withIndex()) {
            println("[$index] ${offer.playerQuantity}x ${offer.playerItem} -> ${offer.traderQuantity}x ${offer.traderItem.name}")
        }
    }
    
    fun executeTrade(offer: TradeOffer, player: Player): Boolean {
        // Проверяем есть ли нужные предметы
        // Выполняем обмен
        player.weapons.add(offer.traderItem)
        return true
    }
}

/**
 * Торговое предложение
 */
data class TradeOffer(
    val playerItem: String,
    val playerQuantity: Int,
    val traderItem: Weapon,
    val traderQuantity: Int
)

package com.example.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object TradingDeck : AppRoute

    @Serializable
    data object Markets : AppRoute

    @Serializable
    data object Portfolio : AppRoute

    @Serializable
    data object Ranks : AppRoute

    @Serializable
    data object Audio : AppRoute

    @Serializable
    data object Wallet : AppRoute

    @Serializable
    data object LockscreenAlert : AppRoute
}

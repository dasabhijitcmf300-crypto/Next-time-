package com.example

import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object HomeRoute

@Serializable
object WalletRoute

@Serializable
object AddAppRoute

@Serializable
data class RewardAdRoute(val packageName: String, val appName: String)

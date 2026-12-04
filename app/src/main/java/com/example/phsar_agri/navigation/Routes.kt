package com.example.phsar_agri.navigation

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val MARKET_PRICES = "market_prices"
    const val SELL = "sell"
    const val CHAT = "chat"
    const val PROFILE = "profile"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SWITCH_ROLE = "switch_role"
    const val EDIT_PROFILE = "edit_profile"
    const val LANGUAGE = "language"
    const val HELP = "help"

    // Sell
    const val POST_PRODUCT = "post_product"
    const val MY_PRODUCTS = "my_products"
    const val PRODUCT_PUBLISHED = "product_published/{cropId}"
    fun productPublished(cropId: String) = "product_published/$cropId"
    const val EDIT_PRODUCT = "edit_product/{cropId}"
    fun editProduct(cropId: String) = "edit_product/$cropId"

    // Browse
    const val PRODUCT_DETAILS = "product_details/{cropId}"
    fun productDetails(cropId: String) = "product_details/$cropId"
    const val FARMER_PROFILE = "farmer_profile/{farmerId}"
    fun farmerProfile(farmerId: String) = "farmer_profile/$farmerId"

    // Chat: one conversation with another user
    const val CONVERSATION = "conversation/{otherUserId}"
    fun conversation(otherUserId: String) = "conversation/$otherUserId"
}
package com.example.phsar_agri.data.model
//// Stores fixed options such as categories, units, and provinces.
object CropOptions {

    /** Matches the category chips on Home (Figma): All, Vegetables, Fruits, Rice */
    val categories = listOf("Vegetables", "Fruits", "Rice", "Other")

    /** Units for price and quantity */
    val units = listOf("kg", "bunch", "piece", "sack", "box")

    /** Cambodia's 25 provinces (product location + the location filter on Home) */
    val provinces = listOf(
        "Phnom Penh", "Banteay Meanchey", "Battambang", "Kampong Cham", "Kampong Chhnang",
        "Kampong Speu", "Kampong Thom", "Kampot", "Kandal", "Kep",
        "Koh Kong", "Kratie", "Mondulkiri", "Oddar Meanchey", "Pailin",
        "Preah Sihanouk", "Preah Vihear", "Prey Veng", "Pursat", "Ratanakiri",
        "Siem Reap", "Stung Treng", "Svay Rieng", "Takeo", "Tbong Khmum"
    )

    const val MAX_PHOTOS = 5
}
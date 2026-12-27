package com.example.phsar_agri.ui.components
// Formats crop prices and available quantities.


import com.example.phsar_agri.data.model.Crop
import java.util.Locale

/** "$0.80 / kg" */
fun Crop.priceLabel(): String =
    "$" + String.format(Locale.US, "%.2f", price) + " / " + priceUnit

/** "120 kg available" (no ".0" for whole numbers) */
fun Crop.quantityLabel(): String {
    val amount = if (quantity % 1.0 == 0.0) quantity.toLong().toString() else quantity.toString()
    return "$amount $quantityUnit available"
}
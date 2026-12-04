package com.example.phsar_agri.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.CropOptions
import com.example.phsar_agri.ui.components.PrimaryButton
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextPrimary
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

@Composable
fun FilterProductsScreen(
    initial: ProductFilters,
    previewCount: (ProductFilters) -> Int,
    onApply: (ProductFilters) -> Unit,
    onBack: () -> Unit
) {
    // A "draft" copy: nothing changes on Home until the user taps Show
    var category by remember { mutableStateOf(initial.category) }
    var province by remember { mutableStateOf(initial.province) }
    var minText by remember { mutableStateOf(initial.minPrice?.toPlainText().orEmpty()) }
    var maxText by remember { mutableStateOf(initial.maxPrice?.toPlainText().orEmpty()) }
    var sort by remember { mutableStateOf(initial.sort) }

    val minPrice = minText.trim().toDoubleOrNull()
    val maxPrice = maxText.trim().toDoubleOrNull()
    val priceError = when {
        minText.isNotBlank() && minPrice == null -> "Enter a valid minimum price."
        maxText.isNotBlank() && maxPrice == null -> "Enter a valid maximum price."
        minPrice != null && maxPrice != null && minPrice > maxPrice ->
            "Minimum price can't be higher than maximum price."
        else -> null
    }

    val draft = ProductFilters(category, province, minPrice, maxPrice, sort)
    val count = previewCount(draft)

    Column(Modifier.fillMaxSize()) {
        // ----- Top bar -----
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
            }
            Text("Filter products", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilterDropdown(
                label = "Category",
                value = category,
                options = listOf(ALL_CATEGORIES) + CropOptions.categories,
                onSelect = { category = it }
            )

            FilterDropdown(
                label = "Province",
                value = province,
                options = listOf(ALL_PROVINCES) + CropOptions.provinces,
                onSelect = { province = it }
            )

            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PriceField(
                        label = "Min price (USD)",
                        value = minText,
                        placeholder = "0.00",
                        onValueChange = { minText = it },
                        modifier = Modifier.weight(1f)
                    )
                    PriceField(
                        label = "Max price (USD)",
                        value = maxText,
                        placeholder = "Any",
                        onValueChange = { maxText = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                priceError?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }

            FilterDropdown(
                label = "Sort by",
                value = sort.label,
                options = SortOption.entries.map { it.label },
                onSelect = { label -> sort = SortOption.entries.first { it.label == label } }
            )

            Text(
                "Prices are per unit (kg, bunch, sack…). Contact the farmer to confirm what's available.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            PrimaryButton(
                text = when {
                    priceError != null -> "Check the price range"
                    count == 0 -> "No products match"
                    count == 1 -> "Show 1 product"
                    else -> "Show $count products"
                },
                onClick = { if (priceError == null) onApply(draft) }
            )

            OutlinedButton(
                onClick = {
                    category = ALL_CATEGORIES
                    province = ALL_PROVINCES
                    minText = ""
                    maxText = ""
                    sort = SortOption.NEWEST
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderLight),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Reset filters", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------- Small helpers (only used on this screen) ----------

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, color = TextPrimary)
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceWhite,
    unfocusedContainerColor = SurfaceWhite,
    unfocusedBorderColor = BorderLight
)

@Composable
private fun PriceField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextTertiary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FilterDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        FieldLabel(label)
        Spacer(Modifier.height(6.dp))
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = {
                    Icon(
                        painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.rotate(if (expanded) 270f else 90f)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            // Invisible layer on top so the whole field opens the menu
            Box(
                Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/** 0.5 -> "0.5", 2.0 -> "2" */
private fun Double.toPlainText(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
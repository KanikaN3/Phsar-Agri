package com.example.phsar_agri.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.theme.AccentSurface
import com.example.phsar_agri.ui.theme.TextSecondary

data class BottomNavItem(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
)

/**
 * Guest & Buyer: Home, Market Prices, Chat, Profile
 * Farmer:        Home, Market Prices, Sell, Chat, Profile
 */
fun bottomNavItems(isFarmer: Boolean): List<BottomNavItem> = buildList {
    add(BottomNavItem(Routes.HOME, "Home", R.drawable.ic_nav_home))
    add(BottomNavItem(Routes.MARKET_PRICES, "Market Prices", R.drawable.ic_nav_market))
    if (isFarmer) add(BottomNavItem(Routes.SELL, "Sell", R.drawable.ic_nav_sell))
    add(BottomNavItem(Routes.CHAT, "Chat", R.drawable.ic_nav_chat))
    add(BottomNavItem(Routes.PROFILE, "Profile", R.drawable.ic_nav_profile))
}

/** Floating rounded bar, matching the Figma design. */
@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onItemClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()                       // stay above the gesture bar
            .padding(horizontal = 16.dp, vertical = 8.dp), // space around → "floating"
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,          // white
        shadowElevation = 2.dp                              // soft shadow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items.forEach { item ->
                NavItem(
                    item = item,
                    selected = currentRoute == item.route,
                    onClick = { onItemClick(item.route) },
                    modifier = Modifier.weight(1f)          // every tab gets equal width
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) MaterialTheme.colorScheme.primary else TextSecondary

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            // selectable = clickable + tells screen readers "this tab is selected"
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Light-green pill behind the selected icon
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .background(
                    color = if (selected) AccentSurface else Color.Transparent,
                    shape = RoundedCornerShape(50)   // 50% corners = pill shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(item.iconRes),
                contentDescription = null,           // the Text label below already describes it
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
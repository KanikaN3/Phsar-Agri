package com.example.phsar_agri.ui.screens.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.R
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.ui.components.SecondaryButton
import com.example.phsar_agri.ui.components.UserAvatar
import com.example.phsar_agri.ui.screens.settings.AppLanguage
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.example.phsar_agri.ui.theme.TextSecondary
import com.example.phsar_agri.ui.theme.TextTertiary

/** Same layout for Farmer and Buyer (your requirement) — only the data differs. */
@Composable
fun ProfileScreen(
    user: User?,
    onSwitchRole: () -> Unit,
    onEditProfile: () -> Unit,
    onPublicProfile: () -> Unit,
    onLanguage: () -> Unit,
    onHelp: () -> Unit,
    onLogout: () -> Unit
) {
    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Only farmers have a public profile (with products and reviews)
    val isFarmer = UserRole.FARMER in user.roles

    // "farmer" → Farmer / កសិករ
    val roleName = when (user.activeRole) {
        UserRole.FARMER -> stringResource(R.string.role_farmer)
        UserRole.BUYER -> stringResource(R.string.role_buyer)
        else -> user.activeRole.replaceFirstChar { it.uppercase() }
    }

    // Shown on the right of the Language row
    val languageName = if (AppLanguage.current() == AppLanguage.KHMER) "ខ្មែរ" else "English"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            stringResource(R.string.profile_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(20.dp))

        // ----- Photo, name, contact -----
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UserAvatar(name = user.name, imageUrl = user.profileImageUrl, size = 80.dp)
            Spacer(Modifier.height(12.dp))
            Text(user.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            // Phone users have no email → don't show an empty line
            if (user.email.isNotBlank()) {
                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Text(
                stringResource(
                    R.string.phone_label,
                    user.phoneNumber.ifBlank { stringResource(R.string.not_added) }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (user.location.isNotBlank()) {
                Text(user.location, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(20.dp))

        // ----- Current role card -----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceWhite)
                .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.current_role),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = roleName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(text = stringResource(R.string.switch_role), onClick = onSwitchRole)
        }
        Spacer(Modifier.height(16.dp))

        // ----- Menu -----
        MenuRow(R.drawable.ic_edit, stringResource(R.string.edit_profile), value = null, onClick = onEditProfile)
        Spacer(Modifier.height(10.dp))
        if (isFarmer) {
            MenuRow(
                R.drawable.ic_nav_profile,
                stringResource(R.string.my_public_profile),
                value = null,
                onClick = onPublicProfile
            )
            Spacer(Modifier.height(10.dp))
        }
        MenuRow(R.drawable.ic_language, stringResource(R.string.language), value = languageName, onClick = onLanguage)
        Spacer(Modifier.height(10.dp))
        MenuRow(R.drawable.ic_help, stringResource(R.string.help_support), value = null, onClick = onHelp)
        Spacer(Modifier.height(16.dp))

        // ----- Log out -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceWhite)
                .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onLogout)
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.log_out),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** One row: icon · title · (value) · › */
@Composable
private fun MenuRow(
    @DrawableRes iconRes: Int,
    title: String,
    value: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}
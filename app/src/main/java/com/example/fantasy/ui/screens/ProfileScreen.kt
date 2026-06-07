package com.example.fantasy.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fantasy.R
import com.example.fantasy.ui.theme.AppThemeMode
import com.example.fantasy.ui.theme.FantasyDimens
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.theme.FantasyThemeExtras
import com.example.fantasy.ui.theme.GoldBadgeBackground
import com.example.fantasy.ui.viewmodel.ProfileUiState
import com.example.fantasy.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileRoute(
    modifier: Modifier = Modifier,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ProfileScreen(
        uiState = uiState,
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange,
        onLogout = viewModel::logout,
        onSwitchUser = {},
        onScheduleReminder = viewModel::scheduleTeamReminder,
        modifier = modifier
    )
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onLogout: () -> Unit,
    onSwitchUser: () -> Unit,
    onScheduleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = FantasyDimens.screenHorizontalPadding, vertical = FantasyDimens.screenVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileHeader(
                onSwitchUser = onSwitchUser,
                onLogout = onLogout
            )

            Spacer(modifier = Modifier.height(30.dp))

            AvatarSection()

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = uiState.name,
                color = colorScheme.onBackground,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = GoldBadgeBackground,
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = null,
                        tint = GoldBadgeText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiState.rank,
                        color = GoldBadgeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            ThemeSelector(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )

            Spacer(modifier = Modifier.height(24.dp))

            NotificationsSection(onScheduleReminder = onScheduleReminder)

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    value = uiState.totalPoints.toString(),
                    label = stringResource(R.string.profile_total_points),
                    icon = Icons.Default.MilitaryTech,
                    valueColor = colorScheme.onSurface,
                    labelColor = colorScheme.onSurface.copy(alpha = 0.72f)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    value = stringResource(R.string.profile_global_position_value, uiState.globalPosition),
                    label = stringResource(R.string.profile_global_position),
                    icon = Icons.Default.Shield,
                    valueColor = uiColors.accent,
                    labelColor = uiColors.accent.copy(alpha = 0.82f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = uiColors.accent,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = stringResource(R.string.profile_edit_button),
                    fontWeight = FontWeight.Bold
                )
            }

        }
    }
}

@Composable
private fun ProfileHeader(
    onSwitchUser: () -> Unit,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.profile_title),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End
        ) {
            HeaderActionButton(
                icon = Icons.Default.ManageAccounts,
                contentDescription = stringResource(R.string.profile_switch_user_button),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                containerColor = FantasyThemeExtras.colors.overlaySubtle,
                borderColor = FantasyThemeExtras.colors.overlayMedium,
                onClick = onSwitchUser
            )
            Spacer(modifier = Modifier.width(12.dp))
            HeaderActionButton(
                icon = Icons.AutoMirrored.Filled.Logout,
                contentDescription = stringResource(R.string.profile_logout_button),
                tint = LogoutAccent,
                containerColor = LogoutAccent.copy(alpha = 0.14f),
                borderColor = LogoutAccent.copy(alpha = 0.34f),
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun HeaderActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(52.dp),
        shape = CircleShape,
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun AvatarSection() {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Box(
        modifier = Modifier.size(FantasyDimens.profileAvatarSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            GoldGlow.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .size(FantasyDimens.profileAvatarInnerSize)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(GoldBadgeText, GoldGlow)))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(colorScheme.background)
                    .border(1.dp, uiColors.overlayMedium, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.profile_avatar_content_description),
                    tint = colorScheme.onBackground,
                    modifier = Modifier.size(FantasyDimens.profileAvatarIconSize)
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Card(
        modifier = modifier.heightIn(min = 220.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(FantasyDimens.cardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(CircleShape)
                    .background(uiColors.overlaySubtle)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 42.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label.uppercase(),
                color = labelColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.profile_theme_title),
            color = colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(uiColors.card)
                .border(1.dp, uiColors.overlayMedium, RoundedCornerShape(28.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeSegment(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.profile_theme_light),
                icon = Icons.Default.LightMode,
                selected = themeMode == AppThemeMode.Light,
                onClick = { onThemeModeChange(AppThemeMode.Light) }
            )
            ThemeSegment(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.profile_theme_dark),
                icon = Icons.Default.DarkMode,
                selected = themeMode == AppThemeMode.Dark,
                onClick = { onThemeModeChange(AppThemeMode.Dark) }
            )
        }
    }
}

@Composable
private fun ThemeSegment(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) uiColors.overlaySubtle else Color.Transparent,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) uiColors.accent else colorScheme.onSurface.copy(alpha = 0.42f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = if (selected) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.42f),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun NotificationsSection(
    onScheduleReminder: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onScheduleReminder()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.profile_notifications_title),
            color = colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onScheduleReminder()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(FantasyDimens.buttonCornerRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = uiColors.card,
                contentColor = colorScheme.onSurface
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, uiColors.overlayMedium)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = uiColors.accent,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = stringResource(R.string.profile_notifications_button),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        ProfileScreen(
            uiState = ProfileUiState(
                name = "Facundo Pyznar",
                rank = "Gold Manager",
                totalPoints = 1248,
                globalPosition = 37
            ),
            themeMode = AppThemeMode.Dark,
            onThemeModeChange = {},
            onLogout = {},
            onSwitchUser = {},
            onScheduleReminder = {}
        )
    }
}

private val GoldGlow
    @Composable get() = FantasyThemeExtras.colors.accent

private val GoldBadgeText
    @Composable get() = FantasyThemeExtras.colors.accent

private val CardBackground
    @Composable get() = FantasyThemeExtras.colors.card

private val LogoutAccent = Color(0xFFFF6B6B)

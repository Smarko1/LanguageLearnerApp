package com.smarko.languageLearner.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarko.languageLearner.viewmodel.AuthViewModel
import com.smarko.languageLearner.viewmodel.UserViewModel

data class BadgeUI(val emoji: String, val title: String, val isUnlocked: Boolean)

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, userViewModel: UserViewModel) {
    val user by userViewModel.user.collectAsState()
    val authUser by authViewModel.user.collectAsState()

    val currentProgress = userViewModel.getCurrentProgress()
    val level = (currentProgress.xp / 100) + 1
    val progressInLevel = (currentProgress.xp % 100).toFloat() / 100f

    val displayUsername = if (user.username.isNotEmpty()) user.username else (authUser?.email?.substringBefore("@") ?: "Felhasználó")

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val currentFlag = when (user.selectedLanguage) {
        "Angol" -> "🇬🇧"
        "Francia" -> "🇫🇷"
        else -> "🏳️"
    }

    val badges = listOf(
        BadgeUI("🌱", "Első lépés", currentProgress.xp > 0),
        BadgeUI("🔥", "3 Napos Széria", true),
        BadgeUI("⭐", "5. Szint", level >= 5),
        BadgeUI("🏆", "10. Szint", level >= 10),
        BadgeUI("🌍", "Poliglott", false)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-8).dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { showLanguageDialog = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Nyelvek", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            IconButton(onClick = { showSettingsDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Beállítások",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = displayUsername,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "$currentFlag ${user.selectedLanguage} szint: $level",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Összes XP: ${currentProgress.xp}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Következő szinthez:", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progressInLevel },
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.tertiaryContainer,
            strokeCap = StrokeCap.Round
        )

        Text(
            text = "${currentProgress.xp % 100} / 100 XP",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Jelvények",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(badges) { badge ->
                BadgeCard(badge = badge)
            }
        }
    }
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Válassz nyelvet", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column {
                    TextButton(onClick = { userViewModel.changeLanguage("Angol"); showLanguageDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🇬🇧 Angol ${if (user.selectedLanguage == "Angol") "(Kiválasztva)" else ""}", fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = { userViewModel.changeLanguage("Francia"); showLanguageDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🇫🇷 Francia ${if (user.selectedLanguage == "Francia") "(Kiválasztva)" else ""}", fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Hamarosan érkezik:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp))
                    listOf("🇩🇪 Német", "🇪🇸 Spanyol", "🇮🇹 Olasz").forEach { lang ->
                        TextButton(onClick = { }, modifier = Modifier.fillMaxWidth(), enabled = false) {
                            Text(text = lang, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Bezárás") } },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Beállítások", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sötét mód", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Switch(checked = false, onCheckedChange = null, enabled = false)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = { showSettingsDialog = false; authViewModel.signOut() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kijelentkezés", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("Kész") } },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun BadgeCard(badge: BadgeUI) {
    ElevatedCard(
        modifier = Modifier
            .size(100.dp, 100.dp)
            .alpha(if (badge.isUnlocked) 1f else 0.4f),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (badge.isUnlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = badge.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = badge.title,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
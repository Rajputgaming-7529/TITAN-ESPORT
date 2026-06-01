package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Calendar
import com.example.ui.theme.TitanEsportTheme
import com.example.ui.theme.*

// Data representation for team players
data class PlayerInfo(
    val id: String,
    val ign: String, // TE-Rajput, etc.
    val roleName: String, // PRIMARY RUSHER, etc.
    val realName: String,
    val mainWeapon: String,
    val secondaryWeapon: String,
    val kdRatio: Double,
    val headshotRate: String,
    val playstyle: String,
    val details: String,
    val highlightAward: String,
    val tacticalIndex: Float, // 0f to 1f
    val aimIndex: Float,
    val speedIndex: Float
)

// Data representation for upcoming events
data class TournamentInfo(
    val id: String,
    val name: String,
    val dateDisplay: String,
    val month: Int, // 1-indexed (6 for June)
    val day: Int,
    val year: Int,
    val badgeIcon: ImageVector,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TitanEsportTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    containerColor = DeepSpaceObsidian
                ) { innerPadding ->
                    TitanEsportsApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun TitanEsportsApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    // Shared Preferences for persisting active subscription notifications
    val sharedPrefs = remember {
        context.getSharedPreferences("titan_reminders", Context.MODE_PRIVATE)
    }
    
    // State of scheduled reminders
    var activeReminders by remember {
        mutableStateOf(
            setOf(
                "scrims" to sharedPrefs.getBoolean("reminder_scrims", false),
                "clash" to sharedPrefs.getBoolean("reminder_clash", false),
                "league" to sharedPrefs.getBoolean("reminder_league", false)
            ).filter { it.second }.map { it.first }.toSet()
        )
    }

    // Selected player for detail modal dialog
    var selectedPlayer by remember { mutableStateOf<PlayerInfo?>(null) }

    // Roster of official players
    val teamRoster = remember {
        listOf(
            PlayerInfo(
                id = "rajput",
                ign = "TE–Rᴀᴊᴘᴜᴛ",
                roleName = "PRIMARY RUSHER",
                realName = "Harsh Rajput",
                mainWeapon = "M416",
                secondaryWeapon = "AKM",
                kdRatio = 4.8,
                headshotRate = "38.5%",
                playstyle = "Aggressive Close Range Entry",
                details = "Front-line assault leader responsible for breach operations. Known for lightning reflex entry-frags and supreme high-pressure composure.",
                highlightAward = "🏆 MVP Gujarat Scrims 2025",
                tacticalIndex = 0.85f,
                aimIndex = 0.95f,
                speedIndex = 0.98f
            ),
            PlayerInfo(
                id = "storm",
                ign = "TE–Sᴛᴏʀᴍ",
                roleName = "ALL ROUNDER + FOUNDER",
                realName = "Sanjay Storm",
                mainWeapon = "M416",
                secondaryWeapon = "Beryl M762",
                kdRatio = 4.2,
                headshotRate = "42.0%",
                playstyle = "Tactical IGL / Coordinator",
                details = "Coaches squad placement, manages team chemistry, and anchors dynamic play zones mid-game. Founding father of critical Titan game strategy.",
                highlightAward = "🛡️ Supreme Commander Title 2025",
                tacticalIndex = 0.98f,
                aimIndex = 0.88f,
                speedIndex = 0.82f
            ),
            PlayerInfo(
                id = "sniper",
                ign = "TE–Sɴɪᴘᴇʀ",
                roleName = "SNIPER",
                realName = "Devendra Sniper",
                mainWeapon = "AWM",
                secondaryWeapon = "M24",
                kdRatio = 5.1,
                headshotRate = "64.2%",
                playstyle = "Long Range Surgical Cover",
                details = "Marksman of the century. Locks down massive valleys and structural corridors alone. Holds regional record for longest compound knockouts.",
                highlightAward = "🎯 Golden Marksman League 2025",
                tacticalIndex = 0.90f,
                aimIndex = 0.99f,
                speedIndex = 0.75f
            ),
            PlayerInfo(
                id = "blast",
                ign = "TE–Bʟᴀsᴛ",
                roleName = "BOMBER + ASSAULTER",
                realName = "Vikram Blast",
                mainWeapon = "Groza",
                secondaryWeapon = "Frag Grenades",
                kdRatio = 3.9,
                headshotRate = "30.4%",
                playstyle = "Area Denial / Grenade Tactics",
                details = "Disrupts fortified buildings and enemy compounds. Precision explosive angles and intense secondary assault support during close encounters.",
                highlightAward = "💥 Grenade Master Title 2025",
                tacticalIndex = 0.82f,
                aimIndex = 0.87f,
                speedIndex = 0.91f
            ),
            PlayerInfo(
                id = "patel",
                ign = "TE–Pᴀᴛᴇʟ",
                roleName = "SECONDARY RUSHER",
                realName = "Amit Patel",
                mainWeapon = "UMP45",
                secondaryWeapon = "DBS Shotgun",
                kdRatio = 4.1,
                headshotRate = "35.1%",
                playstyle = "High-Speed Flank Specialist",
                details = "Attacks from dynamic blindspots during team conflicts. Possesses unparalleled mobility routing and swift reaction weapon swapping skills.",
                highlightAward = "🏅 Speed Elite Regional Champion",
                tacticalIndex = 0.80f,
                aimIndex = 0.91f,
                speedIndex = 0.96f
            )
        )
    }

    // Schedule of upcoming matches
    val agendaList = remember {
        listOf(
            TournamentInfo(
                id = "scrims",
                name = "Gujarat Scrims Championship",
                dateDisplay = "5 June",
                month = 6,
                day = 5,
                year = 2026,
                badgeIcon = Icons.Filled.EmojiEvents,
                description = "High tier state championship matching elite regional clubs of Western India. Points stage with total prize pool of ₹5,00,000."
            ),
            TournamentInfo(
                id = "clash",
                name = "Rajkot Clash Squad Cup",
                dateDisplay = "10 June",
                month = 6,
                day = 10,
                year = 2026,
                badgeIcon = Icons.Filled.Whatshot,
                description = "Rapid fire close combat brackets. Intensely structured team gunfights demanding swift reaction times and aggressive rush tactics."
            ),
            TournamentInfo(
                id = "league",
                name = "India Battle Royale League",
                dateDisplay = "20 June",
                month = 6,
                day = 20,
                year = 2026,
                badgeIcon = Icons.Filled.Shield,
                description = "The ultimate national stage. 32 top tier licensed gaming esports clubs battle over 15 grueling rounds for supreme division glory."
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpaceObsidian)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
        ) {
            // Header Content
            item {
                TitanHeaderSection()
            }

            // Official Lineup List Title
            item {
                SectionTitle(title = "OFFICIAL LINEUP")
            }

            // Player Cards Render
            items(teamRoster) { player ->
                PlayerCardItem(
                    player = player,
                    onViewDetails = { selectedPlayer = player }
                )
            }

            // Upcoming Tournaments List Title
            item {
                SectionTitle(title = "UPCOMING TOURNAMENTS")
            }

            // Tournaments Render
            items(agendaList) { event ->
                val isSubscribed = activeReminders.contains(event.id)
                TournamentCardItem(
                    event = event,
                    isSubscribed = isSubscribed,
                    onToggleReminder = {
                        val updated = activeReminders.toMutableSet()
                        if (isSubscribed) {
                            updated.remove(event.id)
                            sharedPrefs.edit().putBoolean("reminder_${event.id}", false).apply()
                            Toast.makeText(context, "Bell alert deactivated for ${event.name}", Toast.LENGTH_SHORT).show()
                        } else {
                            updated.add(event.id)
                            sharedPrefs.edit().putBoolean("reminder_${event.id}", true).apply()
                            Toast.makeText(context, "🔔 Reminder synced! You will be notified for ${event.name}", Toast.LENGTH_LONG).show()
                        }
                        activeReminders = updated
                    }
                )
            }

            // CTA Social Block
            item {
                JoinDiscordCTABlock(
                    onJoinClick = {
                        val discordUrl = "https://discord.gg/titanesports"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(discordUrl))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Opening Discord Link: $discordUrl", Toast.LENGTH_LONG).show()
                        }
                    }
                )
            }

            // Footer Stamp
            item {
                FooterStampSection()
            }
        }

        // Animated Popup Detail Dialog
        if (selectedPlayer != null) {
            selectedPlayer?.let { player ->
                PlayerDetailDialog(
                    player = player,
                    onDismiss = { selectedPlayer = null }
                )
            }
        }
    }
}

@Composable
fun TitanHeaderSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("header_section"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glowing Mascot Container
        Box(
            modifier = Modifier
                .padding(top = 16.dp, bottom = 12.dp)
                .size(150.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(MidnightAbyssal)
                .border(2.dp, CyberTealAccent, RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.titan_esport_logo),
                contentDescription = "Titan Mascot Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(32.dp))
                    .testTag("mascot_logo"),
                contentScale = ContentScale.Crop
            )
        }

        // Title
        Text(
            text = "TITAN ESPORT",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            ),
            color = CyberTealAccent,
            modifier = Modifier.testTag("app_header_title")
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Tagline with glowing design
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(CyberTealAccent.copy(alpha = 0.1f))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NeonCrimsonFire)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RULE THE BATTLEGROUND 🔥",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Pro Team Metrics Block
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MidnightAbyssal)
                .border(1.dp, CyberTealAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MetricBadge(label = "WIN RATE", value = "87.4%", color = ElectricBlueAccent)
            VerticalDivider()
            MetricBadge(label = "DIVISION", value = "TIER-1 PRO", color = CyberTealAccent)
            VerticalDivider()
            MetricBadge(label = "REGION", value = "WEST INDIA", color = Color.White)
        }
    }
}

@Composable
fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(Color.White.copy(alpha = 0.15f))
    )
}

@Composable
fun MetricBadge(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            ),
            color = TextMutedSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            ),
            color = color
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(CyberTealAccent)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            ),
            color = CyberTealAccent,
            modifier = Modifier.testTag("section_${title.lowercase().replace(" ", "_")}")
        )
    }
}

@Composable
fun PlayerCardItem(
    player: PlayerInfo,
    onViewDetails: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_card_${player.id}")
            .clickable { onViewDetails() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = HyperionBlueCard
        ),
        border = BorderStroke(1.dp, CyberTealAccent.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = player.ign,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    ),
                    color = CyberTealAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ElectricBlueAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = player.roleName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }

            // Interactive Info Action Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MidnightAbyssal)
                    .border(1.dp, CyberTealAccent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "View Profile details",
                    tint = CyberTealAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun TournamentCardItem(
    event: TournamentInfo,
    isSubscribed: Boolean,
    onToggleReminder: () -> Unit
) {
    val context = LocalContext.current
    
    // Live Dynamic Countdown Calculator of current local time reference relative to 2026-06-01 setup
    val daysRemaining = remember {
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 1, 12, 0) // Fixed project date
        }
        val target = Calendar.getInstance().apply {
            set(event.year, event.month - 1, event.day, 18, 0) // Target match at 18:00
        }
        val diff = target.timeInMillis - today.timeInMillis
        val days = diff / (1000 * 60 * 60 * 24)
        days
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${event.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = HyperionBlueCard
        ),
        border = BorderStroke(1.dp, ElectricBlueAccent.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricBlueAccent.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = event.badgeIcon,
                            contentDescription = null,
                            tint = ElectricBlueAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "OFFICIAL TOURNAMENT SCHEDULE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedSecondary
                        )
                    }
                }

                // Bell Indicator Toggle Button
                IconButton(
                    onClick = { onToggleReminder() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isSubscribed) CyberTealAccent.copy(alpha = 0.15f) else MidnightAbyssal)
                        .border(
                            1.dp,
                            if (isSubscribed) CyberTealAccent else ElectricBlueAccent.copy(alpha = 0.2f),
                            CircleShape
                        )
                        .testTag("reminder_toggle_${event.id}")
                ) {
                    Icon(
                        imageVector = if (isSubscribed) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = "Toggle Match Alerts",
                        tint = if (isSubscribed) CyberTealAccent else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMutedSecondary,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sub schedule detail layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MidnightAbyssal)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Label Date representation
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = CyberTealAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = event.dateDisplay,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberTealAccent
                    )
                }

                // Countdown Live representation
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (daysRemaining > 0) NeonCrimsonFire.copy(alpha = 0.1f) else ElectricBlueAccent.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (daysRemaining > 0) "IN $daysRemaining DAYS ⌛" else "URGENT ACTION TODAY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = if (daysRemaining > 0) NeonCrimsonFire else ElectricBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
fun JoinDiscordCTABlock(onJoinClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("discord_cta_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MidnightAbyssal
        ),
        border = BorderStroke(1.dp, CyberTealAccent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CyberTealAccent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = CyberTealAccent,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "COMMUNITY HUB",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                ),
                color = CyberTealAccent
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Join our exclusive Titan Discord community for scrims review, tactical strategies, custom lobbies and immediate fan communication!",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMutedSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onJoinClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("join_discord_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberTealAccent,
                    contentColor = TextDeepDark
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ConnectWithoutContact,
                    contentDescription = null,
                    tint = TextDeepDark
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "JOIN DISCORD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

@Composable
fun FooterStampSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "© 2026 TITAN ESPORT",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = Color.White.copy(alpha = 0.6f)
        )
        Text(
            text = "ALL RIGHTS RESERVED • DIVISION V1.0.4",
            style = MaterialTheme.typography.labelSmall,
            color = TextMutedSecondary.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun PlayerDetailDialog(
    player: PlayerInfo,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .border(2.dp, CyberTealAccent, RoundedCornerShape(24.dp))
                .testTag("player_detail_dialog_${player.id}"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MidnightAbyssal
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = player.ign,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = CyberTealAccent
                        )
                        Text(
                            text = player.roleName,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }

                    // Close Modal Action
                    IconButton(
                        onClick = { onDismiss() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close description dialog",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(HyperionBlueCard)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("K/D RATIO", style = MaterialTheme.typography.labelSmall, color = TextMutedSecondary)
                        Text(player.kdRatio.toString(), style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold), color = CyberTealAccent)
                    }
                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("HEADSHOT %", style = MaterialTheme.typography.labelSmall, color = TextMutedSecondary)
                        Text(player.headshotRate, style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold), color = ElectricBlueAccent)
                    }
                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AIM POWER", style = MaterialTheme.typography.labelSmall, color = TextMutedSecondary)
                        val aimScore = (player.aimIndex * 100).toInt()
                        Text("$aimScore/100", style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bio Description Label
                Text(
                    text = "BIOLOGICAL PROFILE",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                    color = CyberTealAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = player.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Stats Sliders representation of battle indicators
                Text(
                    text = "TACTICAL SKILL MATRIX",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                    color = CyberTealAccent
                )
                Spacer(modifier = Modifier.height(10.dp))

                SkillProgressLine(label = "Combat Aim Intensity", index = player.aimIndex, color = CyberTealAccent)
                SkillProgressLine(label = "Mobility & Agility Speed", index = player.speedIndex, color = ElectricBlueAccent)
                SkillProgressLine(label = "Tactical Team Coordinates", index = player.tacticalIndex, color = Color.White)

                Spacer(modifier = Modifier.height(18.dp))

                // Loadouts Label layout
                Text(
                    text = "PREFERRED COMBAT LOADOUT",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                    color = CyberTealAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeaponBadge(player.mainWeapon)
                    WeaponBadge(player.secondaryWeapon)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Achievement block inside details
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberTealAccent.copy(alpha = 0.1f))
                        .border(1.dp, CyberTealAccent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = "Achievements",
                            tint = CyberTealAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("HIGHEST HIGHLIGHT ACCREDITATION", style = MaterialTheme.typography.labelSmall, color = TextMutedSecondary)
                            Text(player.highlightAward, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkillProgressLine(label: String, index: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMutedSecondary)
            Text(text = "${(index * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { index },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun WeaponBadge(weapon: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(HyperionBlueCard)
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = weapon,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

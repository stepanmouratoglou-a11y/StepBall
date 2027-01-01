package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.AdminBroadcastCategory
import com.stepan.stepball.model.AdminBroadcastNotification
import com.stepan.stepball.model.AdminCustomPopup
import com.stepan.stepball.model.AdminLiveConfig
import com.stepan.stepball.model.AdminPopupTheme
import com.stepan.stepball.model.AdminQuizReport
import com.stepan.stepball.model.AdminRoadmapItem
import com.stepan.stepball.model.AdminUserSummary
import com.stepan.stepball.model.AdminWorkbenchState
import com.stepan.stepball.model.RoadmapStatus
import com.stepan.stepball.ui.components.AdminAnnouncementPopup
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

private val AdminBgTop = Color(0xFF0C101A)
private val AdminBgBottom = Color(0xFF151926)
private val AdminCardBg = Color(0xFF1A2030)
private val AdminCardBorder = Color(0xFF2B354D)
private val AdminGold = Color(0xFFF4CA64)
private val AdminGoldSoft = Color(0xFFFCE39D)
private val AdminEmerald = Color(0xFF34D399)
private val AdminCrimson = Color(0xFFF87171)
private val AdminCyan = Color(0xFF38BDF8)

private data class AdminTabDef(val title: String, val icon: ImageVector)

@Composable
fun AdminControlCenterScreen(
    adminName: String,
    verifiedServerDate: LocalDate?,
    liveConfig: AdminLiveConfig,
    workbench: AdminWorkbenchState,
    onSaveLiveConfig: (AdminLiveConfig) -> Unit,
    onCreatePopup: (AdminCustomPopup) -> Unit,
    onTogglePopupActive: (popupId: String, active: Boolean) -> Unit,
    onDeletePopup: (popupId: String) -> Unit,
    onSendBroadcast: (AdminBroadcastNotification) -> Unit,
    onDeleteBroadcast: (broadcastId: String) -> Unit,
    onAddRoadmapItem: (AdminRoadmapItem) -> Unit,
    onSeedDefaultRoadmap: () -> Unit,
    onUpdateRoadmapStatus: (itemId: String, status: RoadmapStatus) -> Unit,
    onDeleteRoadmapItem: (itemId: String) -> Unit,
    onUpdateReportStatus: (reportId: String, status: String) -> Unit,
    onDeleteReport: (reportId: String) -> Unit,
    onGrantPlayerReward: (targetUid: String, deltaCoins: Int, deltaCrowns: Int) -> Unit,
    onPreviewStepDorGala: () -> Unit,
    onSendLocalTestNotification: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = remember {
        listOf(
            AdminTabDef("Overview", Icons.Rounded.Shield),
            AdminTabDef("Changes", Icons.Rounded.RocketLaunch),
            AdminTabDef("Controls", Icons.Rounded.Tune),
            AdminTabDef("Popups", Icons.Rounded.Campaign),
            AdminTabDef("Notify", Icons.Rounded.NotificationsActive),
            AdminTabDef("Reports & Users", Icons.Rounded.People)
        )
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var previewingPopup by remember { mutableStateOf<AdminCustomPopup?>(null) }
    var giftingUser by remember { mutableStateOf<AdminUserSummary?>(null) }
    val nf = remember { NumberFormat.getNumberInstance(Locale.US) }

    // Live Config Draft State (synced whenever remote liveConfig changes)
    var draftMaintenance by remember { mutableStateOf(liveConfig.maintenanceMode) }
    var draftMaintenanceMsg by remember { mutableStateOf(liveConfig.maintenanceMessage) }
    var draftBannerText by remember { mutableStateOf(liveConfig.globalBannerText) }
    var draftXpMult by remember { mutableDoubleStateOf(liveConfig.safeXpMultiplier) }
    var draftCoinsMult by remember { mutableDoubleStateOf(liveConfig.safeCoinsMultiplier) }
    var draftDoubleCrowns by remember { mutableStateOf(liveConfig.doubleCrownsEvent) }
    LaunchedEffect(liveConfig) {
        draftMaintenance = liveConfig.maintenanceMode
        draftMaintenanceMsg = liveConfig.maintenanceMessage
        draftBannerText = liveConfig.globalBannerText
        draftXpMult = liveConfig.safeXpMultiplier
        draftCoinsMult = liveConfig.safeCoinsMultiplier
        draftDoubleCrowns = liveConfig.doubleCrownsEvent
    }

    // Popup Composer State
    var popupBadge by remember { mutableStateOf("NEW UPDATE") }
    var popupTitle by remember { mutableStateOf("") }
    var popupMessage by remember { mutableStateOf("") }
    var popupCta by remember { mutableStateOf("Awesome!") }
    var popupTheme by remember { mutableStateOf(AdminPopupTheme.GOLD) }
    var popupBonusCoins by remember { mutableIntStateOf(0) }

    // Broadcast Composer State
    var bcastTitle by remember { mutableStateOf("") }
    var bcastBody by remember { mutableStateOf("") }
    var bcastCategory by remember { mutableStateOf(AdminBroadcastCategory.UPDATE) }
    var bcastTargetTab by remember { mutableIntStateOf(0) }

    // Roadmap Composer State
    var roadTitle by remember { mutableStateOf("") }
    var roadDesc by remember { mutableStateOf("") }
    var roadVersion by remember { mutableStateOf("v1.2") }
    var roadEta by remember { mutableStateOf("Next Sprint") }
    var roadStatus by remember { mutableStateOf(RoadmapStatus.PLANNED) }

    // Reports & Users sub-tab + search
    var reportsUsersSubTab by remember { mutableIntStateOf(0) } // 0=Reports, 1=Users
    var userSearchQuery by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AdminBgTop, AdminBgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Executive Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = AdminCardBg,
                        border = BorderStroke(1.dp, AdminCardBorder),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Admin Center",
                                fontFamily = OutfitFont,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Surface(
                                shape = FullRoundedShape,
                                color = AdminGold
                            ) {
                                Text(
                                    text = "ADMIN",
                                    style = MonoSmall.copy(fontSize = 9.5.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1F1303),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Signed in as $adminName • Full Control",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (liveConfig.maintenanceMode) {
                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0x33F87171),
                        border = BorderStroke(1.dp, AdminCrimson)
                    ) {
                        Text(
                            text = "MAINT ON",
                            style = MonoSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminCrimson,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Horizontal Tab Pill Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val selected = selectedTab == idx
                    val badgeCount = when (idx) {
                        5 -> workbench.openReportsCount
                        3 -> workbench.allPopups.count { it.active }
                        else -> 0
                    }
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = FullRoundedShape,
                        color = if (selected) AdminGold else AdminCardBg,
                        border = BorderStroke(1.dp, if (selected) AdminGoldSoft else AdminCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) Color(0xFF1F1303) else AdminGoldSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF1F1303) else Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) Color(0xFF1F1303) else AdminCrimson)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "$badgeCount",
                                        style = MonoSmall.copy(fontSize = 9.5.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Tab Body
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Diagnostics banner if Firestore rules haven't been updated yet
                if (!workbench.lastError.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x28F87171),
                            border = BorderStroke(1.dp, AdminCrimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = AdminCrimson)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Firestore Rules Notice",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = workbench.lastError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                when (selectedTab) {
                    // ─── TAB 0: OVERVIEW ─────────────────────────────────────────────
                    0 -> {
                        item {
                            // Server Clock vs Device Clock Verification Card
                            val deviceDate = remember { LocalDate.now() }
                            AdminSectionCard(title = "Security & Live Server Clock") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AdminStatBox(
                                        label = "FIREBASE SERVER (UTC)",
                                        value = verifiedServerDate?.toString() ?: "Syncing...",
                                        accent = AdminEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminStatBox(
                                        label = "DEVICE CLOCK",
                                        value = deviceDate.toString(),
                                        accent = AdminCyan,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = "Anti-date-spoofing is active. Step d'Or Gala & awards use Firebase server UTC time only.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }

                        item {
                            AdminSectionCard(title = "Live App Telemetry") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdminStatBox("USERS", nf.format(workbench.users.size), AdminGold, Modifier.weight(1f))
                                    AdminStatBox("ONLINE NOW", "${workbench.onlineUsersCount}", AdminEmerald, Modifier.weight(1f))
                                    AdminStatBox("OPEN BUGS", "${workbench.openReportsCount}", if (workbench.openReportsCount > 0) AdminCrimson else AdminEmerald, Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdminStatBox("STEPHUB", "${workbench.activeStepHubPlayersCount}", AdminCyan, Modifier.weight(1f))
                                    AdminStatBox("POPUPS ON", "${workbench.allPopups.count { it.active }}", AdminGoldSoft, Modifier.weight(1f))
                                    AdminStatBox("MATCHES", nf.format(workbench.totalGamesAcrossUsers), Color.White, Modifier.weight(1f))
                                }
                            }
                        }

                        item {
                            AdminSectionCard(title = "Active Live Event Multipliers") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdminStatBox("XP RATE", "${liveConfig.safeXpMultiplier}×", if (liveConfig.safeXpMultiplier > 1.0) AdminEmerald else Color.White, Modifier.weight(1f))
                                    AdminStatBox("COINS RATE", "${liveConfig.safeCoinsMultiplier}×", if (liveConfig.safeCoinsMultiplier > 1.0) AdminGold else Color.White, Modifier.weight(1f))
                                    AdminStatBox("2× CROWNS", if (liveConfig.doubleCrownsEvent) "LIVE" else "OFF", if (liveConfig.doubleCrownsEvent) AdminGold else Color.White.copy(alpha = 0.6f), Modifier.weight(1f))
                                }
                                if (liveConfig.globalBannerText.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0x22F4CA64),
                                        border = BorderStroke(1.dp, AdminGold.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Live Banner: \"${liveConfig.globalBannerText}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AdminGoldSoft,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            AdminSectionCard(title = "Quick Admin Actions") {
                                Button(
                                    onClick = onPreviewStepDorGala,
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303)),
                                    modifier = Modifier.fillMaxWidth().height(46.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Preview January 1st Step d'Or Gala Popup", fontWeight = FontWeight.ExtraBold)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { selectedTab = 3 },
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminGold.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = AdminGoldSoft, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Create Popup", color = Color.White, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { selectedTab = 4 },
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminCyan.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = AdminCyan, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Send Notify", color = Color.White, maxLines = 1)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onSendLocalTestNotification,
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminEmerald.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Test Local Push", color = AdminEmerald, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            reportsUsersSubTab = 0
                                            selectedTab = 5
                                        },
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminCrimson.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Reports (${workbench.openReportsCount})", color = AdminCrimson, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // ─── TAB 1: UPCOMING CHANGES & ROADMAP ───────────────────────────
                    1 -> {
                        item {
                            AdminSectionCard(title = "Add Upcoming Change / Feature") {
                                AdminInputField(value = roadTitle, onValueChange = { roadTitle = it }, label = "Change Title (e.g., 2v2 Co-Op Mode)")
                                AdminInputField(value = roadDesc, onValueChange = { roadDesc = it }, label = "Details / Implementation Notes", singleLine = false)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AdminInputField(value = roadVersion, onValueChange = { roadVersion = it }, label = "Version", modifier = Modifier.weight(1f))
                                    AdminInputField(value = roadEta, onValueChange = { roadEta = it }, label = "ETA", modifier = Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RoadmapStatus.entries.forEach { st ->
                                        val active = roadStatus == st
                                        Surface(
                                            onClick = { roadStatus = st },
                                            shape = FullRoundedShape,
                                            color = if (active) st.badgeBg else AdminBgTop,
                                            border = BorderStroke(1.dp, if (active) AdminGold else AdminCardBorder)
                                        ) {
                                            Text(
                                                text = st.label,
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) st.badgeFg else Color.White.copy(alpha = 0.75f),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (roadTitle.isNotBlank()) {
                                            onAddRoadmapItem(
                                                AdminRoadmapItem(
                                                    title = roadTitle.trim(),
                                                    description = roadDesc.trim(),
                                                    versionTag = roadVersion.trim().ifBlank { "v1.2" },
                                                    etaLabel = roadEta.trim().ifBlank { "Soon" },
                                                    status = roadStatus
                                                )
                                            )
                                            roadTitle = ""
                                            roadDesc = ""
                                        }
                                    },
                                    enabled = roadTitle.isNotBlank(),
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303)),
                                    modifier = Modifier.fillMaxWidth().height(44.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Upcoming Change", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        if (workbench.roadmapItems.isEmpty()) {
                            item {
                                AdminSectionCard(title = "Upcoming Roadmap") {
                                    Text(
                                        text = "No upcoming changes saved in Firestore yet. Seed the starter StepBall roadmap or add your own items above.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                    OutlinedButton(
                                        onClick = onSeedDefaultRoadmap,
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AdminGoldSoft, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Load Starter StepBall Roadmap", color = AdminGoldSoft, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            items(workbench.roadmapItems, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = AdminCardBg,
                                    border = BorderStroke(1.dp, AdminCardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(shape = FullRoundedShape, color = Color(0x2838BDF8)) {
                                                    Text(
                                                        text = item.versionTag,
                                                        style = MonoSmall,
                                                        color = AdminCyan,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "• ${item.etaLabel}",
                                                    style = MonoSmall,
                                                    color = Color.White.copy(alpha = 0.65f)
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    onClick = { onUpdateRoadmapStatus(item.id, item.status.next()) },
                                                    shape = FullRoundedShape,
                                                    color = item.status.badgeBg
                                                ) {
                                                    Text(
                                                        text = "${item.status.label} ↻",
                                                        style = MonoSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = item.status.badgeFg,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Delete",
                                                    tint = AdminCrimson.copy(alpha = 0.85f),
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clickable { onDeleteRoadmapItem(item.id) }
                                                )
                                            }
                                        }
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        if (item.description.isNotBlank()) {
                                            Text(
                                                text = item.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ─── TAB 2: LIVE REMOTE CONTROLS ─────────────────────────────────
                    2 -> {
                        item {
                            AdminSectionCard(title = "Maintenance Mode (Non-Admins Locked)") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Enable Maintenance Shield",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Regular users see a maintenance screen. Admins always bypass it.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.65f)
                                        )
                                    }
                                    Switch(
                                        checked = draftMaintenance,
                                        onCheckedChange = { draftMaintenance = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = AdminCrimson
                                        )
                                    )
                                }
                                AdminInputField(
                                    value = draftMaintenanceMsg,
                                    onValueChange = { draftMaintenanceMsg = it },
                                    label = "Maintenance Message",
                                    singleLine = false
                                )
                            }
                        }

                        item {
                            AdminSectionCard(title = "Live Home Banner & Reward Multipliers") {
                                AdminInputField(
                                    value = draftBannerText,
                                    onValueChange = { draftBannerText = it },
                                    label = "Global Top Announcement Banner (blank = hidden)"
                                )

                                Text(
                                    text = "Global XP Multiplier",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminGoldSoft
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(1.0, 1.5, 2.0, 3.0).forEach { mult ->
                                        val selected = draftXpMult == mult
                                        Surface(
                                            onClick = { draftXpMult = mult },
                                            shape = FullRoundedShape,
                                            color = if (selected) AdminEmerald else AdminBgTop,
                                            border = BorderStroke(1.dp, if (selected) AdminEmerald else AdminCardBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "${mult}×",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color(0xFF022C22) else Color.White,
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Global StepCoins Multiplier",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminGoldSoft
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(1.0, 1.5, 2.0).forEach { mult ->
                                        val selected = draftCoinsMult == mult
                                        Surface(
                                            onClick = { draftCoinsMult = mult },
                                            shape = FullRoundedShape,
                                            color = if (selected) AdminGold else AdminBgTop,
                                            border = BorderStroke(1.dp, if (selected) AdminGoldSoft else AdminCardBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "${mult}×",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color(0xFF1F1303) else Color.White,
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "2× StepCrowns Happy Hour",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Doubles base StepCrowns rewards across StepHub modes.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.65f)
                                        )
                                    }
                                    Switch(
                                        checked = draftDoubleCrowns,
                                        onCheckedChange = { draftDoubleCrowns = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF1F1303),
                                            checkedTrackColor = AdminGold
                                        )
                                    )
                                }

                                Button(
                                    onClick = {
                                        onSaveLiveConfig(
                                            liveConfig.copy(
                                                maintenanceMode = draftMaintenance,
                                                maintenanceMessage = draftMaintenanceMsg,
                                                globalBannerText = draftBannerText,
                                                xpMultiplier = draftXpMult,
                                                coinsMultiplier = draftCoinsMult,
                                                doubleCrownsEvent = draftDoubleCrowns
                                            )
                                        )
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303)),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Publish Live Changes to All Users", fontFamily = OutfitFont, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    // ─── TAB 3: CUSTOM POPUPS STUDIO ─────────────────────────────────
                    3 -> {
                        item {
                            AdminSectionCard(title = "Create In-App Popup") {
                                AdminInputField(value = popupBadge, onValueChange = { popupBadge = it }, label = "Badge Pill (e.g. NEW EVENT, GIFT DROP)")
                                AdminInputField(value = popupTitle, onValueChange = { popupTitle = it }, label = "Popup Headline")
                                AdminInputField(value = popupMessage, onValueChange = { popupMessage = it }, label = "Popup Message Content", singleLine = false)
                                AdminInputField(value = popupCta, onValueChange = { popupCta = it }, label = "Button Label (e.g. Play Now!)")

                                Text("Popup Theme", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AdminGoldSoft)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdminPopupTheme.entries.forEach { theme ->
                                        val selected = popupTheme == theme
                                        Surface(
                                            onClick = { popupTheme = theme },
                                            shape = FullRoundedShape,
                                            color = theme.gradientColors.getOrElse(1) { AdminCardBg },
                                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Color.White else theme.accentColor.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = theme.label,
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Text("Optional Gift Drop (Free StepCoins)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AdminGoldSoft)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(0, 50, 100, 250, 500).forEach { coins ->
                                        val selected = popupBonusCoins == coins
                                        Surface(
                                            onClick = { popupBonusCoins = coins },
                                            shape = FullRoundedShape,
                                            color = if (selected) AdminGold else AdminBgTop,
                                            border = BorderStroke(1.dp, if (selected) AdminGoldSoft else AdminCardBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = if (coins == 0) "None" else "+$coins",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color(0xFF1F1303) else Color.White,
                                                modifier = Modifier.padding(vertical = 7.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            previewingPopup = AdminCustomPopup(
                                                id = "preview_draft",
                                                badge = popupBadge.ifBlank { "ANNOUNCEMENT" },
                                                title = popupTitle.ifBlank { "Preview Title" },
                                                message = popupMessage.ifBlank { "This is how users will see your live popup when they enter StepBall." },
                                                ctaLabel = popupCta.ifBlank { "Got it!" },
                                                theme = popupTheme,
                                                bonusCoins = popupBonusCoins,
                                                active = true
                                            )
                                        },
                                        shape = FullRoundedShape,
                                        border = BorderStroke(1.dp, AdminGold),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = AdminGoldSoft, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Preview", color = AdminGoldSoft, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = {
                                            if (popupTitle.isNotBlank()) {
                                                onCreatePopup(
                                                    AdminCustomPopup(
                                                        badge = popupBadge.ifBlank { "ANNOUNCEMENT" },
                                                        title = popupTitle.trim(),
                                                        message = popupMessage.trim(),
                                                        ctaLabel = popupCta.ifBlank { "Got it!" },
                                                        theme = popupTheme,
                                                        bonusCoins = popupBonusCoins,
                                                        active = true
                                                    )
                                                )
                                                popupTitle = ""
                                                popupMessage = ""
                                                popupBonusCoins = 0
                                            }
                                        },
                                        enabled = popupTitle.isNotBlank(),
                                        shape = FullRoundedShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303)),
                                        modifier = Modifier.weight(1.3f).height(46.dp)
                                    ) {
                                        Text("Publish Popup", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        items(workbench.allPopups, key = { it.id }) { p ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = AdminCardBg,
                                border = BorderStroke(1.dp, if (p.active) p.theme.accentColor.copy(alpha = 0.7f) else AdminCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(shape = FullRoundedShape, color = if (p.active) Color(0x2834D399) else Color(0x28FFFFFF)) {
                                                Text(
                                                    text = if (p.active) "LIVE" else "PAUSED",
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (p.active) AdminEmerald else Color.White.copy(alpha = 0.6f),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (p.bonusCoins > 0) {
                                                Surface(shape = FullRoundedShape, color = Color(0x33F4CA64)) {
                                                    Text(
                                                        text = "+${p.bonusCoins} Coins",
                                                        style = MonoSmall,
                                                        color = AdminGoldSoft,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                imageVector = Icons.Rounded.Visibility,
                                                contentDescription = "Preview",
                                                tint = AdminCyan,
                                                modifier = Modifier.size(20.dp).clickable { previewingPopup = p }
                                            )
                                            Switch(
                                                checked = p.active,
                                                onCheckedChange = { onTogglePopupActive(p.id, it) }
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete",
                                                tint = AdminCrimson,
                                                modifier = Modifier.size(20.dp).clickable { onDeletePopup(p.id) }
                                            )
                                        }
                                    }
                                    Text(p.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    if (p.message.isNotBlank()) {
                                        Text(p.message, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                                    }
                                }
                            }
                        }
                    }

                    // ─── TAB 4: SEND NOTIFICATIONS (BROADCASTS) ──────────────────────
                    4 -> {
                        item {
                            AdminSectionCard(title = "Send Global Notification") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdminBroadcastCategory.entries.forEach { cat ->
                                        val selected = bcastCategory == cat
                                        Surface(
                                            onClick = { bcastCategory = cat },
                                            shape = FullRoundedShape,
                                            color = if (selected) AdminGold else AdminBgTop,
                                            border = BorderStroke(1.dp, if (selected) AdminGoldSoft else AdminCardBorder)
                                        ) {
                                            Text(
                                                text = "${cat.emoji} ${cat.label}",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color(0xFF1F1303) else Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                AdminInputField(value = bcastTitle, onValueChange = { bcastTitle = it }, label = "Notification Title")
                                AdminInputField(value = bcastBody, onValueChange = { bcastBody = it }, label = "Notification Content / Message", singleLine = false)

                                Text("When user taps notification, open tab:", style = MaterialTheme.typography.labelMedium, color = AdminGoldSoft, fontWeight = FontWeight.Bold)
                                val tabNames = listOf("Home", "Online", "StepHub", "Friends", "Profile")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tabNames.forEachIndexed { idx, name ->
                                        val selected = bcastTargetTab == idx
                                        Surface(
                                            onClick = { bcastTargetTab = idx },
                                            shape = FullRoundedShape,
                                            color = if (selected) AdminCyan else AdminBgTop,
                                            border = BorderStroke(1.dp, if (selected) AdminCyan else AdminCardBorder)
                                        ) {
                                            Text(
                                                text = name,
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color(0xFF082F49) else Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (bcastTitle.isNotBlank() && bcastBody.isNotBlank()) {
                                            onSendBroadcast(
                                                AdminBroadcastNotification(
                                                    title = bcastTitle.trim(),
                                                    body = bcastBody.trim(),
                                                    category = bcastCategory,
                                                    targetTab = bcastTargetTab
                                                )
                                            )
                                            bcastTitle = ""
                                            bcastBody = ""
                                        }
                                    },
                                    enabled = bcastTitle.isNotBlank() && bcastBody.isNotBlank(),
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303)),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Broadcast Notification to All Users", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        items(workbench.broadcasts, key = { it.id }) { b ->
                            val dateStr = remember(b.createdAtMs) {
                                if (b.createdAtMs > 0L) SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date(b.createdAtMs)) else ""
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = AdminCardBg,
                                border = BorderStroke(1.dp, AdminCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${b.category.emoji} ${b.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (dateStr.isNotBlank()) {
                                                Text(dateStr, style = MonoSmall, color = Color.White.copy(alpha = 0.55f))
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete",
                                                tint = AdminCrimson,
                                                modifier = Modifier.size(18.dp).clickable { onDeleteBroadcast(b.id) }
                                            )
                                        }
                                    }
                                    Text(b.body, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }

                    // ─── TAB 5: QUIZ REPORTS & PLAYER MANAGER ────────────────────────
                    5 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { reportsUsersSubTab = 0 },
                                    shape = FullRoundedShape,
                                    color = if (reportsUsersSubTab == 0) AdminCrimson else AdminCardBg,
                                    border = BorderStroke(1.dp, if (reportsUsersSubTab == 0) AdminCrimson else AdminCardBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Bug Reports (${workbench.openReportsCount})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { reportsUsersSubTab = 1 },
                                    shape = FullRoundedShape,
                                    color = if (reportsUsersSubTab == 1) AdminCyan else AdminCardBg,
                                    border = BorderStroke(1.dp, if (reportsUsersSubTab == 1) AdminCyan else AdminCardBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.People, contentDescription = null, tint = if (reportsUsersSubTab == 1) Color(0xFF082F49) else Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Players (${workbench.users.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (reportsUsersSubTab == 1) Color(0xFF082F49) else Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (reportsUsersSubTab == 0) {
                            if (workbench.quizReports.isEmpty()) {
                                item {
                                    AdminSectionCard(title = "Quiz Problem Reports Inbox") {
                                        Text(
                                            text = "No user quiz reports right now — clean sheet!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AdminEmerald
                                        )
                                    }
                                }
                            } else {
                                items(workbench.quizReports, key = { it.id }) { report ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = AdminCardBg,
                                        border = BorderStroke(1.dp, if (report.isResolved) AdminEmerald.copy(alpha = 0.4f) else AdminCrimson.copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${report.modeTitle} • ${report.category}",
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (report.isResolved) AdminEmerald else AdminGoldSoft,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        onClick = { onUpdateReportStatus(report.id, if (report.isResolved) "open" else "resolved") },
                                                        shape = FullRoundedShape,
                                                        color = if (report.isResolved) Color(0x2834D399) else Color(0x28F87171)
                                                    ) {
                                                        Text(
                                                            text = if (report.isResolved) "RESOLVED ✓" else "MARK RESOLVED",
                                                            style = MonoSmall.copy(fontSize = 10.sp),
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (report.isResolved) AdminEmerald else AdminCrimson,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Icon(
                                                        imageVector = Icons.Rounded.Delete,
                                                        contentDescription = "Delete",
                                                        tint = AdminCrimson,
                                                        modifier = Modifier.size(18.dp).clickable { onDeleteReport(report.id) }
                                                    )
                                                }
                                            }
                                            if (report.questionSummary.isNotBlank()) {
                                                Text(
                                                    text = "Question: ${report.questionSummary}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.65f)
                                                )
                                            }
                                            Text(
                                                text = report.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White
                                            )
                                            if (report.reporterEmail.isNotBlank()) {
                                                Text(
                                                    text = "From: ${report.reporterEmail}",
                                                    style = MonoSmall.copy(fontSize = 10.sp),
                                                    color = Color.White.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                AdminInputField(
                                    value = userSearchQuery,
                                    onValueChange = { userSearchQuery = it },
                                    label = "Search player by name or @username",
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminGoldSoft) }
                                )
                            }
                            val filteredUsers = workbench.users.filter { u ->
                                val q = userSearchQuery.trim()
                                q.isBlank() ||
                                    u.displayName.contains(q, ignoreCase = true) ||
                                    u.username.contains(q, ignoreCase = true) ||
                                    u.clubName.contains(q, ignoreCase = true)
                            }
                            items(filteredUsers, key = { it.uid }) { user ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = AdminCardBg,
                                    border = BorderStroke(1.dp, if (user.isAdmin) AdminGold else AdminCardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box {
                                            PlayerAvatar(
                                                uid = user.uid,
                                                photoData = user.profilePhotoData,
                                                initials = user.initials,
                                                backgroundColor = Color(0xFF2B354D),
                                                contentColor = Color.White,
                                                size = 42.dp
                                            )
                                            if (user.isOnline) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(11.dp)
                                                        .align(Alignment.BottomEnd)
                                                        .clip(CircleShape)
                                                        .background(AdminEmerald)
                                                        .border(1.5.dp, AdminCardBg, CircleShape)
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = user.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (user.isAdmin) {
                                                    Surface(shape = FullRoundedShape, color = AdminGold) {
                                                        Text("ADMIN", style = MonoSmall.copy(fontSize = 9.sp), fontWeight = FontWeight.ExtraBold, color = Color(0xFF1F1303), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "Lv.${user.level} • ${nf.format(user.crowns)} 👑 (${user.division}) • ${nf.format(user.coins)} Coins",
                                                style = MonoSmall.copy(fontSize = 10.5.sp),
                                                color = AdminGoldSoft,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = buildString {
                                                    if (user.username.isNotBlank()) append("@${user.username} • ")
                                                    append("${user.gamesPlayed} games • ${user.accuracyPercent}% acc")
                                                    if (user.clubName.isNotBlank()) append(" • ${user.clubName}")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.6f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Surface(
                                            onClick = { giftingUser = user },
                                            shape = FullRoundedShape,
                                            color = Color(0x2EF4CA64),
                                            border = BorderStroke(1.dp, AdminGold)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = AdminGoldSoft, modifier = Modifier.size(14.dp))
                                                Text("Gift", style = MonoSmall, fontWeight = FontWeight.ExtraBold, color = AdminGoldSoft)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    // Live Popup Preview Dialog
    previewingPopup?.let { popup ->
        AdminAnnouncementPopup(
            popup = popup,
            isAdminPreview = true,
            onActionClick = { previewingPopup = null },
            onDismiss = { previewingPopup = null }
        )
    }

    // Gift Coins / Crowns Dialog
    giftingUser?.let { target ->
        var giftCoins by remember(target.uid) { mutableIntStateOf(250) }
        var giftCrowns by remember(target.uid) { mutableIntStateOf(0) }
        AlertDialog(
            onDismissRequest = { giftingUser = null },
            containerColor = AdminCardBg,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Gift Reward to ${target.displayName}",
                    fontFamily = OutfitFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bonus StepCoins", style = MaterialTheme.typography.labelMedium, color = AdminGoldSoft, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(0, 100, 250, 500, 1000).forEach { amt ->
                            val sel = giftCoins == amt
                            Surface(
                                onClick = { giftCoins = amt },
                                shape = FullRoundedShape,
                                color = if (sel) AdminGold else AdminBgTop,
                                border = BorderStroke(1.dp, if (sel) AdminGoldSoft else AdminCardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (amt == 0) "0" else "+$amt",
                                    style = MonoSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (sel) Color(0xFF1F1303) else Color.White,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    Text("Bonus StepCrowns", style = MaterialTheme.typography.labelMedium, color = AdminGoldSoft, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(0, 25, 50, 100, 250).forEach { amt ->
                            val sel = giftCrowns == amt
                            Surface(
                                onClick = { giftCrowns = amt },
                                shape = FullRoundedShape,
                                color = if (sel) AdminEmerald else AdminBgTop,
                                border = BorderStroke(1.dp, if (sel) AdminEmerald else AdminCardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (amt == 0) "0" else "+$amt",
                                    style = MonoSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (sel) Color(0xFF022C22) else Color.White,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (giftCoins > 0 || giftCrowns > 0) {
                            onGrantPlayerReward(target.uid, giftCoins, giftCrowns)
                        }
                        giftingUser = null
                    },
                    enabled = giftCoins > 0 || giftCrowns > 0,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold, contentColor = Color(0xFF1F1303))
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Send Gift", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { giftingUser = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.75f))
                }
            }
        )
    }
}

@Composable
private fun AdminSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AdminCardBg,
        border = BorderStroke(1.dp, AdminCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontFamily = OutfitFont,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminGoldSoft
            )
            content()
        }
    }
}

@Composable
private fun AdminStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AdminBgTop,
        border = BorderStroke(1.dp, AdminCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MonoMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MonoSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = leadingIcon,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = AdminGold,
            unfocusedBorderColor = AdminCardBorder,
            focusedLabelColor = AdminGoldSoft,
            unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
            cursorColor = AdminGold,
            focusedContainerColor = AdminBgTop,
            unfocusedContainerColor = AdminBgTop
        ),
        modifier = modifier.fillMaxWidth()
    )
}

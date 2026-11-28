package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ResortCatalog
import com.example.model.ResortImages
import com.example.ui.components.ResortAsyncImage
import com.example.ui.components.goldGradientBrush
import com.example.ui.theme.*
import com.example.viewmodel.ResortUiState

@Composable
fun VipMembershipScreen(
    uiState: ResortUiState,
    onTapDigitalKey: () -> Unit,
    onCallButler: () -> Unit,
    onServiceRequested: (String) -> Unit,
    onSendButlerMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showChatDialog by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    val nfcTransition = rememberInfiniteTransition(label = "nfc_pulse")
    val nfcScale by nfcTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nfc_scale"
    )
    val nfcAlpha by nfcTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nfc_alpha"
    )

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Active Stay & Key Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerHigh,
                    shadowElevation = 12.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 30.dp, y = (-30).dp)
                                .size(140.dp)
                                .background(
                                    Brush.radialGradient(listOf(GoldPrimary.copy(alpha = 0.12f), Color.Transparent))
                                )
                        )

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(GoldPrimary)
                                    )
                                    Text(
                                        text = "ACTIVE VILLA STAY",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                        color = GoldPrimary
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = SurfaceContainerLowest
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Checkout: 3 Days",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceVariantDark
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = "Presidential ${uiState.selectedSuite.name}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurfaceDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "North Lagoon Sanctuary • Private Heated Pool",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSecondary
                                )
                            }

                            // Digital Key Tap Strip
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceContainerLowest.copy(alpha = 0.85f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .scale(nfcScale)
                                                    .clip(CircleShape)
                                                    .background(GoldPrimary.copy(alpha = nfcAlpha))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Nfc,
                                                    contentDescription = "NFC Key",
                                                    tint = GoldPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = if (uiState.suiteDoorUnlocked) "Suite Unlocked" else "Digital Suite Key",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (uiState.suiteDoorUnlocked) EmeraldSecondary else OnSurfaceDark
                                            )
                                            Text(
                                                text = "Hold near door lock to unlock",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                                color = OnSurfaceVariantDark
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable(onClick = onTapDigitalKey)
                                            .testTag("tap_digital_key_button"),
                                        shape = CircleShape,
                                        color = GoldPrimary,
                                        shadowElevation = 6.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LockOpen,
                                                contentDescription = null,
                                                tint = OnGoldPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "TAP KEY",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = OnGoldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Digital Luxury Sovereign Membership Card (3D Glassmorphic)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(22.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainer,
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(SurfaceContainerHighest, SurfaceContainer, SurfaceContainerLowest)
                                )
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            GoldPrimary.copy(alpha = 0.10f),
                                            Color.Transparent,
                                            AmberTertiaryContainer.copy(alpha = 0.14f)
                                        )
                                    )
                                )
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Top Card Strip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceContainerLowest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.HotelClass,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "AGY SOVEREIGN",
                                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp),
                                                color = GoldPrimary
                                            )
                                            Text(
                                                text = "BLACK DIAMOND TIER",
                                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                                color = EmeraldSecondary
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = SurfaceContainerLowest.copy(alpha = 0.90f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "VIP SOVEREIGN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldPrimary
                                            )
                                        }
                                    }
                                }

                                // Gold Microchip & Member ID
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .width(48.dp)
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(GoldPrimaryFixedDim, GoldPrimary, GoldPrimaryContainer)
                                                    )
                                                )
                                                .padding(5.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(OnGoldPrimary.copy(alpha = 0.35f)))
                                            Box(modifier = Modifier.fillMaxWidth(0.75f).height(2.dp).background(OnGoldPrimary.copy(alpha = 0.35f)))
                                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(OnGoldPrimary.copy(alpha = 0.35f)))
                                        }
                                        Icon(
                                            imageVector = Icons.Outlined.Contactless,
                                            contentDescription = "Contactless membership",
                                            tint = GoldPrimary.copy(alpha = 0.65f),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "MEMBER ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceVariantDark
                                        )
                                        Text(
                                            text = "AGY-VIP-00918",
                                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp),
                                            color = OnSurfaceDark
                                        )
                                    }
                                }

                                // Member Name & Expiry
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "EXCLUSIVE MEMBER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceVariantDark
                                        )
                                        Text(
                                            text = "Lord Sterling Vance",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = GoldPrimary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "VALID THRU",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceVariantDark
                                        )
                                        Text(
                                            text = "12 / 2026",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnSurfaceDark
                                        )
                                    }
                                }
                            }

                            // Tier Privileges Strip
                            val perks = listOf(
                                Icons.Outlined.Upgrade to "Complimentary Villa Upgrade",
                                Icons.Outlined.DirectionsBoat to "Private Yacht 4hrs/stay",
                                Icons.Outlined.RoomService to "Personal 24/7 Butler"
                            )
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceContainerLowest.copy(alpha = 0.72f))
                                    .padding(vertical = 12.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(perks) { (icon, title) ->
                                    Surface(
                                        shape = CircleShape,
                                        color = SurfaceContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = title.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Dedicated Butler Contact Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerHigh,
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(56.dp)) {
                                ResortAsyncImage(
                                    url = ResortImages.BUTLER_VIP_PORTRAIT,
                                    contentDescription = "Julian Vance Senior Private Concierge",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(GoldPrimary)
                                        .border(2.dp, SurfaceContainerHigh, CircleShape)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Julian Vance",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = OnSurfaceDark
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = SurfaceContainerLowest
                                    ) {
                                        Text(
                                            text = "ACTIVE NOW",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Senior Private Concierge & Master Butler",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantDark
                                )
                                Text(
                                    text = "Average response < 2 minutes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showChatDialog = true }
                                    .testTag("butler_direct_chat_button"),
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainerLowest
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Direct Chat",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnSurfaceDark
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(goldGradientBrush())
                                    .clickable(onClick = onCallButler)
                                    .padding(vertical = 12.dp)
                                    .testTag("call_butler_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RoomService,
                                        contentDescription = null,
                                        tint = OnGoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "CALL BUTLER",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnGoldPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Butler Experiences & Services Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Butler Experiences & Services",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurfaceDark
                            )
                            Text(
                                text = "Tap to summon instant white-glove assistance",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantDark
                            )
                        }
                        Text(
                            text = "6 AVAILABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                    }

                    ResortCatalog.butlerServices.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { service ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(142.dp)
                                        .shadow(8.dp, RoundedCornerShape(14.dp))
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onServiceRequested(service.title) }
                                        .testTag("butler_service_${service.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceContainer
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceContainerLowest),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = service.icon,
                                                    contentDescription = service.title,
                                                    tint = if (service.usePrimaryAccent) GoldPrimary else EmeraldSecondary,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                            Text(
                                                text = service.tag.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (service.usePrimaryAccent) GoldPrimary else EmeraldSecondary
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = service.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = service.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariantDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChatDialog) {
        AlertDialog(
            onDismissRequest = { showChatDialog = false },
            containerColor = SurfaceContainer,
            title = {
                Column {
                    Text("ENCRYPTED CONCIERGE LINE", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                    Text("Julian Vance • Lead Butler", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceDark)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.butlerChatHistory.takeLast(4).forEach { (isGuest, msg) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isGuest) GoldPrimary.copy(alpha = 0.16f) else SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isGuest) GoldPrimary else OnSurfaceDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text("Request anything for Villa 108...", color = OnSurfaceVariantDark) },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    onSendButlerMessage(chatDraft)
                                    chatDraft = ""
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = GoldPrimary)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = OutlineVariantDark,
                            focusedTextColor = OnSurfaceDark,
                            unfocusedTextColor = OnSurfaceDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showChatDialog = false }) {
                    Text("Close", color = GoldPrimary)
                }
            }
        )
    }
}

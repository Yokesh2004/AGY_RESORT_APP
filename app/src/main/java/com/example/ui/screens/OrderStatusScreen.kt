package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ResortCatalog
import com.example.model.ResortImages
import com.example.ui.components.ResortAsyncImage
import com.example.ui.theme.*
import com.example.viewmodel.ResortUiState

@Composable
fun OrderStatusScreen(
    uiState: ResortUiState,
    onToggleOrderAccordion: () -> Unit,
    onAdvanceStage: (Int) -> Unit,
    onCallButlerAudio: () -> Unit,
    onSendVillaNote: (String) -> Unit,
    onRequestTablePlacement: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExpandedMap by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    val mins = uiState.countdownSeconds / 60
    val secs = uiState.countdownSeconds % 60
    val formattedCountdown = "%02d:%02d".format(mins, secs)
    val stageProgress = when (uiState.activeStage) {
        1 -> 0.22f
        2 -> 0.45f
        3 -> 0.74f
        else -> 1.0f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Active Delivery Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 12.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 30.dp, y = (-30).dp)
                                .size(150.dp)
                                .background(
                                    Brush.radialGradient(listOf(GoldPrimary.copy(alpha = 0.14f), Color.Transparent))
                                )
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldSecondaryContainer
                                    ) {
                                        Text(
                                            text = "LIVE DELIVERY",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = uiState.activeOrderNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariantDark
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = SurfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(GoldPrimary)
                                        )
                                        Text(
                                            text = "PRIORITY IN-SUITE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = GoldPrimary)) {
                                            append("Arriving in ")
                                        }
                                        withStyle(SpanStyle(color = OnSurfaceDark)) {
                                            append(formattedCountdown)
                                        }
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.testTag("order_countdown_text")
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Master Chef plating complete • Transferred to Climate Cloche Cart",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantDark
                                )
                            }

                            // Linear Progress Indicator
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLowest)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(stageProgress)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(listOf(GoldPrimary, GoldPrimaryContainer))
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Animated 4-Stage Luxury Status Stepper
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Concierge Sequence",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurfaceDark
                            )
                            Text(
                                text = "STAGE ${uiState.activeStage} OF 4",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ResortCatalog.orderStages.forEach { stage ->
                                val isCompleted = stage.stageNumber < uiState.activeStage
                                val isActive = stage.stageNumber == uiState.activeStage
                                val rowAlpha = when {
                                    isCompleted || isActive -> 1f
                                    stage.stageNumber == uiState.activeStage + 1 -> 0.65f
                                    else -> 0.45f
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(rowAlpha)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onAdvanceStage(stage.stageNumber) }
                                        .padding(vertical = 2.dp)
                                        .testTag("order_stage_${stage.stageNumber}"),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier.size(34.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isActive) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .scale(pulseScale)
                                                    .clip(CircleShape)
                                                    .background(GoldPrimary.copy(alpha = pulseAlpha))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceContainerHighest),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(GoldPrimary)
                                                )
                                            }
                                        } else if (isCompleted) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldPrimaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Completed",
                                                    tint = OnGoldPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = stage.icon,
                                                    contentDescription = stage.title,
                                                    tint = OnSurfaceVariantDark,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stage.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isActive) GoldPrimary else OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isActive) "Active" else stage.rightLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) GoldPrimary else OnSurfaceVariantDark
                                            )
                                        }
                                        Text(
                                            text = stage.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isActive) OnSurfaceDark else OnSurfaceVariantDark,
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

            // 3. Live Resort Route Map Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 12.dp
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(SurfaceContainerLowest)
                        ) {
                            ResortRouteCanvas(
                                activeStage = uiState.activeStage,
                                pulseScale = pulseScale,
                                pulseAlpha = pulseAlpha,
                                modifier = Modifier.fillMaxSize()
                            )

                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                shape = CircleShape,
                                color = SurfaceContainerLowest.copy(alpha = 0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(GoldPrimary)
                                    )
                                    Text(
                                        text = "MICHELIN CENTRAL KITCHEN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceDark
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                                shape = CircleShape,
                                color = SurfaceContainerHigh.copy(alpha = 0.9f)
                            ) {
                                Text(
                                    text = "Speed: 18 km/h • Silent Eco Cart",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp),
                                shape = CircleShape,
                                color = SurfaceContainerLowest.copy(alpha = 0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Villa,
                                        contentDescription = null,
                                        tint = EmeraldSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Villa 108 (Beachfront)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceContainerHigh)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AltRoute,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Transit Corridor: Hibiscus Lagoon Way",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showExpandedMap = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("expand_map_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "EXPAND MAP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrimary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.OpenInFull,
                                    contentDescription = "Expand map",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Dedicated Sommelier & Butler Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DEDICATED SOMMELIER & BUTLER",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantDark
                            )
                            Surface(
                                shape = CircleShape,
                                color = SurfaceContainerHighest
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "4.99 (2,140)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(56.dp)) {
                                ResortAsyncImage(
                                    url = ResortImages.BUTLER_STATUS_PORTRAIT,
                                    contentDescription = "Lead Butler Julian Vance",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSecondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldSecondary)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Julian Vance",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurfaceDark
                                )
                                Text(
                                    text = "Lead Concierge • 5-Star Grand Palm Laureate",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldPrimary
                                )
                                Text(
                                    text = "Equipped with Heated Cloches & Wine Cradle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantDark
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
                                    .clip(CircleShape)
                                    .clickable(onClick = onCallButlerAudio)
                                    .testTag("butler_direct_audio_button"),
                                shape = CircleShape,
                                color = SurfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Direct Audio",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnSurfaceDark
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { showNoteDialog = true }
                                    .testTag("butler_villa_note_button"),
                                shape = CircleShape,
                                color = SurfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Gate / Villa Note",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnSurfaceDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Order Summary Card with Interactive Accordion
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 6.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onToggleOrderAccordion)
                                .padding(16.dp)
                                .testTag("order_details_accordion_toggle"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Curated Order Details",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurfaceDark
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$${uiState.trackedFolioTotal}.00",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPrimary
                                )
                                Icon(
                                    imageVector = if (uiState.orderDetailsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Toggle order details",
                                    tint = OnSurfaceVariantDark
                                )
                            }
                        }

                        AnimatedVisibility(visible = uiState.orderDetailsExpanded) {
                            Column(
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                uiState.trackedOrderItems.forEach { line ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = SurfaceContainerHigh
                                            ) {
                                                Text(
                                                    text = "${line.quantity}x",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldPrimary,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = line.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = OnSurfaceDark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = line.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariantDark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "$${line.totalPrice}.00",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnSurfaceDark
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceContainerLow
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "In-Suite Epicurean Subtotal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariantDark
                                            )
                                            Text(
                                                text = "$${uiState.trackedSubtotal}.00",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariantDark
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Resort Sanctuary Service (10%)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariantDark
                                            )
                                            Text(
                                                text = "$${uiState.trackedServiceFee}.00",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariantDark
                                            )
                                        }
                                        HorizontalDivider(color = OutlineVariantDark.copy(alpha = 0.25f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Folio Bill Amount",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = GoldPrimary
                                            )
                                            Text(
                                                text = "$${uiState.trackedFolioTotal}.00",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = GoldPrimary
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceContainerHighest
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.RoomPreferences,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Dining Setup Requested: ${uiState.diningSpecialNote}",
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

            // 6. Request Dining Table Placement CTA
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(GoldPrimaryFixed, GoldPrimary))
                        )
                        .clickable(onClick = onRequestTablePlacement)
                        .padding(vertical = 15.dp)
                        .testTag("request_table_placement_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RoomService,
                            contentDescription = null,
                            tint = OnGoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "REQUEST DINING TABLE PLACEMENT",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = OnGoldPrimary
                        )
                    }
                }
            }
        }
    }

    if (showExpandedMap) {
        Dialog(
            onDismissRequest = { showExpandedMap = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceContainer
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sanctuary Transit Map",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPrimary
                        )
                        IconButton(onClick = { showExpandedMap = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close map", tint = OnSurfaceDark)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .background(SurfaceContainerLowest)
                    ) {
                        ResortRouteCanvas(
                            activeStage = uiState.activeStage,
                            pulseScale = pulseScale,
                            pulseAlpha = pulseAlpha,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "Silent Eco Cart #4 is navigating Hibiscus Lagoon Way toward Villa 108.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantDark,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = SurfaceContainer,
            title = { Text("Note for Julian Vance", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("e.g. Ring private pool bell on arrival", color = OnSurfaceVariantDark) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = OutlineVariantDark,
                        focusedTextColor = OnSurfaceDark,
                        unfocusedTextColor = OnSurfaceDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendVillaNote(noteText)
                        noteText = ""
                        showNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGoldPrimary)
                ) {
                    Text("Send Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("Cancel", color = OnSurfaceVariantDark)
                }
            }
        )
    }
}

@Composable
private fun ResortRouteCanvas(
    activeStage: Int,
    pulseScale: Float,
    pulseAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle dotted background grid
        val step = 16.dp.toPx()
        var x = step
        while (x < w) {
            var y = step
            while (y < h) {
                drawCircle(
                    color = SurfaceContainer.copy(alpha = 0.65f),
                    radius = 1.2.dp.toPx(),
                    center = Offset(x, y)
                )
                y += step
            }
            x += step
        }

        // Emerald Lagoon curved outline
        val lagoonPath = Path().apply {
            moveTo(w * 0.11f, h * 0.31f)
            cubicTo(w * 0.30f, h * 0.22f, w * 0.44f, h * 0.58f, w * 0.64f, h * 0.49f)
            cubicTo(w * 0.75f, h * 0.42f, w * 0.86f, h * 0.62f, w * 0.94f, h * 0.54f)
        }
        drawPath(
            path = lagoonPath,
            color = OnEmeraldSecondary.copy(alpha = 0.45f),
            style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = lagoonPath,
            color = EmeraldDarkAccent.copy(alpha = 0.35f),
            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Dashed Full Route Path
        val start = Offset(w * 0.18f, h * 0.28f)
        val mid = Offset(w * 0.51f, h * 0.58f)
        val end = Offset(w * 0.82f, h * 0.75f)

        val fullRoute = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(w * 0.36f, h * 0.40f, mid.x, mid.y)
            quadraticTo(w * 0.66f, h * 0.74f, end.x, end.y)
        }
        drawPath(
            path = fullRoute,
            color = OutlineVariantDark,
            style = Stroke(
                width = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )

        // Active Gold Segment
        val cartPos = when (activeStage) {
            1 -> Offset(w * 0.24f, h * 0.33f)
            2 -> mid
            3 -> Offset(w * 0.68f, h * 0.69f)
            else -> end
        }
        val activeRoute = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(w * 0.36f, h * 0.40f, cartPos.x, cartPos.y)
        }
        drawPath(
            path = activeRoute,
            color = GoldPrimary,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Origin Pin: Michelin Pavilion
        drawCircle(color = SurfaceContainerHighest, radius = 6.dp.toPx(), center = start)
        drawCircle(color = GoldPrimary, radius = 6.dp.toPx(), center = start, style = Stroke(width = 2.dp.toPx()))

        // Pulsing Eco Cart Marker
        drawCircle(
            color = GoldPrimaryContainer.copy(alpha = pulseAlpha),
            radius = 12.dp.toPx() * pulseScale,
            center = cartPos
        )
        drawCircle(color = GoldPrimary, radius = 5.5.dp.toPx(), center = cartPos)

        // Destination Pin: Villa 108
        drawCircle(color = EmeraldSecondaryContainer, radius = 7.dp.toPx(), center = end)
        drawCircle(color = EmeraldSecondary, radius = 7.dp.toPx(), center = end, style = Stroke(width = 2.dp.toPx()))
    }
}

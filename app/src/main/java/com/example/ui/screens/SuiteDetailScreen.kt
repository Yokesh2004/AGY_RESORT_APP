package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import com.example.model.Suite
import com.example.ui.components.ResortAsyncImage
import com.example.ui.components.goldGradientBrush
import com.example.ui.theme.*

private enum class SuiteDetailTab(val label: String) {
    OVERVIEW("Overview"),
    AMENITIES("Amenities"),
    POLICIES("Suite Policies")
}

@Composable
fun SuiteDetailScreen(
    suite: Suite,
    isFavorite: Boolean,
    dateRangeLabel: String,
    nightsCount: Int,
    startWithVirtualTour: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onBookSuite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(SuiteDetailTab.OVERVIEW) }
    var showVirtualTour by remember(startWithVirtualTour) { mutableStateOf(startWithVirtualTour) }

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            // 1. Immersive Hero Gallery & 360 Trigger
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(SurfaceContainerLowest)
                ) {
                    ResortAsyncImage(
                        url = suite.detailHeroUrl,
                        contentDescription = suite.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        SurfaceDark.copy(alpha = 0.65f),
                                        SurfaceDark.copy(alpha = 0.30f),
                                        SurfaceDark
                                    )
                                )
                            )
                    )

                    // Top Overlay Action Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(SurfaceContainerLow.copy(alpha = 0.85f))
                                .testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Go back",
                                tint = OnSurfaceDark
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow.copy(alpha = 0.85f))
                                    .testTag("detail_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Save to favorites",
                                    tint = if (isFavorite) GoldPrimary else OnSurfaceDark
                                )
                            }
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow.copy(alpha = 0.85f))
                                    .testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share villa",
                                    tint = OnSurfaceDark
                                )
                            }
                        }
                    }

                    // Bottom Floating Golden Badges & 360 Trigger
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldSecondaryContainer.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = suite.tierBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = SurfaceContainerLow.copy(alpha = 0.92f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${suite.rating} (${suite.reviewCount} VIP Reviews)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GoldPrimaryFixed, GoldPrimary, GoldPrimaryContainer)
                                    )
                                )
                                .clickable { showVirtualTour = true }
                                .padding(vertical = 13.dp)
                                .testTag("open_360_tour_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ViewInAr,
                                    contentDescription = null,
                                    tint = OnGoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "360° VIRTUAL TOUR",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnGoldPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Suite Title & Pricing Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = suite.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = OnSurfaceDark
                    )
                    Text(
                        text = suite.locationLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${"%,d".format(suite.pricePerNight)}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GoldPrimary
                            )
                            Text(
                                text = " / night",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantDark,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = EmeraldSecondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = null,
                                    tint = OnEmeraldSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Private Butler & Helipad",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // 3. 2x2 Glassmorphic Amenities Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    suite.highlights.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { highlight ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceContainer.copy(alpha = 0.85f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldSecondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = highlight.icon,
                                                contentDescription = highlight.title,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = highlight.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = highlight.subtitle,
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

            // 4. Interactive Tabs (Overview, Amenities, Suite Policies)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SuiteDetailTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(if (selected) GoldPrimary else Color.Transparent)
                                        .clickable { activeTab = tab }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) OnGoldPrimary else OnSurfaceVariantDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    when (activeTab) {
                        SuiteDetailTab.OVERVIEW -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = suite.editorialHeadline,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldPrimary
                                    )
                                    Text(
                                        text = suite.editorialBody1,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariantDark
                                    )
                                    Text(
                                        text = suite.editorialBody2,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariantDark
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                ResortAsyncImage(
                                    url = suite.interiorImageUrl,
                                    contentDescription = "Master Ocean Suite interior",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, SurfaceContainerLowest.copy(alpha = 0.90f))
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Master Ocean Suite",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = OnSurfaceDark
                                    )
                                    Text(
                                        text = "3,400 SQ.FT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                }
                            }
                        }

                        SuiteDetailTab.AMENITIES -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Bespoke Villa Inclusions",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldPrimary
                                    )
                                    suite.inclusions.forEach { inclusion ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = inclusion,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = OnSurfaceVariantDark
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SuiteDetailTab.POLICIES -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Stay & Arrival Protocol",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldPrimary
                                    )
                                    PolicyParagraph("Check-in / Check-out: ", suite.checkInPolicy)
                                    PolicyParagraph("Helipad Transfer: ", suite.transferPolicy)
                                    PolicyParagraph("Cancellation: ", suite.cancellationPolicy)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Sticky Bottom Booking Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .shadow(20.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceContainerLow.copy(alpha = 0.96f),
            border = BorderStroke(0.5.dp, GoldPrimary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${"%,d".format(suite.pricePerNight)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPrimary
                        )
                        Text(
                            text = " / night",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantDark,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Text(
                        text = "$dateRangeLabel • $nightsCount Nights",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariantDark
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldPrimaryFixed, GoldPrimary, GoldPrimaryContainer)
                            )
                        )
                        .clickable(onClick = onBookSuite)
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                        .testTag("detail_book_suite_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BOOK SUITE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = OnGoldPrimary
                    )
                }
            }
        }
    }

    if (showVirtualTour) {
        VirtualTourModal(
            suite = suite,
            onDismiss = { showVirtualTour = false }
        )
    }
}

@Composable
private fun PolicyParagraph(label: String, body: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = OnSurfaceDark, fontWeight = FontWeight.SemiBold)) {
                append(label)
            }
            withStyle(SpanStyle(color = OnSurfaceVariantDark)) {
                append(body)
            }
        },
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun VirtualTourModal(
    suite: Suite,
    onDismiss: () -> Unit
) {
    var panFraction by remember { mutableFloatStateOf(0.5f) }
    var activeHotspot by remember { mutableStateOf(ResortCatalog.tourHotspots.first()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceContainerLowest.copy(alpha = 0.94f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceContainer,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
            ) {
                Column {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerLow)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                            )
                            Text(
                                text = "360° LIVE VIEW • ${suite.shortName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_360_tour_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close 360 Virtual Tour",
                                tint = OnSurfaceDark
                            )
                        }
                    }

                    // Interactive Panoramic Viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .background(SurfaceContainerLowest)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    panFraction = (panFraction - dragAmount / 600f).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        ResortAsyncImage(
                            url = suite.panoramaUrl,
                            contentDescription = "360 degree panoramic view of ${suite.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle gradient + pan bias visual indicator
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            SurfaceContainerLowest.copy(alpha = 0.25f),
                                            Color.Transparent,
                                            SurfaceContainerLowest.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )

                        // Hotspot Pins
                        ResortCatalog.tourHotspots.forEach { hotspot ->
                            val isSelected = activeHotspot.id == hotspot.id
                            val biasX = ((hotspot.xFraction - 0.5f) * 1.6f) + (0.5f - panFraction) * 0.45f
                            val biasY = (hotspot.yFraction - 0.5f) * 1.6f
                            Surface(
                                modifier = Modifier
                                    .align(BiasAlignment(biasX.coerceIn(-0.9f, 0.9f), biasY.coerceIn(-0.8f, 0.8f)))
                                    .clip(CircleShape)
                                    .clickable {
                                        activeHotspot = hotspot
                                        panFraction = hotspot.panFraction
                                    }
                                    .testTag("tour_hotspot_${hotspot.id}"),
                                shape = CircleShape,
                                color = if (isSelected) GoldPrimary else SurfaceContainerLow.copy(alpha = 0.92f),
                                shadowElevation = 6.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = hotspot.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) OnGoldPrimary else OnSurfaceDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = hotspot.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) OnGoldPrimary else OnSurfaceDark
                                    )
                                }
                            }
                        }

                        // Pan Left / Right Buttons
                        IconButton(
                            onClick = { panFraction = (panFraction - 0.2f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerLow.copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Pan left",
                                tint = OnSurfaceDark
                            )
                        }

                        IconButton(
                            onClick = { panFraction = (panFraction + 0.2f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerLow.copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Pan right",
                                tint = OnSurfaceDark
                            )
                        }
                    }

                    // Active Hotspot Caption
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activeHotspot.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPrimary
                        )
                        Text(
                            text = activeHotspot.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantDark
                        )
                    }
                }
            }
        }
    }
}

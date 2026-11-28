package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CuratedExperience
import com.example.model.ResortCatalog
import com.example.model.Suite
import com.example.ui.components.ResortAsyncImage
import com.example.ui.components.amberDiningGradientBrush
import com.example.ui.components.goldGradientBrush
import com.example.ui.theme.*
import com.example.viewmodel.PortalMode
import com.example.viewmodel.ResortUiState

@Composable
fun LuxuryPortalScreen(
    uiState: ResortUiState,
    onPortalModeSelected: (PortalMode) -> Unit,
    onCheckAvailability: () -> Unit,
    onOpenDining: () -> Unit,
    onCycleDates: () -> Unit,
    onAdjustGuests: () -> Unit,
    onCycleSuiteClass: () -> Unit,
    onSuiteClick: (String) -> Unit,
    onVirtualTourClick: (String) -> Unit,
    onBookSuiteClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onConnectButler: () -> Unit,
    onExperienceRequested: (CuratedExperience) -> Unit,
    modifier: Modifier = Modifier
) {
    val carouselState = rememberLazyListState()
    val currentSuiteIndex by remember {
        derivedStateOf {
            (carouselState.firstVisibleItemIndex + 1).coerceIn(1, uiState.suites.size)
        }
    }
    var selectedExperience by remember { mutableStateOf<CuratedExperience?>(null) }

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        // Subtle Ambient Glow Orbs
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp)
                .size(width = 320.dp, height = 180.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GoldPrimary.copy(alpha = 0.10f), Color.Transparent)
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. VIP Welcome Greeting
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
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
                                text = "SANCTUARY OF SERENITY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                color = GoldPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome, Lord Sterling",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurfaceDark
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerHigh.copy(alpha = 0.92f),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Emerald Elite Tier",
                                tint = GoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "EMERALD ELITE",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary
                            )
                        }
                    }
                }
            }

            // 2. Luxury Dual Toggle: Stay vs Dine
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(10.dp, CircleShape),
                    shape = CircleShape,
                    color = SurfaceContainerLowest.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val isStay = uiState.portalMode == PortalMode.STAY
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(
                                    brush = if (isStay) goldGradientBrush() else Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                )
                                .clickable { onPortalModeSelected(PortalMode.STAY) }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                                .testTag("toggle_stay_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bed,
                                    contentDescription = null,
                                    tint = if (isStay) OnGoldPrimary else OnSurfaceVariantDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Book A Suite",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isStay) OnGoldPrimary else OnSurfaceVariantDark
                                )
                            }
                        }

                        val isDine = uiState.portalMode == PortalMode.DINE
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(
                                    brush = if (isDine) amberDiningGradientBrush() else Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                )
                                .clickable { onPortalModeSelected(PortalMode.DINE) }
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                                .testTag("toggle_dine_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestaurantMenu,
                                    contentDescription = null,
                                    tint = if (isDine) OnAmberTertiaryContainer else OnSurfaceVariantDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Order Dining",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDine) OnAmberTertiaryContainer else OnSurfaceVariantDark
                                )
                            }
                        }
                    }
                }
            }

            // 3. Quick Booking Engine Card (adapts cleanly for Stay vs Dine toggle)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow.copy(alpha = 0.94f),
                    border = BorderStroke(0.5.dp, GoldPrimary.copy(alpha = 0.14f))
                ) {
                    if (uiState.portalMode == PortalMode.STAY) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Dates Selector
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onCycleDates)
                                    .testTag("portal_dates_selector"),
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainerHighest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarToday,
                                            contentDescription = "Stay Period",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "STAY PERIOD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OutlineDark
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = uiState.dateRangeLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = OnSurfaceDark
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = SurfaceContainerHighest
                                            ) {
                                                Text(
                                                    text = "${uiState.nightsCount} Nights",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Guests & Class row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onAdjustGuests)
                                        .testTag("portal_guests_selector"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Group,
                                                contentDescription = "Guests",
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "GUESTS",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OutlineDark
                                            )
                                            Text(
                                                text = uiState.occupancyLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onCycleSuiteClass)
                                        .testTag("portal_class_selector"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.KingBed,
                                                contentDescription = "Suite Class",
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "CLASS",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OutlineDark
                                            )
                                            Text(
                                                text = uiState.selectedSuite.shortName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GoldPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // Check Sanctuary Availability Button
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(goldGradientBrush())
                                    .clickable(onClick = onCheckAvailability)
                                    .padding(vertical = 14.dp, horizontal = 16.dp)
                                    .testTag("check_availability_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "CHECK SANCTUARY AVAILABILITY",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnGoldPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = OnGoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Dine Quick Mode Card
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "24/7 IN-VILLA EPICUREAN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberTertiary
                                    )
                                    Text(
                                        text = uiState.deliveryRoomLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurfaceDark
                                    )
                                }
                                Surface(shape = CircleShape, color = SurfaceContainerHighest) {
                                    Text(
                                        text = "32 MIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${uiState.cartItemCount} items currently curated in your silver service tray ($${uiState.cartTotalPrice}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantDark
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(amberDiningGradientBrush())
                                    .clickable(onClick = onOpenDining)
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "EXPLORE GOURMET MENUS",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnAmberTertiaryContainer
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = OnAmberTertiaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Curated Bespoke Experiences Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SIGNATURE PRIVILEGES",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                color = GoldPrimary
                            )
                            Text(
                                text = "Curated Pleasures",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurfaceDark
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedExperience = ResortCatalog.curatedExperiences.first() }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "VIEW ALL",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantDark
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View all curated pleasures",
                                tint = OnSurfaceVariantDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ResortCatalog.curatedExperiences, key = { it.id }) { exp ->
                            Surface(
                                modifier = Modifier
                                    .width(146.dp)
                                    .height(132.dp)
                                    .shadow(8.dp, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedExperience = exp }
                                    .testTag("experience_card_${exp.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceContainerLow
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldSecondaryContainer.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = exp.icon,
                                            contentDescription = exp.title,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = exp.category.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OutlineDark
                                        )
                                        Text(
                                            text = exp.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnSurfaceDark,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Exclusive Room Showcase Header + Suites Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "THE SANCTUARY COLLECTION",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                color = GoldPrimary
                            )
                            Text(
                                text = "Experience Ultimate Luxury",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurfaceDark
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "$currentSuiteIndex",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldPrimary
                            )
                            Text(
                                text = "/ ${uiState.suites.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnSurfaceVariantDark
                            )
                        }
                    }

                    LazyRow(
                        state = carouselState,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.suites, key = { it.id }) { suite ->
                            SuiteShowcaseCard(
                                suite = suite,
                                isFavorite = uiState.favoriteSuiteIds.contains(suite.id),
                                onCardClick = { onSuiteClick(suite.id) },
                                onToggleFavorite = { onToggleFavorite(suite.id) },
                                onVirtualTour = { onVirtualTourClick(suite.id) },
                                onBookSuite = { onBookSuiteClick(suite.id) }
                            )
                        }
                    }
                }
            }

            // 6. Private Butler Direct Hotline Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(12.dp, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SurfaceContainerHigh, SurfaceContainer, SurfaceContainerHigh)
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SupportAgent,
                                    contentDescription = "Private Butler",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Private Butler Direct",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSurfaceDark
                                )
                                Text(
                                    text = "Instant WhatsApp & In-Villa Dispatch",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantDark
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onConnectButler)
                                .testTag("connect_butler_button"),
                            shape = CircleShape,
                            color = SurfaceContainerHighest
                        ) {
                            Text(
                                text = "CONNECT",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    selectedExperience?.let { exp ->
        AlertDialog(
            onDismissRequest = { selectedExperience = null },
            containerColor = SurfaceContainer,
            titleContentColor = GoldPrimary,
            textContentColor = OnSurfaceDark,
            icon = {
                Icon(exp.icon, contentDescription = null, tint = GoldPrimary)
            },
            title = {
                Text(exp.title, style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Text(exp.description, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantDark)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onExperienceRequested(exp)
                        selectedExperience = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGoldPrimary)
                ) {
                    Text("Request Concierge", style = MaterialTheme.typography.labelMedium)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedExperience = null }) {
                    Text("Close", color = OnSurfaceVariantDark)
                }
            }
        )
    }
}

@Composable
private fun SuiteShowcaseCard(
    suite: Suite,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onVirtualTour: () -> Unit,
    onBookSuite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(316.dp)
            .shadow(16.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag("suite_card_${suite.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceContainerLow
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            ) {
                ResortAsyncImage(
                    url = suite.cardImageUrl,
                    contentDescription = suite.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SurfaceContainerLow.copy(alpha = 0.25f),
                                    SurfaceContainerLow
                                )
                            )
                        )
                )

                // Rating Badge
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Rating",
                            tint = GoldPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${suite.rating} (${suite.reviewCount} VIP Reviews)",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                    }
                }

                // Wishlist Heart
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("favorite_suite_${suite.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLowest.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Add to Wishlist",
                            tint = if (isFavorite) GoldPrimary else OnSurfaceVariantDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom Overlay Title + Price
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = suite.tierBadge,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = EmeraldSecondary
                        )
                        Text(
                            text = suite.shortName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurfaceDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$${"%,d".format(suite.pricePerNight)}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary
                        )
                        Text(
                            text = "/ night",
                            style = MaterialTheme.typography.labelSmall,
                            color = OutlineDark
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    suite.tags.take(2).forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = tag.icon,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tag.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantDark,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Text(
                    text = suite.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariantDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onVirtualTour)
                            .testTag("virtual_tour_btn_${suite.id}"),
                        shape = CircleShape,
                        color = SurfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ViewInAr,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Tour 360°",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceDark,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(goldGradientBrush())
                            .clickable(onClick = onBookSuite)
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("book_suite_btn_${suite.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "BOOK SUITE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnGoldPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

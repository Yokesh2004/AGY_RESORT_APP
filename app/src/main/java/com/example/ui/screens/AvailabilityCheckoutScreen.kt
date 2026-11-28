package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ResortCatalog
import com.example.model.ResortImages
import com.example.ui.components.ResortAsyncImage
import com.example.ui.components.sovereignGoldGradientBrush
import com.example.ui.theme.*
import com.example.viewmodel.ResortUiState

@Composable
fun AvailabilityCheckoutScreen(
    uiState: ResortUiState,
    onQuickFilter: (String) -> Unit,
    onSwitchMonth: (Int) -> Unit,
    onSelectDay: (Int) -> Unit,
    onAdjustGuests: (Int) -> Unit,
    onToggleInclusion: (String) -> Unit,
    onSelectPaymentMethod: (String) -> Unit,
    onConfirmReservation: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onViewSuiteDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var folioExpanded by remember { mutableStateOf(true) }
    var showPaymentPicker by remember { mutableStateOf(false) }

    val suite = uiState.selectedSuite
    val thumbUrl = if (suite.id == "villa_108") ResortImages.VILLA_108_BOOKING_THUMB else suite.cardImageUrl

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        // Ambient orb
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-30).dp)
                .size(width = 320.dp, height = 240.dp)
                .background(
                    Brush.radialGradient(
                        listOf(GoldPrimary.copy(alpha = 0.10f), Color.Transparent)
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Suite Context Header Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow.copy(alpha = 0.96f),
                    border = BorderStroke(0.5.dp, GoldPrimary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onViewSuiteDetail(suite.id) },
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                ResortAsyncImage(
                                    url = thumbUrl,
                                    contentDescription = suite.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = SurfaceContainerLowest.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = suite.suiteNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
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
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "BLACK DIAMOND TIER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = suite.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurfaceDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = suite.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$${"%,d".format(suite.pricePerNight)}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = GoldPrimary
                                )
                                Text(
                                    text = "/ NIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3-Step Stepper Pills
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceContainerLowest.copy(alpha = 0.65f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StepperPill(
                                    number = "1",
                                    label = "DATES",
                                    active = true,
                                    modifier = Modifier.weight(1f)
                                )
                                StepperPill(
                                    number = "2",
                                    label = "INCLUSIONS",
                                    active = uiState.selectedInclusionIds.isNotEmpty(),
                                    modifier = Modifier.weight(1f)
                                )
                                StepperPill(
                                    number = "3",
                                    label = "RESERVE",
                                    active = uiState.reservationConfirmed,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Quick Date Filters
            item {
                val filters = listOf(
                    "Next Weekend" to Icons.Outlined.Bolt,
                    "Full Week (10% VIP Off)" to Icons.Rounded.Stars,
                    "Thanksgiving Escape" to null
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { (label, icon) ->
                        val active = uiState.selectedFilterTag == label
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onQuickFilter(label) }
                                .testTag("quick_filter_${label.take(8).lowercase().replace(" ", "_")}"),
                            shape = CircleShape,
                            color = if (active) GoldPrimary.copy(alpha = 0.16f) else SurfaceContainer,
                            border = if (active) BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (icon != null) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) GoldPrimary else OnSurfaceVariantDark
                                )
                            }
                        }
                    }
                }
            }

            // 3. Calendar Interactive Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(14.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow.copy(alpha = 0.96f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Header & Navigation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "SELECTED SANCTUARY WINDOW",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                    color = GoldPrimary
                                )
                                Text(
                                    text = uiState.monthTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurfaceDark
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = SurfaceContainer
                            ) {
                                Row(modifier = Modifier.padding(4.dp)) {
                                    IconButton(
                                        onClick = { onSwitchMonth(-1) },
                                        modifier = Modifier.size(34.dp).testTag("prev_month_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronLeft,
                                            contentDescription = "Previous Month",
                                            tint = OnSurfaceVariantDark
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSwitchMonth(1) },
                                        modifier = Modifier.size(34.dp).testTag("next_month_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = "Next Month",
                                            tint = OnSurfaceVariantDark
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Weekday headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU").forEach { dayName ->
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantDark.copy(alpha = 0.7f),
                                    modifier = Modifier.weight(1f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Calendar Grid (5 weeks = 35 cells)
                        val leadingOffset = if (uiState.selectedMonthIndex == 0) 1 else 4 // Oct 2024 starts Tue, Nov 2024 starts Fri
                        val daysInMonth = if (uiState.selectedMonthIndex == 0) 31 else 30
                        val totalCells = 35

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until 5) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    for (col in 0 until 7) {
                                        val cellIndex = row * 7 + col
                                        val dayNum = cellIndex - leadingOffset + 1
                                        if (dayNum < 1) {
                                            // Previous month filler
                                            val prevDay = (if (uiState.selectedMonthIndex == 0) 30 else 31) + dayNum
                                            CalendarFillerCell(
                                                dayText = "$prevDay",
                                                priceText = null,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else if (dayNum > daysInMonth) {
                                            // Next month trailing filler
                                            val nextDay = dayNum - daysInMonth
                                            CalendarFillerCell(
                                                dayText = "$nextDay",
                                                priceText = "$1.5k",
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            val isPastBooked = uiState.selectedMonthIndex == 0 && dayNum <= 20
                                            val isCheckIn = dayNum == uiState.checkInDay
                                            val isCheckOut = dayNum == uiState.checkOutDay
                                            val isInRange = dayNum > uiState.checkInDay && dayNum < uiState.checkOutDay
                                            val isWeekend = col == 4 || col == 5
                                            val shortPrice = if (isWeekend) "$1.5k" else "$1.4k"
                                            val fullPrice = if (isWeekend) "$${suite.pricePerNight + 100}" else "$${"%,d".format(suite.pricePerNight)}"

                                            CalendarDayCell(
                                                day = dayNum,
                                                priceText = if (isPastBooked) shortPrice else if (isCheckIn) "IN" else if (isCheckOut) "OUT" else fullPrice,
                                                isPastBooked = isPastBooked,
                                                isCheckIn = isCheckIn,
                                                isCheckOut = isCheckOut,
                                                isInRange = isInRange,
                                                onClick = { onSelectDay(dayNum) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Selected Window Status Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(GoldPrimary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarMonth,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "${uiState.shortMonthName.uppercase()} ${uiState.checkInDay} • 15:00 — ${uiState.shortMonthName.uppercase()} ${uiState.checkOutDay} • 12:00",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary
                                        )
                                        Text(
                                            text = "${uiState.nightsCount} Nights Luxury Stay Selected",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = OnSurfaceDark
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onQuickFilter("Next Weekend") },
                                    shape = CircleShape,
                                    color = SurfaceContainerHigh
                                ) {
                                    Text(
                                        text = "Modify",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Guest Configuration Bar
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow.copy(alpha = 0.96f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Group,
                                    contentDescription = "Villa Occupancy",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "VILLA OCCUPANCY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariantDark
                                )
                                Text(
                                    text = uiState.occupancyLabel,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = OnSurfaceDark
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { onAdjustGuests(-1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainer)
                                    .testTag("decrease_guests_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease guests",
                                    tint = OnSurfaceDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${uiState.totalGuests}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldPrimary
                            )
                            IconButton(
                                onClick = { onAdjustGuests(1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainer)
                                    .testTag("increase_guests_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase guests",
                                    tint = OnSurfaceDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Curated Inclusions
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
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
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Curated Inclusions",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurfaceDark
                            )
                        }
                        Text(
                            text = "BESPOKE CONCIERGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                    }

                    ResortCatalog.bookingInclusions.forEach { inclusion ->
                        val checked = uiState.selectedInclusionIds.contains(inclusion.id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .then(
                                    if (!inclusion.isComplimentaryPerk) {
                                        Modifier.clickable { onToggleInclusion(inclusion.id) }
                                    } else Modifier
                                )
                                .testTag("inclusion_${inclusion.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceContainerLow.copy(alpha = 0.96f),
                            border = if (checked && !inclusion.isComplimentaryPerk) {
                                BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.38f))
                            } else null
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (inclusion.isComplimentaryPerk) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldSecondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Complimentary perk",
                                            tint = EmeraldSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (checked) GoldPrimary else SurfaceContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = OnGoldPrimary,
                                                modifier = Modifier.size(14.dp)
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
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = inclusion.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (inclusion.perkBadge != null) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = EmeraldSecondaryContainer
                                                ) {
                                                    Text(
                                                        text = inclusion.perkBadge,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                        color = EmeraldSecondary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = inclusion.priceLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (inclusion.isComplimentaryPerk) EmeraldSecondary else GoldPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = inclusion.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariantDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Sovereign Folio Breakdown Checkout Sheet Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(20.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = SurfaceContainerLow.copy(alpha = 0.98f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Top Glowing Accent Hairline
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, GoldPrimaryContainer, Color.Transparent)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .width(48.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceVariantDark)
                            )

                            // Drawer Title & Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { folioExpanded = !folioExpanded }
                                    .testTag("toggle_folio_breakdown"),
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Sovereign Folio Breakdown",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = OnSurfaceDark
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "ITEMIZED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary
                                    )
                                    Icon(
                                        imageVector = if (folioExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "Toggle breakdown",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = folioExpanded) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceContainerLowest.copy(alpha = 0.85f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FolioLineRow(
                                            label = "${suite.shortName} (${uiState.nightsCount} Nights @ $${"%,d".format(suite.pricePerNight)})",
                                            amount = "$${"%,d".format(uiState.roomSubtotal)}.00"
                                        )
                                        FolioLineRow(
                                            label = "Curated Inclusions (${uiState.selectedInclusionIds.size} Selected)",
                                            amount = "$${"%,d".format(uiState.inclusionsTotal)}.00"
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = null,
                                                    tint = EmeraldSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Black Diamond Loyalty Savings (10%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = EmeraldSecondary
                                                )
                                            }
                                            Text(
                                                text = "-$${"%,d".format(uiState.loyaltyDiscount)}.00",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = EmeraldSecondary
                                            )
                                        }
                                        FolioLineRow(
                                            label = "Eco Marine Levy & Resort Amenities",
                                            amount = "$${uiState.ecoMarineLevy}.00"
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = SurfaceContainer.copy(alpha = 0.7f)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "TOTAL INVESTMENT",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnSurfaceVariantDark
                                                    )
                                                    Text(
                                                        text = "$${"%,d".format(uiState.totalInvestment)}.00",
                                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = GoldPrimary
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = "DUE TODAY (DEPOSIT)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EmeraldSecondary
                                                    )
                                                    Text(
                                                        text = "$${"%,d".format(uiState.depositDueToday)}.00",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = OnSurfaceDark
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Payment Instrument Selector
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceContainer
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
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(SurfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CreditCard,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = uiState.selectedPaymentMethod,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "INSTANT PRE-AUTHORIZED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSecondary
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { showPaymentPicker = true },
                                        modifier = Modifier.testTag("change_payment_button")
                                    ) {
                                        Text(
                                            text = "CHANGE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }

                            // Master Reservation CTA
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .shadow(16.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(sovereignGoldGradientBrush())
                                    .clickable(onClick = onConfirmReservation)
                                    .padding(vertical = 16.dp, horizontal = 16.dp)
                                    .testTag("confirm_reservation_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = SovereignButtonText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "CONFIRM RESERVATION & LOCK VILLA",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SovereignButtonText,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Microcopy note
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RoomService,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Instant 24/7 Butler dispatch notification sent upon confirmation.",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp, fontWeight = FontWeight.Normal),
                                    color = OnSurfaceVariantDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentPicker) {
        val methods = listOf(
            "AGY Sovereign Vault (Centurion ••918)",
            "Private Wire Escrow (Swiss ••440)",
            "Black Diamond Folio Credit"
        )
        AlertDialog(
            onDismissRequest = { showPaymentPicker = false },
            containerColor = SurfaceContainer,
            title = { Text("Select Payment Instrument", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    methods.forEach { method ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectPaymentMethod(method)
                                    showPaymentPicker = false
                                },
                            color = if (uiState.selectedPaymentMethod == method) GoldPrimary.copy(alpha = 0.16f) else SurfaceContainerLow
                        ) {
                            Text(
                                text = method,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.selectedPaymentMethod == method) GoldPrimary else OnSurfaceDark,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPaymentPicker = false }) {
                    Text("Close", color = GoldPrimary)
                }
            }
        )
    }

    if (uiState.reservationConfirmed) {
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            containerColor = SurfaceContainer,
            icon = {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(32.dp))
            },
            title = {
                Text("Sanctuary Locked", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary)
            },
            text = {
                Text(
                    text = "Reservation ${uiState.confirmedReferenceCode ?: "AGY-108-VIP"} confirmed for ${suite.name} (${uiState.dateRangeLabel}). Julian Vance has been alerted for arrival preparation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariantDark
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissConfirmation,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGoldPrimary)
                ) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun StepperPill(
    number: String,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (active) SurfaceContainerHigh else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (active) GoldPrimary else SurfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (active) OnGoldPrimary else OnSurfaceVariantDark
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (active) GoldPrimary else OnSurfaceVariantDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CalendarFillerCell(
    dayText: String,
    priceText: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.height(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayText,
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariantDark.copy(alpha = 0.28f)
        )
        if (priceText != null) {
            Text(
                text = priceText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = GoldPrimary.copy(alpha = 0.35f)
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    priceText: String,
    isPastBooked: Boolean,
    isCheckIn: Boolean,
    isCheckOut: Boolean,
    isInRange: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgModifier = when {
        isCheckIn -> Modifier
            .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
            .background(GoldPrimary)
        isCheckOut -> Modifier
            .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
            .background(GoldPrimary)
        isInRange -> Modifier.background(GoldPrimary.copy(alpha = 0.24f))
        else -> Modifier.clip(RoundedCornerShape(8.dp))
    }

    Column(
        modifier = modifier
            .height(48.dp)
            .then(bgModifier)
            .clickable(enabled = !isPastBooked, onClick = onClick)
            .testTag("calendar_day_$day"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$day",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isCheckIn || isCheckOut) FontWeight.Bold else FontWeight.Medium,
                textDecoration = if (isPastBooked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = when {
                isPastBooked -> OutlineDark.copy(alpha = 0.35f)
                isCheckIn || isCheckOut -> OnGoldPrimary
                isInRange -> GoldPrimary
                else -> OnSurfaceDark
            }
        )
        Text(
            text = priceText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 0.sp,
                textDecoration = if (isPastBooked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = when {
                isPastBooked -> OutlineDark.copy(alpha = 0.35f)
                isCheckIn || isCheckOut -> OnGoldPrimary
                else -> GoldPrimary
            }
        )
    }
}

@Composable
private fun FolioLineRow(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariantDark,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = OnSurfaceDark
        )
    }
}

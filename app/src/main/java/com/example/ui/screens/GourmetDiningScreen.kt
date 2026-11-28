package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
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
import com.example.model.DiningCategory
import com.example.model.DishBadgeStyle
import com.example.model.DishItem
import com.example.model.ResortCatalog
import com.example.model.ResortImages
import com.example.ui.components.ResortAsyncImage
import com.example.ui.theme.*
import com.example.viewmodel.DeliveryDestinationMode
import com.example.viewmodel.ResortUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GourmetDiningScreen(
    uiState: ResortUiState,
    onDeliveryModeChange: (DeliveryDestinationMode) -> Unit,
    onCycleDeliveryRoom: () -> Unit,
    onOutsideAddressChange: (String) -> Unit,
    onSelectCategory: (DiningCategory) -> Unit,
    onAddDish: (DishItem) -> Unit,
    onUpdateDishQty: (String, Int) -> Unit,
    onUpdateDiningNote: (String) -> Unit,
    onSubmitOrderToTracker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showOrderSheet by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(SurfaceDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Culinary Express Hero Visual Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(224.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                ) {
                    ResortAsyncImage(
                        url = ResortImages.DINING_HERO,
                        contentDescription = "AGY Epicurean Atelier gourmet presentation",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        SurfaceContainerLowest.copy(alpha = 0.65f),
                                        SurfaceContainerLowest
                                    )
                                )
                            )
                    )

                    // Top Floating Badges
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceContainerLowest.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stars,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "AGY EPICUREAN ATELIER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrimary
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = EmeraldSecondaryContainer.copy(alpha = 0.92f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = null,
                                    tint = OnEmeraldSecondaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "FAST TRACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldSecondaryContainer
                                )
                            }
                        }
                    }

                    // Bottom Hero Copy
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceContainerHigh.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
                                    text = "24/7 BUTLER & EXPRESS DELIVERY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrimaryFixed
                                )
                            }
                        }
                        Text(
                            text = "Gourmet Dining",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurfaceDark
                        )
                        Text(
                            text = "Curated by Master Chefs for your in-suite indulgence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Interactive Destination Selector & Delivery Mode
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainer,
                    shadowElevation = 8.dp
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
                                text = "DESTINATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantDark
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "32 MINS • HOT SEALED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrimary
                                )
                            }
                        }

                        // Segmented Toggle
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceContainerLowest
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val isRoom = uiState.deliveryMode == DeliveryDestinationMode.ROOM
                                DeliveryModeButton(
                                    icon = Icons.Outlined.Bed,
                                    label = "Deliver to Room",
                                    selected = isRoom,
                                    onClick = { onDeliveryModeChange(DeliveryDestinationMode.ROOM) },
                                    modifier = Modifier.weight(1f).testTag("deliver_to_room_tab")
                                )
                                DeliveryModeButton(
                                    icon = Icons.Outlined.NearMe,
                                    label = "Outside Address",
                                    selected = !isRoom,
                                    onClick = { onDeliveryModeChange(DeliveryDestinationMode.OUTSIDE) },
                                    modifier = Modifier.weight(1f).testTag("outside_address_tab")
                                )
                            }
                        }

                        if (uiState.deliveryMode == DeliveryDestinationMode.ROOM) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                                .clip(CircleShape)
                                                .background(GoldPrimary.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.MeetingRoom,
                                                contentDescription = null,
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = uiState.deliveryRoomLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnSurfaceDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "North Pavilion Wing • Direct Butler Plating",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                                color = OnSurfaceVariantDark
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(onClick = onCycleDeliveryRoom)
                                            .testTag("change_delivery_room_button"),
                                        shape = RoundedCornerShape(6.dp),
                                        color = SurfaceContainerHighest
                                    ) {
                                        Text(
                                            text = "CHANGE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceDark,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = uiState.outsideAddressQuery,
                                onValueChange = onOutsideAddressChange,
                                placeholder = {
                                    Text(
                                        "Enter villa, gate or PIN lookup...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariantDark
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Search, contentDescription = null, tint = GoldPrimary)
                                },
                                trailingIcon = {
                                    Surface(shape = RoundedCornerShape(6.dp), color = SurfaceContainer) {
                                        Text(
                                            text = "LIVE GPS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary.copy(alpha = 0.5f),
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedTextColor = OnSurfaceDark,
                                    unfocusedTextColor = OnSurfaceDark
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("outside_address_input")
                            )
                        }
                    }
                }
            }

            // 3. Artisanal Menus Categories Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Artisanal Menus",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurfaceDark
                        )
                        Text(
                            text = "SWIPE • 6 CATEGORIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(DiningCategory.entries) { category ->
                            val selected = uiState.selectedDiningCategory == category
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onSelectCategory(category) }
                                    .testTag("dining_category_${category.name.lowercase()}"),
                                shape = CircleShape,
                                color = if (selected) GoldPrimary else SurfaceContainer,
                                shadowElevation = if (selected) 8.dp else 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = if (selected) OnGoldPrimary else OnSurfaceDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) OnGoldPrimary else OnSurfaceDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Signature Selections Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary)
                        )
                        Text(
                            text = "Signature Selections",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurfaceDark
                        )
                    }
                    Text(
                        text = "À LA CARTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariantDark
                    )
                }
            }

            // 5. 2-Column Dish Grid
            val dishRows = uiState.filteredDishes.chunked(2)
            items(dishRows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { dish ->
                        DishCard(
                            dish = dish,
                            qtyInCart = uiState.cartQuantities[dish.id] ?: 0,
                            onAddClick = { onAddDish(dish) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 6. Direct Silverware Service Chef's Note Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RoomService,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Direct Silverware Service",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurfaceDark
                            )
                            Text(
                                text = "Your private butler arrives in formal attire with heated cloches, customized table setting, and estate wine pairings upon request.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantDark
                            )
                        }
                    }
                }
            }
        }

        // 7. Floating Active Order Drawer Pinned Above Bottom Nav
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .shadow(20.dp, CircleShape),
            shape = CircleShape,
            color = SurfaceContainerHighest.copy(alpha = 0.96f),
            border = BorderStroke(0.5.dp, GoldPrimary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = "Shopping bag",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (uiState.cartItemCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 3.dp, y = (-3).dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${uiState.cartItemCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = OnGoldPrimary
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "${uiState.cartItemCount} Items Selected",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceDark
                        )
                        Text(
                            text = "$${uiState.cartTotalPrice}.00",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(GoldPrimary)
                        .clickable { showOrderSheet = true }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("view_order_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "VIEW ORDER",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnGoldPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = OnGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOrderSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOrderSheet = false },
            containerColor = SurfaceContainerLow,
            contentColor = OnSurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "IN-SUITE SILVER SERVICE TRAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary
                )
                Text(
                    text = "Review Gourmet Order",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceDark
                )

                if (uiState.cartQuantities.isEmpty()) {
                    Text(
                        text = "Your tray is currently empty. Add selections from the Artisanal Menu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariantDark
                    )
                } else {
                    uiState.cartQuantities.entries.forEach { (dishId, qty) ->
                        val dish = ResortCatalog.dishes.firstOrNull { it.id == dishId }
                        if (dish != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dish.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnSurfaceDark
                                        )
                                        Text(
                                            text = "$${dish.price * qty}.00",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GoldPrimary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconButton(
                                            onClick = { onUpdateDishQty(dish.id, -1) },
                                            modifier = Modifier.size(34.dp).clip(CircleShape).background(SurfaceContainerHigh)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = OnSurfaceDark, modifier = Modifier.size(16.dp))
                                        }
                                        Text("$qty", style = MaterialTheme.typography.labelLarge, color = OnSurfaceDark)
                                        IconButton(
                                            onClick = { onUpdateDishQty(dish.id, 1) },
                                            modifier = Modifier.size(34.dp).clip(CircleShape).background(SurfaceContainerHigh)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = OnSurfaceDark, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.diningSpecialNote,
                        onValueChange = onUpdateDiningNote,
                        label = { Text("Butler Plating Note", color = OnSurfaceVariantDark) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = OutlineVariantDark,
                            focusedTextColor = OnSurfaceDark,
                            unfocusedTextColor = OnSurfaceDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            showOrderSheet = false
                            onSubmitOrderToTracker()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("dispatch_kitchen_order_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGoldPrimary)
                    ) {
                        Text(
                            text = "DISPATCH TO KITCHEN • $${uiState.cartTotalPrice}.00",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) SurfaceContainerHigh else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) GoldPrimary else OnSurfaceVariantDark,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) GoldPrimary else OnSurfaceVariantDark,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DishCard(
    dish: DishItem,
    qtyInCart: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when (dish.badgeStyle) {
        DishBadgeStyle.PRIMARY -> GoldPrimary
        DishBadgeStyle.SECONDARY -> EmeraldSecondaryContainer
        DishBadgeStyle.NEUTRAL -> SurfaceContainerHighest
        DishBadgeStyle.TERTIARY -> AmberTertiaryContainer
    }
    val badgeText = when (dish.badgeStyle) {
        DishBadgeStyle.PRIMARY -> OnGoldPrimary
        DishBadgeStyle.SECONDARY -> OnEmeraldSecondaryContainer
        DishBadgeStyle.NEUTRAL -> OnSurfaceVariantDark
        DishBadgeStyle.TERTIARY -> OnAmberTertiary
    }

    Surface(
        modifier = modifier.shadow(10.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceContainer
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp)
                    .background(SurfaceContainerLowest)
            ) {
                ResortAsyncImage(
                    url = dish.imageUrl,
                    contentDescription = dish.name,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = badgeBg
                ) {
                    Text(
                        text = dish.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = SurfaceContainerLowest.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = dish.rating,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceDark
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        color = OnSurfaceDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dish.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantDark,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$${dish.price}",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = GoldPrimary
                        )
                        if (qtyInCart > 0) {
                            Text(
                                text = "×$qtyInCart",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldPrimaryContainer)
                            .testTag("add_dish_${dish.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${dish.name} to order",
                            tint = OnGoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

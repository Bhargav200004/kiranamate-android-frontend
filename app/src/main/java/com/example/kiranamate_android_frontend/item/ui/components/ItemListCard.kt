package com.example.kiranamate_android_frontend.item.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.item.model.Item


@Composable
fun ItemListCard(
    modifier: Modifier = Modifier,
    item: Item,
    onToggleIsBuy: (itemId : String , isBuy : Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: (item : Item) -> Unit

    ) {
    val statusColor = if (item.isBuy) MaterialTheme.colorScheme.primaryContainer else Color(
        0xFFE9CC6E
    )
    val statusTextColor = if (item.isBuy) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFFE9CC6E)

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable { onToggleIsBuy(item.itemId, item.isBuy) },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, statusColor), // Border matches the status badge
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface // Adapts to Light/Dark background automatically
        ),
        elevation = CardDefaults.outlinedCardElevation(
            defaultElevation = 18.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {


                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.itemName.first().uppercaseChar().toString(),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Text Content
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.itemName.let {
                            it.first().uppercaseChar() + it.drop(1).lowercase()
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.itemDescription ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(32.dp) // Kept slightly smaller so it aligns nicely with the title
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.action_edit_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { onDeleteClick(item) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete_item),
                        tint = MaterialTheme.colorScheme.errorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Section: Price/Points and Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price with a "coin" icon
                Column (
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyRupee,
                            contentDescription = stringResource(R.string.cd_price_points),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = item.priceDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }


                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.item_qty_format, item.itemQuantity.toString(), item.itemQuantityType.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Dynamic Status Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor,
                    contentColor = statusTextColor,
                ) {
                    Text(
                        text = stringResource(if (item.isBuy) R.string.item_status_purchased else R.string.item_status_pending),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isBuy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.background,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}





//                    Item(
//                        itemId = "item_001",
//                        itemName = "Organic Whole Milk",
//                        itemDescription = "1 Gallon, 100% grass-fed whole milk",
//                        itemPrice = "4.49",
//                        itemQuantity = 2,
//                        isBuy = true,
//                        createdBy = "user_01",
//                        createdAt = "2026-09-01T08:30:00Z",
//                        updatedAt = "2026-09-01T08:30:00Z"
//                    )

//                    var mockItem by remember {
//                        mutableStateOf(
//                            Item(
//                                itemId = "item_001",
//                                itemName = "Organic Whole Milk",
//                                itemDescription = "100% grass-fed whole milk",
//                                itemPrice = "4.49",
//                                itemQuantity = 2.0,
//                                isBuy = false, // Try toggling this to true to see the check circle
//                                createdBy = "user_01",
//                                createdAt = "2026-09-01T08:30:00Z",
//                                updatedAt = "2026-09-01T08:30:00Z"
//                            )
//                        )
//                    }
//
//                    val scrollState = rememberScrollState()
//
//                    Column(
//                        modifier = Modifier.verticalScroll(scrollState)
//                    ) {
//
//
//
//                        // Render the accessible card
//                        ShoppingItemCard(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard1(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard2(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard4(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard3Adjusted(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard5(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            createdBy = mockItem.createdBy,
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard6(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallons",
//                            createdBy = mockItem.createdBy,
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//                        ShoppingItemCard7(
//                            modifier = Modifier.padding(16.dp),
//                            itemName = mockItem.itemName,
//                            itemDescription = mockItem.itemDescription ?: "",
//                            itemPrice = mockItem.itemPrice,
//                            itemQuantity = mockItem.itemQuantity,
//                            quantityType = "Gallon",
//                            isBuy = mockItem.isBuy,
//                            onCheckedChange = { isChecked ->
//                                mockItem = mockItem.copy(isBuy = isChecked)
//                            }
//                        )
//
//
//
//
//                    }




// This section reference cards

//@Composable
//fun ShoppingItemCard7(
//    modifier: Modifier = Modifier,
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//) {
//
//
//
//    val outlineColor = Color(0xFFEEEEEE) // Light gray border for the card
//    val accentRed = Color(0xFFE53935)    // Red accent for the button
//    val textPrimary = Color(0xFF222222)  // Dark text for title and price
//    val textSecondary = Color(0xFF757575) // Gray text for description
//
//    OutlinedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight(),
//        shape = RoundedCornerShape(16.dp),
//        border = BorderStroke(1.dp, outlineColor),
//        colors = CardDefaults.outlinedCardColors(
//            containerColor = Color.White
//        )
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp)
//        ) {
//            // Top Section: Image, Title, and Description
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.Top
//            ) {
//                // Image Placeholder
//                Box(
//                    modifier = Modifier
//                        .size(64.dp)
//                        .clip(RoundedCornerShape(12.dp))
//                        .background(Color(0xFFFFF8E1)), // Soft yellow/pastel background
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Rounded.ShoppingBasket,
//                        contentDescription = "Item Image",
//                        tint = Color(0xFFFFB300),
//                        modifier = Modifier.size(32.dp)
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(16.dp))
//
//                // Text Content
//                Column(
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text(
//                        text = itemName,
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.Bold,
//                        color = textPrimary,
//                        maxLines = 1,
//                        overflow = TextOverflow.Ellipsis
//                    )
//
//                    Spacer(modifier = Modifier.height(4.dp))
//
//                    Text(
//                        text = itemDescription,
//                        style = MaterialTheme.typography.bodySmall,
//                        color = textSecondary,
//                        lineHeight = 16.sp,
//                        maxLines = 2,
//                        overflow = TextOverflow.Ellipsis
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Bottom Section: Price/Points and Action Button
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Price with a "coin" icon
//                Row(
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        imageVector = Icons.Rounded.MonetizationOn,
//                        contentDescription = "Price/Points",
//                        tint = Color(0xFF9E9E9E),
//                        modifier = Modifier.size(18.dp)
//                    )
//
//                    Spacer(modifier = Modifier.width(6.dp))
//
//                    Text(
//                        text = itemPrice,
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.ExtraBold,
//                        color = textPrimary
//                    )
//
//                    Spacer(modifier = Modifier.width(8.dp))
//
//                    // Added quantity discreetly next to price to maintain the data model structure
//                    Text(
//                        text = "(Qty: $itemQuantity $quantityType)",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = textSecondary
//                    )
//                }
//
//                // Action Button (Outlined, pill-shaped)
//                OutlinedButton(
//                    onClick = { onCheckedChange?.invoke(!isBuy) },
//                    shape = RoundedCornerShape(50),
//                    border = BorderStroke(
//                        width = 1.dp,
//                        color = if (isBuy) outlineColor else accentRed
//                    ),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = if (isBuy) textSecondary else accentRed
//                    ),
//                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
//                    modifier = Modifier.height(32.dp)
//                ) {
//                    Text(
//                        text = if (isBuy) "Comprado" else "Participar", // Or "Bought" / "Buy"
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard6(
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    createdBy: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//    modifier: Modifier = Modifier
//) {
//    // Dark theme colors based on the reference image
//    val cardBackgroundColor = Color(0xFF222224)
//    val primaryTextColor = Color.White
//    val secondaryTextColor = Color(0xFFB3B3B3)
//    val buttonActiveColor = Color.White
//    val buttonActiveText = Color.Black
//    val buttonInactiveColor = Color(0xFF333333)
//    val buttonInactiveText = Color.White
//
//    Card(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight(),
//        shape = RoundedCornerShape(12.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = cardBackgroundColor
//        )
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp)
//        ) {
//            // Top Section: Title and Quantity
//            Text(
//                text = itemName,
//                style = MaterialTheme.typography.titleMedium,
//                fontWeight = FontWeight.Bold,
//                color = primaryTextColor,
//                maxLines = 2,
//                overflow = TextOverflow.Ellipsis
//            )
//
//            Spacer(modifier = Modifier.height(6.dp))
//
//            Text(
//                text = "Qty: $itemQuantity $quantityType",
//                style = MaterialTheme.typography.bodySmall,
//                color = secondaryTextColor
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Bottom Section: Icon, Price/Details, and Buy Button
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Left: Placeholder Icon (matching the Red Sox logo position)
//                Box(
//                    modifier = Modifier
//                        .size(40.dp)
//                        .background(Color.Transparent),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Rounded.LocalOffer,
//                        contentDescription = "Item Icon",
//                        tint = Color(0xFFE53935), // A red tint for visual pop
//                        modifier = Modifier.size(32.dp)
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(12.dp))
//
//                // Middle: Price, Description, and Creator
//                Column(
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text(
//                        text = "US$$itemPrice",
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.ExtraBold,
//                        color = primaryTextColor
//                    )
//
//                    Text(
//                        text = itemDescription,
//                        style = MaterialTheme.typography.bodySmall,
//                        color = secondaryTextColor,
//                        maxLines = 1,
//                        overflow = TextOverflow.Ellipsis
//                    )
//
//                    Text(
//                        text = "Created by $createdBy",
//                        fontSize = 11.sp,
//                        color = secondaryTextColor.copy(alpha = 0.8f),
//                        maxLines = 1,
//                        overflow = TextOverflow.Ellipsis
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(12.dp))
//
//                // Right: Pill-shaped Action Button
//                Surface(
//                    shape = CircleShape,
//                    color = if (isBuy) buttonInactiveColor else buttonActiveColor,
//                    modifier = Modifier
//                        .clip(CircleShape)
//                        .clickable { onCheckedChange?.invoke(!isBuy) }
//                ) {
//                    Text(
//                        text = if (isBuy) "Bought" else "Buy",
//                        fontWeight = FontWeight.Bold,
//                        fontSize = 13.sp,
//                        color = if (isBuy) buttonInactiveText else buttonActiveText,
//                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard5(
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    createdBy: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//    modifier: Modifier = Modifier
//) {
//    // Colors based on the reference badge styles
//    val badgeBgColor = if (isBuy) Color(0xFFE8F5E9) else Color(0xFFFFEBEB) // Soft Green vs Soft Red
//    val badgeTextColor = if (isBuy) Color(0xFF2E7D32) else Color(0xFFC62828) // Dark Green vs Dark Red
//
//    OutlinedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            .clickable { onCheckedChange?.invoke(!isBuy) },
//        shape = RoundedCornerShape(12.dp),
//        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
//        colors = CardDefaults.outlinedCardColors(
//            containerColor = Color.White
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            // Left Column: Badge, Title, Description, Avatar
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                // Top Badge
//                Surface(
//                    shape = RoundedCornerShape(4.dp),
//                    color = badgeBgColor
//                ) {
//                    Text(
//                        text = if (isBuy) "Purchased" else "Pending Purchase",
//                        color = badgeTextColor,
//                        fontSize = 11.sp,
//                        fontWeight = FontWeight.Medium,
//                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
//                    )
//                }
//
//                Spacer(modifier = Modifier.height(10.dp))
//
//                // Title
//                Text(
//                    text = itemName,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Black,
//                    textDecoration = if (isBuy) TextDecoration.LineThrough else TextDecoration.None
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                // Description
//                Text(
//                    text = itemDescription,
//                    style = MaterialTheme.typography.bodySmall,
//                    color = Color.DarkGray,
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis
//                )
//
//                Spacer(modifier = Modifier.height(12.dp))
//
//                // Bottom Row: Avatar and User / Quantity Info
//                Row(
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    // Avatar Placeholder
//                    Box(
//                        modifier = Modifier
//                            .size(20.dp)
//                            .background(Color(0xFFEEEEEE), CircleShape),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Icon(
//                            imageVector = Icons.Rounded.Person,
//                            contentDescription = "User Avatar",
//                            tint = Color.Gray,
//                            modifier = Modifier.size(14.dp)
//                        )
//                    }
//
//                    Spacer(modifier = Modifier.width(8.dp))
//
//                    Text(
//                        text = "$createdBy • Qty: $itemQuantity $quantityType",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = Color.Gray
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Right Column: Image and ID/Price
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                // Image Placeholder (mimicking the car image)
//                Box(
//                    modifier = Modifier
//                        .size(width = 60.dp, height = 40.dp)
//                        .clip(RoundedCornerShape(4.dp))
//                        .background(Color(0xFFF5F5F5)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Rounded.Image,
//                        contentDescription = "Item Image",
//                        tint = Color.LightGray
//                    )
//                }
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                // Price (mimicking the ID text)
//                Text(
//                    text = "$$itemPrice",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = Color.DarkGray
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard4(
//    modifier: Modifier = Modifier,
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//
//    ) {
//    // Solid colors inspired directly by the reference image's wallet passes
//    val unboughtColor = Color(0xFFF4A26C) // Solid peach/orange pass
//    val boughtColor = Color(0xFF8E9F76)   // Solid muted green pass
//
//    val containerColor = if (isBuy) boughtColor else unboughtColor
//    val contentColor = Color(0xFF1E1E1E) // High contrast dark text
//
//    Card(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            // Highly rounded corners typical of wallet passes
//            .clip(RoundedCornerShape(28.dp))
//            .clickable { onCheckedChange?.invoke(!isBuy) },
//        shape = RoundedCornerShape(28.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = containerColor,
//            contentColor = contentColor
//        )
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(20.dp)
//        ) {
//            // Top Row: Circular Icon & Status/Price Pill
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.Top
//            ) {
//                // Left Icon inside a white circular background
//                Box(
//                    modifier = Modifier
//                        .size(40.dp)
//                        .background(Color.White, CircleShape),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = if (isBuy) Icons.Rounded.Circle else Icons.Rounded.LocalMall,
//                        contentDescription = "Status Icon",
//                        tint = containerColor, // Icon matches the card background
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//
//                // Right Pill Badge (Price or Purchased label)
//                Surface(
//                    shape = RoundedCornerShape(50),
//                    // Semi-transparent white to mimic the "On time" badge
//                    color = Color.White.copy(alpha = 0.35f),
//                    contentColor = contentColor
//                ) {
//                    Text(
//                        text = if (isBuy) "Purchased" else "$$itemPrice",
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold,
//                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            // Middle Row: Prominent Item Name (Mimicking the JFK -> FRA text)
//            Text(
//                text = itemName,
//                style = MaterialTheme.typography.headlineMedium,
//                fontWeight = FontWeight.ExtraBold,
//                color = contentColor,
//                maxLines = 1,
//                overflow = TextOverflow.Ellipsis
//            )
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            // Bottom Row: Description and Quantity
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.Bottom
//            ) {
//                Text(
//                    text = itemDescription,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = contentColor.copy(alpha = 0.8f),
//                    modifier = Modifier.weight(1f),
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis
//                )
//
//                Spacer(modifier = Modifier.width(16.dp))
//
//                Text(
//                    text = "Qty: $itemQuantity $quantityType",
//                    style = MaterialTheme.typography.labelLarge,
//                    fontWeight = FontWeight.Bold,
//                    color = contentColor
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard3Adjusted(
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//    modifier: Modifier = Modifier
//) {
//    // Custom colors defining the "Card 3" style
//    val cardBackgroundColor = Color(0xFFFCEBEA)
//    val badgeBackgroundColor = Color(0xFFE2E8F0)
//    val imageBackgroundColor = Color(0xFFFFD4CA)
//    val outlineColor = Color(0xFF2D2D2D)
//
//    OutlinedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            // Entire card is clickable for accessibility (from V2)
//            .clickable { onCheckedChange?.invoke(!isBuy) },
//        shape = RoundedCornerShape(16.dp),
//        border = BorderStroke(1.5.dp, outlineColor),
//        colors = CardDefaults.outlinedCardColors(
//            containerColor = cardBackgroundColor
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Left: Status / Checkbox Icon (from V2)
//            Icon(
//                imageVector = if (isBuy) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
//                contentDescription = if (isBuy) "Marked as bought" else "Mark as unbought",
//                modifier = Modifier.size(32.dp),
//                tint = outlineColor
//            )
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Middle: Details (Badge, Title, Desc, Price)
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                // Pill Badge repurposed for Quantity (from V3 + V2)
//                Surface(
//                    shape = RoundedCornerShape(50),
//                    color = badgeBackgroundColor,
//                    modifier = Modifier.padding(bottom = 8.dp)
//                ) {
//                    Text(
//                        text = "Qty: $itemQuantity $quantityType",
//                        fontSize = 11.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = outlineColor,
//                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
//                    )
//                }
//
//                // Title with Strikethrough logic
//                Text(
//                    text = itemName,
//                    style = MaterialTheme.typography.titleLarge,
//                    fontWeight = FontWeight.ExtraBold,
//                    color = outlineColor,
//                    textDecoration = if (isBuy) TextDecoration.LineThrough else TextDecoration.None
//                )
//
//                Spacer(modifier = Modifier.height(2.dp))
//
//                // Description (from V1)
//                Text(
//                    text = itemDescription,
//                    style = MaterialTheme.typography.bodySmall,
//                    color = outlineColor.copy(alpha = 0.7f),
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // Price (from V3 layout style)
//                Text(
//                    text = "Price : $$itemPrice",
//                    style = MaterialTheme.typography.bodyMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = outlineColor
//                )
//            }
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Right: Image Placeholder block (from V3)
//            Box(
//                modifier = Modifier
//                    .size(width = 80.dp, height = 100.dp)
//                    .background(imageBackgroundColor, RoundedCornerShape(12.dp))
//                    .border(1.dp, outlineColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    imageVector = Icons.Rounded.ShoppingBasket,
//                    contentDescription = "Item Category Image",
//                    tint = outlineColor.copy(alpha = 0.6f),
//                    modifier = Modifier.size(36.dp)
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard2(
//    modifier: Modifier = Modifier,
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//
//    ) {
//    val cardShape = RoundedCornerShape(16.dp)
//
//    OutlinedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            .clip(cardShape)
//            .clickable { onCheckedChange?.invoke(!isBuy) },
//        shape = cardShape,
//        // 1. Subtle, low-opacity border
//        border = BorderStroke(
//            width = 0.5.dp,
//            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
//        ),
//        // 2. Soft elevation for the neumorphic lift
//        elevation = CardDefaults.outlinedCardElevation(
//            defaultElevation = 2.dp
//        ),
//        colors = CardDefaults.outlinedCardColors(
//            containerColor = MaterialTheme.colorScheme.surface
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp, vertical = 20.dp), // More vertical breathing room
//            // 3. Utilizing SpaceBetween to push ends to the edges
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//
//            // Group Leading Icon and Middle Text to keep them anchored left
//            Row(
//                modifier = Modifier.weight(1f),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Leading Circular Icon
//                Icon(
//                    imageVector = if (isBuy) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
//                    contentDescription = if (isBuy) "Marked as bought" else "Mark as unbought",
//                    modifier = Modifier.size(32.dp),
//                    tint = if (isBuy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
//                )
//
//                Spacer(modifier = Modifier.width(16.dp))
//
//                // Middle Text Block (High Contrast Typography)
//                Column(modifier = Modifier.padding(end = 8.dp)) {
//                    Text(
//                        text = itemName,
//                        style = MaterialTheme.typography.titleLarge,
//                        fontWeight = FontWeight.ExtraBold, // High contrast
//                        color = MaterialTheme.colorScheme.onSurface,
//                        textDecoration = if (isBuy) TextDecoration.LineThrough else TextDecoration.None
//                    )
//
//                    Spacer(modifier = Modifier.height(2.dp))
//
//                    Text(
//                        text = itemDescription,
//                        style = MaterialTheme.typography.bodyMedium,
//                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), // Muted for hierarchy
//                        maxLines = 1, // Kept to 1 line for minimal list feel
//                        overflow = TextOverflow.Ellipsis
//                    )
//                }
//            }
//
//            // Trailing Action/Price Block
//            Column(
//                horizontalAlignment = Alignment.End
//            ) {
//                Text(
//                    text = "$$itemPrice",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//
//                Spacer(modifier = Modifier.height(2.dp))
//
//                Text(
//                    text = "Qty: $itemQuantity $quantityType",
//                    style = MaterialTheme.typography.labelMedium,
//                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard1(
//    modifier: Modifier = Modifier,
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//
//    ) {
//    // Defines the shape for both the card, clipping, and the glass border
//    val glassShape = RoundedCornerShape(16.dp)
//
//    ElevatedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            .clip(glassShape)
//            // Maintains the large touch target for accessibility
//            .clickable { onCheckedChange?.invoke(!isBuy) }
//            // 1. The glassmorphic faint translucent stroke
//            .border(
//                width = 1.dp,
//                color = Color.White.copy(alpha = 0.4f),
//                shape = glassShape
//            ),
//        shape = glassShape,
//        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
//        // 2. Set container to transparent to let our custom background show through
//        colors = CardDefaults.elevatedCardColors(
//            containerColor = Color.Transparent
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                // 3. Solid translucent background instead of a gradient
//                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Left: Large Circular Toggle
//            Icon(
//                imageVector = if (isBuy) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
//                contentDescription = if (isBuy) "Marked as bought" else "Mark as unbought",
//                modifier = Modifier.size(36.dp),
//                tint = if (isBuy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
//            )
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Middle: Name and Description
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                Text(
//                    text = itemName,
//                    style = MaterialTheme.typography.titleLarge,
//                    fontWeight = FontWeight.Bold,
//                    textDecoration = if (isBuy) TextDecoration.LineThrough else TextDecoration.None
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                Text(
//                    text = itemDescription,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant,
//                    maxLines = 2,
//                    overflow = TextOverflow.Ellipsis
//                )
//            }
//
//            Spacer(modifier = Modifier.width(12.dp))
//
//            // Right: Price and Quantity
//            Column(
//                horizontalAlignment = Alignment.End
//            ) {
//                Text(
//                    text = "$$itemPrice",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                Text(
//                    text = "Qty: $itemQuantity $quantityType",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ShoppingItemCard(
//    modifier: Modifier = Modifier,
//    itemName: String,
//    itemDescription: String,
//    itemPrice: String,
//    itemQuantity: Double,
//    quantityType: String,
//    isBuy: Boolean,
//    onCheckedChange: ((Boolean) -> Unit)? = null,
//
//    ) {
//    ElevatedCard(
//        modifier = modifier
//            .fillMaxWidth()
//            .wrapContentHeight()
//            // Make the entire card clickable for a massive touch target
//            .clip(CardDefaults.elevatedShape)
//            .clickable { onCheckedChange?.invoke(!isBuy) },
//        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Left: Large Circular Toggle (Radio/Check style)
//            Icon(
//                imageVector = if (isBuy) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
//                contentDescription = if (isBuy) "Marked as bought" else "Mark as unbought",
//                modifier = Modifier.size(36.dp), // Increased size for better visibility
//                tint = if (isBuy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
//            )
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            // Middle: Name and Description
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                Text(
//                    text = itemName,
//                    style = MaterialTheme.typography.titleLarge,
//                    fontWeight = FontWeight.Bold,
//                    textDecoration = if (isBuy) TextDecoration.LineThrough else TextDecoration.None
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                Text(
//                    text = itemDescription,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant,
//                    maxLines = 2,
//                    overflow = TextOverflow.Ellipsis
//                )
//            }
//
//            Spacer(modifier = Modifier.width(12.dp))
//
//            // Right: Price and Quantity
//            Column(
//                horizontalAlignment = Alignment.End
//            ) {
//                Text(
//                    text = "$$itemPrice",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                Text(
//                    text = "Qty: $itemQuantity $quantityType",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//        }
//    }
//}
package com.example.kiranamate_android_frontend.groupItemList.ui.components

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
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import kotlin.text.plus

@Composable
fun GroupItemListCard(
    modifier: Modifier = Modifier,
    groupItem: GroupItem,
    onToggleIsBuy: (itemId : String , isBuy : Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: (groupItem: GroupItem) -> Unit

) {
    val statusColor = if (groupItem.isBuy) MaterialTheme.colorScheme.primaryContainer else Color(
        0xFFE9CC6E
    )
    val statusTextColor = if (groupItem.isBuy) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFFE9CC6E)

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable { onToggleIsBuy(groupItem.itemId, groupItem.isBuy) },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, statusColor),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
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
                        text = groupItem.itemName.first().uppercaseChar().toString(),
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
                        text = groupItem.itemName.let {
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
                        text = groupItem.itemDescription ?: "",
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
                    onClick = { onDeleteClick(groupItem) },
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
                            text = groupItem.priceDisplay ?: stringResource(R.string.item_no_price),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }


                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.item_qty_format, groupItem.itemQuantity.toString(), groupItem.itemQuantityType.toString()),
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
                        text = stringResource(if (groupItem.isBuy) R.string.item_status_purchased else R.string.item_status_pending),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (groupItem.isBuy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.background,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stringResource(R.string.group_item_created_by, groupItem.createdBy))
        }
    }
}

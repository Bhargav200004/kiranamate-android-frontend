package com.example.kiranamate_android_frontend
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.kiranamate_android_frontend.auth.data.remote.dto.PoolNotificationResponse
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroceryEventManager
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GrocerySyncEvent
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object NotificationMessage {
    const val ITEM_ADDED = "ITEM_ADDED"
    const val ITEM_DELETED = "ITEM_DELETED"
    const val ITEM_UPDATED = "ITEM_UPDATED"
    const val ITEM_IS_BUY_TOGGLED = "ITEM_IS_BUY_TOGGLED"
}

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class KiranaMessagingService : FirebaseMessagingService() {

    override fun onRegistered(installationId: String) {
        super.onRegistered(installationId)

    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        if (message.data.isNotEmpty()) {
            val data = message.data
            val type = data["type"]
            val groupId = data["pool_id"] ?: return
            val itemId = data["item_id"] ?: return

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    when (type){
                        NotificationMessage.ITEM_ADDED, NotificationMessage.ITEM_UPDATED -> {

                            val itemPriceRaw = data["item_price"]?.toDoubleOrNull() ?: 0.0
                            val createdAtRaw = data["created_at"] ?: ""

                            // 1. Calculate the UI formatting fields
                            val parsedDate = GroupItem.parseDate(createdAtRaw)
                            val dateHeader = GroupItem.calculateDateHeader(parsedDate)
                            val timeStr = GroupItem.calculateTimeDisplay(parsedDate)

                            val item = GroupItem(
                                groupId = data["pool_id"] ?: "",
                                itemId = data["item_id"] ?: "",
                                itemName = data["item_name"] ?: "",
                                itemDescription = data["item_description"]?.takeIf { it.isNotBlank() },
                                itemPrice = itemPriceRaw,
                                itemQuantity = data["item_quantity"]?.toDoubleOrNull() ?: 0.0,
                                itemQuantityType = QuantityTypeEnum.valueOf(
                                    data["item_quantity_type"] ?: "OTHER"
                                ),
                                isBuy = data["is_buy"].toBoolean(),
                                createdBy = data["created_by"] ?: "",
                                createdAt = createdAtRaw,

                                // Assign the newly calculated static fields
                                priceDisplay = "$itemPriceRaw",
                                timeDisplay = timeStr,
                                dateHeaderDisplay = dateHeader
                            )

                            if (type == NotificationMessage.ITEM_ADDED){
                                GroceryEventManager.emitEvent(GrocerySyncEvent.ItemAdded(item = item))
                            } else {
                                GroceryEventManager.emitEvent(GrocerySyncEvent.ItemUpdated(item))
                            }
                        }

                        NotificationMessage.ITEM_DELETED -> {
                            GroceryEventManager.emitEvent(GrocerySyncEvent.ItemDeleted(groupId = groupId , itemId = itemId))
                        }

                        NotificationMessage.ITEM_IS_BUY_TOGGLED -> {
                            val isBuy = data["is_buy"].toBoolean()
                            GroceryEventManager.emitEvent(GrocerySyncEvent.ItemIsBuyToggled(groupId = groupId, itemId = itemId , isBuy = isBuy))
                        }
                    }

                } catch (e : Exception){
                    Log.e("KiranaMessaging", "Error parsing FCM payload: ${e.message}")
                }
            }
        }
    }
}

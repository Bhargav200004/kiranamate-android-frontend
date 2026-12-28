package com.example.kiranamate_android_frontend.group.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun GroupInviteCodeShareButton(inviteCode : String) {
    val context = LocalContext.current
    val inviteMessage = """
                                    🛒 Let's make grocery shopping a breeze! 
                                    
                                    Join our shared grocery list group so we can plan meals and shop together without missing a thing.
                                    
                                    Use my invite code to join: $inviteCode
                                    
                                    See you there! 🍎🍞🥦
                                """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, inviteMessage)
        putExtra(Intent.EXTRA_TITLE, "Share Grocery Group Invite")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, null)

    IconButton(
        modifier = Modifier.size(20.dp),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = Color.Yellow
        ),
        onClick = {
            context.startActivity(shareIntent)
        }
    ) {
        Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Share Button"
        )
    }
}
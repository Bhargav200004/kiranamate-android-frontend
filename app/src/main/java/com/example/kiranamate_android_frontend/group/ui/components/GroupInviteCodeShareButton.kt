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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.R

@Composable
fun GroupInviteCodeShareButton(inviteCode : String) {
    val context = LocalContext.current
    val inviteMessage = stringResource(R.string.groups_share_invite_message, inviteCode)
    val shareTitle = stringResource(R.string.groups_share_invite_title)

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, inviteMessage)
        putExtra(Intent.EXTRA_TITLE, shareTitle)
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
            contentDescription = stringResource(R.string.cd_share_button)
        )
    }
}
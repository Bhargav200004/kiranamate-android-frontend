package com.example.kiranamate_android_frontend.group.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvatarWithNotification(
    name: String,
    notificationCount: Int,
    modifier: Modifier = Modifier
) {

    val initial = name.take(1).uppercase()

    Box(modifier = modifier) {


        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xFFE9CC6E))
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = Color.DarkGray,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
        }

//        if (notificationCount > 0) { // Only render if there are notifications
//            Box(
//                modifier = Modifier
//                    .align(Alignment.TopEnd)
//                    .offset(x = (3).dp, y = (-1).dp)
//                    .size(25.dp)
//                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
//                contentAlignment = Alignment.Center
//            ) {
//                Text(
//                    text = if (notificationCount > 9) "9+" else notificationCount.toString(),
//                    color = Color.White,
//                    fontSize = 10.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//        }
    }
}
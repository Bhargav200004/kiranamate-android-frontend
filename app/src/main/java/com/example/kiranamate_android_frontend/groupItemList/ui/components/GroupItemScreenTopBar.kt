package com.example.kiranamate_android_frontend.groupItemList.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.R
import com.example.kiranamate_android_frontend.ui.theme.DarkSurfaceVar
import com.example.kiranamate_android_frontend.ui.theme.ErrorRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupItemScreenTopBar(groupName : String = "user" , onNavigationBack : () -> Unit) {
    TopAppBar(
        modifier = Modifier.padding(bottom = 8.dp),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        title = {
            Column(
                modifier = Modifier.padding(top = 9.dp , bottom = 8.dp),
            )
            {
                Text(
                    text = groupName.uppercase(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp
                    )
                )
                Text(
                    text  = stringResource(R.string.group_items_topbar_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigationBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack , contentDescription = stringResource(R.string.cd_back_button))
            }
        }
    )
}
package com.kiranamate.app.groupItemList.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kiranamate.app.R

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
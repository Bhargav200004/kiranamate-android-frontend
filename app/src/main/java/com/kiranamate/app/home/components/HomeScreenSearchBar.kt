package com.kiranamate.app.home.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.kiranamate.app.ui.theme.DarkSurface
import com.kiranamate.app.ui.theme.DividerColor
import com.kiranamate.app.ui.theme.KiraGreen
import com.kiranamate.app.ui.theme.OnDarkDisabled
import com.kiranamate.app.ui.theme.OnDarkHigh
import com.kiranamate.app.ui.theme.OnDarkMedium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenSearchBar(
    searchQuery : String,
    onSearchQueryChange : (String) -> Unit
) {
    OutlinedTextField(
        value         = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder   = { Text("Search items…", color = OnDarkDisabled) },
        leadingIcon   = {
            Icon(Icons.Default.Search, contentDescription = null, tint = OnDarkMedium)
        },
        singleLine = true,
        shape      = RoundedCornerShape(36.dp),
        colors     = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = KiraGreen,
            unfocusedBorderColor    = DividerColor,
            focusedTextColor        = OnDarkHigh,
            unfocusedTextColor      = OnDarkHigh,
            cursorColor             = KiraGreen,
            focusedContainerColor   = DarkSurface,
            unfocusedContainerColor = DarkSurface
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
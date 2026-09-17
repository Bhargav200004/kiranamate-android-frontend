package com.example.kiranamate_android_frontend.home.components

import android.opengl.Matrix.length
import android.text.TextUtils.replace
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.kiranamate_android_frontend.ui.theme.DarkSurface
import com.example.kiranamate_android_frontend.ui.theme.DividerColor
import com.example.kiranamate_android_frontend.ui.theme.KiraGreen
import com.example.kiranamate_android_frontend.ui.theme.OnDarkDisabled
import com.example.kiranamate_android_frontend.ui.theme.OnDarkHigh
import com.example.kiranamate_android_frontend.ui.theme.OnDarkMedium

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
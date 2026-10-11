package com.example.kiranamate_android_frontend.groupItemList.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListUiState
import com.example.kiranamate_android_frontend.groupItemList.viewmodel.GroupItemListViewModel
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum

@Composable
fun AddAndUpdateGroupItemForm(
    uiState: GroupItemListUiState,
    viewModel: GroupItemListViewModel,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .imePadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.isAddMode) "Add Items" else "Edit Item",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.formError != null) {
            Text(
                text = uiState.formError,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        CleanFormLabel("Item")
        CleanFormField(
            value = uiState.formName,
            onValueChange = { itemName ->
                viewModel.onFormNameChange(name = itemName)
            } ,
            placeholder = "Add name of item"
        )

        Spacer(Modifier.height(16.dp))

        CleanFormLabel("Description") // Kept from your old code, styled to match new UI
        CleanFormField(
            value = uiState.formDescription,
            onValueChange = {itemDescription ->
                viewModel.onFormDescriptionChange(description = itemDescription)
            },
            placeholder = "Short note...",
            singleLine = false
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(0.5f)) {
                CleanFormLabel("Quantity")
                CleanFormField(
                    value = uiState.formQuantity,
                    onValueChange = {itemQuality->
                        viewModel.onFormQuantityChange(quantity = itemQuality)
                    },
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                )
            }

            Column(modifier = Modifier.weight(0.4f)) {
                val options =  QuantityTypeEnum.entries
                var expanded by remember { mutableStateOf(false) }
                var selectedOption by remember { mutableStateOf(options[options.size - 1]) }

                CleanFormLabel("Unit")

                Box {
                    // The visual field (matches your existing UI style perfectly)
                    CleanFormField(
                        value = selectedOption.name,
                        onValueChange = {}, // Read-only, updated via dropdown
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = Color.Gray,
                                modifier = Modifier.rotate(if (expanded) 180f else 0f)
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Transparent)
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option.name, color = Color.Black) },
                                onClick = {
                                    selectedOption = option
                                    expanded = false
                                    viewModel.onFormQuantityTypeChange(option.name)
                                }
                            )
                        }
                    }
                }
            }
        }


        Spacer(Modifier.height(16.dp))

        CleanFormLabel("Amount (per item)")
        CleanFormField(
            value = uiState.formPrice,
            onValueChange = {itemPrice ->
                viewModel.onFormPriceChange(price = itemPrice)
            },
            placeholder = "0.00",
            keyboardType = KeyboardType.Decimal,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.CurrencyRupee,
                    contentDescription = "Rupee",
                    tint = MaterialTheme.colorScheme.surface
                )
            }
        )

        Spacer(Modifier.height(24.dp))


        Spacer(modifier = Modifier.weight(1f)) // Push button to bottom


        Button(
            onClick  = { viewModel.submitForm() },
            enabled  = !uiState.isFormSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1A1A1A),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF1A1A1A).copy(alpha = 0.5f)
            )
        ) {
            if (uiState.isFormSubmitting) {
                CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(
                    text = if (uiState.isAddMode) "Add Item" else "Update Item",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp)) // Push button to bottom

        Button(
            onClick  = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onError,
                contentColor = Color.White,
            )
        ) {
            Text(
                text = "Cancel",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun CleanFormLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.DarkGray,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        ),
        modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
    )
}


@Composable
fun CleanFormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 15.sp
        ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, Color(0xFFE0E0E0)), // Light grey border
                        RoundedCornerShape(12.dp) // Rounded corners matching reference
                    )
                    .background(Color(0xFFFAFAFA), RoundedCornerShape(12.dp)) // Very subtle off-white fill
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.LightGray,
                            fontSize = 15.sp
                        )
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }
    )
}
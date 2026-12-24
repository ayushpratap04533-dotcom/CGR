package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalogue
import com.example.data.Product
import com.example.data.SmartUnitValidator
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SkuBadge
import com.example.ui.components.SmartCheckPreviewBanner
import com.example.ui.theme.LocalWholesaleColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateOrderScreen(
    onBack: () -> Unit,
    onCreate: (customer: String, product: Product, quantity: Int, enteredUnit: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val ext = LocalWholesaleColors.current
    var customer by remember { mutableStateOf("") }
    var selectedSku by remember { mutableStateOf(AppCatalogue.products.first().sku) }
    var quantityText by remember { mutableStateOf("10") }
    var selectedUnit by remember { mutableStateOf(AppCatalogue.products.first().unit) }
    var menuExpanded by remember { mutableStateOf(false) }

    val selectedProduct = remember(selectedSku) { AppCatalogue.findBySku(selectedSku) }
    val checkResult = remember(selectedProduct, selectedUnit) {
        SmartUnitValidator.validate(selectedProduct, selectedUnit)
    }
    val quantityInt = quantityText.toIntOrNull() ?: 0
    val canSubmit = customer.isNotBlank() && quantityInt > 0

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.create_order_title),
            subtitle = stringResource(R.string.create_order_subtitle),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Customer Section
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = customer,
                                    onValueChange = { customer = it },
                                    label = { Text(stringResource(R.string.create_customer_label)) },
                                    placeholder = { Text(stringResource(R.string.create_customer_placeholder)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.PersonOutline,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_customer_input")
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.create_frequent_buyers),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.mutedInk
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AppCatalogue.frequentBuyers.forEach { buyer ->
                                        SuggestionChip(
                                            onClick = { customer = buyer },
                                            label = { Text(buyer, style = MaterialTheme.typography.labelMedium) }
                                        )
                                    }
                                }
                            }
                        }

                        // Product & Quantity Section
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.create_product_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                ExposedDropdownMenuBox(
                                    expanded = menuExpanded,
                                    onExpandedChange = { menuExpanded = !menuExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = "${selectedProduct.sku} • ${selectedProduct.name} (${selectedProduct.unit})",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded)
                                        },
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                            .testTag("create_product_dropdown")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        AppCatalogue.products.forEach { product ->
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        SkuBadge(sku = product.sku)
                                                        Text(
                                                            text = "${product.name} (${product.unit})",
                                                            style = MaterialTheme.typography.bodyMedium
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    selectedSku = product.sku
                                                    selectedUnit = product.unit
                                                    menuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    text = stringResource(R.string.create_quantity_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val next = (quantityInt - 1).coerceAtLeast(1)
                                                quantityText = next.toString()
                                            },
                                            modifier = Modifier.testTag("qty_decrease_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = stringResource(R.string.cd_decrease_qty),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = quantityText,
                                        onValueChange = { raw ->
                                            quantityText = raw.filter(Char::isDigit).take(6)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("create_quantity_input")
                                    )
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val next = (quantityInt + 1).coerceAtMost(999999)
                                                quantityText = next.toString()
                                            },
                                            modifier = Modifier.testTag("qty_increase_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = stringResource(R.string.cd_increase_qty),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    text = stringResource(R.string.create_unit_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AppCatalogue.unitOptions.forEach { unit ->
                                        val isSelected = selectedUnit == unit
                                        val matchesCatalogue = unit.equals(selectedProduct.unit, ignoreCase = true)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedUnit = unit },
                                            label = {
                                                Text(
                                                    text = if (matchesCatalogue) "$unit ★" else unit,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (matchesCatalogue) {
                                                    ext.successContainer
                                                } else {
                                                    ext.warningContainer
                                                },
                                                selectedLabelColor = if (matchesCatalogue) {
                                                    ext.onSuccessContainer
                                                } else {
                                                    ext.onWarningContainer
                                                }
                                            ),
                                            modifier = Modifier.testTag("unit_chip_${unit.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }

                        // Live Smart Check Preview
                        SmartCheckPreviewBanner(
                            isValid = checkResult.isValid,
                            title = stringResource(R.string.create_smart_check_title),
                            body = if (checkResult.isValid) {
                                stringResource(R.string.create_smart_check_ok)
                            } else {
                                stringResource(
                                    R.string.create_smart_check_mismatch,
                                    selectedProduct.unit,
                                    selectedUnit
                                )
                            }
                        )

                        Button(
                            onClick = {
                                onCreate(customer.trim(), selectedProduct, quantityInt, selectedUnit)
                            },
                            enabled = canSubmit,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("create_submit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.create_submit_btn),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Text(
                            text = stringResource(R.string.create_local_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedInk
                        )
                    }
                }
            }
        }
    }
}

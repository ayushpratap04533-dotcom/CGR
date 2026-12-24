package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalogue
import com.example.ui.WholesaleUiState
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SkuBadge
import com.example.ui.components.TinyTag
import com.example.ui.theme.LocalWholesaleColors

@Composable
fun SettingsScreen(
    uiState: WholesaleUiState,
    onUpdateBusinessName: (String) -> Unit,
    onResetDemoData: () -> Unit
) {
    val ext = LocalWholesaleColors.current
    var showEditBusinessDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Business Profile
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Business,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.settings_business_profile),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.mutedInk
                                    )
                                    Text(
                                        text = uiState.businessName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = { showEditBusinessDialog = true },
                                    modifier = Modifier.testTag("settings_edit_business_btn")
                                ) {
                                    Text(stringResource(R.string.settings_business_edit))
                                }
                            }
                        }

                        // Product Catalogue
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_catalogue_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TinyTag(
                                        label = stringResource(R.string.badge_local),
                                        containerColor = ext.successContainer,
                                        contentColor = ext.onSuccessContainer
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                AppCatalogue.products.forEachIndexed { idx, product ->
                                    if (idx > 0) HorizontalDivider(color = ext.cardBorder)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SkuBadge(sku = product.sku)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = product.category,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.mutedInk
                                            )
                                        }
                                        Text(
                                            text = "Unit: ${product.unit}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ext.infoAccent
                                        )
                                    }
                                }
                            }
                        }

                        // Planned Integrations
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_planned_section),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                PlannedSettingRow(
                                    icon = Icons.Default.Security,
                                    title = stringResource(R.string.home_shield_title),
                                    detail = stringResource(R.string.settings_shield_detail)
                                )
                                HorizontalDivider(color = ext.cardBorder)
                                PlannedSettingRow(
                                    icon = Icons.Default.Password,
                                    title = stringResource(R.string.settings_password_title),
                                    detail = stringResource(R.string.settings_password_detail)
                                )
                                HorizontalDivider(color = ext.cardBorder)
                                PlannedSettingRow(
                                    icon = Icons.Default.Badge,
                                    title = stringResource(R.string.settings_roles_title),
                                    detail = stringResource(R.string.settings_roles_detail)
                                )
                                HorizontalDivider(color = ext.cardBorder)
                                PlannedSettingRow(
                                    icon = Icons.Default.VolumeUp,
                                    title = stringResource(R.string.settings_sound_title),
                                    detail = stringResource(R.string.settings_sound_detail)
                                )
                            }
                        }

                        // Reset Demo Data
                        Surface(
                            onClick = { showResetDialog = true },
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_reset_demo_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = null,
                                    tint = ext.warning,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.settings_reset_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_reset_sub),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditBusinessDialog) {
        var draftName by remember { mutableStateOf(uiState.businessName) }
        AlertDialog(
            onDismissRequest = { showEditBusinessDialog = false },
            icon = { Icon(Icons.Default.Business, contentDescription = null) },
            title = { Text(stringResource(R.string.settings_business_profile)) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.settings_business_profile)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("business_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateBusinessName(draftName)
                        showEditBusinessDialog = false
                    },
                    enabled = draftName.isNotBlank(),
                    modifier = Modifier.testTag("business_name_save_btn")
                ) {
                    Text(stringResource(R.string.settings_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditBusinessDialog = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = { Icon(Icons.Default.Lock, contentDescription = null) },
            title = { Text(stringResource(R.string.settings_reset_confirm_title)) },
            text = { Text(stringResource(R.string.settings_reset_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemoData()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_demo_btn")
                ) {
                    Text(stringResource(R.string.settings_reset_title))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }
}

@Composable
private fun PlannedSettingRow(
    icon: ImageVector,
    title: String,
    detail: String
) {
    val ext = LocalWholesaleColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ext.mutedInk,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TinyTag(
                    label = stringResource(R.string.badge_planned),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = ext.mutedInk
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedInk
            )
        }
    }
}

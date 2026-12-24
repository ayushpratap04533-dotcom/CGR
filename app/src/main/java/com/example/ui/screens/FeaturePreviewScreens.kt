package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppCatalogue
import com.example.data.OrderStatus
import com.example.data.SmartUnitValidator
import com.example.ui.OrderFilter
import com.example.ui.WholesaleUiState
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SkuBadge
import com.example.ui.components.SmartCheckPreviewBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TinyTag
import com.example.ui.theme.LocalWholesaleColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun VoiceOrderScreen(
    onBack: () -> Unit,
    onCreateManually: () -> Unit
) {
    BackHandler(onBack = onBack)
    FeaturePreviewScaffold(
        title = stringResource(R.string.action_voice_title),
        subtitle = stringResource(R.string.action_voice_sub),
        icon = Icons.Default.Mic,
        body = stringResource(R.string.feature_voice_body),
        onBack = onBack,
        onCreateManually = onCreateManually
    )
}

@Composable
fun PhotoOrderScreen(
    onBack: () -> Unit,
    onCreateManually: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalWholesaleColors.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.action_photo_title),
            subtitle = stringResource(R.string.action_photo_sub),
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PreviewNoticeCard(
                            icon = Icons.Default.PhotoCamera,
                            body = stringResource(R.string.feature_photo_body)
                        )

                        if (selectedImageUri != null) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    AsyncImage(
                                        model = selectedImageUri,
                                        contentDescription = stringResource(R.string.cd_selected_slip),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f)
                                            .clip(MaterialTheme.shapes.medium)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "Image attached locally for reference. Enter items manually until OCR extraction is connected.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedInk
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                pickMedia.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("photo_picker_button")
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(
                                    if (selectedImageUri == null) R.string.feature_pick_photo
                                    else R.string.feature_change_photo
                                )
                            )
                        }

                        Button(
                            onClick = onCreateManually,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("photo_go_create_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.feature_go_create))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartCheckScreen(
    onBack: () -> Unit,
    onCreateManually: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalWholesaleColors.current
    var selectedSku by remember { mutableStateOf(AppCatalogue.products.first().sku) }
    var testUnit by remember { mutableStateOf("Packet") }
    val product = remember(selectedSku) { AppCatalogue.findBySku(selectedSku) }
    val check = remember(product, testUnit) { SmartUnitValidator.validate(product, testUnit) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.action_smart_check_title),
            subtitle = stringResource(R.string.action_smart_check_sub),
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PreviewNoticeCard(
                            icon = Icons.Default.AutoAwesome,
                            body = stringResource(R.string.feature_smart_check_body)
                        )

                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "1. Pick a catalogue product",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AppCatalogue.products.forEach { item ->
                                        FilterChip(
                                            selected = selectedSku == item.sku,
                                            onClick = { selectedSku = item.sku },
                                            label = { Text("${item.sku} • ${item.name}") }
                                        )
                                    }
                                }

                                Text(
                                    text = "2. Test an entered unit (Catalogue: ${product.unit})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AppCatalogue.unitOptions.forEach { unit ->
                                        FilterChip(
                                            selected = testUnit == unit,
                                            onClick = { testUnit = unit },
                                            label = { Text(unit) }
                                        )
                                    }
                                }
                            }
                        }

                        SmartCheckPreviewBanner(
                            isValid = check.isValid,
                            title = "Validation Result",
                            body = if (check.isValid) {
                                stringResource(R.string.create_smart_check_ok)
                            } else {
                                stringResource(R.string.create_smart_check_mismatch, product.unit, testUnit)
                            }
                        )

                        Button(
                            onClick = onCreateManually,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("smart_check_go_create_button")
                        ) {
                            Text(stringResource(R.string.feature_go_create))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveStatusScreen(
    uiState: WholesaleUiState,
    onBack: () -> Unit,
    onOpenOrderFilter: (OrderFilter) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalWholesaleColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.action_live_status_title),
            subtitle = stringResource(R.string.feature_live_status_sub),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.orders, key = { it.id }) { order ->
                val dotColor = when (order.status) {
                    OrderStatus.APPROVED -> ext.success
                    OrderStatus.PENDING -> ext.pendingAccent
                    OrderStatus.NEEDS_CLARIFICATION -> ext.warning
                    OrderStatus.REJECTED -> ext.danger
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Surface(
                        onClick = {
                            val filter = when (order.status) {
                                OrderStatus.PENDING -> OrderFilter.PENDING
                                OrderStatus.NEEDS_CLARIFICATION -> OrderFilter.NEEDS_CLARIFICATION
                                OrderStatus.APPROVED -> OrderFilter.APPROVED
                                OrderStatus.REJECTED -> OrderFilter.REJECTED
                            }
                            onOpenOrderFilter(filter)
                        },
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = order.referenceCode,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    SkuBadge(sku = order.product.sku)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${order.customer} • ${order.quantity} ${order.enteredUnit}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.mutedInk
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            StatusPill(status = order.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturePreviewScaffold(
    title: String,
    subtitle: String,
    icon: ImageVector,
    body: String,
    onBack: () -> Unit,
    onCreateManually: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = title, subtitle = subtitle, onBack = onBack)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PreviewNoticeCard(icon = icon, body = body)
                Button(
                    onClick = onCreateManually,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("feature_go_create_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.feature_go_create))
                }
            }
        }
    }
}

@Composable
private fun PreviewNoticeCard(
    icon: ImageVector,
    body: String
) {
    val ext = LocalWholesaleColors.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ext.success,
                        modifier = Modifier.size(22.dp)
                    )
                }
                TinyTag(
                    label = stringResource(R.string.feature_preview_badge),
                    containerColor = ext.infoContainer,
                    contentColor = ext.infoAccent
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.feature_not_connected),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.mutedInk
            )
        }
    }
}

package com.syd.qcpocket.maluku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.data.QcModule
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SmartBulletList
import com.syd.qcpocket.maluku.ui.components.StatusBadge
import com.syd.qcpocket.maluku.ui.components.divisionContainerColor
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors
import com.syd.qcpocket.maluku.ui.theme.NotionColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModuleDetailScreen(
    module: QcModule,
    onBack: () -> Unit,
    onOpenRfiId: (String) -> Unit
) {
    val c = LocalNotionColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "${module.code} • ${module.division}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NotionCard(containerColor = divisionContainerColor(module.division)) {
                    Text(
                        text = module.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Acuan: ${module.reference}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.slate
                    )
                }
            }

            item {
                NotionCard {
                    Text(
                        text = "Parameter Teknis & Ambang Uji",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SmartBulletList(items = module.keyParams)
                }
            }

            item {
                NotionCard(containerColor = c.mint) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = NotionColors.Success,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Checklist Inspeksi QC Lapangan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SmartBulletList(
                        items = module.qcChecks,
                        dotColor = NotionColors.Success
                    )
                }
            }

            if (module.standards.isNotEmpty()) {
                item {
                    NotionCard {
                        Text(
                            text = "Standar & Regulasi Terkait",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            module.standards.forEach { std ->
                                StatusBadge(
                                    text = std,
                                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = c.charcoal
                                )
                            }
                        }
                    }
                }
            }

            if (module.rfiRefs.isNotEmpty()) {
                item {
                    NotionCard(containerColor = c.yellow) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = NotionColors.Warning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Konflik / RFI Terkait (ketuk untuk lihat)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            module.rfiRefs.forEach { rfiId ->
                                StatusBadge(
                                    text = rfiId,
                                    backgroundColor = if (c.isDark) Color(0xFF472B17) else Color(0xFFFEF0DB),
                                    contentColor = if (c.isDark) Color(0xFFFDBA74) else Color(0xFF9A3412),
                                    onClick = { onOpenRfiId(rfiId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

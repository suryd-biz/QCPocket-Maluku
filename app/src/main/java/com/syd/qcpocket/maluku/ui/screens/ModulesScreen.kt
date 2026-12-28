package com.syd.qcpocket.maluku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.data.QcModule
import com.syd.qcpocket.maluku.data.RksDatabase
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SearchPillBar
import com.syd.qcpocket.maluku.ui.components.SectionHeader
import com.syd.qcpocket.maluku.ui.components.StatusBadge
import com.syd.qcpocket.maluku.ui.components.divisionContainerColor
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors

@Composable
fun ModulesScreen(
    db: RksDatabase,
    initialDivision: String?,
    onSelectModule: (QcModule) -> Unit
) {
    val c = LocalNotionColors.current
    var query by remember { mutableStateOf("") }
    var selectedDivision by remember(initialDivision) { mutableStateOf(initialDivision ?: "Semua") }
    val divisions = remember(db) { listOf("Semua") + db.modules.map { it.division }.distinct() }

    val filtered = remember(db, query, selectedDivision) {
        db.modules.filter { m ->
            val matchDiv = selectedDivision == "Semua" || m.division == selectedDivision
            val q = query.trim()
            val matchQ = q.isEmpty() ||
                m.title.contains(q, true) ||
                m.code.contains(q, true) ||
                m.summary.contains(q, true) ||
                m.keyParams.any { it.contains(q, true) } ||
                m.standards.any { it.contains(q, true) }
            matchDiv && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
                title = "Modul RKS & Checklist QC",
                subtitle = "${filtered.size} dari ${db.modules.size} modul ditampilkan"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SearchPillBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Cari beton, paving, SNI, trafo, pipa..."
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(divisions) { div ->
                val active = div == selectedDivision
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedDivision = div }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = div,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.background else c.slate
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { mod ->
                val badgeBg = divisionContainerColor(mod.division)
                NotionCard(onClick = { onSelectModule(mod) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusBadge(
                                    text = mod.code,
                                    backgroundColor = badgeBg,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                                if (mod.rfiRefs.isNotEmpty()) {
                                    StatusBadge(
                                        text = "${mod.rfiRefs.size} RFI",
                                        backgroundColor = if (c.isDark) Color(0xFF472B17) else Color(0xFFFEF0DB),
                                        contentColor = if (c.isDark) Color(0xFFFDBA74) else Color(0xFF9A3412)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = mod.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = mod.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.slate
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mod.reference,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Buka",
                            tint = c.slate,
                            modifier = Modifier.size(20.dp).padding(top = 4.dp)
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

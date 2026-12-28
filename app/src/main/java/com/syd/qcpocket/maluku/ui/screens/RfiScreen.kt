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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.data.RksDatabase
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SearchPillBar
import com.syd.qcpocket.maluku.ui.components.SectionHeader
import com.syd.qcpocket.maluku.ui.components.StatusBadge
import com.syd.qcpocket.maluku.ui.components.severityColors
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors

@Composable
fun RfiScreen(
    db: RksDatabase,
    initialSeverity: String?,
    initialQuery: String?
) {
    val c = LocalNotionColors.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery ?: "") }
    var selectedSeverity by remember(initialSeverity) { mutableStateOf(initialSeverity ?: "Semua") }
    var expandedId by remember(initialQuery) { mutableStateOf(initialQuery?.takeIf { it.startsWith("RFI-") }) }

    val severities = listOf("Semua", "Kritis", "Tinggi", "Sedang", "Rendah")

    val filtered = remember(db, query, selectedSeverity) {
        db.rfis.filter { r ->
            val matchSev = selectedSeverity == "Semua" || r.severity == selectedSeverity
            val q = query.trim()
            val matchQ = q.isEmpty() ||
                r.id.contains(q, true) ||
                r.division.contains(q, true) ||
                r.location.contains(q, true) ||
                r.issue.contains(q, true) ||
                r.recommendation.contains(q, true) ||
                r.pic.contains(q, true)
            matchSev && matchQ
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
                title = "Matriks Konflik & RFI",
                subtitle = "${filtered.size} dari ${db.rfis.size} temuan dokumen SR Maluku-1"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SearchPillBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Cari RFI-MLK, trafo, proctor, ACP, SNI..."
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(severities) { sev ->
                val active = sev == selectedSeverity
                val count = if (sev == "Semua") db.rfis.size else db.rfis.count { it.severity == sev }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedSeverity = sev }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "$sev ($count)",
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
            items(filtered, key = { it.id }) { rfi ->
                val (bg, fg) = severityColors(rfi.severity)
                val isExpanded = expandedId == rfi.id
                NotionCard(onClick = { expandedId = if (isExpanded) null else rfi.id }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rfi.id,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(text = rfi.severity, backgroundColor = bg, contentColor = fg)
                        }
                        StatusBadge(
                            text = "PIC: ${rfi.pic}",
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = c.slate
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${rfi.division} • ${rfi.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rfi.issue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.charcoal
                    )
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = c.hairline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Rekomendasi QC:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = rfi.recommendation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.charcoal
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk untuk rekomendasi tindak lanjut",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.slate
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

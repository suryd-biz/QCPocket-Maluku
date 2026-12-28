package com.syd.qcpocket.maluku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.data.RksDatabase
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SearchPillBar
import com.syd.qcpocket.maluku.ui.components.SectionHeader
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors

@Composable
fun TablesScreen(db: RksDatabase) {
    val c = LocalNotionColors.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
                title = "Tabel Teknis & Kamus Istilah",
                subtitle = "Referensi cepat SNI, bekisting, paving, air minum & istilah proyek"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Tabel (${db.tables.size})", "Kamus (${db.glossary.size})").forEachIndexed { i, lbl ->
                    val active = tabIndex == i
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { tabIndex = i }
                            .padding(vertical = 8.dp),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.onSurface else c.slate
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SearchPillBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = if (tabIndex == 0) "Cari tabel (paparan, paving, garansi)..." else "Cari istilah (ACP, BMT, WCR, HSFG)..."
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (tabIndex == 0) {
            val filteredTables = remember(db, query) {
                val q = query.trim()
                if (q.isEmpty()) db.tables
                else db.tables.filter { t ->
                    t.title.contains(q, true) ||
                        t.source.contains(q, true) ||
                        t.rows.any { row -> row.any { it.contains(q, true) } }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredTables, key = { it.id }) { tbl ->
                    NotionCard {
                        Text(
                            text = tbl.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tbl.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                                        .padding(vertical = 7.dp, horizontal = 6.dp)
                                ) {
                                    tbl.headers.forEach { h ->
                                        Text(
                                            text = h,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.width(138.dp).padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                                tbl.rows.forEachIndexed { rIdx, row ->
                                    if (rIdx > 0) HorizontalDivider(color = c.hairline)
                                    Row(modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp)) {
                                        row.forEach { cell ->
                                            Text(
                                                text = cell,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = c.charcoal,
                                                modifier = Modifier.width(138.dp).padding(horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            val filteredGlossary = remember(db, query) {
                val q = query.trim()
                if (q.isEmpty()) db.glossary
                else db.glossary.filter { it.term.contains(q, true) || it.def.contains(q, true) }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredGlossary, key = { it.term }) { g ->
                    NotionCard {
                        Text(
                            text = g.term,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = g.def,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.charcoal
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

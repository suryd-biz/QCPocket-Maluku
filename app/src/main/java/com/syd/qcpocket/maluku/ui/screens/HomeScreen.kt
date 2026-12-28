package com.syd.qcpocket.maluku.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.BuildConfig
import com.syd.qcpocket.maluku.data.RksDatabase
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SectionHeader
import com.syd.qcpocket.maluku.ui.components.SmartBulletList
import com.syd.qcpocket.maluku.ui.components.StatusBadge
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors
import com.syd.qcpocket.maluku.ui.theme.NotionColors
import java.text.NumberFormat
import java.util.Locale

private fun formatRupiah(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp" + nf.format(amount)
}

@Composable
fun HomeScreen(
    db: RksDatabase,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenDivision: (String) -> Unit,
    onOpenRfi: (String?) -> Unit,
    onOpenCalculators: () -> Unit
) {
    val c = LocalNotionColors.current
    val meta = db.metadata
    val criticalCount = db.rfis.count { it.severity == "Kritis" }
    val highCount = db.rfis.count { it.severity == "Tinggi" }

    val divEntries = listOf(
        Triple("Umum & Persiapan", "KAK, A & B", Icons.Rounded.Gavel to c.yellow),
        Triple("Arsitektur", "Bag. D (32 Pasal)", Icons.Rounded.Architecture to c.peach),
        Triple("Struktur (Buku C)", "7 Bab Teknis", Icons.Rounded.Construction to c.sky),
        Triple("Struktur & Fondasi (Buku 2)", "Pasal 1–12", Icons.Rounded.Description to c.lavender),
        Triple("MEP", "Bab 1–12", Icons.Rounded.ElectricBolt to c.mint)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Notion-style Deep Navy Hero Band
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.heroBg)
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = "OFFLINE • v${BuildConfig.VERSION_NAME}",
                            backgroundColor = Color(0xFF1E293B),
                            contentColor = Color(0xFFE2E8F0)
                        )
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Ganti Tema",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "QC Pocket Maluku",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = meta.projectName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroStatPill(
                            label = "MODUL",
                            value = "${db.modules.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatPill(
                            label = "KONFLIK RFI",
                            value = "${db.rfis.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatPill(
                            label = "TABEL",
                            value = "${db.tables.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenRfi("Kritis") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NotionColors.PrimaryPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cek $criticalCount Kritis", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onOpenCalculators,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = NotionColors.InkLight
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Kalkulator QC", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Bold Yellow Notion Warning Banner (disclosing critical RFI + PDF gaps)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                NotionCard(
                    containerColor = if (c.isDark) Color(0xFF3E3512) else c.yellowBold,
                    borderColor = Color.Transparent,
                    onClick = { onOpenRfi(null) }
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (c.isDark) Color(0xFFFDE047) else Color(0xFF1A1A1A),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Perhatian Kritis: $criticalCount Kritis & $highCount Tinggi",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (c.isDark) Color(0xFFFEF08A) else Color(0xFF1A1A1A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Termasuk 2 buku RKS Struktur yang bertabrakan, paparan laut SNI 2847:2019 (Aru & Malra), serta gap halaman MEP hal. 2–8 & akhir Bab 12.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (c.isDark) Color(0xFFE5E7EB) else Color(0xFF27272A)
                            )
                        }
                    }
                }
            }
        }

        // Pastel Category Containers
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Divisi RKS",
                    subtitle = "Pilih kategori untuk membuka checklist & parameter uji"
                )
                divEntries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (division, subtitle, iconTint) ->
                            val count = db.modules.count { it.division == division }
                            DivisionCard(
                                title = division,
                                subtitle = "$subtitle • $count modul",
                                icon = iconTint.first,
                                bgColor = iconTint.second,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenDivision(division) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Project Contract Summary
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Identitas Paket (KAK)")
                NotionCard {
                    SmartBulletList(
                        items = listOf(
                            "Satker: ${meta.satker}",
                            "Pagu: ${formatRupiah(meta.paguRp)}",
                            "HPS: ${formatRupiah(meta.hpsRp)} (cek RFI-MLK-01)",
                            "Durasi: ${meta.durationDays} hari kalender (${meta.contractType} ${meta.budgetYear})",
                            "Pemeliharaan: min. ${meta.maintenanceMonths} bulan sejak PHO (MEP 180 HK)",
                            "TKDN Minimum: ${meta.tkdnMinPercent}% & tenaga kerja wajib WNI",
                            "PPK / Kasatker: ${meta.ppkName} / ${meta.kasatkerName}",
                            "Lokasi 1 (Aru): ${meta.locations.getOrNull(0)?.address ?: "-"}",
                            "Lokasi 2 (Malra): ${meta.locations.getOrNull(1)?.address ?: "-"}"
                        )
                    )
                }
            }
        }

        // Coverage Gaps Transparency Card
        if (meta.coverageGaps.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    NotionCard(containerColor = c.rose) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = NotionColors.Error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Catatan Keterbacaan PDF (497 Hal.)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SmartBulletList(
                            items = meta.coverageGaps,
                            dotColor = NotionColors.Error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun DivisionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NotionCard(
        modifier = modifier,
        containerColor = bgColor,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = LocalNotionColors.current.slate
        )
    }
}

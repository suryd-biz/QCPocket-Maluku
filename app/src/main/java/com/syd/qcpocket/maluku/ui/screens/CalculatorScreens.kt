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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.ui.components.NotionCard
import com.syd.qcpocket.maluku.ui.components.SectionHeader
import com.syd.qcpocket.maluku.ui.components.SmartBulletList
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors
import kotlin.math.ceil
import kotlin.math.roundToInt

private fun fmt(v: Double, digits: Int = 2): String = "%.${digits}f".format(v)
private fun String.toD(): Double = replace(',', '.').toDoubleOrNull() ?: 0.0

@Composable
fun CalculatorScreens() {
    val c = LocalNotionColors.current
    var activeCalc by remember { mutableIntStateOf(0) }
    val calcNames = listOf(
        "K ↔ f'c Beton",
        "Besi Tulangan",
        "Beton & Plester",
        "Paving & Epoxy",
        "Uji & Sampling"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
                title = "Kalkulator QC Offline",
                subtitle = "Dikalibrasi ke parameter RKS SR Provinsi Maluku-1 & SNI"
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(calcNames) { idx, name ->
                val active = activeCalc == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { activeCalc = idx }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else c.slate
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                when (activeCalc) {
                    0 -> ConcreteGradeCalc()
                    1 -> RebarWeightCalc()
                    2 -> VolumeMortarCalc()
                    3 -> PavingEpoxyCalc()
                    else -> SamplingFoundationCalc()
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ConcreteGradeCalc() {
    val c = LocalNotionColors.current
    var inputK by remember { mutableStateOf("225") }
    var inputFc by remember { mutableStateOf("25") }

    val kVal = inputK.toD()
    val fcFromK = kVal * 0.0980665 * 0.83
    val fcVal = inputFc.toD()
    val kFromFc = if (fcVal > 0) fcVal / (0.0980665 * 0.83) else 0.0

    NotionCard {
        Text("Konversi Mutu K (Kubus) → f'c (Silinder)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Mutu K (kg/cm², mis. 225, 300, 350)", inputK, { inputK = it })
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "f'c ≈ ${fmt(fcFromK, 2)} MPa (faktor 0,83 × 0,09807)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard {
        Text("Konversi Mutu f'c (MPa) → K (kg/cm²)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Mutu f'c (MPa, mis. 25, 28, 31, 35)", inputFc, { inputFc = it })
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Setara K ≈ ${fmt(kFromFc, 0)} kg/cm²",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard(containerColor = c.sky) {
        Text("Acuan Kelas Paparan Pesisir Maluku (SNI 2847:2019)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        SmartBulletList(
            items = listOf(
                "S1 (air laut / sulfat sedang): min. f'c 28 MPa, w/cm ≤ 0,50",
                "S2/S3 (sulfat tinggi): min. f'c 31 MPa, w/cm ≤ 0,45",
                "C2 (garam/air payau/percikan laut): min. f'c 35 MPa, w/cm ≤ 0,40",
                "RKS D.1 Non-Struktural: K-225 = 18,68 MPa (cek D.32 tulis 19,3 MPa)"
            )
        )
    }
}

@Composable
private fun RebarWeightCalc() {
    val c = LocalNotionColors.current
    var diameter by remember { mutableStateOf("13") }
    var length by remember { mutableStateOf("12") }
    var qty by remember { mutableStateOf("10") }

    val d = diameter.toD()
    val l = length.toD()
    val n = qty.toD()
    val unitKgPerM = 0.006165 * d * d
    val barWeight = unitKgPerM * l
    val totalWeight = barWeight * n

    val tolPct = when {
        d <= 8.0 -> 0.07
        d <= 14.0 -> 0.06
        d <= 29.0 -> 0.05
        else -> 0.04
    }
    val minBar = barWeight * (1.0 - tolPct)
    val maxBar = barWeight * (1.0 + tolPct)

    NotionCard {
        Text("Berat & Toleransi Baja Tulangan (SNI 2052:2024)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField("Diameter (mm)", diameter, { diameter = it }, Modifier.weight(1f))
            NumField("Panjang (m)", length, { length = it }, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Jumlah Batang", qty, { qty = it })
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Berat per meter: ${fmt(unitKgPerM, 3)} kg/m",
                "Berat per batang (${fmt(l, 1)} m): ${fmt(barWeight, 2)} kg",
                "Total berat (${fmt(n, 0)} btg): ${fmt(totalWeight, 2)} kg",
                "Toleransi ulir ±${(tolPct * 100).roundToInt()}%: ${fmt(minBar, 2)} – ${fmt(maxBar, 2)} kg/btg"
            )
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard(containerColor = c.peach) {
        Text("Cek Warna Ujung Baja SNI 2052:2024", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        SmartBulletList(
            items = listOf(
                "BjTP 280 / BjTS 280: Ujung HITAM",
                "BjTS 420 (A/B): Ujung MERAH (wajib Struktur & Kolom)",
                "BjTS 520 / 550 / 690: HIJAU / PUTIH / BIRU"
            )
        )
    }
}

@Composable
private fun VolumeMortarCalc() {
    val c = LocalNotionColors.current
    var length by remember { mutableStateOf("10") }
    var width by remember { mutableStateOf("5") }
    var thickCm by remember { mutableStateOf("12") }
    var wallArea by remember { mutableStateOf("100") }

    val volM3 = length.toD() * width.toD() * (thickCm.toD() / 100.0)
    val area = wallArea.toD()
    val cement320 = volM3 * 320.0
    val cement390 = volM3 * 390.0
    val aacThinbedZak = if (area > 0) ceil(area / 12.0) else 0.0
    val plasterZak = if (area > 0) ceil(area / 2.5) else 0.0
    val plesterVol2cm = area * 0.02

    NotionCard {
        Text("Volume Beton & Kebutuhan Semen RKS", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField("Panjang (m)", length, { length = it }, Modifier.weight(1f))
            NumField("Lebar (m)", width, { width = it }, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Tebal / Tinggi (cm)", thickCm, { thickCm = it })
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Volume bersih: ${fmt(volM3, 3)} m³ (tambah waste 3-5% di lapangan)",
                "Semen min. Buku C (320 kg/m³): ${fmt(cement320, 0)} kg (≈ ${fmt(cement320 / 40.0, 1)} zak 40 kg)",
                "Semen min. f'c 25 MPa (390 kg/m³): ${fmt(cement390, 0)} kg (≈ ${fmt(cement390 / 40.0, 1)} zak 40 kg)"
            )
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard(containerColor = c.mint) {
        Text("Mortar Bata Ringan & Plesteran (D.2 & D.3)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Luas Dinding (m²)", wallArea, { wallArea = it })
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Thinbed AAC 10 cm (11-13 m²/40 kg): ±${fmt(aacThinbedZak, 0)} zak",
                "Mortar instan plester 10 mm (±2,5 m²/50 kg): ±${fmt(plasterZak, 0)} zak",
                "Volume adukan plester konvensional (t = 2 cm): ${fmt(plesterVol2cm, 2)} m³"
            )
        )
    }
}

@Composable
private fun PavingEpoxyCalc() {
    val c = LocalNotionColors.current
    var areaStr by remember { mutableStateOf("500") }
    var fhDose by remember { mutableStateOf("5.0") }

    val area = areaStr.toD()
    val dose = fhDose.toD()
    val abuBatuM3 = area * 0.05
    val cbrTests = if (area > 0) ceil(area / 250.0) else 0.0
    val fhKg = area * dose
    val epoxySetsPerCoat = if (area > 0) ceil(area / 80.0) else 0.0

    NotionCard {
        Text("Paving Block, Floor Hardener & Epoxy (D.10–D.12)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField("Luas Area (m²)", areaStr, { areaStr = it }, Modifier.weight(1f))
            NumField("Dosis FH (kg/m²)", fhDose, { fhDose = it }, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Abu batu padat (t = 5 cm): ${fmt(abuBatuM3, 2)} m³",
                "Minimal uji CBR/kepadatan paving (tiap 250 m²): ${fmt(cbrTests, 0)} titik/lapis",
                "Floor hardener (${fmt(dose, 1)} kg/m²): ${fmt(fhKg, 0)} kg (≈ ${fmt(ceil(fhKg / 25.0), 0)} zak 25 kg)",
                "Epoxy (1 set 20 kg ≈ 80 m²/lapis): ${fmt(epoxySetsPerCoat, 0)} set/lapis (×2 = ${fmt(epoxySetsPerCoat * 2, 0)} set)"
            )
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard(containerColor = c.yellow) {
        Text("Catatan Dosis RKS", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        SmartBulletList(
            items = listOf(
                "Floor Hardener: Medium 4,5–5 kg/m² | Heavy 5–7 kg/m²",
                "Epoxy (Base:Hardener): Primer 3:1 | Filler 4:1 | Finish 3:1"
            )
        )
    }
}

@Composable
private fun SamplingFoundationCalc() {
    val c = LocalNotionColors.current
    var concreteVol by remember { mutableStateOf("180") }
    var boredPiles by remember { mutableStateOf("120") }
    var drivenPiles by remember { mutableStateOf("150") }

    val vol = concreteVol.toD()
    val critSamplesC = if (vol > 0) ceil(vol / 100.0) else 0.0
    val genSamplesC = if (vol > 0) ceil(vol / 150.0) else 0.0
    val trucks = if (vol > 0) ceil(vol / 7.0) else 0.0
    val bpTest = if (boredPiles.toD() > 0) ceil(boredPiles.toD() / 75.0) else 0.0
    val dpTest = if (drivenPiles.toD() > 0) ceil(drivenPiles.toD() / 100.0) else 0.0

    NotionCard {
        Text("Sampling Silinder Beton (Buku C vs Buku 2)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        NumField("Volume Pengecoran (m³)", concreteVol, { concreteVol = it })
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Buku C elemen kritis (1/100 m³, 4 sil.): ${fmt(critSamplesC, 0)} sampel = ${fmt(critSamplesC * 4, 0)} silinder",
                "Buku C elemen lainnya (1/150 m³, 4 sil.): ${fmt(genSamplesC, 0)} sampel = ${fmt(genSamplesC * 4, 0)} silinder",
                "Estimasi truk mixer (@7 m³): ${fmt(trucks, 0)} truk (cek aturan Buku 2 S2.7.6.2 per blok truk!)"
            )
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    NotionCard(containerColor = c.lavender) {
        Text("Jumlah Minimum Loading Test Fondasi (SNI 8460-2017)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField("Jml. Bored Pile", boredPiles, { boredPiles = it }, Modifier.weight(1f))
            NumField("Jml. Driven Pile", drivenPiles, { drivenPiles = it }, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        SmartBulletList(
            items = listOf(
                "Bored pile (1 per 75 tiang sejenis): min. ${fmt(bpTest, 0)} titik uji",
                "Driven pile (1 per 100 tiang sejenis): min. ${fmt(dpTest, 0)} titik uji",
                "Beban uji vertikal statik & PDA: 200% × daya dukung ijin"
            )
        )
    }
}

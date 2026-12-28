package com.syd.qcpocket.maluku.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors

@Composable
fun NotionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalNotionColors.current.hairline,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val clickMod = if (onClick != null) modifier.clip(shape).clickable(onClick = onClick) else modifier
    Surface(
        modifier = clickMod.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun SmartBulletList(
    items: List<String>,
    modifier: Modifier = Modifier,
    dotColor: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { raw ->
            val colonIdx = raw.indexOf(':')
            val hasLead = colonIdx in 2..38
            val annotated = buildAnnotatedString {
                if (hasLead) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)) {
                        append(raw.substring(0, colonIdx + 1))
                    }
                    append(raw.substring(colonIdx + 1))
                } else {
                    append(raw)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalNotionColors.current.charcoal,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val mod = if (onClick != null) {
        modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick)
    } else modifier
    Box(
        modifier = mod
            .background(backgroundColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Composable
fun SearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Cari",
                modifier = Modifier.size(18.dp),
                tint = LocalNotionColors.current.slate
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = LocalNotionColors.current.hairline
        )
    )
}

@Composable
fun divisionContainerColor(division: String): Color {
    val c = LocalNotionColors.current
    return when {
        division.contains("Arsitektur", ignoreCase = true) -> c.peach
        division.contains("Buku C", ignoreCase = true) -> c.sky
        division.contains("Fondasi", ignoreCase = true) || division.contains("Buku 2", ignoreCase = true) -> c.lavender
        division.contains("MEP", ignoreCase = true) -> c.mint
        division.contains("Umum", ignoreCase = true) || division.contains("KAK", ignoreCase = true) -> c.yellow
        else -> c.rose
    }
}

@Composable
fun severityColors(severity: String): Pair<Color, Color> {
    val isDark = LocalNotionColors.current.isDark
    return when (severity) {
        "Kritis" -> if (isDark) Color(0xFF4B1D1D) to Color(0xFFFCA5A5) else Color(0xFFFDE2E1) to Color(0xFF9B1C1C)
        "Tinggi" -> if (isDark) Color(0xFF472B17) to Color(0xFFFDBA74) else Color(0xFFFEF0DB) to Color(0xFF9A3412)
        "Sedang" -> if (isDark) Color(0xFF3E3512) to Color(0xFFFDE047) else Color(0xFFFEF9C3) to Color(0xFF854D0E)
        else -> if (isDark) Color(0xFF1A3525) to Color(0xFF86EFAC) else Color(0xFFE6F4EA) to Color(0xFF166534)
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalNotionColors.current.slate
            )
        }
    }
}

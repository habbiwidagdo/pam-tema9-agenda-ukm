package com.agendaukm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendaukm.model.StatusKegiatan

@Composable
fun LabelStatus(status: StatusKegiatan) {
    val (warnaLatar, warnaTeks, warnaTitik) = when (status) {
        StatusKegiatan.Mendatang ->
            Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Color(0xFF2563EB))
        StatusKegiatan.Berlangsung ->
            Triple(Color(0xFFDCFCE7), Color(0xFF15803D), Color(0xFF16A34A))
        StatusKegiatan.Selesai ->
            Triple(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFD97706))
    }

    Row(
        modifier = Modifier
            .background(color = warnaLatar, shape = RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color = warnaTitik, shape = CircleShape)
        )
        Text(
            text = when (status) {
                StatusKegiatan.Mendatang -> "Mendatang"
                StatusKegiatan.Berlangsung -> "Berlangsung"
                StatusKegiatan.Selesai -> "Selesai"
            },
            color = warnaTeks,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

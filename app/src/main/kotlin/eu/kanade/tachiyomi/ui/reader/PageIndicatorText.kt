package eu.kanade.tachiyomi.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ehviewer.core.ui.component.RollingNumber
import com.ehviewer.core.ui.component.RollingNumberPlaceholder

@Composable
fun PageIndicatorText(
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier,
    animatePageNumber: Boolean = true,
) {
    if (currentPage <= 0 || totalPages <= 0) return

    val style = TextStyle(
        color = Color(235, 235, 235),
        fontSize = MaterialTheme.typography.bodySmall.fontSize,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
    )
    val strokeStyle = style.copy(
        color = Color(45, 45, 45),
        drawStyle = Stroke(width = 4f),
    )

    val total = "$totalPages"

    if (!animatePageNumber) {
        // A spread can advance more than one image at a time. Render the actual
        // first image index directly rather than animating intermediate numbers.
        val pageText = "$currentPage / $totalPages"
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = pageText, style = strokeStyle)
            Text(text = pageText, style = style)
        }
        return
    }

    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        Box(contentAlignment = Alignment.Center) {
            RollingNumber(number = currentPage, style = strokeStyle, length = total.length)
            RollingNumber(number = currentPage, style = style, length = total.length)
        }
        Box(contentAlignment = Alignment.Center) {
            Text(text = " / ", style = strokeStyle)
            Text(text = " / ", style = style)
        }
        Box(contentAlignment = Alignment.Center) {
            RollingNumberPlaceholder(number = totalPages, style = strokeStyle)
            RollingNumberPlaceholder(number = totalPages, style = style)
        }
    }
}

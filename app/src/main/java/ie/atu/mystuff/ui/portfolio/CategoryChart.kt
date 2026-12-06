package ie.atu.mystuff.ui.portfolio

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import ie.atu.mystuff.data.CategoryTotal

private const val BAR_WIDTH_SHARE = 0.6f
private const val SMALLEST_BAR = 6f
private const val CORNER = 10f

// One colour for every category, the same colour marks it in the list under the chart
val chartColors = listOf(
    Color(0xFF00796B),
    Color(0xFF3F51B5),
    Color(0xFFF9A825),
    Color(0xFF8E24AA),
    Color(0xFF2E7D32),
    Color(0xFFD84315),
    Color(0xFF546E7A)
)

// A bar chart drawn by hand, the tallest bar is the category worth the most
@Composable
fun CategoryChart(
    categories: List<CategoryTotal>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    if (categories.isEmpty()) return
    val biggest = categories.maxOf { it.total }.takeIf { it > 0.0 } ?: 1.0

    Canvas(modifier = modifier) {
        val slot = size.width / categories.size
        val barWidth = slot * BAR_WIDTH_SHARE

        categories.forEachIndexed { index, category ->
            val share = (category.total / biggest).toFloat()
            val barHeight = maxOf(size.height * share, SMALLEST_BAR)
            val left = index * slot + (slot - barWidth) / 2f

            drawRoundRect(
                color = colors[index % colors.size],
                topLeft = Offset(left, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(CORNER, CORNER)
            )
        }
    }
}

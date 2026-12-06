package ie.atu.mystuff.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.atu.mystuff.R
import ie.atu.mystuff.data.CategoryTotal
import ie.atu.mystuff.ui.AppViewModelProvider
import ie.atu.mystuff.ui.formatMoney
import ie.atu.mystuff.ui.portfolio.CategoryChart
import ie.atu.mystuff.ui.portfolio.PortfolioUiState
import ie.atu.mystuff.ui.portfolio.PortfolioViewModel
import ie.atu.mystuff.ui.portfolio.chartColors
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    contentPadding: PaddingValues,
    viewModel: PortfolioViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_portfolio)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.itemCount > 0) {
                TotalCard(uiState = uiState)

                Text(
                    text = stringResource(R.string.portfolio_by_category),
                    style = MaterialTheme.typography.titleMedium
                )

                CategoryChart(
                    categories = uiState.categories,
                    colors = chartColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )

                uiState.categories.forEachIndexed { index, category ->
                    CategoryRow(
                        category = category,
                        color = chartColors[index % chartColors.size],
                        totalValue = uiState.totalValue
                    )
                }
            } else if (!uiState.isLoading) {
                Text(
                    text = stringResource(R.string.portfolio_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TotalCard(uiState: PortfolioUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.portfolio_total),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatMoney(uiState.totalValue),
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = pluralStringResource(
                    R.plurals.portfolio_item_count,
                    uiState.itemCount,
                    uiState.itemCount
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            PortfolioFact(
                label = stringResource(R.string.portfolio_paid),
                value = formatMoney(uiState.totalPaid),
                color = MaterialTheme.colorScheme.onSurface
            )
            PortfolioFact(
                label = stringResource(changeLabel(uiState.change)),
                value = formatMoney(abs(uiState.change)),
                color = changeColor(uiState.change)
            )
        }
    }
}

@Composable
private fun PortfolioFact(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color
        )
    }
}

@Composable
private fun CategoryRow(category: CategoryTotal, color: Color, totalValue: Double) {
    val share = if (totalValue > 0.0) (category.total / totalValue * 100).roundToInt() else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = Modifier
                .size(16.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = category.category, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.portfolio_percent, share),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = formatMoney(category.total),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun changeLabel(change: Double): Int = when {
    change < 0 -> R.string.portfolio_change_down
    change > 0 -> R.string.portfolio_change_up
    else -> R.string.portfolio_change_none
}

@Composable
private fun changeColor(change: Double): Color = when {
    change < 0 -> MaterialTheme.colorScheme.error
    change > 0 -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.onSurface
}

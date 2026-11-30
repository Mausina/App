package ie.atu.mystuff.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ie.atu.mystuff.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsListScreen(
    contentPadding: PaddingValues,
    onItemClick: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    val placeholderItems = listOf(1L to "Laptop", 2L to "Bicycle", 3L to "Guitar")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_items)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_item))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            items(placeholderItems) { (id, name) ->
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 6.dp),
                    onClick = { onItemClick(id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = name, style = MaterialTheme.typography.titleMedium)
                        Text(text = "0.00 EUR", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

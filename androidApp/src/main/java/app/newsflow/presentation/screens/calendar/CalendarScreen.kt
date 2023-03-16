package app.newsflow.android.presentation.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import app.newsflow.android.presentation.components.articlesList
import app.newsflow.android.presentation.components.emptyStates.NoResults
import app.newsflow.domain.models.Article
import app.newsflow.presentation.calendar.CalendarScreenState
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
    onBackPress: () -> Unit,
    navigateToDetail: (Article) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis(),
        yearRange = IntRange(2020, Calendar.getInstance().get(Calendar.YEAR))
    )
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val c = Calendar.getInstance().apply { timeInMillis = millis }
                            val dateStr = "${c.get(Calendar.YEAR)}-${(c.get(Calendar.MONTH) + 1).toString().padStart(2, '0')}-${c.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')}"
                            viewModel.onDateSelected(dateStr)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        state.selectedDate ?: "News by date"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (state.selectedDate != null) {
                                viewModel.clearSelection()
                            } else {
                                showDatePicker = true
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        CalendarContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            state = state,
            viewModel = viewModel,
            onOpenDatePicker = { showDatePicker = true },
            navigateToDetail = navigateToDetail
        )
    }
}

@Composable
private fun CalendarContent(
    modifier: Modifier = Modifier,
    state: CalendarScreenState,
    viewModel: CalendarViewModel,
    onOpenDatePicker: () -> Unit,
    navigateToDetail: (Article) -> Unit
) {
    when {
        state.isLoading -> Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        state.error != null -> Column(
            modifier = modifier
                .padding(24.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.error ?: "Error",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.size(16.dp))
            TextButton(onClick = { viewModel.clearSelection() }) {
                Text("Choose another date")
            }
        }
        state.selectedDate == null -> Column(
            modifier = modifier
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NoResults(
                modifier = Modifier.padding(16.dp),
                title = "Pick a date",
                message = "Choose a date to see news from that day."
            )
            Spacer(modifier = Modifier.size(24.dp))
            Button(onClick = onOpenDatePicker) {
                Icon(
                    Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Open calendar")
            }
        }
        state.articles.isEmpty() -> Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            NoResults(
                modifier = Modifier.padding(32.dp),
                title = "No news",
                message = "No articles for this date"
            )
        }
        else -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            articlesList(
                articles = state.articles,
                onArticleClick = navigateToDetail,
                onArticleSaveClick = viewModel::onSaveClick
            )
        }
    }
}

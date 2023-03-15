@file:OptIn(
    ExperimentalMaterialApi::class,
    ExperimentalFoundationApi::class
)

package app.newsflow.android.presentation.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.newsflow.android.presentation.components.topicChips
import app.newsflow.domain.models.Article
import app.newsflow.presentation.home.HomeScreenState
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    navigateToDetail: (Article) -> Unit,
    navigateToSavedScreen: () -> Unit,
    navigateToSearchScreen: () -> Unit = {},
    navigateToCalendarScreen: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis(),
        yearRange = IntRange(2020, Calendar.getInstance().get(Calendar.YEAR))
    )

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
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            HomeAppBar(
                scrollBehavior = scrollBehavior,
                topic = state.topic,
                navigateToSavedScreen = navigateToSavedScreen,
                navigateToSearchScreen = navigateToSearchScreen,
                navigateToCalendarScreen = navigateToCalendarScreen
            )
        },
    ) { paddingValues ->
        HomeScreenRefreshableContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            viewModel = viewModel,
            state = state,
            onOpenDatePicker = { showDatePicker = true },
            navigateToDetail = navigateToDetail
        )
    }
}

@Composable
private fun HomeScreenRefreshableContent(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    state: HomeScreenState,
    onOpenDatePicker: () -> Unit,
    navigateToDetail: (Article) -> Unit
) {
    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing || state.isLoadingDate,
        onRefresh = viewModel::onRefresh
    )
    Box(
        modifier = modifier.pullRefresh(pullRefreshState)
    ) {
        HomeScreenContent(
            modifier = Modifier.fillMaxSize(),
            state = state,
            viewModel = viewModel,
            onOpenDatePicker = onOpenDatePicker,
            navigateToDetail = navigateToDetail
        )
        PullRefreshIndicator(
            refreshing = state.isRefreshing || state.isLoadingDate,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@ExperimentalFoundationApi
@Composable
private fun HomeScreenContent(
    modifier: Modifier = Modifier,
    state: HomeScreenState,
    viewModel: HomeViewModel,
    onOpenDatePicker: () -> Unit,
    navigateToDetail: (Article) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDatePicker),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = state.selectedDate ?: "Today",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                if (state.selectedDate != null) {
                    IconButton(onClick = viewModel::clearDateSelection) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear date")
                    }
                }
            }
        }
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                topicChips(
                    topics = state.topics,
                    selectedTopic = state.topic,
                    onTopicChanged = viewModel::onTopicChange,
                )
            }
        }
        if (state.articles.isEmpty())
            item { NoResults(modifier = Modifier.padding(top = 32.dp)) }
        else
            articlesList(
                articles = state.articles,
                onArticleClick = navigateToDetail,
                onArticleSaveClick = viewModel::onSaveClick
            )
    }
}

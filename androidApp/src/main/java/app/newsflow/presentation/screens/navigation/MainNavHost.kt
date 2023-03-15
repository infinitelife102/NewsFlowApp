package app.newsflow.android.presentation.screens.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import app.newsflow.android.presentation.screens.detail.ArticleScreen
import app.newsflow.android.presentation.screens.home.HomeScreen
import app.newsflow.android.presentation.screens.calendar.CalendarScreen
import app.newsflow.android.presentation.screens.navigation.Screens.ArticleDetail
import app.newsflow.android.presentation.screens.navigation.Screens.Calendar
import app.newsflow.android.presentation.screens.navigation.Screens.Home
import app.newsflow.android.presentation.screens.navigation.Screens.SavedArticles
import app.newsflow.android.presentation.screens.saved.SavedArticlesScreen
import app.newsflow.android.presentation.screens.search.SearchScreen
import app.newsflow.android.util.navigateSafe
import app.newsflow.domain.models.Article

@Composable
fun MainNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navigateBack: () -> Unit = { navController.popBackStack() }
    val navigateToDetail: (Article) -> Unit = {
        navController.navigateSafe(ArticleDetail.createRoute(it))
    }
    NavHost(
        navController = navController,
        startDestination = Home.route,
        modifier = modifier
    ) {
        composable(Home.route) {
            HomeScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToDetail = navigateToDetail,
                navigateToSavedScreen = {
                    navController.navigateSafe(SavedArticles.route)
                },
                navigateToSearchScreen = {
                    navController.navigateSafe(Screens.Search.route)
                },
                navigateToCalendarScreen = {
                    navController.navigateSafe(Calendar.route)
                }
            )
        }
        composable(
            ArticleDetail.route,
            arguments = listOf(navArgument(ArticleDetail.articleArg) { type = NavType.StringType })
        ) {
            ArticleScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = navigateBack
            )
        }

        composable(SavedArticles.route) {
            SavedArticlesScreen(
                modifier = Modifier.fillMaxSize(),
                onBackPress = navigateBack,
                navigateToDetailScreen = navigateToDetail
            )
        }

        composable(Screens.Search.route) {
            SearchScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToDetail = navigateToDetail,
                onBackPress = navigateBack
            )
        }

        composable(Calendar.route) {
            CalendarScreen(
                modifier = Modifier.fillMaxSize(),
                onBackPress = navigateBack,
                navigateToDetail = navigateToDetail
            )
        }
    }
}
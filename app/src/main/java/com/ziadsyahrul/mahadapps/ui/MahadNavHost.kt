package com.ziadsyahrul.mahadapps.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentRepository
import com.ziadsyahrul.mahadapps.ui.article.ArticleDetailScreen
import com.ziadsyahrul.mahadapps.ui.article.ArticleDetailViewModel
import com.ziadsyahrul.mahadapps.ui.article.ArticleListScreen
import com.ziadsyahrul.mahadapps.ui.dzikir.DzikirScreen
import com.ziadsyahrul.mahadapps.ui.dzikir.DzikirTime
import com.ziadsyahrul.mahadapps.ui.home.HomeScreen
import com.ziadsyahrul.mahadapps.ui.reading.DoaScreen
import com.ziadsyahrul.mahadapps.ui.reading.DoaViewModel
import com.ziadsyahrul.mahadapps.ui.reading.HaditsScreen
import kotlinx.serialization.Serializable

@Serializable internal data object HomeRoute
@Serializable internal data object DoaRoute
@Serializable internal data object HaditsRoute
@Serializable internal data class DzikirRoute(val time: DzikirTime)
@Serializable internal data object ArticleListRoute
@Serializable internal data class ArticleDetailRoute(val key: String)

@Composable
fun MahadNavHost(
    repository: ContentRepository,
    navController: NavHostController = rememberNavController()
) {
    // launchSingleTop: ketukan ganda tidak membuka layar yang sama dua kali.
    fun open(route: Any) = navController.navigate(route) { launchSingleTop = true }
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                viewModel = viewModel { ContentViewModel(repository, ContentCollection.Banners) },
                onOpenBanner = { id -> open(if (id == null) ArticleListRoute else ArticleDetailRoute("$id")) },
                onOpenArticles = { open(ArticleListRoute) },
                onOpenDzikir = { open(DzikirRoute(it)) },
                onOpenDoa = { open(DoaRoute) },
                onOpenHadits = { open(HaditsRoute) }
            )
        }
        composable<DoaRoute> {
            DoaScreen(viewModel { DoaViewModel(repository) }, back)
        }
        composable<HaditsRoute> {
            HaditsScreen(viewModel { ContentViewModel(repository, ContentCollection.Hadits) }, back)
        }
        composable<DzikirRoute> { entry ->
            val time = entry.toRoute<DzikirRoute>().time
            DzikirScreen(time, viewModel { ContentViewModel(repository, time.collection) }, back)
        }
        composable<ArticleListRoute> {
            ArticleListScreen(
                viewModel = viewModel { ContentViewModel(repository, ContentCollection.Articles) },
                onBack = back,
                onOpen = { open(ArticleDetailRoute(it.key)) }
            )
        }
        composable<ArticleDetailRoute> { entry ->
            val key = entry.toRoute<ArticleDetailRoute>().key
            ArticleDetailScreen(
                viewModel = viewModel { ArticleDetailViewModel(repository, key) },
                onBack = back,
                onNotFound = {
                    navController.navigate(ArticleListRoute) {
                        popUpTo(HomeRoute)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

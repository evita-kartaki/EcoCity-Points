package com.example.ecocitypointsclean.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecocitypointsclean.data.repository.PointRepository
import com.example.ecocitypointsclean.ui.screens.PointListScreen
import com.example.ecocitypointsclean.ui.screens.AddPointScreen
import com.example.ecocitypointsclean.ui.screens.EditPointScreen
import com.example.ecocitypointsclean.ui.screens.PointDetailsScreen
@Composable
fun AppNavigation(repository: PointRepository) {
    val navController = rememberNavController()

    var points by remember {
        mutableStateOf(repository.getAllPoints())
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            PointListScreen(
                points = points,

                onAddClick = {
                    navController.navigate(Screen.AddPoint.route)
                },

                onDeleteClick = { point ->
                    repository.deletePoint(point.id)
                    points = repository.getAllPoints()
                },

                onEditClick = { point ->
                    navController.navigate(Screen.Edit.createRoute(point.id))
                },

                onDetailsClick = { point ->
                    navController.navigate(Screen.Details.createRoute(point.id))
                }
            )
        }

        composable(Screen.AddPoint.route) {
            AddPointScreen(
                onSaveClick = { point ->
                    repository.insertPoint(point)
                    points = repository.getAllPoints()
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Details.route) { backStackEntry ->

            val pointId = backStackEntry.arguments
                ?.getString("pointId")
                ?.toIntOrNull()

            val point = pointId?.let { repository.getPointById(it) }

            if (point != null) {
                PointDetailsScreen(
                    point = point,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onEditClick = {
                        navController.navigate(Screen.Edit.createRoute(point.id))
                    }
                )
            }
        }

        composable(Screen.Edit.route) { backStackEntry ->

            val pointId = backStackEntry.arguments
                ?.getString("pointId")
                ?.toIntOrNull()

            val point = pointId?.let { repository.getPointById(it) }

            if (point != null) {
                EditPointScreen(
                    point = point,

                    onSaveClick = { updatedPoint ->
                        repository.updatePoint(updatedPoint)
                        points = repository.getAllPoints()
                        navController.popBackStack()
                    },

                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
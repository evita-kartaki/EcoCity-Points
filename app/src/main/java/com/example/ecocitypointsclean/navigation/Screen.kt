package com.example.ecocitypointsclean.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object AddPoint : Screen("add_point")

    data object Details : Screen("details/{pointId}") {
        fun createRoute(pointId: Int) = "details/$pointId"
    }

    data object Edit : Screen("edit/{pointId}") {
        fun createRoute(pointId: Int) = "edit/$pointId"
    }
}
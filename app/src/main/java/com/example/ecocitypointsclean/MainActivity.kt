package com.example.ecocitypointsclean

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.ecocitypointsclean.data.model.SustainablePoint
import com.example.ecocitypointsclean.data.repository.PointRepository
import com.example.ecocitypointsclean.ui.screens.PointListScreen
import com.example.ecocitypointsclean.ui.theme.EcoCityPointsCleanTheme
import com.example.ecocitypointsclean.navigation.AppNavigation
class MainActivity : ComponentActivity() {

    private lateinit var repository: PointRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = PointRepository(this)

        // Αρχικά δοκιμαστικά δεδομένα
        if (repository.getAllPoints().isEmpty()) {
            repository.insertPoint(
                SustainablePoint(
                    title = "Κάδος ανακύκλωσης χαρτιού",
                    category = "Ανακύκλωση",
                    rating = 4,
                    status = "Λειτουργεί",
                    latitude = 37.9838,
                    longitude = 23.7275,
                    photoUri = null,
                    comments = "Βρίσκεται κοντά σε στάση λεωφορείου."
                )
            )

            repository.insertPoint(
                SustainablePoint(
                    title = "Ποδηλατοστάσιο πλατείας",
                    category = "Μετακίνηση",
                    rating = 5,
                    status = "Λειτουργεί",
                    latitude = 37.9842,
                    longitude = 23.7281,
                    photoUri = null,
                    comments = "Έχει αρκετές θέσεις για ποδήλατα."
                )
            )
        }

        enableEdgeToEdge()

        setContent {
            EcoCityPointsCleanTheme {
                AppNavigation(repository = repository)
            }
        }
    }
}
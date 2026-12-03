package com.example.ecocitypointsclean.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.ecocitypointsclean.data.model.SustainablePoint
import java.io.File
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointDetailsScreen(
    point: SustainablePoint,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val context = LocalContext.current
    val stars = "★".repeat(point.rating) + "☆".repeat(5 - point.rating)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Point Details") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!point.photoUri.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(File(point.photoUri)),
                    contentDescription = "Point photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Text(
                text = point.title,
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Rating: $stars")
            Text("Category: ${point.category}")
            Text("Status: ${point.status}")

            Divider()

            Text("Location")
            Text("Latitude: %.6f".format(point.latitude))
            Text("Longitude: %.6f".format(point.longitude))

            Divider()

            Text("Comments")
            Text(point.comments.ifBlank { "No comments available." })

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onEditClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit")
            }

            Button(
                onClick = {
                    val uri = Uri.parse(
                        "geo:${point.latitude},${point.longitude}?q=${point.latitude},${point.longitude}"
                    )

                    val intent = Intent(Intent.ACTION_VIEW, uri)

                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open in Maps")
            }

            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }
}
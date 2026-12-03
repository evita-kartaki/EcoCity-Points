package com.example.ecocitypointsclean.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ecocitypointsclean.data.model.SustainablePoint
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointListScreen(
    points: List<SustainablePoint>,
    onAddClick: () -> Unit,
    onDeleteClick: (SustainablePoint) -> Unit,
    onEditClick: (SustainablePoint) -> Unit,
    onDetailsClick: (SustainablePoint) -> Unit
) {
    var pointToDelete by remember {
        mutableStateOf<SustainablePoint?>(null)
    }

    var searchText by remember {
        mutableStateOf("")
    }

    val filteredPoints = points.filter { point ->
        point.title.contains(searchText, ignoreCase = true) ||
                point.category.contains(searchText, ignoreCase = true) ||
                point.status.contains(searchText, ignoreCase = true) ||
                point.rating.toString().contains(searchText)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EcoCity Points") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("+")
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = {
                        Text("Search by title, category, rating or status")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (points.isEmpty()) {
                item {
                    Text("No points available.")
                }
            } else if (filteredPoints.isEmpty()) {
                item {
                    Text("No results found.")
                }
            } else {
                items(filteredPoints) { point ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        onClick = {
                            onDetailsClick(point)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = point.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (!point.photoUri.isNullOrBlank()) {
                                Image(
                                    painter = rememberAsyncImagePainter(File(point.photoUri)),
                                    contentDescription = "Point photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Text("Category: ${point.category}")
                            Text("Rating: ${point.rating}/5")
                            Text("Status: ${point.status}")
                            Text("Comments: ${point.comments}")

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    onEditClick(point)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Edit")
                            }

                            Button(
                                onClick = {
                                    pointToDelete = point
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    pointToDelete?.let { point ->
        AlertDialog(
            onDismissRequest = {
                pointToDelete = null
            },
            title = {
                Text("Delete Point")
            },
            text = {
                Text("Are you sure you want to delete \"${point.title}\"?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClick(point)
                        pointToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        pointToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
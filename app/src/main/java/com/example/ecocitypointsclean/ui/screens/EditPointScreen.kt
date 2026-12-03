package com.example.ecocitypointsclean.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.ecocitypointsclean.data.model.SustainablePoint
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPointScreen(
    point: SustainablePoint,
    onSaveClick: (SustainablePoint) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(point.title) }
    var category by remember { mutableStateOf(point.category) }
    var rating by remember { mutableStateOf(point.rating.toString()) }
    var status by remember { mutableStateOf(point.status) }
    var comments by remember { mutableStateOf(point.comments) }

    var existingPhotoPath by remember { mutableStateOf(point.photoUri) }
    var newPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        newPhotoUri = uri
    }

    fun copyImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val imagesDir = File(context.filesDir, "images")

            if (!imagesDir.exists()) {
                imagesDir.mkdirs()
            }

            val imageFile = File(imagesDir, "point_${System.currentTimeMillis()}.jpg")

            inputStream?.use { input ->
                imageFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            imageFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Point") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = { Text("Rating 1-5") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = comments,
                onValueChange = { comments = it },
                label = { Text("Comments") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Photo")

            if (newPhotoUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(newPhotoUri),
                    contentDescription = "New selected photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            } else if (!existingPhotoPath.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(File(existingPhotoPath!!)),
                    contentDescription = "Existing point photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text("No photo selected.")
            }

            OutlinedButton(
                onClick = {
                    imagePickerLauncher.launch("image/*")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (existingPhotoPath.isNullOrBlank() && newPhotoUri == null) {
                        "Select Photo"
                    } else {
                        "Change Photo"
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val finalPhotoPath =
                            newPhotoUri?.let { copyImageToInternalStorage(it) }
                                ?: existingPhotoPath

                        val updatedPoint = point.copy(
                            title = title,
                            category = category,
                            rating = rating.toIntOrNull()?.coerceIn(1, 5) ?: point.rating,
                            status = status,
                            comments = comments,
                            photoUri = finalPhotoPath
                        )

                        onSaveClick(updatedPoint)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}
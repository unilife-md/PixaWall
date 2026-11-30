package com.example.pixawall.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TextButton(onClick = onBack) { Text("← Back") }

        when (val s = state) {
            DetailUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
            is DetailUiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(s.message)
            }
            is DetailUiState.Success -> Column(
                Modifier.fillMaxSize().padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = s.image.largeImageURL,
                        contentDescription = s.image.tags,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 16.dp)
                ) {
                    Text("By ${s.image.user}", style = MaterialTheme.typography.titleMedium)
                    Text("❤ ${s.image.likes} likes", style = MaterialTheme.typography.bodyMedium)
                    Text(s.image.tags, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
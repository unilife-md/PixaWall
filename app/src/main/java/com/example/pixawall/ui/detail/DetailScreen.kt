package com.example.pixawall.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.pixawall.R
import com.example.pixawall.domain.model.DemoAccount

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hdDownload by viewModel.hdDownload.collectAsStateWithLifecycle()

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
                    if (s.image.id == DemoPhoto.ID) {
                        Image(
                            painter = painterResource(R.drawable.demo3_lake),
                            contentDescription = s.image.tags,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        AsyncImage(
                            model = s.image.largeImageURL,
                            contentDescription = s.image.tags,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp)
                ) {
                    Text("By ${s.image.user}", style = MaterialTheme.typography.titleMedium)
                    Text("❤ ${s.image.likes} likes", style = MaterialTheme.typography.bodyMedium)
                    Text(s.image.tags, style = MaterialTheme.typography.bodySmall)
                    HdDownloadControls(
                        state = hdDownload,
                        onAccountSelected = viewModel::selectDemoAccount,
                        onDownloadClick = viewModel::checkHdDownload
                    )
                }
            }
        }
    }
}

@Composable
private fun HdDownloadControls(
    state: HdDownloadUiState,
    onAccountSelected: (DemoAccount) -> Unit,
    onDownloadClick: () -> Unit
) {
    val checking = state.status == HdDownloadStatus.CHECKING
    val statusText = when (state.status) {
        HdDownloadStatus.READY -> null
        HdDownloadStatus.CHECKING -> R.string.demo_hd_checking
        HdDownloadStatus.ALLOWED -> R.string.demo_hd_allowed
        HdDownloadStatus.PREMIUM_REQUIRED -> R.string.demo_hd_premium_required
        HdDownloadStatus.FAILED -> R.string.demo_hd_failed
    }

    Column(
        modifier = Modifier.padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(R.string.demo_account), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.account == DemoAccount.FREE,
                onClick = { onAccountSelected(DemoAccount.FREE) },
                enabled = !checking,
                label = { Text(stringResource(R.string.demo_account_free)) }
            )
            FilterChip(
                selected = state.account == DemoAccount.PREMIUM,
                onClick = { onAccountSelected(DemoAccount.PREMIUM) },
                enabled = !checking,
                label = { Text(stringResource(R.string.demo_account_premium)) }
            )
        }
        Button(onClick = onDownloadClick, enabled = !checking) {
            Text(stringResource(R.string.demo_hd_download))
        }
        if (statusText != null) {
            Text(
                text = stringResource(statusText),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

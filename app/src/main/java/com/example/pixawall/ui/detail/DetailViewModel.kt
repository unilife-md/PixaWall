package com.example.pixawall.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pixawall.domain.model.DemoAccount
import com.example.pixawall.domain.model.ImageRepository
import com.example.pixawall.domain.model.PixabayImage
import com.example.pixawall.domain.model.PremiumChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val image: PixabayImage) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

enum class HdDownloadStatus {
    READY, CHECKING, ALLOWED, PREMIUM_REQUIRED, FAILED
}

data class HdDownloadUiState(
    val account: DemoAccount = DemoAccount.FREE,
    val status: HdDownloadStatus = HdDownloadStatus.READY
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ImageRepository,
    private val premiumChecker: PremiumChecker
) : ViewModel() {
    private val imageId: Long = checkNotNull(savedStateHandle["id"])
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _hdDownload = MutableStateFlow(HdDownloadUiState())
    val hdDownload: StateFlow<HdDownloadUiState> = _hdDownload.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = if (imageId == DemoPhoto.ID) {
                DetailUiState.Success(DemoPhoto.image)
            } else {
                loadImage()
            }
        }
    }

    fun selectDemoAccount(account: DemoAccount) {
        val current = _hdDownload.value
        if (current.status != HdDownloadStatus.CHECKING && current.account != account) {
            _hdDownload.value = HdDownloadUiState(account)
        }
    }

    fun checkHdDownload() {
        val current = _hdDownload.value
        if (_uiState.value !is DetailUiState.Success || current.status == HdDownloadStatus.CHECKING) {
            return
        }

        _hdDownload.value = current.copy(status = HdDownloadStatus.CHECKING)
        viewModelScope.launch {
            val status = try {
                if (premiumChecker.isPremium(current.account)) {
                    HdDownloadStatus.ALLOWED
                } else {
                    HdDownloadStatus.PREMIUM_REQUIRED
                }
            } catch (e: IOException) {
                HdDownloadStatus.FAILED
            } catch (e: HttpException) {
                HdDownloadStatus.FAILED
            }
            _hdDownload.value = current.copy(status = status)
        }
    }

    private suspend fun loadImage(): DetailUiState = try {
        repository.getById(imageId)
            ?.let { DetailUiState.Success(it) }
            ?: DetailUiState.Error("Image not found")
    } catch (e: IOException) {
        DetailUiState.Error("Network error. Check your connection.")
    } catch (e: HttpException) {
        DetailUiState.Error("Server error (${e.code()}).")
    }
}

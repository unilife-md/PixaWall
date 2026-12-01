package com.example.pixawall.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pixawall.domain.model.ImageRepository
import com.example.pixawall.domain.model.PixabayImage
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

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ImageRepository
) : ViewModel() {
    private val imageId: Long = checkNotNull(savedStateHandle["id"])
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = try {
                repository.getById(imageId)
                    ?.let { DetailUiState.Success(it) }
                    ?: DetailUiState.Error("Image not found")
            } catch (e: IOException) {
                DetailUiState.Error("Network error. Check your connection.")
            } catch (e: HttpException) {
                DetailUiState.Error("Server error (${e.code()}).")
            }
        }
    }
}
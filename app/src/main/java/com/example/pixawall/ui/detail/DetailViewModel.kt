package com.example.pixawall.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pixawall.PixaWallApp
import com.example.pixawall.domain.model.ImageRepository
import com.example.pixawall.domain.model.PixabayImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val image: PixabayImage) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PixaWallApp
                DetailViewModel(createSavedStateHandle(), app.container.imageRepository)
            }
        }
    }
}
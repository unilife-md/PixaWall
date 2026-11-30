package com.example.pixawall.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pixawall.data.PixabayApi
import com.example.pixawall.data.PixabayImageRepository
import com.example.pixawall.domain.model.PixabayImage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException

private const val API_KEY = "58910208-c402783fb741f112c0c7f16f9"

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val image: PixabayImage) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val imageId: Long = checkNotNull(savedStateHandle["id"])

    private val repository = PixabayImageRepository(
        Retrofit.Builder()
            .baseUrl("https://pixabay.com/")
            .client(
                OkHttpClient.Builder().addInterceptor { chain ->
                    val url = chain.request().url.newBuilder()
                        .addQueryParameter("key", API_KEY).build()
                    chain.proceed(chain.request().newBuilder().url(url).build())
                }.build()
            )
            .addConverterFactory(
                MoshiConverterFactory.create(
                    Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                )
            )
            .build()
            .create(PixabayApi::class.java)
    )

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
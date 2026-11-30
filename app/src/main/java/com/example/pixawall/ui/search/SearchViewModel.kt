package com.example.pixawall.ui.search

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

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(val images: List<PixabayImage>) : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class SearchViewModel : ViewModel() {
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val url = chain.request().url.newBuilder()
                .addQueryParameter("key", API_KEY)
                .build()
            chain.proceed(chain.request().newBuilder().url(url).build())
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://pixabay.com/")
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory.create(
                Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            )
        )
        .build()

    private val repository = PixabayImageRepository(retrofit.create(PixabayApi::class.java))

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        search("nature")
    }

    fun search(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            _uiState.value = try {
                val images = repository.search(query.trim())
                if (images.isEmpty()) SearchUiState.Empty else SearchUiState.Success(images)
            } catch (e: IOException) {
                SearchUiState.Error("Network error. Check your connection.")
            } catch (e: HttpException) {
                SearchUiState.Error("Server error (${e.code()}).")
            }
        }
    }
}
package com.example.pixawall.ui.search

import com.example.pixawall.MainDispatcherRule
import com.example.pixawall.data.FakeImageRepository
import com.example.pixawall.domain.model.PixabayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sample = PixabayImage(
        id = 1, tags = "mountain", webformatURL = "u1",
        largeImageURL = "u2", user = "tester", likes = 5
    )

    @Test
    fun `search with results shows Success`() {
        val fake = FakeImageRepository().apply { images = listOf(sample) }

        val viewModel = SearchViewModel(fake)   // init runs search("nature")

        val state = viewModel.uiState.value
        assertTrue(state is SearchUiState.Success)
        assertEquals(listOf(sample), (state as SearchUiState.Success).images)
    }

    @Test
    fun `search with no results shows Empty`() {
        val fake = FakeImageRepository().apply { images = emptyList() }

        val viewModel = SearchViewModel(fake)

        assertEquals(SearchUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `network failure shows Error`() {
        val fake = FakeImageRepository().apply { error = IOException("offline") }

        val viewModel = SearchViewModel(fake)

        assertTrue(viewModel.uiState.value is SearchUiState.Error)
    }
}
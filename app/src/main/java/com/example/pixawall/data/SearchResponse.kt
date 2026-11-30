package com.example.pixawall.data

import com.example.pixawall.domain.model.PixabayImage

data class SearchResponse(val hits: List<PixabayImage>)
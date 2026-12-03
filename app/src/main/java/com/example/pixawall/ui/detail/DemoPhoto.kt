package com.example.pixawall.ui.detail

import com.example.pixawall.domain.model.PixabayImage

internal object DemoPhoto {
    const val ID = -1L

    val image = PixabayImage(
        id = ID,
        tags = "Ảnh mẫu Demo 3",
        webformatURL = "",
        largeImageURL = "",
        user = "PixaWall",
        likes = 0
    )
}

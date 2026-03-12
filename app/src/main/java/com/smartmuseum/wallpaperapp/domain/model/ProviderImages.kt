package com.smartmuseum.wallpaperapp.domain.model

import kotlinx.collections.immutable.ImmutableList

data class ProviderImages(
    val providerName: String,
    val images: ImmutableList<AtmosImage>,
    val isLoading: Boolean = false,
    val error: String? = null
)

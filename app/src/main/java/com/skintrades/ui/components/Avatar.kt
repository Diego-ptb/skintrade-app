package com.skintrades.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.skintrades.ui.i18n.LocalAppStrings

@Composable
fun Avatar(
    imageUrl: String?,
    name: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val finalUrl = if (!imageUrl.isNullOrBlank()) {
        imageUrl
    } else {
        "https://ui-avatars.com/api/?name=${android.net.Uri.encode(name)}&background=random"
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(finalUrl)
                .crossfade(true)
                .build(),
            contentDescription = strings.avatarContentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(size / 2))
                }
            }
        )
    }
}

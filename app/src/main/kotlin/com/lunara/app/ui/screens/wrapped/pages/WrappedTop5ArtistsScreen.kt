/**
 * Ankit Khatri KC (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0
 */

package com.lunara.app.ui.screens.wrapped.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lunara.app.R
import com.lunara.app.db.entities.Artist
import com.lunara.app.ui.screens.wrapped.components.AnimatedBackground
import com.lunara.app.ui.screens.wrapped.components.ShapeType
import com.lunara.app.ui.theme.bbh_bartle

@Composable
fun WrappedTop5ArtistsScreen(topArtists: List<Artist>) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground(elementCount = 15, shapeTypes = listOf(ShapeType.Line))
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.wrapped_top_5_artists_title),
                    fontSize = 32.sp,
                    color = Color.White,
                    textAlign = TextAlign.Start,
                    fontFamily = bbh_bartle,
                    lineHeight = 38.sp,
                )
            }

            itemsIndexed(topArtists, key = { _, artist -> artist.id }) { index, artist ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        fontFamily = bbh_bartle,
                        fontSize = 25.sp,
                        color = Color(0xFFC9F36B),
                        modifier = Modifier.width(42.dp),
                    )
                    AsyncImage(
                        model = artist.artist.thumbnailUrl,
                        contentDescription = stringResource(R.string.wrapped_top_artist_image_content_description),
                        modifier = Modifier.size(56.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = artist.artist.name,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.wrapped_artist_listening_time, (artist.timeListened ?: 0) / 60000),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

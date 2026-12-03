package com.lunara.app.ui.screens.wrapped.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunara.app.R
import com.lunara.app.db.entities.SongWithStats
import com.lunara.app.ui.screens.wrapped.WrappedConstants
import com.lunara.app.ui.theme.bbh_bartle

@Composable
fun WrappedIntro(onNext: () -> Unit, introTrack: SongWithStats?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF102E24), Color(0xFF15251F), Color(0xFF4A351D)),
                ),
            ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.lunara_logo_white),
                contentDescription = stringResource(R.string.wrapped_logo_content_description),
                tint = Color.Unspecified,
                modifier = Modifier.size(84.dp),
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = WrappedConstants.year().toString(),
                color = Color(0xFFC9F36B),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.wrapped_home_title, WrappedConstants.year()),
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = bbh_bartle),
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.wrapped_home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
            introTrack?.let { song ->
                Spacer(Modifier.height(36.dp))
                Column(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.wrapped_intro_track_label),
                        color = Color(0xFFC9F36B),
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(song.title, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(
                        song.artists.joinToString(", ") { it.name }.ifBlank { song.artistName.orEmpty() },
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(40.dp))
            Button(onClick = onNext) {
                Text(stringResource(R.string.wrapped_intro_button))
            }
        }
    }
}

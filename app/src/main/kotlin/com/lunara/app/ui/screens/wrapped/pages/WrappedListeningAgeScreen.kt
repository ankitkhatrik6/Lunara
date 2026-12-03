package com.lunara.app.ui.screens.wrapped.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunara.app.R
import com.lunara.app.ui.screens.wrapped.components.AnimatedBackground
import com.lunara.app.ui.screens.wrapped.components.ShapeType
import com.lunara.app.ui.theme.bbh_bartle
import java.text.NumberFormat

@Composable
fun WrappedListeningAgeScreen(listeningAgeYears: Int, isVisible: Boolean) {
    val animatedYears = remember { Animatable(0f) }
    LaunchedEffect(isVisible, listeningAgeYears) {
        if (isVisible) {
            animatedYears.animateTo(listeningAgeYears.toFloat(), animationSpec = tween(1200))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF174A38), Color(0xFF17303B), Color(0xFF533526)))),
    ) {
        AnimatedBackground(elementCount = 18, shapeTypes = listOf(ShapeType.Line, ShapeType.Rect))
        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.wrapped_listening_age_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = if (listeningAgeYears == 0) "<1" else NumberFormat.getIntegerInstance().format(animatedYears.value.toInt()),
                fontFamily = bbh_bartle,
                fontSize = 112.sp,
                lineHeight = 120.sp,
                color = Color(0xFFC9F36B),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(if (listeningAgeYears == 0) R.string.wrapped_listening_age_less_than_year else R.string.wrapped_listening_age_years),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.wrapped_listening_age_description),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.74f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
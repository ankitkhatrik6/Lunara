package com.lunara.app.ui.screens.wrapped.pages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lunara.app.R
import com.lunara.app.ui.screens.wrapped.WrappedConstants
import com.lunara.app.ui.theme.bbh_bartle
import kotlinx.coroutines.delay

private const val FADE_IN_DURATION = 1000
private const val SLIDE_IN_DURATION = 1000
private const val INITIAL_DELAY = 200
private val BOTTOM_PADDING = 64.dp

@Composable
fun AutoResizingText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle
) {
    var scaledTextStyle by remember { mutableStateOf(style) }
    var readyToDraw by remember { mutableStateOf(false) }

    Text(
        text = text,
        style = scaledTextStyle,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.drawWithContent {
            if (readyToDraw) {
                drawContent()
            }
        },
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.didOverflowWidth) {
                scaledTextStyle =
                    scaledTextStyle.copy(fontSize = scaledTextStyle.fontSize * 0.9f)
            } else {
                readyToDraw = true
            }
        }
    )
}

@Composable
fun WrappedIntro(onNext: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(INITIAL_DELAY.toLong())
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "WrappedIntro bg")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(durationMillis = 3000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "intro scale"
        )
        val rotation by infiniteTransition.animateFloat(
            initialValue = -95f,
            targetValue = -85f,
            animationSpec = infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(durationMillis = 5000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "intro rotation"
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                }
        ) {
            BoxWithConstraints {
                AutoResizingText(
                    text = WrappedConstants.year().toString(),
                    style = TextStyle.Default.copy(
                        fontFamily = bbh_bartle,
                        fontSize = 800.sp,
                        color = Color.White,
                        drawStyle = Stroke(width = 2f)
                    ),
                    modifier = Modifier.width(this.maxHeight)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(FADE_IN_DURATION, delayMillis = INITIAL_DELAY)) + slideInVertically(animationSpec = androidx.compose.animation.core.tween(SLIDE_IN_DURATION, delayMillis = INITIAL_DELAY))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.lunara_logo_white),
                    contentDescription = stringResource(id = R.string.wrapped_logo_content_description),
                    modifier = Modifier.size(100.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(FADE_IN_DURATION, delayMillis = INITIAL_DELAY)) + slideInVertically(animationSpec = androidx.compose.animation.core.tween(SLIDE_IN_DURATION, delayMillis = INITIAL_DELAY))
            ) {
                Box {
                    val baseStyle = TextStyle(
                        fontFamily = bbh_bartle,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp,
                        fontSize = 50.sp
                    )
                    AutoResizingText(text = stringResource(id = R.string.wrapped_intro_title), style = baseStyle.copy(color = Color.DarkGray), modifier = Modifier.offset(x = 2.dp, y = 2.dp))
                    AutoResizingText(text = stringResource(id = R.string.wrapped_intro_title), style = baseStyle.copy(color = Color.Gray), modifier = Modifier.offset(x = 1.dp, y = 1.dp))
                    AutoResizingText(text = stringResource(id = R.string.wrapped_intro_title), style = baseStyle.copy(color = Color.White))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(FADE_IN_DURATION, delayMillis = INITIAL_DELAY)) + slideInVertically(animationSpec = androidx.compose.animation.core.tween(SLIDE_IN_DURATION, delayMillis = INITIAL_DELAY))
            ) {
                Text(
                    text = stringResource(id = R.string.wrapped_intro_subtitle),
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(FADE_IN_DURATION, delayMillis = INITIAL_DELAY + 400)) + slideInVertically(animationSpec = androidx.compose.animation.core.tween(SLIDE_IN_DURATION, delayMillis = INITIAL_DELAY + 400))
            ) {
                Text(
                    text = stringResource(R.string.wrapped_home_title),
                    style = TextStyle(
                        fontFamily = bbh_bartle,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(FADE_IN_DURATION, delayMillis = INITIAL_DELAY + 800)) + slideInVertically(animationSpec = androidx.compose.animation.core.tween(SLIDE_IN_DURATION, delayMillis = INITIAL_DELAY + 800))
            ) {
                Text(
                    text = stringResource(R.string.wrapped_home_subtitle),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

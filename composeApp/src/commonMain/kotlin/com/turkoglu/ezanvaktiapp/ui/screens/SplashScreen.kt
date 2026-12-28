package com.turkoglu.ezanvaktiapp.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmeraldLight
import ezanvaktiapp.composeapp.generated.resources.Res
import ezanvaktiapp.composeapp.generated.resources.app_logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun SplashScreen(
    statusText: String = "Hazırlanıyor...",
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.86f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "splashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 550),
        label = "splashAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A3729), PrimaryEmerald, PrimaryEmeraldLight)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .scale(scale)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.app_logo),
                contentDescription = "Ezan Vakti Logosu",
                modifier = Modifier
                    .size(136.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(1.5.dp, AccentGold.copy(alpha = 0.65f), RoundedCornerShape(32.dp))
            )

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Ezan Vakti",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Kur'an  •  Tefsir  •  Hadis",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFF3DC8D),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )

            Spacer(Modifier.height(36.dp))

            CircularProgressIndicator(
                color = AccentGold,
                trackColor = Color.White.copy(alpha = 0.16f),
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(26.dp)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCDEEE1)
            )
        }
    }
}

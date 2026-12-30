package com.phanvanhai.luckywheel.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phanvanhai.luckywheel.model.Prize
import com.phanvanhai.luckywheel.ui.theme.AmberGold
import com.phanvanhai.luckywheel.ui.theme.BlueAccent
import com.phanvanhai.luckywheel.ui.theme.EmeraldAccent
import com.phanvanhai.luckywheel.ui.theme.OrangeAccent
import com.phanvanhai.luckywheel.ui.theme.PurpleLight
import com.phanvanhai.luckywheel.ui.theme.PurplePrimary
import com.phanvanhai.luckywheel.ui.theme.RoseAccent
import kotlin.random.Random

private data class ConfettiParticle(
    val xRatio: Float,
    val startY: Float,
    val speedY: Float,
    val driftX: Float,
    val width: Float,
    val height: Float,
    val rotationSpeed: Float,
    val color: Color
)

@Composable
fun WinnerDialog(
    prize: Prize,
    confettiEnabled: Boolean,
    onDismiss: () -> Unit,
    onSpinAgain: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.75f) }
    var elapsedMillis by remember { mutableLongStateOf(0L) }

    val particles = remember {
        val colors = listOf(PurpleLight, OrangeAccent, AmberGold, BlueAccent, EmeraldAccent, RoseAccent)
        List(72) {
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                startY = -Random.nextFloat() * 0.45f,
                speedY = 0.22f + Random.nextFloat() * 0.35f,
                driftX = (Random.nextFloat() - 0.5f) * 0.14f,
                width = 10f + Random.nextFloat() * 10f,
                height = 6f + Random.nextFloat() * 8f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 320f,
                color = colors[it % colors.size]
            )
        }
    }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    LaunchedEffect(confettiEnabled) {
        if (!confettiEnabled) return@LaunchedEffect
        val startTime = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsedMillis = (now - startTime) / 1_000_000L
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.48f)),
            contentAlignment = Alignment.Center
        ) {
            if (confettiEnabled) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = elapsedMillis / 1000f
                    particles.forEach { p ->
                        val progressY = (p.startY + t * p.speedY) % 1.35f
                        val x = ((p.xRatio + kotlin.math.sin(t * 2.2f + p.xRatio * 6f).toFloat() * p.driftX) * size.width)
                        val y = progressY * size.height
                        if (y in -40f..(size.height + 40f)) {
                            rotate(degrees = t * p.rotationSpeed, pivot = Offset(x, y)) {
                                drawRect(
                                    color = p.color,
                                    topLeft = Offset(x - p.width / 2f, y - p.height / 2f),
                                    size = Size(p.width, p.height)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .scale(scaleAnim.value),
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CHÚC MỪNG BẠN!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OrangeAccent,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "PHẦN THƯỞNG CỦA BẠN LÀ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3EEFF), RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = prize.name,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PurplePrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("ĐÓNG", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onSpinAgain,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                        ) {
                            Text("QUAY TIẾP", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

package com.progressive.gmailautomation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ProgNavy = Color(0xFF06172F)
private val ProgBlue = Color(0xFF0B3970)
private val ProgGold = Color(0xFFFFD477)

@Composable
fun ProgressiveSplash(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2400)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ProgNavy, ProgBlue, ProgNavy)
                )
            )
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "WELCOME",
                color = Color(0xFFB9D8F5),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(18.dp))
            Image(
                painter = painterResource(R.drawable.ic_progagent_mark),
                contentDescription = "ProgAgent.AI robot and PCTC education emblem",
                modifier = Modifier.size(236.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                        append("ProgAgent.")
                    }
                    withStyle(SpanStyle(color = ProgGold, fontWeight = FontWeight.ExtraBold)) {
                        append("AI")
                    }
                },
                fontSize = 36.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "One Agent. All Tools. One Intelligence.",
                color = Color(0xFFE0EDFA),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Text(
                "POWERED BY",
                color = ProgGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.2.sp
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "Progressive Coaching and Training Center",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "Made by Mohammad Minhajul Hasan Ashim",
                color = Color(0xFFB9D8F5),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "Executive Director, PCTC",
                color = Color(0xFFB9D8F5),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

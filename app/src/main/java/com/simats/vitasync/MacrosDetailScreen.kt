package com.simats.vitasync

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.vitasync.ui.theme.BrandOrange
import com.simats.vitasync.ui.theme.BrandYellow
import com.simats.vitasync.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// PHASE 21: Added intake and burned parameters to match Navigation
fun MacrosDetailScreen(navController: NavController, intake: Float, burned: Float) {

    val netCalories = (intake - burned).toInt()

    // We don't have historical macros saved yet, so we will do a rough estimate
    // based on standard diet logic (45% carbs, 35% protein, 20% fats) of the INTAKE.
    val carbsEst = (intake * 0.45f) / 4f // 4 kcal per gram of carb
    val proteinEst = (intake * 0.35f) / 4f // 4 kcal per gram of protein
    val fatsEst = (intake * 0.20f) / 9f // 9 kcal per gram of fat

    // Entrance Animation
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "DonutChartAnimation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Macros", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            // THE CANVAS DONUT CHART
            Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(260.dp)) {
                    val strokeWidth = 50f

                    // Background Track
                    drawArc(color = Color(0xFFEEEEEE), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

                    if (intake > 0) {
                        // Carbs (Yellow - 45%)
                        drawArc(color = BrandYellow, startAngle = -90f, sweepAngle = (360f * 0.45f) * animatedProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

                        // Protein (Orange - 35%)
                        drawArc(color = BrandOrange, startAngle = -90f + (360f * 0.45f), sweepAngle = (360f * 0.35f) * animatedProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

                        // Fats (Red - 20%)
                        drawArc(color = Color(0xFFE53935), startAngle = -90f + (360f * 0.80f), sweepAngle = (360f * 0.20f) * animatedProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                    }
                }

                // Center Text (Net Calories)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NET CALS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
                    Text("${Math.abs(netCalories)}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Text("kcal", fontSize = 16.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Details Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroCard(title = "Carbs", value = "${carbsEst.toInt()}g", color = BrandYellow, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(12.dp))
                MacroCard(title = "Protein", value = "${proteinEst.toInt()}g", color = BrandOrange, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(12.dp))
                MacroCard(title = "Fats", value = "${fatsEst.toInt()}g", color = Color(0xFFE53935), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp), spotColor = Color(0x1A000000)), shape = RoundedCornerShape(16.dp), color = Color.White) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.LocalDining, contentDescription = null, tint = Color(0xFF4CAF50))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Total Intake", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("${intake.toInt()} kcal", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MacroCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.shadow(8.dp, RoundedCornerShape(16.dp), spotColor = Color(0x1A000000)), shape = RoundedCornerShape(16.dp), color = Color.White) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
        }
    }
}
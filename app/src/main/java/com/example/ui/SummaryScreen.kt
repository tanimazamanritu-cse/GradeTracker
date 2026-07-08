package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Subject
import com.example.ui.theme.*

@Composable
fun SummaryScreen(
    viewModel: GradeTrackerViewModel,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.subjects.collectAsState()

    // Calculations using Kotlin's map and filter (.where in dart)
    val totalSubjects = subjects.size
    val averageMark = if (subjects.isNotEmpty()) {
        subjects.map { it.mark }.average()
    } else {
        0.0
    }

    // Overall grade mapping
    val overallGrade = when {
        subjects.isEmpty() -> "N/A"
        averageMark >= 80 -> "A"
        averageMark >= 65 -> "B"
        averageMark >= 50 -> "C"
        else -> "F"
    }

    // Determine colors
    val isLightTheme = MaterialTheme.colorScheme.primary == LightPrimary
    
    val purpleContainer = if (isLightTheme) LightPurpleContainer else DarkPurpleContainer
    val onPurpleContainer = if (isLightTheme) LightOnPurpleContainer else DarkOnPurpleContainer
    
    val blueContainer = if (isLightTheme) LightBlueContainer else DarkBlueContainer
    val onBlueContainer = if (isLightTheme) LightOnBlueContainer else DarkOnBlueContainer

    val gradeColor = when (overallGrade) {
        "A" -> GradeAColor
        "B" -> GradeBColor
        "C" -> GradeCColor
        "F" -> GradeFColor
        else -> MaterialTheme.colorScheme.primary
    }

    // Using .filter to isolate passing subjects (marks >= 50)
    val passingSubjects = subjects.filter { it.mark >= 50 }
    val passingCount = passingSubjects.size
    val passingPercentage = if (subjects.isNotEmpty()) {
        (passingCount.toFloat() / totalSubjects) * 100
    } else {
        0f
    }

    // Using .map to list out names of passing subjects
    val passingSubjectNames = if (passingSubjects.isNotEmpty()) {
        passingSubjects.map { it.name }.joinToString(", ")
    } else {
        "None yet"
    }

    val scrollState = rememberScrollState()

    if (subjects.isEmpty()) {
        EmptySubjectsState(modifier)
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp)
                .verticalScroll(scrollState)
                .testTag("summary_content"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Overall Result Title
            Text(
                text = "OVERALL RESULT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Premium Circle Gauge matching HTML specification
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(180.dp)
            ) {
                val animatedSweepAngle by animateFloatAsState(
                    targetValue = (averageMark.toFloat() / 100f) * 360f,
                    animationSpec = tween(durationMillis = 1000),
                    label = "average_sweep"
                )

                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                val primaryColor = MaterialTheme.colorScheme.primary

                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    // Draw clean background track circle
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Draw progress track circle matching overall score percentage
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweepAngle,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = overallGrade,
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black
                        ),
                        modifier = Modifier.testTag("summary_overall_grade")
                    )
                    Text(
                        text = String.format("%.1f%%", averageMark),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .testTag("summary_average_mark")
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Two-column stats grid matching HTML design exactly (Purple/Blue Container cards)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Subjects count (Purple highlight)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = purpleContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = "Subjects registered",
                            tint = onPurpleContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = String.format("%02d", totalSubjects),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = onPurpleContainer
                                ),
                                modifier = Modifier.testTag("summary_total_subjects")
                            )
                            Text(
                                text = "SUBJECTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = onPurpleContainer.copy(alpha = 0.7f),
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    }
                }

                // Card 2: Passed count (Blue highlight)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = blueContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Passed subjects",
                            tint = onBlueContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = String.format("%02d", passingCount),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = onBlueContainer
                                )
                            )
                            Text(
                                text = "PASSED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = onBlueContainer.copy(alpha = 0.7f),
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dynamic Actionable Insights & Information list matching HTML cards with pill borders
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Insight Item 1: Overall standing
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Rounded left-side highlight indicator bar matching HTML design
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (averageMark >= 80) "High Honors Potential" else "Academic Standing",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = when (overallGrade) {
                                        "A" -> "Excellent! Perfect academic performance."
                                        "B" -> "Very Good! Keep up the great work."
                                        "C" -> "Good standing, minor improvements possible."
                                        else -> "Requires attention. Focus on improvements."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Trending icon",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Insight Item 2: Class info & progress summary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Rounded left-side highlight indicator bar matching HTML design
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(36.dp)
                                    .clip(CircleShape)
                                    .background(GradeCColor)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Class Passing List",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = "Passed: $passingSubjectNames",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Details Info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

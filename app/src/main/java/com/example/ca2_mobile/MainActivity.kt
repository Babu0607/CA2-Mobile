package com.example.ca2_mobile // Ensure this matches your project name

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// --- TASK 2: LOGIC CLASS ---
class HostelReview(val loc: Float, val vfm: Float, val staff: Float) {
    fun calculateScore(): Float {
        // Location 40% (0.4), Value 30% (0.3), Staff 30% (0.3)
        return (loc * 0.4f) + (vfm * 0.3f) + (staff * 0.3f)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SimpleReviewForm()
        }
    }
}

// --- TASK 1: THE FORM ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleReviewForm() {
    var email by remember { mutableStateOf("") }
    var scoreDisplay by remember { mutableStateOf("") }

    // Dropdown for 1-30 days
    val dayOptions = (1..30).map { it.toString() }
    var expanded by remember { mutableStateOf(false) }
    var selectedDays by remember { mutableStateOf(dayOptions[0]) }

    // Rating states
    var locRating by remember { mutableFloatStateOf(5f) }
    var vfmRating by remember { mutableFloatStateOf(5f) }
    var staffRating by remember { mutableFloatStateOf(5f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2E5A74)) // Dark blue background
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Hostel Review", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(20.dp))
        }

        // Email Field
        item {
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            )
        }

        // No of Days Stayed (Dropdown)
        item {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = "Days Stayed: $selectedDays",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth().background(Color.White)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    dayOptions.forEach { day ->
                        DropdownMenuItem(
                            text = { Text(day) },
                            onClick = { selectedDays = day; expanded = false }
                        )
                    }
                }
            }
        }

        // --- Rating Sections with points on top ---
        item { RatingSection("Location", locRating) { locRating = it } }
        item { RatingSection("Value for Money", vfmRating) { vfmRating = it } }
        item { RatingSection("Staff", staffRating) { staffRating = it } }

        // Button: Validation & Reset
        item {
            Button(
                onClick = {
                    if (email.contains("@")) {
                        val review = HostelReview(locRating, vfmRating, staffRating)
                        scoreDisplay = "Final Score: ${"%.1f".format(review.calculateScore())}"

                        // Reset fields but keep score
                        email = ""
                        selectedDays = "1"
                        locRating = 5f
                        vfmRating = 5f
                        staffRating = 5f
                    } else {
                        scoreDisplay = "Error: Invalid Email!"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF76AD43)),
                modifier = Modifier.padding(top = 30.dp).fillMaxWidth(0.7f)
            ) { Text("Send Review", color = Color.White) }
        }

        // Result Score Card
        if (scoreDisplay.isNotEmpty()) {
            item {
                Card(modifier = Modifier.padding(top = 20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Text(scoreDisplay, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

// --- REUSABLE COMPOSABLE: Slider with Point Label on Top ---
@Composable
fun RatingSection(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(top = 15.dp)) {
        // This puts the point value (e.g. 7.5/10) on top of the slider
        Text(
            text = "$label: ${"%.1f".format(value)}/10",
            color = Color.White,
            style = MaterialTheme.typography.bodySmall
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..10f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
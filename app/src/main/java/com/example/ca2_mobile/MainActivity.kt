package com.example.ca2_mobile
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SimpleReviewForm()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleReviewForm() {
    //form
    var email by remember { mutableStateOf("") }
    var scoreDisplay by remember { mutableStateOf("") }

    // Dropdown for 1-30 days selection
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
            .background(Color(0xFF2E5A74))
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

        //no of days selection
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

        //rate
        item { RatingSection("Location", locRating) { locRating = it } }
        item { RatingSection("Value for Money", vfmRating) { vfmRating = it } }
        item { RatingSection("Staff", staffRating) { staffRating = it } }


        item {
            Button(
                onClick = {
                    if (email.contains("@")) {
                        // Use the class from HostelReview.kt
                        val review = HostelReview(locRating, vfmRating, staffRating)
                        scoreDisplay = "Final Score: ${"%.1f".format(review.calculateScore())}"

                        // Reset fields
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

        //result
        if (scoreDisplay.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.padding(top = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(scoreDisplay, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun RatingSection(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(top = 15.dp)) {
        // Points on top of slider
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
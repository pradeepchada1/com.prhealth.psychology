package com.prhealth.psychology

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrandPurple = Color(0xFF7052A3)
private val Lavender = Color(0xFFEDE7F6)
private val GrowthTeal = Color(0xFF16A6A0)
private val Ink = Color(0xFF17243B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ManoviraTheme { ManoviraApp() } }
    }
}

@Composable
private fun ManoviraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = BrandPurple,
            secondary = GrowthTeal,
            background = Color(0xFFFAF9FC),
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        ),
        content = content
    )
}

@Composable
private fun ManoviraApp() {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(
        containerColor = Color(0xFFFAF9FC),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Outlined.Insights, null) }, label = { Text("Home") })
                NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Outlined.FavoriteBorder, null) }, label = { Text("Mood") })
                NavigationBarItem(tab == 2, { tab = 2 }, icon = { Icon(Icons.Outlined.SelfImprovement, null) }, label = { Text("Explore") })
                NavigationBarItem(tab == 3, { tab = 3 }, icon = { Icon(Icons.Outlined.MenuBook, null) }, label = { Text("Learn") })
            }
        }
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(padding)
            1 -> PlaceholderScreen(padding, "Mood check-in", "Pause and notice how you feel.")
            2 -> PlaceholderScreen(padding, "Explore yourself", "Discover reflection tools and guided exercises.")
            else -> PlaceholderScreen(padding, "Psychology library", "Explore evidence-aware learning content.")
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Lavender, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("M", color = BrandPurple, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("MANOVIRA", color = BrandPurple, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Psychology, Self-Discovery & Wellness", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Lavender, RoundedCornerShape(24.dp)).padding(22.dp)) {
                Text("Understand Yourself. Grow Within.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
                Spacer(Modifier.height(8.dp))
                Text("A private space for reflection, awareness and personal growth.", color = Ink.copy(alpha = .78f))
                Spacer(Modifier.height(18.dp))
                Text("YOUR JOURNEY STARTS HERE", color = BrandPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        item { Text("Your daily space", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { FeatureCard("Mood check-in", "Notice and record how you feel.", "A gentle daily reflection") }
        item { FeatureCard("Self-discovery", "Explore your strengths and patterns.", "Learn about yourself") }
        item { FeatureCard("Emotional wellbeing", "Try practical, guided exercises.", "Small steps, at your pace") }
        item { FeatureCard("Psychology library", "Learn about thoughts, feelings and behaviour.", "Knowledge for everyday life") }
        item {
            Text(
                "MANOVIRA supports education and self-reflection. It does not diagnose conditions or replace professional care.",
                color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(padding: PaddingValues, title: String, description: String) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.Gray)
    }
}

@Composable
private fun FeatureCard(title: String, description: String, footer: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Ink)
            Spacer(Modifier.height(5.dp))
            Text(description, color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Text(footer, color = BrandPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

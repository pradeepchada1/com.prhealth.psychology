package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class LearningArticle(
    val category: String,
    val title: String,
    val summary: String,
    val sections: List<Pair<String, String>>
)

private val LearningPurple = Color(0xFF7052A3)
private val LearningMist = Color(0xFFEDE7F6)
private val LearningInk = Color(0xFF17243B)

private val learningArticles = listOf(
    LearningArticle(
        "Emotions", "Understanding emotions",
        "Emotions are signals about how we experience what is happening around and within us.",
        listOf(
            "Notice" to "Pause and observe what you feel without immediately judging it.",
            "Name" to "Try a specific word such as disappointed, relieved, curious or worried.",
            "Explore" to "Ask what happened just before the feeling and what you might need.",
            "Respond" to "Choose a helpful next step. You do not have to act on every feeling."
        )
    ),
    LearningArticle(
        "Stress", "Understanding everyday stress",
        "Stress can affect attention, energy, sleep and the way we respond to everyday demands.",
        listOf(
            "Spot your signals" to "Notice changes in your body, thoughts, mood or routines.",
            "Separate what you can control" to "Write down one part you can influence and one part you cannot.",
            "Take one small step" to "Break a large task into a manageable action.",
            "Reach out" to "Talk with a trusted person when stress feels difficult to manage."
        )
    ),
    LearningArticle(
        "Thinking", "Thoughts are not always facts",
        "A thought is an interpretation. It can be useful to check it gently before treating it as certain.",
        listOf(
            "Write the thought" to "Describe the thought in one clear sentence.",
            "Look for evidence" to "What facts support it? What facts might not fit?",
            "Consider another view" to "What might you say to a friend in the same situation?",
            "Choose a balanced statement" to "Aim for something realistic, not forced positivity."
        )
    ),
    LearningArticle(
        "Relationships", "Listening with empathy",
        "Empathy means trying to understand another person's experience while respecting your own boundaries.",
        listOf(
            "Give attention" to "Reduce distractions and let the other person finish.",
            "Reflect back" to "Summarise what you heard and ask whether you understood correctly.",
            "Stay curious" to "Ask open questions instead of assuming you know their intention.",
            "Keep boundaries" to "You can care about someone and still say what is or is not okay for you."
        )
    ),
    LearningArticle(
        "Habits", "How small habits grow",
        "A habit is a behaviour that becomes easier to repeat when it is linked to a consistent cue.",
        listOf(
            "Choose one behaviour" to "Make it small enough to begin on a busy day.",
            "Connect it to a cue" to "For example, stretch briefly after brushing your teeth.",
            "Make it easier" to "Prepare what you need and reduce unnecessary steps.",
            "Review without blame" to "Notice what helped and adjust when a day does not go to plan."
        )
    ),
    LearningArticle(
        "Mindfulness", "A short mindful pause",
        "Mindfulness is paying attention to the present moment with openness and without demanding that it feel a certain way.",
        listOf(
            "Settle" to "Sit or stand in a comfortable position, if that feels safe.",
            "Notice" to "Pay attention to sounds, contact with the floor or objects around you.",
            "Return" to "When attention wanders, gently bring it back to one chosen sensation.",
            "Finish" to "Notice how you feel. It is okay if nothing has changed."
        )
    ),
    LearningArticle(
        "Sleep", "Building a gentle wind-down routine",
        "A regular, relaxing routine can help create a transition between daytime activity and rest.",
        listOf(
            "Keep a rhythm" to "Where possible, keep sleep and wake times reasonably consistent.",
            "Create a buffer" to "Set aside a little time for quieter activities before bed.",
            "Reduce stimulation" to "Dim bright lights and put away demanding tasks when practical.",
            "Be kind to yourself" to "Rest can vary from night to night. Avoid turning sleep into a test."
        )
    )
)

@Composable
fun LearningLibraryScreen(padding: PaddingValues) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedTitle by remember { mutableStateOf<String?>(null) }
    val categories = listOf("All", "Emotions", "Stress", "Thinking", "Relationships", "Habits", "Mindfulness", "Sleep")
    val visibleArticles = learningArticles.filter { article ->
        (selectedCategory == "All" || article.category == selectedCategory) &&
            (query.isBlank() || article.title.contains(query, true) ||
                article.summary.contains(query, true) || article.category.contains(query, true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Psychology library", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = LearningInk)
            Spacer(Modifier.height(5.dp))
            Text("Short, practical learning guides for everyday self-understanding.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search learning topics") },
                shape = RoundedCornerShape(15.dp)
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Browse topics", color = LearningInk, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    categories.chunked(4).forEach { rowCategories ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowCategories.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
        if (visibleArticles.isEmpty()) {
            item {
                Text("No topics match that search. Try another word or choose All.", color = Color.Gray, modifier = Modifier.padding(12.dp))
            }
        }
        items(visibleArticles, key = { it.title }) { article ->
            Card(
                onClick = { expandedTitle = if (expandedTitle == article.title) null else article.title },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(article.category.uppercase(), color = LearningPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(article.title, color = LearningInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(article.summary, color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
                    Text(if (expandedTitle == article.title) "Close guide" else "Read guide  →", color = LearningPurple, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    if (expandedTitle == article.title) {
                        HorizontalDivider(color = LearningMist)
                        article.sections.forEachIndexed { index, section ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(color = LearningMist, shape = RoundedCornerShape(10.dp)) {
                                    Text("${index + 1}", color = LearningPurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(section.first, color = LearningInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(section.second, color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(color = LearningMist, shape = RoundedCornerShape(16.dp)) {
                Text(
                    "Learning content is general education, not a psychological assessment, diagnosis or treatment. If something feels difficult or unsafe, consider speaking with a trusted person or qualified professional.",
                    modifier = Modifier.padding(15.dp), color = LearningInk, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
    }
}

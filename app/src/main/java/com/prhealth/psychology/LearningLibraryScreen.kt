package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    ),
    LearningArticle(
        "CBT", "CBT basics: thoughts, feelings and actions",
        "Cognitive behavioural approaches explore how thoughts, feelings, body sensations and actions can influence one another.",
        listOf(
            "Notice a situation" to "Describe what happened using observable details, without adding an interpretation.",
            "Catch the thought" to "Write the first thought that came to mind and name the feeling that followed.",
            "Explore the response" to "Notice what you did next and whether it helped in the short and longer term.",
            "Try a balanced alternative" to "Consider another realistic perspective and one small action. You do not need to force positive thinking.",
            "Use support when needed" to "This learning guide is not CBT treatment. A qualified mental health professional can help you practise these methods safely."
        )
    ),
    LearningArticle(
        "CBT", "Working with difficult thoughts",
        "Difficult thoughts can feel convincing, especially under stress. You can practise responding with curiosity rather than arguing with yourself.",
        listOf(
            "Give the thought a name" to "For example: 'I am having the thought that I will fail.' This creates a little distance without dismissing the concern.",
            "Separate facts from predictions" to "Write what you know, what you are assuming and what remains uncertain.",
            "Look for a fairer view" to "What information might you be overlooking? What would you say to someone you care about?",
            "Choose a next step" to "Pick one small, safe action that is possible now, even if the thought remains.",
            "Be gentle" to "If this exercise increases distress, pause and consider support from someone you trust or a qualified professional."
        )
    ),
    LearningArticle(
        "Emotional intelligence", "Emotional intelligence in everyday life",
        "Emotional intelligence is a broad set of skills often discussed in terms of noticing emotions, understanding others and responding thoughtfully.",
        listOf(
            "Recognise your signals" to "Notice feelings, body sensations and the situations around them.",
            "Build an emotion vocabulary" to "Try precise words such as frustrated, hopeful, lonely, relieved or uncertain.",
            "Pause before responding" to "A brief pause can create room to choose a response that fits your values.",
            "Practise empathy" to "Ask what another person may be experiencing while remembering that you cannot know their feelings without asking.",
            "Respect boundaries" to "Understanding someone does not mean agreeing with them or ignoring your own needs."
        )
    ),
    LearningArticle(
        "Communication", "Healthy communication and boundaries",
        "Clear communication combines listening, expressing needs respectfully and recognising that each person has limits.",
        listOf(
            "Use a clear observation" to "Describe the specific situation rather than labelling the other person's character.",
            "Speak from your perspective" to "Try 'I feel...' and 'I need...' statements without assuming the other person's intentions.",
            "Make a specific request" to "Explain what would help, using a practical and respectful request.",
            "Listen and clarify" to "Reflect back what you heard and ask questions when something is unclear.",
            "Hold a boundary" to "A boundary describes what you will do to protect your wellbeing. It is not a way to control another person."
        )
    ),
    LearningArticle(
        "Focus", "Supporting memory and concentration",
        "Attention and memory vary with sleep, stress, health, surroundings and the demands placed on us. Small environmental changes may help.",
        listOf(
            "Choose one priority" to "Write down the next task and define what 'finished for now' means.",
            "Reduce competing cues" to "Silence non-essential notifications and keep only the materials you need nearby.",
            "Work in manageable intervals" to "Try a short, realistic focus period followed by a brief break. Adjust it to your needs.",
            "Use external reminders" to "Calendars, checklists and notes can reduce the need to hold every detail in memory.",
            "Review the basics" to "Regular rest, meals, movement and hydration support general wellbeing. Persistent or concerning memory changes deserve professional advice."
        )
    )
)

@Composable
fun LearningLibraryScreen(padding: PaddingValues, language: String = "English") {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedTitle by remember { mutableStateOf<String?>(null) }
    var statusFilter by remember { mutableStateOf("All lessons") }
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("aneuro_learning_progress", android.content.Context.MODE_PRIVATE)
    }
    var completedTitles by remember(preferences) {
        mutableStateOf(preferences.getStringSet("completed_titles", emptySet())?.toSet() ?: emptySet())
    }
    var bookmarkedTitles by remember(preferences) {
        mutableStateOf(preferences.getStringSet("bookmarked_titles", emptySet())?.toSet() ?: emptySet())
    }
    val categories = listOf("All", "Emotions", "Stress", "Thinking", "CBT", "Emotional intelligence", "Relationships", "Communication", "Habits", "Mindfulness", "Sleep", "Focus")
    val visibleArticles = learningArticles.filter { article ->
        (selectedCategory == "All" || article.category == selectedCategory) &&
            (statusFilter == "All lessons" ||
                (statusFilter == "Completed" && article.title in completedTitles) ||
                (statusFilter == "Bookmarked" && article.title in bookmarkedTitles)) &&
            (query.isBlank() || article.title.contains(query, true) ||
                article.summary.contains(query, true) || article.category.contains(query, true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(uiText(language, "Psychology library", "మనోవిజ్ఞాన గ్రంథాలయం", "मनोविज्ञान पुस्तकालय"), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = LearningInk)
            Spacer(Modifier.height(5.dp))
            Text(uiText(language, "Short, practical learning guides for everyday self-understanding.", "రోజువారీ స్వీయ అవగాహన కోసం సంక్షిప్తమైన, ఆచరణాత్మక మార్గదర్శకాలు.", "रोज़मर्रा की आत्म-समझ के लिए छोटे और व्यावहारिक मार्गदर्शक।"), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(10.dp))
            Surface(color = LearningMist, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(uiText(language, "YOUR LEARNING JOURNEY", "మీ అభ్యాస ప్రయాణం", "आपकी सीखने की यात्रा"), color = LearningPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${completedTitles.size} of ${learningArticles.size} lessons completed · ${bookmarkedTitles.size} bookmarked", color = LearningInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    LinearProgressIndicator(
                        progress = { completedTitles.size.toFloat() / learningArticles.size },
                        modifier = Modifier.fillMaxWidth(),
                        color = LearningPurple
                    )
                }
            }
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
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Your library", color = LearningInk, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All lessons", "Completed", "Bookmarked").forEach { filter ->
                        FilterChip(
                            selected = statusFilter == filter,
                            onClick = { statusFilter = filter },
                            label = { Text(filter, fontSize = 11.sp) }
                        )
                    }
                }
            }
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
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = {
                                bookmarkedTitles = if (article.title in bookmarkedTitles) bookmarkedTitles - article.title else bookmarkedTitles + article.title
                                preferences.edit().putStringSet("bookmarked_titles", bookmarkedTitles.toSet()).apply()
                            }
                        ) {
                            Text(if (article.title in bookmarkedTitles) "★ Bookmarked" else "☆ Bookmark")
                        }
                        TextButton(
                            onClick = {
                                completedTitles = if (article.title in completedTitles) completedTitles - article.title else completedTitles + article.title
                                preferences.edit().putStringSet("completed_titles", completedTitles.toSet()).apply()
                            }
                        ) {
                            Text(if (article.title in completedTitles) "✓ Completed" else "Mark complete")
                        }
                    }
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

package com.example.article

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.article.ui.theme.ArticleTheme
import kotlinx.coroutines.launch

data class Task(val id: Int, val title: String, val isDone: Boolean = false)

private val green = Color(0xFF254F46)
private val paper = Color(0xFFF4F6F0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArticleTheme(darkTheme = false, dynamicColor = false) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = paper
                ) { innerPadding ->
                    TasksContent(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun TasksContent(modifier: Modifier = Modifier) {
    MaterialTheme(colorScheme = lightColorScheme(primary = green, surface = paper)) {
        TaskScreen(modifier)
    }
}

@Composable
private fun TaskScreen(modifier: Modifier) {
    var input by remember { mutableStateOf("") }
    var nextId by remember { mutableIntStateOf(1) }
    val tasks = remember { mutableStateListOf<Task>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val done = tasks.count { it.isDone }

    fun addTask() {
        val title = input.trim()
        if (title.isEmpty()) return
        tasks.add(Task(nextId, title))
        nextId++
        input = ""
        scope.launch {
            if (tasks.isNotEmpty()) listState.scrollToItem(tasks.lastIndex)
        }
    }

    Column(
        modifier.fillMaxSize().background(paper)
            .imePadding().padding(horizontal = 16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("После уроков", Modifier.weight(1f), color = green,
                fontSize = 25.sp, fontWeight = FontWeight.Bold)
            if (tasks.isNotEmpty()) {
                Text("Готово $done из ${tasks.size}",
                    Modifier.background(Color(0xFFDDF28C), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    color = green, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            placeholder = { Text("Что нужно сделать?") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { addTask() })
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { addTask() },
            enabled = input.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Добавить", fontSize = 16.sp)
        }

        if (tasks.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(52.dp).background(green, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = Color(0xFFDDF28C), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
                Text("Задач пока нет", color = green, fontSize = 21.sp,
                    fontWeight = FontWeight.Bold)
                Text("Добавь первую задачу", color = Color(0xFF59665F))
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(top = 12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onChecked = { checked ->
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index >= 0) tasks[index] = task.copy(isDone = checked)
                        },
                        onDelete = { tasks.removeAll { it.id == task.id } }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskRow(task: Task, onChecked: (Boolean) -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = task.isDone, onCheckedChange = onChecked)
        Text(
            text = task.title,
            modifier = Modifier.weight(1f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            color = if (task.isDone) Color(0xFF606C65) else Color(0xFF192F29),
            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
        )
        TextButton(onClick = onDelete) {
            Text("Удалить", color = Color(0xFFA13932))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ArticleTheme {
        TasksContent()
    }
}

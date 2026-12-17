package com.example.pz11_pr_25107k_tsikh.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.pz11_pr_25107k_tsikh.MAX_TITLE_LENGTH
import com.example.pz11_pr_25107k_tsikh.R
import com.example.pz11_pr_25107k_tsikh.Task
import kotlinx.coroutines.launch

/**
 * Главный экран приложения: ввод задачи, список задач, счётчики и действия
 * с каждой задачей (отметка, удаление, добавление в календарь).
 */
@Composable
fun TaskScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var taskName by rememberSaveable { mutableStateOf("") }
    var nextId by rememberSaveable { mutableStateOf(1) }
    var limitExceeded by remember { mutableStateOf(false) }
    val tasks = remember { mutableStateListOf<Task>() }

    val completedCount = tasks.count { it.completed }

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    // Сообщение при попытке ввести название длиннее установленного лимита.
    LaunchedEffect(limitExceeded) {
        if (limitExceeded) {
            snackbarHostState.showSnackbar(context.getString(R.string.length_message))
        }
    }

    val emptyMessage = stringResource(R.string.empty_task_message)
    val calendarError = stringResource(R.string.calendar_error)
    val deleteDescription = stringResource(R.string.delete_task)
    val calendarDescription = stringResource(R.string.add_to_calendar)

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.screen_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = taskName,
                onValueChange = { value ->
                    if (value.length <= MAX_TITLE_LENGTH) {
                        taskName = value
                        limitExceeded = false
                    } else {
                        // Ограничение длины названия задачи.
                        taskName = value.take(MAX_TITLE_LENGTH)
                        limitExceeded = true
                    }
                },
                label = { Text(stringResource(R.string.task_input_label)) },
                supportingText = {
                    Text("${taskName.length} / $MAX_TITLE_LENGTH")
                },
                isError = limitExceeded,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val title = taskName.trim()
                    if (title.isEmpty()) {
                        // Запрет добавления пустых задач + сообщение пользователю.
                        showMessage(emptyMessage)
                    } else {
                        tasks.add(Task(id = nextId, title = title))
                        nextId++
                        taskName = ""
                        limitExceeded = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add_task))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.total_tasks),
                    value = tasks.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.completed_tasks),
                    value = completedCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.empty_list),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(items = tasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onCheckedChange = { checked ->
                                val index = tasks.indexOfFirst { it.id == task.id }
                                if (index != -1) {
                                    tasks[index] = task.copy(completed = checked)
                                }
                            },
                            onDelete = {
                                tasks.removeAll { it.id == task.id }
                            },
                            onAddToCalendar = {
                                addTaskToCalendar(context, task) { showMessage(calendarError) }
                            },
                            deleteDescription = deleteDescription,
                            calendarDescription = calendarDescription
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onAddToCalendar: () -> Unit,
    deleteDescription: String,
    calendarDescription: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.completed,
                onCheckedChange = onCheckedChange
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.completed) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )
                Text(
                    text = stringResource(
                        if (task.completed) R.string.status_done else R.string.status_new
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                TextButton(
                    onClick = onAddToCalendar,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.semantics { contentDescription = calendarDescription }
                ) {
                    Text("📅")
                }
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.semantics { contentDescription = deleteDescription }
                ) {
                    Text("🗑")
                }
            }
        }
    }
}

/**
 * Открывает системное приложение календаря с подготовленным событием.
 * Разрешение WRITE_CALENDAR не требуется: событие создаёт само приложение календаря.
 */
private fun addTaskToCalendar(
    context: Context,
    task: Task,
    onError: () -> Unit
) {
    val startMillis = System.currentTimeMillis()
    val endMillis = startMillis + 60 * 60 * 1000L

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, task.title)
        putExtra(
            CalendarContract.Events.DESCRIPTION,
            "Задача из приложения «Мои задачи»"
        )
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
    }

    try {
        context.startActivity(Intent.createChooser(intent, "Добавить в календарь"))
    } catch (e: ActivityNotFoundException) {
        onError()
    }
}

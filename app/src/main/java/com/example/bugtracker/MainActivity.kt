package com.example.bugtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bugtracker.ui.theme.BugTrackerTheme

class MainActivity : ComponentActivity() {

    private val vm: IssueViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SyncWorker.schedule(this) // sync once when the app opens
        setContent {
            BugTrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    IssueScreen(vm, Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueScreen(vm: IssueViewModel, modifier: Modifier = Modifier) {
    val issues by vm.issues.collectAsState()
    val title by vm.title.collectAsState()
    val desc by vm.description.collectAsState()
    val priority by vm.priority.collectAsState()

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("Bug Tracker", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = title, onValueChange = vm::onTitle,
            label = { Text("Title") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = desc, onValueChange = vm::onDescription,
            label = { Text("Description") }, modifier = Modifier.fillMaxWidth()
        )
        Row {
            listOf("LOW", "MEDIUM", "HIGH").forEach { p ->
                FilterChip(selected = p == priority, onClick = { vm.onPriority(p) }, label = { Text(p) })
                Spacer(Modifier.width(8.dp))
            }
        }
        Row {
            Button(onClick = { vm.submit() }) { Text("Add issue") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = { vm.refresh() }) { Text("Sync now") }
        }
        LazyColumn {
            items(issues, key = { it.id }) { issue ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(issue.title, style = MaterialTheme.typography.titleMedium)
                        if (issue.description.isNotBlank()) Text(issue.description)
                        Text("${issue.priority} · ${issue.status} · ${issue.syncState}")
                        Row {
                            TextButton(onClick = { vm.nextStatus(issue) }) { Text("Next status") }
                            TextButton(onClick = { vm.delete(issue) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}

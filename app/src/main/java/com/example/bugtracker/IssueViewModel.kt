package com.example.bugtracker

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueViewModel(app: Application, private val state: SavedStateHandle) : AndroidViewModel(app) {

    private val repo = IssueRepository(AppDatabase.get(app).issueDao(), RetrofitClient.api)

    val issues: StateFlow<List<Issue>> =
        repo.issues.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Form draft is kept in SavedStateHandle, so it survives rotation and process death
    val title = state.getStateFlow("title", "")
    val description = state.getStateFlow("description", "")
    val priority = state.getStateFlow("priority", "MEDIUM")

    fun onTitle(t: String) { state["title"] = t }
    fun onDescription(d: String) { state["description"] = d }
    fun onPriority(p: String) { state["priority"] = p }

    fun submit() {
        if (title.value.isBlank()) return
        viewModelScope.launch {
            // saved in Room first, so the issue is never only in memory
            repo.create(title.value.trim(), description.value.trim(), priority.value)
            state["title"] = ""
            state["description"] = ""
            Toast.makeText(getApplication(), "Saved offline, will sync later", Toast.LENGTH_SHORT).show()
            SyncWorker.schedule(getApplication())
        }
    }

    fun nextStatus(issue: Issue) {
        viewModelScope.launch {
            val next = when (issue.status) {
                "OPEN" -> "IN_PROGRESS"
                "IN_PROGRESS" -> "CLOSED"
                else -> "OPEN"
            }
            repo.update(issue.copy(status = next))
            SyncWorker.schedule(getApplication())
        }
    }

    fun delete(issue: Issue) {
        viewModelScope.launch {
            repo.delete(issue)
            SyncWorker.schedule(getApplication())
        }
    }

    fun refresh() = SyncWorker.schedule(getApplication())
}

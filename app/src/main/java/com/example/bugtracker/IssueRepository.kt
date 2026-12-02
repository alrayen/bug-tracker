package com.example.bugtracker

import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

class IssueRepository(private val dao: IssueDao, private val api: IssueApi) {

    // The UI always reads from Room, so it works offline
    val issues: Flow<List<Issue>> = dao.getAll()

    suspend fun create(title: String, description: String, priority: String) =
        dao.upsert(Issue(title = title, description = description, priority = priority, status = "OPEN"))

    suspend fun update(issue: Issue) =
        dao.upsert(issue.copy(updatedAt = System.currentTimeMillis(), syncState = "PENDING"))

    suspend fun delete(issue: Issue) = dao.markDeleted(issue.id)

    suspend fun sync() {
        // 1. Push local changes to the server
        for (issue in dao.getUnsynced()) {
            val synced = issue.copy(syncState = "SYNCED")
            if (issue.syncState == "DELETED") {
                try {
                    api.delete(issue.id)
                } catch (e: HttpException) {
                    if (e.code() != 404) throw e // 404 = already gone on the server
                }
                dao.deleteForever(issue.id)
            } else {
                val remote = try {
                    api.getIssue(issue.id)
                } catch (e: HttpException) {
                    if (e.code() == 404) null else throw e
                }
                when {
                    remote == null -> { api.create(synced); dao.upsert(synced) }
                    // conflict: the newer version wins ("last write wins")
                    remote.updatedAt > issue.updatedAt -> dao.upsert(remote.copy(syncState = "SYNCED"))
                    else -> { api.update(issue.id, synced); dao.upsert(synced) }
                }
            }
        }

        // 2. Pull server data, but skip tickets that still wait to be synced
        val waiting = dao.getUnsynced().map { it.id }.toSet()
        for (remote in api.getIssues()) {
            if (remote.id !in waiting) dao.upsert(remote.copy(syncState = "SYNCED"))
        }
    }
}

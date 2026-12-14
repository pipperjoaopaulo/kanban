package com.joaopaulo.kanban.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.joaopaulo.kanban.data.model.Status
import com.joaopaulo.kanban.data.model.Task

class TaskRepository {
    private val collection = FirebaseFirestore.getInstance().collection("tasks")

    // Escuta em tempo real as tarefas de um status
    fun listenByStatus(
        status: Status,
        onResult: (List<Task>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return collection
            .whereEqualTo("status", status.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Task::class.java)?.apply { id = doc.id }
                } ?: emptyList()
                onResult(tasks)
            }
    }

    fun add(task: Task, onDone: (Boolean) -> Unit) {
        val doc = collection.document()
        task.id = doc.id
        doc.set(task).addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun update(task: Task, onDone: (Boolean) -> Unit) {
        collection.document(task.id).set(task)
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun delete(task: Task, onDone: (Boolean) -> Unit) {
        collection.document(task.id).delete()
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }
}
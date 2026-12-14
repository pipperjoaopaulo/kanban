package com.joaopaulo.kanban.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.joaopaulo.kanban.R
import com.joaopaulo.kanban.data.model.Status
import com.joaopaulo.kanban.data.model.Task
import com.joaopaulo.kanban.data.repository.TaskRepository
import com.joaopaulo.kanban.databinding.FragmentDoneBinding
import com.joaopaulo.kanban.ui.adapter.TaskAdapter

class DoneFragment : Fragment() {
    private var _binding: FragmentDoneBinding? = null
    private val binding get() = _binding!!

    private lateinit var taskAdapter: TaskAdapter
    private val repository = TaskRepository()
    private var listener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDoneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListeners()
        initRecyclerViewTask(emptyList())
        listenTasks()
    }

    private fun initListeners() {
        binding.floatingActionButton3.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_formTaskFragment)
        }
    }

    private fun listenTasks() {
        listener = repository.listenByStatus(
            Status.DONE,
            onResult = { tasks ->
                if (_binding != null) initRecyclerViewTask(tasks)
            },
            onError = { erro ->
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Erro: ${erro.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun initRecyclerViewTask(taskList: List<Task>) {
        taskAdapter = TaskAdapter(requireContext(), taskList) { task, option ->
            optionSelected(task, option)
        }
        binding.recyclerViewTask3.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTask3.setHasFixedSize(true)
        binding.recyclerViewTask3.adapter = taskAdapter
    }

    private fun optionSelected(task: Task, option: Int) {
        when (option) {
            TaskAdapter.SELECT_REMOVER -> {
                repository.delete(task) { ok ->
                    if (ok && _binding != null) {
                        Toast.makeText(requireContext(), "Tarefa removida", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            TaskAdapter.SELECT_EDIT -> {
                Toast.makeText(requireContext(), "Editando ${task.description}", Toast.LENGTH_SHORT).show()
            }
            TaskAdapter.SELECT_DETAILS -> {
                Toast.makeText(requireContext(), "Detalhes ${task.description}", Toast.LENGTH_SHORT).show()
            }
            TaskAdapter.SELECT_NEXT -> {
                // Done é a última etapa, então não há próximo status
                Toast.makeText(requireContext(), "Esta tarefa já está concluída", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        listener = null
        _binding = null
    }
}
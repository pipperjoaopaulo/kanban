package com.joaopaulo.kanban.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.joaopaulo.kanban.R
import com.joaopaulo.kanban.data.model.Status
import com.joaopaulo.kanban.data.model.Task
import com.joaopaulo.kanban.data.repository.TaskRepository
import com.joaopaulo.kanban.databinding.FragmentFormTaskBinding
import com.joaopaulo.kanban.util.initToolbar
import com.joaopaulo.kanban.util.showBottomSheet

class FormTaskFragment : Fragment() {
    private var _binding: FragmentFormTaskBinding? = null
    private val binding get() = _binding!!

    private val repository = TaskRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initToolbar(binding.toolbar)
        initListener()
    }

    private fun initListener() {
        binding.botaosalvar.setOnClickListener {
            validarData()
        }
    }

    private fun validarData() {
        val descricao = binding.editTextDescricao.text.toString().trim()

        if (descricao.isNotBlank()) {
            salvarTask(descricao)
        } else {
            showBottomSheet(message = getString(R.string.description_empty_form_task_fragment))
        }
    }

    private fun salvarTask(descricao: String) {
        // Evita cliques duplos enquanto salva
        binding.botaosalvar.isEnabled = false

        val task = Task(
            description = descricao,
            status = Status.TODO
        )

        repository.add(task) { sucesso ->
            // O callback pode chegar depois de sair da tela
            if (_binding == null) return@add

            if (sucesso) {
                Toast.makeText(requireContext(), "Tarefa salva com sucesso!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } else {
                binding.botaosalvar.isEnabled = true
                Toast.makeText(requireContext(), "Erro ao salvar a tarefa", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
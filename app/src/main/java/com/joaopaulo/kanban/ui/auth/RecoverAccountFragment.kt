package com.joaopaulo.kanban.ui.auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.joaopaulo.kanban.R
import com.joaopaulo.kanban.databinding.FragmentRecoverAccountBinding
import com.joaopaulo.kanban.util.initToolbar
import com.joaopaulo.kanban.util.showBottomSheet

class RecoverAccountFragment : Fragment() {
    private var _binding: FragmentRecoverAccountBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecoverAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        initToolbar(binding.toolbar)
        initListener()
    }

    private fun initListener() {
        binding.botaoenviar2.setOnClickListener {
            validarData()
        }
    }

    private fun validarData() {
        val email = binding.edittextemail2.text.toString().trim()

        if (email.isNotBlank()) {
            recuperarConta(email)
        } else {
            showBottomSheet(message = getString(R.string.email_empty))
        }
    }

    private fun recuperarConta(email: String) {
        // Evita cliques duplos enquanto envia
        binding.botaoenviar2.isEnabled = false

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                // O callback pode chegar depois de sair da tela
                if (_binding == null) return@addOnCompleteListener

                binding.botaoenviar2.isEnabled = true

                if (task.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Enviamos um link de redefinição para o seu e-mail.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    showBottomSheet(message = "Não foi possível enviar o e-mail. Verifique o endereço e tente novamente.")
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.joaopaulo.kanban.ui.auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.joaopaulo.kanban.R
import com.joaopaulo.kanban.databinding.FragmentLoginBinding
import com.joaopaulo.kanban.util.showBottomSheet

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        initListener()
    }

    private fun initListener() {
        binding.botaologin.setOnClickListener {
            validarData()
        }
        binding.criarconta.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
        binding.recuperarconta.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_recoverAccountFragment)
        }
    }

    private fun validarData() {
        val email = binding.digiteemail.text.toString().trim()
        val senha = binding.digitesenha.text.toString().trim()

        if (email.isNotBlank()) {
            if (senha.isNotBlank()) {
                loginFirebase(email, senha)
            } else {
                showBottomSheet(message = getString(R.string.password_empty))
            }
        } else {
            showBottomSheet(message = getString(R.string.email_empty))
        }
    }

    private fun loginFirebase(email: String, senha: String) {
        // Evita cliques duplos enquanto autentica
        binding.botaologin.isEnabled = false

        auth.signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                // O callback pode chegar depois de sair da tela
                if (_binding == null) return@addOnCompleteListener

                binding.botaologin.isEnabled = true

                if (task.isSuccessful) {
                    findNavController().navigate(R.id.action_global_homeFragment)
                } else {
                    showBottomSheet(message = "E-mail ou senha inválidos. Tente novamente.")
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
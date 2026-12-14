package com.joaopaulo.kanban.ui.auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.joaopaulo.kanban.R
import com.joaopaulo.kanban.databinding.FragmentRegisterBinding
import com.joaopaulo.kanban.util.initToolbar
import com.joaopaulo.kanban.util.showBottomSheet

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        initToolbar(binding.toolbar)
        initListener()
    }

    private fun initListener() {
        binding.botaoenviar.setOnClickListener {
            validarData()
        }
    }

    private fun validarData() {
        val email = binding.edittextemail.text.toString().trim()
        val senha = binding.edittextsenha.text.toString().trim()

        if (email.isNotBlank()) {
            if (senha.isNotBlank()) {
                if (senha.length >= 6) {
                    criarConta(email, senha)
                } else {
                    showBottomSheet(message = "A senha deve ter pelo menos 6 caracteres.")
                }
            } else {
                showBottomSheet(message = getString(R.string.password_empty_register_fragment))
            }
        } else {
            showBottomSheet(message = getString(R.string.email_empty_register_fragment))
        }
    }

    private fun criarConta(email: String, senha: String) {
        // Evita cliques duplos enquanto cria a conta
        binding.botaoenviar.isEnabled = false

        auth.createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                // O callback pode chegar depois de sair da tela
                if (_binding == null) return@addOnCompleteListener

                binding.botaoenviar.isEnabled = true

                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                    // O Firebase já deixa o usuário logado após criar a conta
                    findNavController().navigate(R.id.action_global_homeFragment)
                } else {
                    val mensagem = when (task.exception) {
                        is FirebaseAuthUserCollisionException -> "Este e-mail já está cadastrado."
                        is FirebaseAuthWeakPasswordException -> "Senha muito fraca. Use pelo menos 6 caracteres."
                        is FirebaseAuthInvalidCredentialsException -> "E-mail inválido. Verifique o endereço digitado."
                        else -> "Não foi possível criar a conta. Tente novamente."
                    }
                    showBottomSheet(message = mensagem)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
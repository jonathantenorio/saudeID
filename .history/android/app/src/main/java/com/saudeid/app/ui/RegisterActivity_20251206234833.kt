package com.saudeid.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saudeid.app.data.local.PreferencesManager
import com.saudeid.app.data.model.RegisterRequest
import com.saudeid.app.data.remote.RetrofitClient
import com.saudeid.app.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

/**
 * Tela de Cadastro
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = PreferencesManager(this)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val nomeCompleto = binding.etNomeCompleto.text.toString().trim()
            val cpf = binding.etCpf.text.toString().trim().replace("[^0-9]".toRegex(), "")
            val dataNascimento = binding.etDataNascimento.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val operadora = binding.etOperadora.text.toString().trim()
            val numeroPlano = binding.etNumeroPlano.text.toString().trim()

            if (validateInputs(nomeCompleto, cpf, dataNascimento, email, password, operadora, numeroPlano)) {
                performRegister(nomeCompleto, cpf, dataNascimento, email, password, operadora, numeroPlano)
            }
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateInputs(
        nomeCompleto: String,
        cpf: String,
        dataNascimento: String,
        email: String,
        password: String,
        operadora: String,
        numeroPlano: String
    ): Boolean {
        if (nomeCompleto.isEmpty()) {
            binding.etNomeCompleto.error = "Nome completo é obrigatório"
            return false
        }
        if (cpf.length != 11) {
            binding.etCpf.error = "CPF deve ter 11 dígitos"
            return false
        }
        if (dataNascimento.isEmpty() || !dataNascimento.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            binding.etDataNascimento.error = "Data no formato yyyy-MM-dd"
            return false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Email inválido"
            return false
        }
        if (password.length < 6) {
            binding.etPassword.error = "Senha deve ter no mínimo 6 caracteres"
            return false
        }
        if (operadora.isEmpty()) {
            binding.etOperadora.error = "Operadora é obrigatória"
            return false
        }
        if (numeroPlano.isEmpty()) {
            binding.etNumeroPlano.error = "Número do plano é obrigatório"
            return false
        }
        return true
    }

    private fun performRegister(
        nomeCompleto: String,
        cpf: String,
        dataNascimento: String,
        email: String,
        password: String,
        operadora: String,
        numeroPlano: String
    ) {
        showLoading(true)

        lifecycleScope.launch {
            try {
                val request = RegisterRequest(
                    nomeCompleto, cpf, dataNascimento, email, password, operadora, numeroPlano
                )
                val response = RetrofitClient.api.register(request)

                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    
                    // Salvar dados localmente
                    preferencesManager.saveToken(authResponse.token)
                    preferencesManager.saveUserData(
                        authResponse.patientId,
                        authResponse.email,
                        authResponse.nomeCompleto
                    )

                    Toast.makeText(
                        this@RegisterActivity,
                        "Cadastro realizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Navegar para a tela principal
                    val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    showLoading(false)
                    Toast.makeText(
                        this@RegisterActivity,
                        "Erro ao cadastrar: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(
                    this@RegisterActivity,
                    "Erro ao conectar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !show
    }
}

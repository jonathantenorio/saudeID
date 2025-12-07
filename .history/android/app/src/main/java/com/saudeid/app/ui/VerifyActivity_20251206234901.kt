package com.saudeid.app.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saudeid.app.data.remote.RetrofitClient
import com.saudeid.app.databinding.ActivityVerifyBinding
import kotlinx.coroutines.launch

/**
 * Tela de Verificação (para uso do hospital)
 */
class VerifyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerifyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerifyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnVerify.setOnClickListener {
            val code = binding.etSaudeIdCode.text.toString().trim()
            
            if (code.isEmpty()) {
                binding.etSaudeIdCode.error = "Digite o código SaúdeID"
                return@setOnClickListener
            }

            verifyCode(code)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun verifyCode(code: String) {
        showLoading(true)
        binding.resultCard.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.verify(code)

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    displayResult(result)
                } else {
                    showLoading(false)
                    Toast.makeText(
                        this@VerifyActivity,
                        "Erro ao verificar código",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(
                    this@VerifyActivity,
                    "Erro ao conectar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun displayResult(result: com.saudeid.app.data.model.VerifyResponse) {
        showLoading(false)

        if (result.valid) {
            binding.tvResultTitle.text = "✓ PACIENTE VERIFICADO"
            binding.tvResultTitle.setTextColor(getColor(android.R.color.holo_green_dark))
        } else {
            binding.tvResultTitle.text = "⚠ ATENÇÃO"
            binding.tvResultTitle.setTextColor(getColor(android.R.color.holo_orange_dark))
        }

        binding.tvResultNome.text = "Nome: ${result.nomeCompleto}"
        binding.tvResultCpf.text = "CPF: ${formatCpf(result.cpf)}"
        binding.tvResultDataNascimento.text = "Nascimento: ${formatDate(result.dataNascimento)}"
        binding.tvResultOperadora.text = "Operadora: ${result.operadora}"
        binding.tvResultNumeroPlano.text = "Plano: ${result.numeroPlano}"
        binding.tvResultStatus.text = "Status: ${result.status}"
        binding.tvResultMessage.text = result.message

        // Colorir o status
        when (result.status) {
            "ATIVO" -> binding.tvResultStatus.setTextColor(getColor(android.R.color.holo_green_dark))
            "SUSPENSO" -> binding.tvResultStatus.setTextColor(getColor(android.R.color.holo_orange_dark))
            "CANCELADO" -> binding.tvResultStatus.setTextColor(getColor(android.R.color.holo_red_dark))
        }

        binding.resultCard.visibility = View.VISIBLE
    }

    private fun formatCpf(cpf: String): String {
        return if (cpf.length == 11) {
            "${cpf.substring(0, 3)}.${cpf.substring(3, 6)}.${cpf.substring(6, 9)}-${cpf.substring(9)}"
        } else {
            cpf
        }
    }

    private fun formatDate(date: String): String {
        return try {
            val parts = date.split("-")
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } catch (e: Exception) {
            date
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnVerify.isEnabled = !show
    }
}

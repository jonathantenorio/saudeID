package com.saudeid.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saudeid.app.data.local.PreferencesManager
import com.saudeid.app.data.remote.RetrofitClient
import com.saudeid.app.databinding.ActivityMainBinding
import com.saudeid.app.utils.QRCodeGenerator
import kotlinx.coroutines.launch

/**
 * Tela Principal - Exibe a carteirinha digital com QR Code
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = PreferencesManager(this)

        setupListeners()
        loadCard()
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            preferencesManager.clear()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        binding.btnVerify.setOnClickListener {
            startActivity(Intent(this, VerifyActivity::class.java))
        }
    }

    private fun loadCard() {
        showLoading(true)

        val token = preferencesManager.getToken()
        if (token == null) {
            navigateToLogin()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getCard("Bearer $token")

                if (response.isSuccessful && response.body() != null) {
                    val card = response.body()!!
                    displayCard(card)
                } else {
                    showLoading(false)
                    Toast.makeText(
                        this@MainActivity,
                        "Erro ao carregar carteirinha",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    if (response.code() == 401) {
                        navigateToLogin()
                    }
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(
                    this@MainActivity,
                    "Erro ao conectar: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun displayCard(card: com.saudeid.app.data.model.Card) {
        binding.tvNome.text = card.nomeCompleto
        binding.tvOperadora.text = "Operadora: ${card.operadora}"
        binding.tvNumeroPlano.text = "Plano: ${card.numeroPlano}"
        binding.tvStatus.text = "Status: ${card.status}"
        binding.tvCpf.text = "CPF: ${formatCpf(card.cpf)}"
        binding.tvDataNascimento.text = "Nascimento: ${formatDate(card.dataNascimento)}"
        binding.tvSaudeIdCode.text = "Código: ${card.saudeIdCode}"

        // Gerar QR Code
        val qrBitmap = QRCodeGenerator.generateQRCode(card.saudeIdCode, 512)
        if (qrBitmap != null) {
            binding.ivQrCode.setImageBitmap(qrBitmap)
        }

        showLoading(false)
        binding.cardContent.visibility = View.VISIBLE
    }

    private fun formatCpf(cpf: String): String {
        return if (cpf.length == 11) {
            "${cpf.substring(0, 3)}.${cpf.substring(3, 6)}.${cpf.substring(6, 9)}-${cpf.substring(9)}"
        } else {
            cpf
        }
    }

    private fun formatDate(date: String): String {
        // Converte de yyyy-MM-dd para dd/MM/yyyy
        return try {
            val parts = date.split("-")
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } catch (e: Exception) {
            date
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}

package br.ufpr.carteiravirtual.controller

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.ufpr.carteiravirtual.R
import br.ufpr.carteiravirtual.api.Cotacao
import br.ufpr.carteiravirtual.api.CotacaoApi
import br.ufpr.carteiravirtual.data.dao.RecursoDAO
import br.ufpr.carteiravirtual.model.Moeda
import br.ufpr.carteiravirtual.util.validarValor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ConverterActivity : AppCompatActivity() {

    private lateinit var recursoDAO: RecursoDAO
    private lateinit var cotacaoApi: CotacaoApi
    private lateinit var spOrigem: Spinner
    private lateinit var spDestino: Spinner
    private lateinit var etValor: EditText
    private lateinit var btnConverter: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvResultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_converter)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        spOrigem = findViewById(R.id.spOrigem)
        spDestino = findViewById(R.id.spDestino)
        etValor = findViewById(R.id.etValor)
        btnConverter = findViewById(R.id.btnConverter)
        progressBar = findViewById(R.id.progressBar)
        tvResultado = findViewById(R.id.tvResultado)
        recursoDAO = RecursoDAO(this)
        configurarSpinners()

        cotacaoApi = Retrofit.Builder()
            .baseUrl(CotacaoApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CotacaoApi::class.java)
    }

    private fun configurarSpinners() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Moeda.TODAS)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spOrigem.adapter = adapter
        spDestino.adapter = adapter
        spDestino.setSelection(1)
    }

    fun converter(view: View) {
        if (!view.isEnabled) return
        val valor = validarValor(etValor) ?: return
        if (!valor.isFinite()) {
            etValor.error = getString(R.string.erro_valor_invalido)
            return
        }

        val origem = spOrigem.selectedItem as Moeda
        val destino = spDestino.selectedItem as Moeda
        if (origem == destino) {
            Toast.makeText(this, R.string.erro_moedas_iguais, Toast.LENGTH_SHORT).show()
            return
        }

        val saldoOrigem = recursoDAO.getByMoeda(origem.codigo)?.valor ?: 0.0
        if (!saldoOrigem.isFinite() || valor > saldoOrigem) {
            avisarSaldoInsuficiente(origem)
            return
        }

        converterNaApi(origem, destino, valor)
    }

    private fun converterNaApi(origem: Moeda, destino: Moeda, valor: Double) {
        lifecycleScope.launch {
            mostrarCarregando()
            try {
                val cotacoes = withContext(Dispatchers.IO) {
                    cotacaoApi.getCotacoes(CotacaoApi.MOEDAS)
                }
                val valorEmReais = valor * cotacaoEmReais(cotacoes, origem)
                val convertido = valorEmReais / cotacaoEmReais(cotacoes, destino)
                if (!recursoDAO.atualizarSaldos(origem.codigo, destino.codigo, valor, convertido)) {
                    avisarSaldoInsuficiente(origem)
                    return@launch
                }
                tvResultado.text = getString(
                    R.string.resultado_conversao, origem.formatar(valor), destino.formatar(convertido)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ConverterActivity", "Erro ao converter moedas", e)
                Toast.makeText(this@ConverterActivity, R.string.erro_cotacao, Toast.LENGTH_LONG).show()
            } finally {
                esconderCarregando()
            }
        }
    }

    private fun cotacaoEmReais(cotacoes: Map<String, Cotacao>, moeda: Moeda): Double {
        if (moeda.codigo == "BRL") return 1.0

        val cotacao = cotacoes[moeda.codigo + "BRL"]?.bid?.toDoubleOrNull()
        require(cotacao != null && cotacao.isFinite() && cotacao > 0.0)
        return cotacao
    }

    private fun avisarSaldoInsuficiente(origem: Moeda) {
        val mensagem = getString(R.string.erro_saldo_insuficiente, origem.nome)
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        btnConverter.isEnabled = false
        tvResultado.text = ""
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
        btnConverter.isEnabled = true
    }
}

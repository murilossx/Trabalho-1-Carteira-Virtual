package br.ufpr.carteiravirtual.controller

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.ufpr.carteiravirtual.R
import br.ufpr.carteiravirtual.data.dao.RecursoDAO
import br.ufpr.carteiravirtual.model.Moeda
import br.ufpr.carteiravirtual.util.validarValor

class DepositoActivity : AppCompatActivity() {

    private lateinit var recursoDAO: RecursoDAO
    private lateinit var tvSaldoAtual: TextView
    private lateinit var etValor: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deposito)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvSaldoAtual = findViewById(R.id.tvSaldoAtual)
        etValor = findViewById(R.id.etValor)
        recursoDAO = RecursoDAO(this)
        mostrarSaldo()
    }

    fun depositar(view: View) {
        val valor = validarValor(etValor) ?: return
        val saldo = recursoDAO.getByMoeda("BRL")?.valor ?: 0.0
        recursoDAO.atualizarValor("BRL", saldo + valor)
        val mensagem = getString(R.string.deposito_realizado, Moeda.buscar("BRL").formatar(valor))
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun mostrarSaldo() {
        val saldo = recursoDAO.getByMoeda("BRL")?.valor ?: 0.0
        tvSaldoAtual.text = getString(R.string.saldo_atual, Moeda.buscar("BRL").formatar(saldo))
    }
}

package br.ufpr.carteiravirtual.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.ufpr.carteiravirtual.R
import br.ufpr.carteiravirtual.data.dao.RecursoDAO
import br.ufpr.carteiravirtual.model.Moeda

class MainActivity : AppCompatActivity() {

    private lateinit var recursoDAO: RecursoDAO
    private lateinit var tvSaldo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvSaldo = findViewById(R.id.tvSaldo)
        recursoDAO = RecursoDAO(this)
    }

    override fun onResume() {
        super.onResume()
        mostrarSaldo()
    }

    private fun mostrarSaldo() {
        val saldo = recursoDAO.getByMoeda("BRL")?.valor ?: 0.0
        tvSaldo.text = Moeda.buscar("BRL").formatar(saldo)
    }

    fun abrirDeposito(view: View) {
        startActivity(Intent(this, DepositoActivity::class.java))
    }

    fun abrirRecursos(view: View) {
        startActivity(Intent(this, RecursosActivity::class.java))
    }

    fun abrirConverter(view: View) {
        startActivity(Intent(this, ConverterActivity::class.java))
    }
}

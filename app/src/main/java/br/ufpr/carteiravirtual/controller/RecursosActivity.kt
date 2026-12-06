package br.ufpr.carteiravirtual.controller

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.carteiravirtual.R
import br.ufpr.carteiravirtual.adapter.RecursosAdapter
import br.ufpr.carteiravirtual.data.dao.RecursoDAO

class RecursosActivity : AppCompatActivity() {

    private lateinit var recursoDAO: RecursoDAO
    private lateinit var rvRecursos: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recursos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recursoDAO = RecursoDAO(this)
        rvRecursos = findViewById(R.id.rvRecursos)
        rvRecursos.layoutManager = LinearLayoutManager(this)
        rvRecursos.setHasFixedSize(true)
        rvRecursos.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))
    }

    override fun onResume() {
        super.onResume()
        carregarRecursos()
    }

    private fun carregarRecursos() {
        rvRecursos.adapter = RecursosAdapter(recursoDAO.getAll(), this)
    }
}

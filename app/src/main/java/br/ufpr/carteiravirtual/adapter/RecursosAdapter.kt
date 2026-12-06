package br.ufpr.carteiravirtual.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.carteiravirtual.R
import br.ufpr.carteiravirtual.model.Moeda
import br.ufpr.carteiravirtual.model.Recurso

class RecursosAdapter(
    private val recursos: List<Recurso>,
    private val context: Context
) : RecyclerView.Adapter<RecursosAdapter.RecursoViewHolder>() {

    inner class RecursoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recursoNome = itemView.findViewById<TextView>(R.id.recursoNome)
        val recursoValor = itemView.findViewById<TextView>(R.id.recursoValor)

        fun bind(recurso: Recurso) {
            val moeda = Moeda.buscar(recurso.moeda)
            recursoNome.text = context.getString(R.string.recurso_nome, moeda.nome, moeda.codigo)
            recursoValor.text = moeda.formatar(recurso.valor)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecursoViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.recurso_item, parent, false)
        return RecursoViewHolder(view)
    }

    override fun getItemCount(): Int {
        return recursos.size
    }

    override fun onBindViewHolder(holder: RecursoViewHolder, position: Int) {
        holder.bind(recursos[position])
    }
}

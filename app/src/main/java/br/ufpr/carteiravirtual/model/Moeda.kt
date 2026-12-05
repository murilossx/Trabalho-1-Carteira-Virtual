package br.ufpr.carteiravirtual.model

import java.util.Locale

data class Moeda(
    val codigo: String,
    val nome: String,
    val simbolo: String,
    val casas: Int
) {
    override fun toString(): String {
        return nome
    }

    fun formatar(valor: Double): String {
        val numero = String.format(BRASIL, "%,.${casas}f", valor)
        return if (casas > 2) "$numero $simbolo" else "$simbolo $numero"
    }

    companion object {
        private val BRASIL: Locale = Locale.forLanguageTag("pt-BR")

        val TODAS = listOf(
            Moeda("BRL", "Real", "R$", 2),
            Moeda("USD", "Dólar", "US$", 2),
            Moeda("EUR", "Euro", "€", 2),
            Moeda("BTC", "Bitcoin", "BTC", 8),
            Moeda("ETH", "Ethereum", "ETH", 8)
        )

        fun buscar(codigo: String): Moeda {
            return TODAS.first { it.codigo == codigo }
        }
    }
}

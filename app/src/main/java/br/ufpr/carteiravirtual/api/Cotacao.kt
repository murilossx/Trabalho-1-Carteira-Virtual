package br.ufpr.carteiravirtual.api

data class Cotacao(
    val code: String,
    val codein: String,
    val name: String,
    val bid: String?
)

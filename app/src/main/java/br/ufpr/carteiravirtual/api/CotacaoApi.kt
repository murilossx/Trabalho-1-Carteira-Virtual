package br.ufpr.carteiravirtual.api

import retrofit2.http.GET
import retrofit2.http.Path

interface CotacaoApi {

    @GET("json/last/{moedas}")
    suspend fun getCotacoes(@Path("moedas") moedas: String): Map<String, Cotacao>

    companion object {
        const val BASE_URL = "https://economia.awesomeapi.com.br/"
        const val MOEDAS = "USD-BRL,EUR-BRL,BTC-BRL,ETH-BRL"
    }
}

package br.ufpr.carteiravirtual.util

import android.widget.EditText
import br.ufpr.carteiravirtual.R

fun validarValor(campo: EditText): Double? {
    val texto = campo.text.toString().trim().replace(",", ".")
    if (texto.isEmpty()) {
        campo.error = campo.context.getString(R.string.erro_valor_vazio)
        return null
    }
    val valor = texto.toDoubleOrNull()
    if (valor == null || valor <= 0) {
        campo.error = campo.context.getString(R.string.erro_valor_invalido)
        return null
    }
    return valor
}

package br.ufpr.carteiravirtual.data.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import br.ufpr.carteiravirtual.data.db.DBHelper
import br.ufpr.carteiravirtual.model.Recurso

class RecursoDAO(private val context: Context) {

    private val dbHelper = DBHelper(context)

    fun getAll(): List<Recurso> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(DBHelper.TABLE_NAME, null, null,
            null, null, null, "id")
        val recursos = mutableListOf<Recurso>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val moeda = cursor.getString(cursor.getColumnIndexOrThrow("moeda"))
            val valor = cursor.getDouble(cursor.getColumnIndexOrThrow("valor"))
            recursos.add(Recurso(id, moeda, valor))
        }
        cursor.close()
        db.close()
        return recursos
    }

    fun getByMoeda(moeda: String): Recurso? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(DBHelper.TABLE_NAME, null,
            "moeda=?", arrayOf(moeda), null, null, null)

        var recurso: Recurso? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val valor = cursor.getDouble(cursor.getColumnIndexOrThrow("valor"))
            recurso = Recurso(id, moeda, valor)
        }
        cursor.close()
        db.close()
        return recurso
    }

    fun atualizarValor(moeda: String, valor: Double): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("valor", valor)
        }
        val rowsAffected = db.update(DBHelper.TABLE_NAME, values,
            "moeda=?", arrayOf(moeda))
        db.close()
        return rowsAffected
    }
}

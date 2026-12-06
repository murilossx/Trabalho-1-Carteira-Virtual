package br.ufpr.carteiravirtual.data.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.sqlite.transaction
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
        return dbHelper.readableDatabase.use { db -> getByMoeda(db, moeda) }
    }

    private fun getByMoeda(db: SQLiteDatabase, moeda: String): Recurso? {
        return db.query(DBHelper.TABLE_NAME, null,
            "moeda=?", arrayOf(moeda), null, null, null).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val valor = cursor.getDouble(cursor.getColumnIndexOrThrow("valor"))
            Recurso(id, moeda, valor)
        }
    }

    fun atualizarValor(moeda: String, valor: Double): Int {
        return dbHelper.writableDatabase.use { db -> atualizarValor(db, moeda, valor) }
    }

    private fun atualizarValor(db: SQLiteDatabase, moeda: String, valor: Double): Int {
        val values = ContentValues().apply {
            put("valor", valor)
        }
        return db.update(DBHelper.TABLE_NAME, values,
            "moeda=?", arrayOf(moeda))
    }

    fun atualizarSaldos(origem: String, destino: String, valor: Double, convertido: Double): Boolean {
        require(origem != destino && valor.isFinite() && valor > 0.0)
        require(convertido.isFinite() && convertido > 0.0)

        return dbHelper.writableDatabase.use { db ->
            db.transaction {
                val saldoOrigem = getByMoeda(db, origem)?.valor ?: return@transaction false
                if (!saldoOrigem.isFinite() || saldoOrigem < valor) return@transaction false

                val saldoDestino = checkNotNull(getByMoeda(db, destino)).valor
                val novoSaldoOrigem = saldoOrigem - valor
                val novoSaldoDestino = saldoDestino + convertido
                check(novoSaldoOrigem < saldoOrigem && novoSaldoDestino > saldoDestino)
                check(novoSaldoDestino.isFinite())
                check(atualizarValor(db, origem, novoSaldoOrigem) == 1)
                check(atualizarValor(db, destino, novoSaldoDestino) == 1)
                true
            }
        }
    }
}

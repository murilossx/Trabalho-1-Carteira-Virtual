package br.ufpr.carteiravirtual.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.ufpr.carteiravirtual.model.Moeda

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "carteira.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "recurso"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                moeda TEXT NOT NULL UNIQUE,
                valor REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)

        for (moeda in Moeda.TODAS) {
            val values = ContentValues().apply {
                put("moeda", moeda.codigo)
                put("valor", 0.0)
            }
            db.insert(TABLE_NAME, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}

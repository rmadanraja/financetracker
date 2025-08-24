package com.example.personalfinancetracker.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class FinanceDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    companion object {
        const val DB_NAME = "personal_finance.db"
        const val DB_VERSION = 1
        const val TABLE_NAME = "transactions"
        const val COL_ID = "id"
        const val COL_AMOUNT = "amount"
        const val COL_CATEGORY = "category"
        const val COL_DATE = "date"
        const val COL_DESCRIPTION = "description"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE person (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                salary_per_day REAL
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE logistics (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                quantity INTEGER,
                amount REAL
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE attendance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                person_id INTEGER,
                number_of_days INTEGER,
                date INTEGER
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE advance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                person_id INTEGER,
                amount REAL,
                date INTEGER
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                material_id INTEGER,
                quantity INTEGER,
                amount REAL,
                date INTEGER
            )
        """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS person")
        db.execSQL("DROP TABLE IF EXISTS logistics")
        db.execSQL("DROP TABLE IF EXISTS attendance")
        db.execSQL("DROP TABLE IF EXISTS advance")
        db.execSQL("DROP TABLE IF EXISTS expenses")
        onCreate(db)
    }

    fun insertTransaction(amount: Double, category: String, date: Long, description: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_AMOUNT, amount)
            put(COL_CATEGORY, category)
            put(COL_DATE, date)
            put(COL_DESCRIPTION, description)
        }
        db.insert(TABLE_NAME, null, values)
        db.close()
    }

    fun deleteTransaction(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
    }


    // Person CRUD
    fun insertPerson(name: String, salaryPerDay: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("salary_per_day", salaryPerDay)
        }
        db.insert("person", null, values)
        db.close()
    }

    fun getAllPersons(): List<Person> {
        val db = readableDatabase
        val cursor = db.query("person", null, null, null, null, null, null)
        val persons = mutableListOf<Person>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val salary = cursor.getDouble(cursor.getColumnIndexOrThrow("salary_per_day"))
            persons.add(Person(id, name, salary))
        }
        cursor.close()
        db.close()
        return persons
    }

    // Logistics CRUD
    fun insertLogistics(name: String, quantity: Int, amount: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("quantity", quantity)
            put("amount", amount)
        }
        db.insert("logistics", null, values)
        db.close()
    }

    fun getAllLogistics(): List<Logistics> {
        val db = readableDatabase
        val cursor = db.query("logistics", null, null, null, null, null, null)
        val logistics = mutableListOf<Logistics>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            logistics.add(Logistics(id, name, quantity, amount))
        }
        cursor.close()
        db.close()
        return logistics
    }

    // Attendance CRUD
    fun insertAttendance(personId: Int, numberOfDays: Int, date: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("person_id", personId)
            put("number_of_days", numberOfDays)
            put("date", date)
        }
        db.insert("attendance", null, values)
        db.close()
    }

    fun getAllAttendance(): List<Attendance> {
        val db = readableDatabase
        val cursor = db.query("attendance", null, null, null, null, null, null)
        val attendanceList = mutableListOf<Attendance>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val personId = cursor.getInt(cursor.getColumnIndexOrThrow("person_id"))
            val numberOfDays = cursor.getInt(cursor.getColumnIndexOrThrow("number_of_days"))
            val date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
            attendanceList.add(Attendance(id, personId, numberOfDays, date))
        }
        cursor.close()
        db.close()
        return attendanceList
    }

    fun updateAttendance(personId: Int, numberOfDays: Int, date: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("number_of_days", numberOfDays)
            put("date", date)
        }
        db.update("attendance", values, "person_id=?", arrayOf(personId.toString()))
        db.close()
    }

    fun incrementAttendance(personId: Int, numberOfDays: Int, date: Long) {
        val db = writableDatabase
        val cursor = db.query("attendance", arrayOf("number_of_days", "date"), "person_id=?", arrayOf(personId.toString()), null, null, null)
        var currentDays = 0
        var currentDate = 0L
        if (cursor.moveToFirst()) {
            currentDays = cursor.getInt(cursor.getColumnIndexOrThrow("number_of_days"))
            currentDate = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
        }
        cursor.close()
        val newDays = currentDays + numberOfDays
        val values = ContentValues().apply {
            put("number_of_days", newDays)
            put("date", date)
        }
        db.update("attendance", values, "person_id=?", arrayOf(personId.toString()))
        db.close()
    }

    // Advance CRUD
    fun insertAdvance(personId: Int, amount: Double, date: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("person_id", personId)
            put("amount", amount)
            put("date", date)
        }
        db.insert("advance", null, values)
        db.close()
    }

    fun getAllAdvances(): List<Advance> {
        val db = readableDatabase
        val cursor = db.query("advance", null, null, null, null, null, null)
        val advances = mutableListOf<Advance>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val personId = cursor.getInt(cursor.getColumnIndexOrThrow("person_id"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            val date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
            advances.add(Advance(id, personId, amount, date))
        }
        cursor.close()
        db.close()
        return advances
    }

    // Expenses CRUD
    fun insertExpense(materialId: Int, quantity: Int, amount: Double, date: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("material_id", materialId)
            put("quantity", quantity)
            put("amount", amount)
            put("date", date)
        }
        db.insert("expenses", null, values)
        db.close()
    }

    fun getAllExpenses(): List<Expense> {
        val db = readableDatabase
        val cursor = db.query("expenses", null, null, null, null, null, null)
        val expenses = mutableListOf<Expense>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val materialId = cursor.getInt(cursor.getColumnIndexOrThrow("material_id"))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            val date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
            expenses.add(Expense(id, materialId, quantity, amount, date))
        }
        cursor.close()
        db.close()
        return expenses
    }

    // Data classes
    data class Person(val id: Int, val name: String, val salaryPerDay: Double)
    data class Logistics(val id: Int, val name: String, val quantity: Int, val amount: Double)
    data class Attendance(
        val id: Int,
        val personId: Int,
        val numberOfDays: Int,
        val date: Long
    )

    data class Advance(val id: Int, val personId: Int, val amount: Double, val date: Long)

    data class Expense(val id: Int, val materialId: Int, val quantity: Int, val amount: Double, val date: Long)

}
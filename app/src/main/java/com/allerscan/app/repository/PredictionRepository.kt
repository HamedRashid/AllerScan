package com.allerscan.app.repository

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.allerscan.app.database.DatabaseHelper
import com.allerscan.app.models.Allergen
import com.allerscan.app.models.FoodItem
import com.allerscan.app.models.ScanResult

class PredictionRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun saveFoodImage(userId: Int, imagePath: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("user_id", userId)
            put("image_path", imagePath)
        }
        return db.insert(DatabaseHelper.TABLE_FOOD_IMAGE, null, values)
    }

    fun savePrediction(foodImageId: Int, foodItemId: Int, allergenId: Int, confidence: Float): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("food_image_id", foodImageId)
            put("food_item_id", foodItemId)
            put("allergen_id", allergenId)
            put("confidence", confidence)
        }
        return db.insert(DatabaseHelper.TABLE_PREDICTION, null, values)
    }


    fun getAllergensForFood(foodItemId: Int): List<Allergen> {
        val db = dbHelper.readableDatabase
        val allergens = mutableListOf<Allergen>()

        val query = """
            SELECT DISTINCT a.* 
            FROM ${DatabaseHelper.TABLE_ALLERGEN} a
            INNER JOIN FoodAllergen fa ON a.id = fa.allergen_id
            WHERE fa.food_item_id = ?
        """

        val cursor = db.rawQuery(query, arrayOf(foodItemId.toString()))
        while (cursor.moveToNext()) {
            allergens.add(
                Allergen(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    null
                )
            )
        }
        cursor.close()

        Log.d("PredictionRepository", "Found ${allergens.size} allergens for food ID: $foodItemId")
        return allergens
    }

    fun getFoodItemByName(name: String): FoodItem? {
        val db = dbHelper.readableDatabase

        val cleanName = name.replace("_", " ")

        var cursor = db.query(
            DatabaseHelper.TABLE_FOOD_ITEM,
            arrayOf("id", "name", "description", "category"),
            "LOWER(name) = LOWER(?)",
            arrayOf(cleanName),
            null, null, null, "1"
        )

        if (!cursor.moveToFirst()) {
            cursor.close()
            cursor = db.query(
                DatabaseHelper.TABLE_FOOD_ITEM,
                arrayOf("id", "name", "description", "category"),
                "LOWER(name) LIKE LOWER(?)",
                arrayOf("%$cleanName%"),
                null, null, null, "1"
            )
        }

        var foodItem: FoodItem? = null
        if (cursor.moveToFirst()) {
            foodItem = FoodItem(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
        }
        cursor.close()
        return foodItem
    }


    fun getUserScanHistory(userId: Int): List<ScanResult> {
        val db = dbHelper.readableDatabase
        val results = mutableListOf<ScanResult>()

        val query = """
            SELECT DISTINCT fi.image_path, f.name, p.confidence, fi.id
            FROM ${DatabaseHelper.TABLE_FOOD_IMAGE} fi
            INNER JOIN ${DatabaseHelper.TABLE_PREDICTION} p ON fi.id = p.food_image_id
            INNER JOIN ${DatabaseHelper.TABLE_FOOD_ITEM} f ON p.food_item_id = f.id
            WHERE fi.user_id = ?
            GROUP BY fi.id
            ORDER BY fi.id DESC
            LIMIT 50
        """

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        while (cursor.moveToNext()) {
            try {
                val foodImageId = cursor.getInt(3)
                val allergens = getAllergensForImage(foodImageId)

                results.add(
                    ScanResult(
                        cursor.getString(1),
                        cursor.getFloat(2),
                        allergens,
                        cursor.getString(0)
                    )
                )
            } catch (e: Exception) {
                Log.e("PredictionRepository", "Error loading history item", e)
            }
        }
        cursor.close()
        return results
    }

    private fun getAllergensForImage(foodImageId: Int): List<Allergen> {
        val db = dbHelper.readableDatabase
        val allergens = mutableListOf<Allergen>()

        val query = """
            SELECT DISTINCT a.*
            FROM ${DatabaseHelper.TABLE_ALLERGEN} a
            INNER JOIN ${DatabaseHelper.TABLE_PREDICTION} p 
            ON a.id = p.allergen_id
            WHERE p.food_image_id = ?
        """

        val cursor = db.rawQuery(query, arrayOf(foodImageId.toString()))
        while (cursor.moveToNext()) {
            allergens.add(
                Allergen(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    null
                )
            )
        }
        cursor.close()
        return allergens
    }
}

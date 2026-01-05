package com.allerscan.app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "AllerScan.db"
        private const val DATABASE_VERSION = 2
        const val TABLE_USER = "User"
        const val TABLE_FOOD_IMAGE = "FoodImage"
        const val TABLE_PREDICTION = "Prediction"
        const val TABLE_FOOD_ITEM = "FoodItem"
        const val TABLE_ALLERGEN = "Allergen"
        private const val TAG = "DatabaseHelper"
    }

    override fun onCreate(db: SQLiteDatabase) {
        Log.d(TAG, "Creating database tables...")

        db.execSQL("""
            CREATE TABLE $TABLE_USER (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_FOOD_IMAGE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                image_path TEXT NOT NULL,
                captured_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(user_id) REFERENCES $TABLE_USER(id)
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_FOOD_ITEM (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                description TEXT,
                category TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ALLERGEN (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                severity TEXT,
                description TEXT,
                icon TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_PREDICTION (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                food_image_id INTEGER NOT NULL,
                food_item_id INTEGER NOT NULL,
                allergen_id INTEGER NOT NULL,
                confidence REAL,
                predicted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(food_image_id) REFERENCES $TABLE_FOOD_IMAGE(id),
                FOREIGN KEY(food_item_id) REFERENCES $TABLE_FOOD_ITEM(id),
                FOREIGN KEY(allergen_id) REFERENCES $TABLE_ALLERGEN(id)
            )
        """)


        db.execSQL("""
            CREATE TABLE FoodAllergen (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                food_item_id INTEGER NOT NULL,
                allergen_id INTEGER NOT NULL,
                FOREIGN KEY(food_item_id) REFERENCES $TABLE_FOOD_ITEM(id),
                FOREIGN KEY(allergen_id) REFERENCES $TABLE_ALLERGEN(id),
                UNIQUE(food_item_id, allergen_id)
            )
        """)

        Log.d(TAG, "Tables created successfully")

        insertDefaultAllergens(db)
        insertDefaultFoodItems(db)
        insertFoodAllergenMappings(db)

        Log.d(TAG, "Database initialization complete")
    }

    private fun insertDefaultAllergens(db: SQLiteDatabase) {
        val allergens = arrayOf(
            Triple("Milk", "High", "Dairy products"),
            Triple("Eggs", "High", "Egg proteins"),
            Triple("Peanuts", "Critical", "Ground nuts"),
            Triple("Tree Nuts", "Critical", "Almonds, walnuts"),
            Triple("Soy", "Medium", "Soybean products"),
            Triple("Wheat", "High", "Gluten grains"),
            Triple("Fish", "High", "All fish species"),
            Triple("Shellfish", "Critical", "Crustaceans"),
            Triple("Sesame", "Medium", "Sesame seeds")
        )

        allergens.forEach { (name, severity, description) ->
            val values = ContentValues().apply {
                put("name", name)
                put("severity", severity)
                put("description", description)
            }
            db.insert(TABLE_ALLERGEN, null, values)
        }

        Log.d(TAG, "Inserted ${allergens.size} allergens")
    }

    private fun insertDefaultFoodItems(db: SQLiteDatabase) {
        val foods = arrayOf(
            Triple("Pizza", "Italian flatbread with toppings", "Main Course"),
            Triple("Pasta", "Italian noodles", "Main Course"),
            Triple("Bread", "Baked grain product", "Bakery"),
            Triple("Bread Loaf", "Sliced bread", "Bakery"),
            Triple("Roti", "Indian flatbread", "Bakery"),
            Triple("Cooked Meat", "Prepared meat dish", "Main Course"),
            Triple("Raw Meat", "Uncooked meat", "Ingredient"),
            Triple("Egg", "Chicken egg", "Ingredient"),
            Triple("Whole Egg Boiled", "Boiled egg", "Side Dish"),
            Triple("Cheese", "Dairy product", "Ingredient"),
            Triple("Milk", "Dairy beverage", "Beverage"),
            Triple("Milk Based Beverage", "Dairy drink", "Beverage"),
            Triple("Non Milk Based Beverage", "Non-dairy drink", "Beverage"),
            Triple("Icecream", "Frozen dessert", "Dessert"),
            Triple("Chocolate", "Sweet confection", "Dessert"),
            Triple("Avocado", "Green fruit", "Fruit"),
            Triple("Strawberry", "Red berry", "Fruit"),
            Triple("Blueberry", "Blue berry", "Fruit"),
            Triple("Blackberry", "Dark berry", "Fruit"),
            Triple("Pineapple", "Tropical fruit", "Fruit"),
            Triple("Tomato", "Red vegetable", "Vegetable"),
            Triple("Spinach", "Leafy green", "Vegetable"),
            Triple("Eggplant", "Purple vegetable", "Vegetable"),
            Triple("Capsicum", "Bell pepper", "Vegetable"),
            Triple("Mushroom", "Edible fungi", "Vegetable"),
            Triple("Almond", "Tree nut", "Nut"),
            Triple("Pistachio", "Green nut", "Nut"),
            Triple("Dates", "Sweet fruit", "Fruit"),
            Triple("Alcohol", "Alcoholic beverage", "Beverage"),
            Triple("Alcohol Glass", "Drink in glass", "Beverage")
        )

        foods.forEach { (name, description, category) ->
            val values = ContentValues().apply {
                put("name", name)
                put("description", description)
                put("category", category)
            }
            db.insert(TABLE_FOOD_ITEM, null, values)
        }

        Log.d(TAG, "Inserted ${foods.size} food items")
    }

    private fun insertFoodAllergenMappings(db: SQLiteDatabase) {

        val mappings = mapOf(
            "Pizza" to listOf("Milk", "Wheat", "Eggs"),
            "Pasta" to listOf("Wheat", "Eggs"),
            "Bread" to listOf("Wheat", "Milk"),
            "Bread Loaf" to listOf("Wheat", "Milk"),
            "Roti" to listOf("Wheat"),
            "Cooked Meat" to emptyList(),
            "Raw Meat" to emptyList(),
            "Egg" to listOf("Eggs"),
            "Whole Egg Boiled" to listOf("Eggs"),
            "Cheese" to listOf("Milk"),
            "Milk" to listOf("Milk"),
            "Milk Based Beverage" to listOf("Milk"),
            "Non Milk Based Beverage" to emptyList(),
            "Icecream" to listOf("Milk", "Eggs"),
            "Chocolate" to listOf("Milk", "Soy"),
            "Avocado" to emptyList(),
            "Strawberry" to emptyList(),
            "Blueberry" to emptyList(),
            "Blackberry" to emptyList(),
            "Pineapple" to emptyList(),
            "Tomato" to emptyList(),
            "Spinach" to emptyList(),
            "Eggplant" to emptyList(),
            "Capsicum" to emptyList(),
            "Mushroom" to emptyList(),
            "Almond" to listOf("Tree Nuts"),
            "Pistachio" to listOf("Tree Nuts"),
            "Dates" to emptyList(),
            "Alcohol" to emptyList(),
            "Alcohol Glass" to emptyList()
        )

        var mappingCount = 0
        mappings.forEach { (foodName, allergenNames) ->
            val foodCursor = db.query(
                TABLE_FOOD_ITEM,
                arrayOf("id"),
                "name = ?",
                arrayOf(foodName),
                null, null, null
            )

            if (foodCursor.moveToFirst()) {
                val foodId = foodCursor.getInt(0)
                allergenNames.forEach { allergenName ->
                    val allergenCursor = db.query(
                        TABLE_ALLERGEN,
                        arrayOf("id"),
                        "name = ?",
                        arrayOf(allergenName),
                        null, null, null
                    )

                    if (allergenCursor.moveToFirst()) {
                        val allergenId = allergenCursor.getInt(0)
                        val values = ContentValues().apply {
                            put("food_item_id", foodId)
                            put("allergen_id", allergenId)
                        }
                        db.insert("FoodAllergen", null, values)
                        mappingCount++
                    }
                    allergenCursor.close()
                }
            }
            foodCursor.close()
        }

        Log.d(TAG, "Inserted $mappingCount food-allergen mappings")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d(TAG, "Upgrading database from version $oldVersion to $newVersion")

        db.execSQL("DROP TABLE IF EXISTS FoodAllergen")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PREDICTION")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOOD_IMAGE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ALLERGEN")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOOD_ITEM")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")

        onCreate(db)
    }
}
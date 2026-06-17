package com.project.coffeediseasedetectapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "CoffeeDisease.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_DETECTION_HISTORY = "detection_history"
        
        // Column names
        private const val COLUMN_ID = "id"
        private const val COLUMN_DISEASE = "disease"
        private const val COLUMN_CONFIDENCE = "confidence"
        private const val COLUMN_RECOMMENDATION = "recommendation"
        private const val COLUMN_IMAGE_PATH = "image_path"
        private const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_DETECTION_HISTORY (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DISEASE TEXT NOT NULL,
                $COLUMN_CONFIDENCE REAL NOT NULL,
                $COLUMN_RECOMMENDATION TEXT NOT NULL,
                $COLUMN_IMAGE_PATH TEXT NOT NULL,
                $COLUMN_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DETECTION_HISTORY")
        onCreate(db)
    }

    fun addDetection(detection: DetectionHistory): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DISEASE, detection.disease)
            put(COLUMN_CONFIDENCE, detection.confidence)
            put(COLUMN_RECOMMENDATION, detection.recommendation)
            put(COLUMN_IMAGE_PATH, detection.imagePath)
            put(COLUMN_TIMESTAMP, System.currentTimeMillis())
        }
        
        return db.insert(TABLE_DETECTION_HISTORY, null, values)
    }

    fun getAllDetections(): List<DetectionHistory> {
        val detections = mutableListOf<DetectionHistory>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_DETECTION_HISTORY,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                val detection = DetectionHistory(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    disease = getString(getColumnIndexOrThrow(COLUMN_DISEASE)),
                    confidence = getFloat(getColumnIndexOrThrow(COLUMN_CONFIDENCE)),
                    recommendation = getString(getColumnIndexOrThrow(COLUMN_RECOMMENDATION)),
                    imagePath = getString(getColumnIndexOrThrow(COLUMN_IMAGE_PATH)),
                    timestamp = getLong(getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                )
                detections.add(detection)
            }
        }
        cursor.close()
        
        return detections
    }

    fun getDetection(id: Int): DetectionHistory? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_DETECTION_HISTORY,
            null,
            "$COLUMN_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            val detection = DetectionHistory(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                disease = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISEASE)),
                confidence = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_CONFIDENCE)),
                recommendation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECOMMENDATION)),
                imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)),
                timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
            )
            cursor.close()
            detection
        } else {
            cursor.close()
            null
        }
    }

    fun deleteDetection(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(
            TABLE_DETECTION_HISTORY,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun clearHistory() {
        val db = this.writableDatabase
        db.delete(TABLE_DETECTION_HISTORY, null, null)
    }
}

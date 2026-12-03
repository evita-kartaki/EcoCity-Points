package com.example.ecocitypointsclean.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.ecocitypointsclean.data.database.DatabaseHelper
import com.example.ecocitypointsclean.data.model.SustainablePoint

class PointRepository(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    fun getAllPoints(): List<SustainablePoint> {
        val points = mutableListOf<SustainablePoint>()
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_POINTS,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COL_ID} DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                points.add(cursorToPoint(it))
            }
        }

        return points
    }

    fun insertPoint(point: SustainablePoint): Long {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_TITLE, point.title)
            put(DatabaseHelper.COL_CATEGORY, point.category)
            put(DatabaseHelper.COL_RATING, point.rating)
            put(DatabaseHelper.COL_STATUS, point.status)
            put(DatabaseHelper.COL_LAT, point.latitude)
            put(DatabaseHelper.COL_LON, point.longitude)
            put(DatabaseHelper.COL_PHOTO, point.photoUri)
            put(DatabaseHelper.COL_COMMENTS, point.comments)
        }

        return db.insert(DatabaseHelper.TABLE_POINTS, null, values)
    }

    fun deletePoint(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            DatabaseHelper.TABLE_POINTS,
            "${DatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun searchPoints(query: String): List<SustainablePoint> {
        val points = mutableListOf<SustainablePoint>()
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_POINTS,
            null,
            "${DatabaseHelper.COL_TITLE} LIKE ? OR ${DatabaseHelper.COL_CATEGORY} LIKE ? OR ${DatabaseHelper.COL_STATUS} LIKE ?",
            arrayOf("%$query%", "%$query%", "%$query%"),
            null,
            null,
            "${DatabaseHelper.COL_ID} DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                points.add(cursorToPoint(it))
            }
        }

        return points
    }
    fun getPointById(id: Int): SustainablePoint? {
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_POINTS,
            null,
            "${DatabaseHelper.COL_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        cursor.use {
            return if (it.moveToFirst()) {
                cursorToPoint(it)
            } else {
                null
            }
        }
    }

    fun updatePoint(point: SustainablePoint): Int {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_TITLE, point.title)
            put(DatabaseHelper.COL_CATEGORY, point.category)
            put(DatabaseHelper.COL_RATING, point.rating)
            put(DatabaseHelper.COL_STATUS, point.status)
            put(DatabaseHelper.COL_LAT, point.latitude)
            put(DatabaseHelper.COL_LON, point.longitude)
            put(DatabaseHelper.COL_PHOTO, point.photoUri)
            put(DatabaseHelper.COL_COMMENTS, point.comments)
        }

        return db.update(
            DatabaseHelper.TABLE_POINTS,
            values,
            "${DatabaseHelper.COL_ID} = ?",
            arrayOf(point.id.toString())
        )
    }
    private fun cursorToPoint(cursor: android.database.Cursor): SustainablePoint {
        return SustainablePoint(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY)),
            rating = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RATING)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STATUS)),
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LAT)),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LON)),
            photoUri = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO)),
            comments = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COMMENTS))
        )
    }
}
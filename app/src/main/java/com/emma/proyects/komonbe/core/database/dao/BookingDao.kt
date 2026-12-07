package com.emma.proyects.komonbe.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.emma.proyects.komonbe.core.database.entity.CachedBookingEntity

@Dao
interface BookingDao {
    @Query("SELECT * FROM cached_bookings ORDER BY bookingId DESC")
    suspend fun getAll(): List<CachedBookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedBookingEntity>)

    @Query("UPDATE cached_bookings SET status = :status WHERE bookingId = :bookingId")
    suspend fun updateStatus(bookingId: Int, status: String)

    @Query("DELETE FROM cached_bookings")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<CachedBookingEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            upsertAll(items)
        }
    }
}

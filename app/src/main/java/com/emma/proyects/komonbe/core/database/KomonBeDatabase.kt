package com.emma.proyects.komonbe.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.emma.proyects.komonbe.core.database.dao.BookingDao
import com.emma.proyects.komonbe.core.database.dao.RouteDao
import com.emma.proyects.komonbe.core.database.entity.CachedBookingEntity
import com.emma.proyects.komonbe.core.database.entity.CachedRouteEntity

/**
 * SQLite database persisted via Jetpack Room for offline trip and booking cache support.
 */
@Database(
    entities = [CachedBookingEntity::class, CachedRouteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class KomonBeDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun routeDao(): RouteDao
}

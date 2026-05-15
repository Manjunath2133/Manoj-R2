package com.reshme.nammapride.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "batches")
data class Batch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val breed: String,
    val startDate: Long // Timestamp in ms
)

@Entity(
    tableName = "climate_logs",
    foreignKeys = [
        ForeignKey(
            entity = Batch::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("batchId"),
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("batchId")]
)
data class ClimateLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val timestamp: Long,
    val temperature: Float,
    val humidity: Float,
    val instarStage: String
)

@Dao
interface SericultureDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: Batch): Long

    @Query("SELECT * FROM batches ORDER BY startDate DESC")
    fun getAllBatches(): Flow<List<Batch>>

    @Query("SELECT * FROM batches ORDER BY startDate DESC LIMIT 1")
    fun getActiveBatch(): Flow<Batch?>

    @Insert
    suspend fun insertClimateLog(log: ClimateLog)

    @Query("SELECT * FROM climate_logs WHERE batchId = :batchId ORDER BY timestamp DESC")
    fun getLogsForBatch(batchId: Long): Flow<List<ClimateLog>>
}

@Database(entities = [Batch::class, ClimateLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sericultureDao(): SericultureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "reshme_namma_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

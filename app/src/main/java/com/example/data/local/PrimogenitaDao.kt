package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrimogenitaDao {
    // Businesses
    @Query("SELECT * FROM businesses ORDER BY featured DESC, onDuty DESC, rating DESC")
    fun observeBusinesses(): Flow<List<BusinessEntity>>

    @Query("SELECT COUNT(*) FROM businesses")
    suspend fun countBusinesses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinesses(items: List<BusinessEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusiness(item: BusinessEntity)

    @Query("UPDATE businesses SET favorite = :favorite WHERE id = :id")
    suspend fun setBusinessFavorite(id: String, favorite: Boolean)

    @Query("UPDATE businesses SET photoUrl = :photoUrl WHERE id = :id")
    suspend fun updateBusinessPhoto(id: String, photoUrl: String)

    @Query("DELETE FROM businesses WHERE id = :id")
    suspend fun deleteBusinessById(id: String)

    // News
    @Query("SELECT * FROM news_items ORDER BY urgent DESC, sortOrder ASC")
    fun observeNews(): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(items: List<NewsEntity>)

    @Query("DELETE FROM news_items WHERE id LIKE 'rss_%'")
    suspend fun clearRssNews()

    @Query("UPDATE news_items SET liked = :liked, likesCount = :count WHERE id = :id")
    suspend fun updateNewsLikeLocal(id: String, liked: Boolean, count: Int)

    @Query("UPDATE news_items SET commentsCount = :count WHERE id = :id")
    suspend fun updateNewsCommentCount(id: String, count: Int)

    @Query("UPDATE news_items SET imageUrl = :imageUrl WHERE id = :id")
    suspend fun updateNewsImage(id: String, imageUrl: String)

    // Jobs
    @Query("SELECT * FROM job_postings ORDER BY featured DESC, sortOrder ASC")
    fun observeJobs(): Flow<List<JobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(items: List<JobEntity>)

    @Query("UPDATE job_postings SET applied = :applied WHERE id = :id")
    suspend fun setJobApplied(id: String, applied: Boolean)

    @Query("DELETE FROM job_postings WHERE isWebListing = 1")
    suspend fun clearWebJobs()

    // Community
    @Query("SELECT * FROM community_posts ORDER BY createdAtMillis DESC")
    fun observeCommunityPosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPosts(items: List<CommunityPostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommunityPost(item: CommunityPostEntity)

    @Query("UPDATE community_posts SET liked = :liked, likesCount = :count WHERE id = :id")
    suspend fun updatePostLike(id: String, liked: Boolean, count: Int)

    @Query("UPDATE community_posts SET interested = :interested WHERE id = :id")
    suspend fun updateEventInterest(id: String, interested: Boolean)

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deleteCommunityPostById(id: String)

    @Query("DELETE FROM community_posts WHERE authorId LIKE 'seed_user_%'")
    suspend fun deleteLegacySeedCommunityPosts()

    @Query("DELETE FROM community_posts")
    suspend fun clearCommunityPosts()

    // Emergencies & on-duty pharmacies
    @Query("SELECT * FROM emergency_contacts ORDER BY type ASC, name ASC")
    fun observeEmergencies(): Flow<List<EmergencyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmergencies(items: List<EmergencyEntity>)

    // Transit routes
    @Query("SELECT * FROM transit_routes ORDER BY code ASC")
    fun observeTransitRoutes(): Flow<List<TransitRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransitRoutes(items: List<TransitRouteEntity>)

    // Classifieds & Technicians
    @Query("SELECT * FROM classified_ads ORDER BY createdAtMillis DESC")
    fun observeClassifieds(): Flow<List<ClassifiedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassifieds(items: List<ClassifiedEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClassified(item: ClassifiedEntity)

    // Weather cache
    @Query("SELECT * FROM weather_cache WHERE id = 1")
    fun observeWeather(): Flow<WeatherCacheEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWeather(weather: WeatherCacheEntity)

    // Beach & Mochima guide
    @Query("SELECT * FROM beach_guide ORDER BY zone DESC, name ASC")
    fun observeBeaches(): Flow<List<BeachGuideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeaches(items: List<BeachGuideEntity>)

    @Query("UPDATE beach_guide SET photoUrl = :photoUrl WHERE id = :id")
    suspend fun updateBeachPhoto(id: String, photoUrl: String)

    // Sector utility schedules (water, power, gas)
    @Query("SELECT * FROM sector_schedules ORDER BY sectorName ASC")
    fun observeSectorSchedules(): Flow<List<SectorScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSectorSchedules(items: List<SectorScheduleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSectorSchedule(item: SectorScheduleEntity)

    // Profile & preferences
    @Query("SELECT * FROM user_profile_local WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfileEntity)
}

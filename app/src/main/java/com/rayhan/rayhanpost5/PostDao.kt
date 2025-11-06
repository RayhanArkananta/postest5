package com.rayhan.rayhanpost5

import androidx.room.*

@Dao
interface PostDao {

    @Query("SELECT * FROM post_table ORDER BY id DESC")
    suspend fun fetchAllPosts(): List<PostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addPost(post: PostEntity)

    @Update
    suspend fun modifyPost(post: PostEntity)

    @Delete
    suspend fun removePost(post: PostEntity)

    @Query("DELETE FROM post_table")
    suspend fun wipeAllPosts()
}

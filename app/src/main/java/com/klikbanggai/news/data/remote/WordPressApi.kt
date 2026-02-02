package com.klikbanggai.news.data.remote

import com.klikbanggai.news.data.remote.dto.CategoryDto
import com.klikbanggai.news.data.remote.dto.PostDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WordPressApi {

    @GET("wp-json/wp/v2/posts")
    suspend fun getPosts(
        @Query("_embed") embed: Boolean = true,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 10,
        @Query("categories") categoryId: Int? = null,
        @Query("search") search: String? = null,
        @Query("orderby") orderBy: String = "date",
        @Query("order") order: String = "desc"
    ): List<PostDto>

    @GET("wp-json/wp/v2/posts/{id}")
    suspend fun getPost(
        @Path("id") id: Int,
        @Query("_embed") embed: Boolean = true
    ): PostDto

    @GET("wp-json/wp/v2/categories")
    suspend fun getCategories(
        @Query("per_page") perPage: Int = 100,
        @Query("orderby") orderBy: String = "count",
        @Query("order") order: String = "desc"
    ): List<CategoryDto>

    @GET("wp-json/wp/v2/posts")
    suspend fun searchPosts(
        @Query("search") query: String,
        @Query("_embed") embed: Boolean = true,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 10
    ): List<PostDto>

    companion object {
        const val BASE_URL = "https://klikbanggai.com/"
    }
}

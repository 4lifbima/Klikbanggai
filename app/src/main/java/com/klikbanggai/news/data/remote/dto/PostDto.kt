package com.klikbanggai.news.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PostDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("date")
    val date: String,

    @SerializedName("date_gmt")
    val dateGmt: String,

    @SerializedName("modified")
    val modified: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("link")
    val link: String,

    @SerializedName("title")
    val title: RenderedContent,

    @SerializedName("content")
    val content: RenderedContent,

    @SerializedName("excerpt")
    val excerpt: RenderedContent,

    @SerializedName("author")
    val authorId: Int,

    @SerializedName("featured_media")
    val featuredMediaId: Int,

    @SerializedName("categories")
    val categories: List<Int>,

    @SerializedName("tags")
    val tags: List<Int>,

    @SerializedName("_embedded")
    val embedded: EmbeddedData? = null
)

data class RenderedContent(
    @SerializedName("rendered")
    val rendered: String,

    @SerializedName("protected")
    val protected: Boolean = false
)

data class EmbeddedData(
    @SerializedName("author")
    val author: List<AuthorDto>? = null,

    @SerializedName("wp:featuredmedia")
    val featuredMedia: List<FeaturedMediaDto>? = null,

    @SerializedName("wp:term")
    val terms: List<List<TermDto>>? = null
)

data class AuthorDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("avatar_urls")
    val avatarUrls: Map<String, String>? = null
)

data class FeaturedMediaDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("source_url")
    val sourceUrl: String,

    @SerializedName("alt_text")
    val altText: String? = null,

    @SerializedName("media_details")
    val mediaDetails: MediaDetailsDto? = null,

    @SerializedName("caption")
    val caption: RenderedContent? = null
)

data class MediaDetailsDto(
    @SerializedName("width")
    val width: Int,

    @SerializedName("height")
    val height: Int,

    @SerializedName("sizes")
    val sizes: Map<String, MediaSizeDto>? = null
)

data class MediaSizeDto(
    @SerializedName("source_url")
    val sourceUrl: String,

    @SerializedName("width")
    val width: Int,

    @SerializedName("height")
    val height: Int
)

data class TermDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("taxonomy")
    val taxonomy: String? = null
)

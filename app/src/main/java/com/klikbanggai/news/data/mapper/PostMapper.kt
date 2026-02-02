package com.klikbanggai.news.data.mapper

import android.text.Html
import com.klikbanggai.news.data.local.entity.BookmarkedPost
import com.klikbanggai.news.data.remote.dto.CategoryDto
import com.klikbanggai.news.data.remote.dto.PostDto
import com.klikbanggai.news.domain.model.Category
import com.klikbanggai.news.domain.model.Post
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun PostDto.toPost(bookmarkedIds: Set<Int> = emptySet()): Post {
    val author = embedded?.author?.firstOrNull()
    val featuredMedia = embedded?.featuredMedia?.firstOrNull()
    val categoryTerms = embedded?.terms?.firstOrNull()?.filter { it.taxonomy == "category" } ?: emptyList()

    return Post(
        id = id,
        title = Html.fromHtml(title.rendered, Html.FROM_HTML_MODE_COMPACT).toString().trim(),
        content = content.rendered,
        excerpt = Html.fromHtml(excerpt.rendered, Html.FROM_HTML_MODE_COMPACT).toString().trim(),
        date = formatDate(date),
        link = link,
        slug = slug,
        featuredImageUrl = featuredMedia?.sourceUrl,
        featuredImageThumbnail = featuredMedia?.mediaDetails?.sizes?.get("medium")?.sourceUrl
            ?: featuredMedia?.sourceUrl,
        authorName = author?.name ?: "Unknown",
        authorAvatar = author?.avatarUrls?.get("96") ?: author?.avatarUrls?.get("48"),
        categories = categoryTerms.map { term ->
            Category(
                id = term.id,
                name = term.name,
                slug = term.slug
            )
        },
        isBookmarked = bookmarkedIds.contains(id)
    )
}

fun CategoryDto.toCategory(): Category {
    return Category(
        id = id,
        name = name,
        slug = slug,
        count = count,
        parent = parent
    )
}

fun Post.toBookmarkedPost(): BookmarkedPost {
    val gson = Gson()
    return BookmarkedPost(
        id = id,
        title = title,
        excerpt = excerpt,
        content = content,
        date = date,
        link = link,
        slug = slug,
        featuredImageUrl = featuredImageUrl,
        featuredImageThumbnail = featuredImageThumbnail,
        authorName = authorName,
        authorAvatar = authorAvatar,
        categoriesJson = gson.toJson(categories)
    )
}

fun BookmarkedPost.toPost(): Post {
    val gson = Gson()
    val type = object : TypeToken<List<Category>>() {}.type
    val categories: List<Category> = try {
        gson.fromJson(categoriesJson, type)
    } catch (e: Exception) {
        emptyList()
    }

    return Post(
        id = id,
        title = title,
        excerpt = excerpt,
        content = content,
        date = date,
        link = link,
        slug = slug,
        featuredImageUrl = featuredImageUrl,
        featuredImageThumbnail = featuredImageThumbnail,
        authorName = authorName,
        authorAvatar = authorAvatar,
        categories = categories,
        isBookmarked = true
    )
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = inputFormat.parse(dateString)

        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        outputFormat.timeZone = TimeZone.getDefault()
        date?.let { outputFormat.format(it) } ?: dateString
    } catch (e: Exception) {
        dateString
    }
}

package com.github.rphlfc.tabnews_kotlin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.Serializable as JavaSerializable

/**
 * A post or comment.
 *
 * Everything but [id] can be absent, because TabNews withholds the details of content that is no
 * longer published yet still has to be referenced: a removed comment that has live replies stays in
 * the tree as little more than an id and its [children], and a removed parent or root comes back
 * without author, slug or body. Requiring those fields would fail the whole response over a single
 * such item. Check [isUnavailable] before relying on them.
 */
@Serializable
data class Content(
    val id: String,
    @SerialName("owner_id")
    val ownerId: String = "",
    @SerialName("parent_id")
    val parentId: String?,
    val slug: String = "",
    val title: String? = null,
    val body: String? = null,
    val status: String = "",
    @SerialName("source_url")
    val sourceUrl: String?,
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = "",
    @SerialName("published_at")
    val publishedAt: String?,
    @SerialName("deleted_at")
    val deletedAt: String?,
    val type: String? = null,
    val tabcoins: Int = 0,
    @SerialName("tabcoins_credit")
    val tabcoinsCredit: Int? = null,
    @SerialName("tabcoins_debit")
    val tabcoinsDebit: Int? = null,
    @SerialName("owner_username")
    val ownerUsername: String = "",
    val children: List<Content>? = null,
    @SerialName("children_deep_count")
    val childrenDeepCount: Int? = null
) : JavaSerializable {

    /**
     * True when TabNews withheld this content's details. There is no author, slug or body, so it
     * can't be opened, voted on or replied to, but its [children] are still valid.
     */
    val isUnavailable: Boolean
        get() = ownerUsername.isEmpty()
}

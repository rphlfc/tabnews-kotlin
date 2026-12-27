package com.github.rphlfc.tabnews_kotlin

import com.github.rphlfc.tabnews_kotlin.api.APIClientConfig
import com.github.rphlfc.tabnews_kotlin.model.Content
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {

    private val json = APIClientConfig().json

    private fun published(id: String, parentId: String) = """
        {"id":"$id","owner_id":"o1","parent_id":"$parentId","slug":"slug-$id","title":null,
         "body":"texto","status":"published","source_url":null,"type":"content",
         "created_at":"2022-11-25T01:00:00.000Z","updated_at":"2022-11-25T01:00:00.000Z",
         "published_at":"2022-11-25T01:00:00.000Z","deleted_at":null,"tabcoins":3,
         "owner_username":"alguem","children":[],"children_deep_count":0}
    """

    @Test
    fun `a removed comment does not fail the list and keeps its replies`() {
        val comments = json.decodeFromString<List<Content>>(
            """[
                ${published("a", "post")},
                {"id":"gone","parent_id":"post","type":"content","children_deep_count":2,
                 "children":[${published("b", "gone")}, ${published("c", "gone")}]}
            ]"""
        )

        assertEquals(listOf(false, true), comments.map { it.isUnavailable })
        assertEquals(listOf("b", "c"), comments[1].children?.map { it.id })
        assertFalse(comments[1].children!!.any { it.isUnavailable })
    }

    @Test
    fun `a removed parent parses without author, slug or body`() {
        val parent = json.decodeFromString<Content>(
            """{"id":"gone","parent_id":"post","status":"deleted","type":"content",
                "created_at":"2022-11-25T01:00:00.000Z","updated_at":"2022-11-26T01:00:00.000Z",
                "published_at":"2022-11-25T01:00:00.000Z","deleted_at":"2022-11-26T01:00:00.000Z"}"""
        )

        assertTrue(parent.isUnavailable)
        assertEquals("deleted", parent.status)
    }
}

package com.ruizlenato.karabau.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreatedBookmarkIdTest {
    @Test
    fun readsIdFromTrpcResponse() {
        assertEquals("bookmark-123", createdBookmarkId("""{"result":{"data":{"json":{"id":"bookmark-123"}}}}"""))
    }

    @Test
    fun rejectsMissingEmptyAndMalformedResponses() {
        assertNull(createdBookmarkId(""))
        assertNull(createdBookmarkId("{}"))
        assertNull(createdBookmarkId("""{"result":{"data":{"json":{"id":""}}}}"""))
        assertNull(createdBookmarkId("""{"result":{"data":{"json":{"id":null}}}}"""))
    }
}

package pm.antani.resentin.domain.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SendMessageResponseTest {
    @Test
    fun createdResponseDecodesThePersistedRow() {
        val result = decodeSentMessageResponse(201, ROW)

        assertEquals(7L, result?.id)
        assertEquals("libera", result?.network)
        assertEquals("#linux", result?.channel)
        assertEquals("privmsg", result?.kind)
        assertEquals("vjt", result?.sender)
        assertEquals("ciao", result?.body)
    }

    @Test
    fun okResponseWithARowRemainsSupported() {
        assertEquals(7L, decodeSentMessageResponse(200, ROW)?.id)
    }

    @Test
    fun acceptedWithoutRowDoesNotDecodeAnAckAsAMessage() {
        assertNull(decodeSentMessageResponse(202, """{"ok":true}"""))
        assertNull(decodeSentMessageResponse(201, null))
        assertNull(decodeSentMessageResponse(202, null))
    }

    private companion object {
        val ROW = """
            {
              "id": 7,
              "network": "libera",
              "channel": "#linux",
              "server_time": 1700000000000,
              "kind": "privmsg",
              "sender": "vjt",
              "body": "ciao",
              "meta": {}
            }
        """.trimIndent()
    }
}

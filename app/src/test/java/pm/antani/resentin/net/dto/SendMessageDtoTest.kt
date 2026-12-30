package pm.antani.resentin.net.dto

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test
import pm.antani.resentin.net.AppJson

class SendMessageDtoTest {
    @Test
    fun plainMessageOmitsRelayTargets() {
        val body = encode(SendMessageDto(body = "ciao"))

        assertEquals(setOf("body"), body.keys)
        assertEquals("ciao", body.getValue("body").jsonPrimitive.content)
    }

    @Test
    fun ctcpRelayUsesSnakeCaseTargetWithoutNoticeTarget() {
        val body = encode(SendMessageDto(body = "\u0001VERSION\u0001", ctcpTarget = "mario"))

        assertEquals(setOf("body", "ctcp_target"), body.keys)
        assertEquals("mario", body.getValue("ctcp_target").jsonPrimitive.content)
    }

    @Test
    fun noticeRelayUsesSnakeCaseTargetWithoutCtcpTarget() {
        val body = encode(SendMessageDto(body = "hello", noticeTarget = "#linux"))

        assertEquals(setOf("body", "notice_target"), body.keys)
        assertEquals("#linux", body.getValue("notice_target").jsonPrimitive.content)
    }

    private fun encode(dto: SendMessageDto): JsonObject =
        AppJson.parseToJsonElement(AppJson.encodeToString(SendMessageDto.serializer(), dto)).jsonObject
}

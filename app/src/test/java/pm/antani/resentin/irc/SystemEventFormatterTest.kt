package pm.antani.resentin.irc

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import org.junit.Assert.assertEquals
import org.junit.Test

class SystemEventFormatterTest {

    private val noMeta = JsonObject(emptyMap())

    @Test
    fun `join renders a compact system line`() {
        val result = SystemEventFormatter.format("join", "vjt", null, noMeta)
        assertEquals(FormattedEvent.System.Join("vjt"), result)
    }

    @Test
    fun `join carries the hostmask when the server sent one`() {
        val meta = JsonObject(
            mapOf("sender_user" to JsonPrimitive("~caio"), "sender_host" to JsonPrimitive("sempronio.net")),
        )
        val result = SystemEventFormatter.format("join", "tizio", null, meta)
        assertEquals(FormattedEvent.System.Join("tizio", "~caio@sempronio.net"), result)
    }

    @Test
    fun `join has no hostmask when the server didn't send one`() {
        val result = SystemEventFormatter.format("join", "vjt", null, noMeta)
        assertEquals(null, (result as FormattedEvent.System.Join).userHost)
    }

    @Test
    fun `part without reason`() {
        val result = SystemEventFormatter.format("part", "vjt", null, noMeta)
        assertEquals(FormattedEvent.System.Part("vjt", null), result)
    }

    @Test
    fun `part with reason includes it in parentheses`() {
        val result = SystemEventFormatter.format("part", "vjt", "brb", noMeta)
        assertEquals(FormattedEvent.System.Part("vjt", "brb"), result)
    }

    @Test
    fun `quit with reason`() {
        val result = SystemEventFormatter.format("quit", "Guest1", "Ping timeout", noMeta)
        assertEquals(FormattedEvent.System.Quit("Guest1", "Ping timeout"), result)
    }

    @Test
    fun `kick includes target and reason`() {
        val meta = JsonObject(mapOf("target" to JsonPrimitive("Fox")))
        val result = SystemEventFormatter.format("kick", "saBOTage", "no file sharing", meta)
        assertEquals(FormattedEvent.System.Kick("saBOTage", "Fox", "no file sharing"), result)
    }

    @Test
    fun `mode includes modes and args`() {
        val meta = JsonObject(
            mapOf(
                "modes" to JsonPrimitive("+v"),
                "args" to buildJsonArray { add(JsonPrimitive("DreamsProgrammer")) },
            ),
        )
        val result = SystemEventFormatter.format("mode", "ChanServ", null, meta)
        assertEquals(FormattedEvent.System.Mode("ChanServ", "+v", "DreamsProgrammer"), result)
    }

    @Test
    fun `mode without args`() {
        val meta = JsonObject(mapOf("modes" to JsonPrimitive("+n")))
        val result = SystemEventFormatter.format("mode", "vjt", null, meta)
        assertEquals(FormattedEvent.System.Mode("vjt", "+n", null), result)
    }

    @Test
    fun `nick_change reports the new nick`() {
        val meta = JsonObject(mapOf("new_nick" to JsonPrimitive("Guest29636")))
        val result = SystemEventFormatter.format("nick_change", "DreamsProgrammer", null, meta)
        assertEquals(FormattedEvent.System.NickChange("DreamsProgrammer", "Guest29636"), result)
    }

    @Test
    fun `topic change`() {
        val result = SystemEventFormatter.format("topic", "vjt", "new topic text", noMeta)
        assertEquals(FormattedEvent.System.TopicChanged("vjt"), result)
    }

    @Test
    fun `action strips the CTCP envelope`() {
        val body = "${Char(1)}ACTION si sposta in laboratorio ${Char(1)}"
        val result = SystemEventFormatter.format("action", "Johnny", body, noMeta)
        assertEquals(FormattedEvent.Chat("si sposta in laboratorio", isAction = true, isNotice = false), result)
    }

    @Test
    fun `notice is a chat bubble flagged as notice`() {
        val result = SystemEventFormatter.format("notice", "NickServ", "you are now identified", noMeta)
        assertEquals(FormattedEvent.Chat("you are now identified", isAction = false, isNotice = true), result)
    }

    @Test
    fun `privmsg is a plain chat bubble`() {
        val result = SystemEventFormatter.format("privmsg", "vjt", "ciao", noMeta)
        assertEquals(FormattedEvent.Chat("ciao", isAction = false, isNotice = false), result)
    }

    @Test
    fun `outbound ctcp query uses typed metadata instead of raw delimiters`() {
        val meta = JsonObject(
            mapOf(
                "ctcp_verb" to JsonPrimitive("${Char(1)}VERSION"),
                "ctcp_args" to JsonPrimitive("${Char(1)}"),
                "ctcp_target" to JsonPrimitive("mario"),
            ),
        )

        val result = SystemEventFormatter.format("privmsg", "vjt", "${Char(1)}VERSION${Char(1)}", meta, "#linux")

        assertEquals(FormattedEvent.System.CtcpQuery("vjt", "VERSION", "", "mario"), result)
    }

    @Test
    fun `outbound ctcp query falls back to the source channel for old rows`() {
        val meta = JsonObject(mapOf("ctcp_verb" to JsonPrimitive("PING")))

        val result = SystemEventFormatter.format("privmsg", "vjt", null, meta, "mario")

        assertEquals(FormattedEvent.System.CtcpQuery("vjt", "PING", "", "mario"), result)
    }

    @Test
    fun `inbound ctcp reply uses typed metadata`() {
        val meta = JsonObject(
            mapOf(
                "ctcp_verb" to JsonPrimitive("VERSION"),
                "ctcp_args" to JsonPrimitive("irssi 1.4"),
            ),
        )

        val result = SystemEventFormatter.format("notice", "mario", "${Char(1)}VERSION irssi 1.4${Char(1)}", meta)

        assertEquals(FormattedEvent.System.CtcpReply("mario", "VERSION", "irssi 1.4"), result)
    }

    @Test
    fun `outbound notice keeps its body and exposes the relay target`() {
        val meta = JsonObject(mapOf("notice_target" to JsonPrimitive("#linux")))

        val result = SystemEventFormatter.format("notice", "vjt", "hello", meta, "#altra")

        assertEquals(
            FormattedEvent.Chat("hello", isAction = false, isNotice = true, noticeTarget = "#linux"),
            result,
        )
    }

    @Test
    fun `unknown future kind falls back to a plain chat bubble`() {
        val result = SystemEventFormatter.format("some_future_kind", "vjt", "text", noMeta)
        assertEquals(FormattedEvent.Chat("text", isAction = false, isNotice = false), result)
    }
}

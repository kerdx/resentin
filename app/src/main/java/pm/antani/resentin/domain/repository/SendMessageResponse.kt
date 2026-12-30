package pm.antani.resentin.domain.repository

import pm.antani.resentin.net.AppJson
import pm.antani.resentin.net.dto.ScrollbackMessageDto

internal fun decodeSentMessageResponse(code: Int, body: String?): ScrollbackMessageDto? {
    if (code == 202 || body.isNullOrBlank()) return null
    return AppJson.decodeFromString(ScrollbackMessageDto.serializer(), body)
}

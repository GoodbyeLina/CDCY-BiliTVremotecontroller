package tvrc.app

import java.net.URI
import java.net.URLEncoder
import tvrc.core.bili.UrlConnectionHttpText
import tvrc.core.json.Json
import tvrc.core.json.field
import tvrc.core.json.strOrNull

internal object WebVideo {
    private val streamAddress = Regex("""http://[^\s/]+/[a-f0-9]{32}/(?:stream|metadata)[^\s]*""")
    fun redact(target: String): String =
        streamAddress.replace(target, "电脑解析服务")

    fun site(url: String): String? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        if (uri.scheme != "https" || uri.userInfo != null || uri.port !in listOf(-1, 443)) return null
        val host = uri.host?.lowercase() ?: return null
        fun matches(domain: String) = host == domain || host.endsWith(".$domain")
        return when {
            matches("douyin.com") -> "抖音"
            matches("iqiyi.com") || matches("iq.com") -> "爱奇艺"
            matches("youtube.com") || matches("youtu.be") -> "YouTube"
            else -> null
        }
    }

    fun directMedia(url: String): URI? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        if (uri.scheme !in setOf("http", "https") || uri.host == null || uri.userInfo != null) return null
        val extension = uri.path.substringAfterLast('.', "").lowercase()
        return uri.takeIf { extension in setOf("mp4", "mkv", "webm", "mov", "m3u8", "mpd") }
    }

    fun target(endpoint: String, source: String): String {
        require(site(source) != null)
        val uri = runCatching { URI(endpoint) }.getOrNull()
        require(uri != null && uri.scheme == "http" && uri.host != null && uri.port in 1..65535 &&
            uri.userInfo == null && uri.query == null && uri.fragment == null &&
            uri.path.matches(Regex("/[a-f0-9]{32}/stream"))) {
            "请在设备页填写电脑解析服务输出的地址"
        }
        return uri.toASCIIString() + "?url=" + URLEncoder.encode(source, "UTF-8")
    }

    fun title(endpoint: String, source: String): String {
        val target = target(endpoint, source)
        val address = target.substringBefore('?').removeSuffix("/stream") +
            "/metadata?" + target.substringAfter('?')
        fun readTitle(): String? {
            val body = UrlConnectionHttpText().get(address, emptyMap(), 50_000)
            return Json.parse(body).field("title").strOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        }
        return runCatching { readTitle() }.getOrNull()
            ?: error("未能读取视频标题，请确认电脑解析服务已更新并能访问该视频")
    }
}

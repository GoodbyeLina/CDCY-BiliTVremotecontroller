package tvrc.app

import java.net.URI
import java.util.UUID
import tvrc.core.adb.AdbKeyStore
import tvrc.core.adb.DadbClient
import tvrc.core.config.AppConfig

internal object TvLocalMedia {
    const val scheme = "tv-local"
    private val folders = listOf("/sdcard/Movies/", "/sdcard/Download/", "/sdcard/DCIM/")
    private val removableRoots = Regex("^/(?:storage|mnt/media_rw|mnt/mnt_usb|mnt/usb_storage)/(?!(?:emulated|self|enc_emulated)/)[^/]+/")
    private val vendorRoots = Regex("^/(?:mnt|storage)/(?:usb|udisk)[A-Za-z0-9_-]*/", RegexOption.IGNORE_CASE)
    private val extensions = setOf("mp4", "mkv", "webm", "mov", "avi", "ts", "m4v", "m2ts", "mpg", "mpeg", "rmvb", "flv")

    private fun allowed(path: String): Boolean =
        (folders.any { path.startsWith(it) } || removableRoots.containsMatchIn(path) ||
            vendorRoots.containsMatchIn(path)) &&
            path.split('/').none { it == "." || it == ".." } &&
            path.substringAfterLast('.').lowercase() in extensions

    fun list(cfg: AppConfig, store: Store): List<LibItem> {
        require(cfg.tvHost.isNotBlank()) { "请先保存电视地址" }
        val command = """
            for dir in /storage/* /mnt/media_rw/* /mnt/mnt_usb/* /mnt/usb_storage/* /mnt/usb* /mnt/udisk* /sdcard/Movies /sdcard/Download /sdcard/DCIM; do
                case "${'$'}dir" in
                    /storage/emulated|/storage/self|/storage/enc_emulated|/mnt/usb_storage) continue ;;
                esac
                [ -d "${'$'}dir" ] || continue
                printf 'ROOT:%s\000' "${'$'}dir"
                if [ ! -r "${'$'}dir" ] || [ ! -x "${'$'}dir" ]; then
                    printf 'DENIED:%s\000' "${'$'}dir"
                    continue
                fi
                find "${'$'}dir/." -type f \( -iname '*.mp4' -o -iname '*.mkv' -o -iname '*.webm' -o -iname '*.mov' -o -iname '*.avi' -o -iname '*.ts' -o -iname '*.m4v' -o -iname '*.m2ts' -o -iname '*.mpg' -o -iname '*.mpeg' -o -iname '*.rmvb' -o -iname '*.flv' \) -print0 2>/dev/null ||
                    printf 'SCAN_ERROR:%s\000' "${'$'}dir"
            done | head -c 262144
        """.trimIndent()
        val active = Ctl.service?.activeAdbShell(cfg)
        val result = if (active != null) active(command, 12_000)
        else DadbClient(cfg.tvHost, cfg.tvPort, AdbKeyStore(store.keyDir, "adbkey")).use { client ->
            client.connect()
            client.shell(command, 12_000)
        }
        check(result.ok) { "电视未返回文件列表，请检查 ADB 授权" }
        val records = result.stdout.split('\u0000').dropLast(1)
        val roots = records.filter { it.startsWith("ROOT:") || it.startsWith("DENIED:") || it.startsWith("SCAN_ERROR:") }
        val files = records.filter { it.startsWith('/') }.map { it.replace("/./", "/") }
            .filter(::allowed).distinct().take(300)
        store.trace("电视", "本地视频扫描", if (files.isEmpty()) TraceStatus.WARNING else TraceStatus.SUCCESS,
            "扫描到 ${files.size} 个视频", roots.joinToString("\n").ifBlank { "电视未返回可见的挂载目录" })
        if (files.isEmpty() && roots.any { it.startsWith("DENIED:") || it.startsWith("SCAN_ERROR:") }) {
            error("电视发现了目录，但 ADB 无法完整读取。请导出 App 诊断")
        }
        return files.map { path ->
            val source = URI(scheme, null, cfg.tvHost, cfg.tvPort, path, null, null).toASCIIString()
            val id = UUID.nameUUIDFromBytes(source.toByteArray(Charsets.UTF_8))
            LibItem("tv-local-$id", ItemKind.VIDEO, path.substringAfterLast('/'),
                subtitle = "电视本地 · ${cfg.tvAddress}", sourceUrl = source)
        }
    }

    fun playbackUrl(source: String, cfg: AppConfig): String? {
        val uri = runCatching { URI(source) }.getOrNull() ?: return null
        if (uri.scheme != scheme || uri.host != cfg.tvHost || uri.port != cfg.tvPort || !allowed(uri.path.orEmpty())) return null
        return URI("file", "", uri.path, null).toASCIIString()
    }
}

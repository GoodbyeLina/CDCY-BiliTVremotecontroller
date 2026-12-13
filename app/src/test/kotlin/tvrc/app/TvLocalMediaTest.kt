package tvrc.app

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import tvrc.core.config.AppConfig

class TvLocalMediaTest {
    private val tv = AppConfig(tvHost = "192.168.1.50", tvPort = 5555)

    private fun source(path: String) = URI("tv-local", null, tv.tvHost, tv.tvPort, path, null, null).toASCIIString()

    @Test
    fun usbAndInternalPathsCanBePlayed() {
        for (path in listOf("/storage/AB12-CDEF/我的 影片.MKV", "/mnt/media_rw/AB12-CDEF/movie.mp4",
            "/storage/0123456789ABCDEF/movie.mp4", "/mnt/mnt_usb/sda1/movie.mp4",
            "/mnt/usb1/movie.mp4", "/sdcard/Movies/movie.mp4")) {
            assertEquals(URI("file", "", path, null).toASCIIString(), TvLocalMedia.playbackUrl(source(path), tv))
        }
    }

    @Test
    fun rejectsUnexpectedPathsAndAnotherTv() {
        assertNull(TvLocalMedia.playbackUrl(source("/storage/emulated/0/Private/movie.mp4"), tv))
        assertNull(TvLocalMedia.playbackUrl(source("/storage/AB12-CDEF/../movie.mp4"), tv))
        assertNull(TvLocalMedia.playbackUrl(source("/storage/AB12-CDEF/movie.txt"), tv))
        assertNull(TvLocalMedia.playbackUrl(source("/storage/AB12-CDEF/movie.mp4"), tv.copy(tvHost = "192.168.1.51")))
    }
}

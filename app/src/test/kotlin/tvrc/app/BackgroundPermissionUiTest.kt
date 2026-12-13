package tvrc.app

import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackgroundPermissionUiTest {
    @Test
    fun permissionButtonsOpenSystemConfirmationForThisApplication() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            fun tap(text: String) = descendants(activity.findViewById(android.R.id.content))
                .filterIsInstance<TextView>().first { it.isClickable && it.text.toString() == text }.performClick()
            tap("设备")
            tap("申请电池优化豁免")
            val request = shadowOf(activity).nextStartedActivity
            assertEquals(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, request.action)
            assertEquals("package:" + activity.packageName, request.data.toString())
            tap("后台运行与自启动设置")
            val details = shadowOf(activity).nextStartedActivity
            assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, details.action)
            assertEquals("package:" + activity.packageName, details.data.toString())
        } finally {
            controller.pause().stop().destroy()
        }
    }

    private fun descendants(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (index in 0 until view.childCount) yieldAll(descendants(view.getChildAt(index)))
    }
}

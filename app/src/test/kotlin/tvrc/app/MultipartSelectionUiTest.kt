package tvrc.app

import android.app.AlertDialog
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MultipartSelectionUiTest {
    @Test
    fun namedPartsAppearInBothEpisodePickerAndSchedulePicker() {
        val store = Store(RuntimeEnvironment.getApplication())
        Ctl.store = store
        val group = store.upsert(LibItem("ui-parts", ItemKind.SERIES, "Carlin", episodes = listOf(
            LibItem("", ItemKind.VIDEO, "P1 First", bvid = "BV1dW411e7Wd", cid = 11),
            LibItem("", ItemKind.VIDEO, "P2 Second", bvid = "BV1dW411e7Wd", cid = 22)
        )))
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            fun tap(text: String) = descendants(activity.findViewById(android.R.id.content))
                .filterIsInstance<TextView>().first { it.isClickable && it.text.toString() == text }.performClick()
            tap("选集")
            val episodeDialog = ShadowAlertDialog.getLatestAlertDialog()
            assertTrue(episodeDialog.listView.adapter.getItem(1).toString().contains("P2 Second"))
            episodeDialog.dismiss()
            tap("节目单")
            tap("新建")
            val scheduleDialog = ShadowAlertDialog.getLatestAlertDialog()
            val labels = descendants(scheduleDialog.window!!.decorView).filterIsInstance<CheckBox>().map { it.text.toString() }.toList()
            assertTrue(labels.any { it.contains("P1 First") })
            assertTrue(labels.any { it.contains("P2 Second") })
            scheduleDialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        } finally {
            controller.pause().stop().destroy()
            store.removeItem(group.id)
        }
    }

    private fun descendants(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (index in 0 until view.childCount) yieldAll(descendants(view.getChildAt(index)))
    }
}

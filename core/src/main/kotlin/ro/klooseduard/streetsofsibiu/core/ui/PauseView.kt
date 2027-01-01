package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.utils.Align

class PauseView(ui: UiKit, onResume: () -> Unit, onSettings: () -> Unit, onMainMenu: () -> Unit, onFinishRun: () -> Unit) : Group() {
    private val stats: Label = ui.label("", 28, face = Fonts.Face.JETBRAINS_MONO_NL, outline = 3, outlineColor = Color(1f, 0.85882354f, 0f, 1f), lineSpacing = 4)

    private val background = Image(ui.flat(PANEL_COLOR, corner = 3))
    private val row = Table()
    private val buttons = Table()
    private val resume: TextButton
    private val settings: TextButton
    private val leave: TextButton
    private val finish: TextButton
    private val hint: Label = ui.label("Continue restarts\nthis level", 24).apply { setAlignment(Align.center) }

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        addActor(background)
        fun button(text: String, action: () -> Unit) = ui.godotDefaultButton(text, 32).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
        resume = button("Resume", onResume)
        settings = button("Settings", onSettings)
        leave = button("Main Menu", onMainMenu)
        finish = button("Finish run", onFinishRun)
        layoutButtons(isSaved = false, canFinish = false)
        buildPanelRow(ui, row, buttons, stats)
        addActor(row)
        fitPanel(row, background)
    }

    private fun layoutButtons(isSaved: Boolean, canFinish: Boolean) {
        val gap = if (canFinish) 50f else 80f
        buttons.clearChildren()
        buttons.add(resume).fillX().row()
        buttons.add(settings).fillX().padTop(gap).row()
        if (canFinish) buttons.add(finish).fillX().padTop(gap).row()
        leave.setText(if (isSaved) "Save & Quit" else "Main Menu")
        buttons.add(leave).fillX().padTop(gap).row()
        if (isSaved) buttons.add(hint).padTop(8f).row()
    }

    fun setup(text: String, isSaved: Boolean, canFinish: Boolean) {
        stats.setText(text)
        layoutButtons(isSaved, canFinish)
        fitPanel(row, background)
    }
}

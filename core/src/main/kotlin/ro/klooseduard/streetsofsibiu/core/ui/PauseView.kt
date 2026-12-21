package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener

class PauseView(ui: UiKit, onResume: () -> Unit, onSettings: () -> Unit, onMainMenu: () -> Unit) : Group() {
    private val stats: Label = ui.label("", 28, face = Fonts.Face.JETBRAINS_MONO_NL, outline = 3, outlineColor = Color(1f, 0.85882354f, 0f, 1f), lineSpacing = 4)

    private val background = Image(ui.flat(PANEL_COLOR, corner = 3))
    private val row = Table()

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        addActor(background)
        val buttons = Table()
        fun button(text: String, action: () -> Unit) = ui.godotDefaultButton(text, 32).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
        buttons.add(button("Resume", onResume)).fillX().row()
        buttons.add(button("Settings", onSettings)).fillX().padTop(80f).row()
        buttons.add(button("Main Menu", onMainMenu)).fillX().padTop(80f).row()
        buildPanelRow(ui, row, buttons, stats)
        addActor(row)
        fitPanel(row, background)
    }

    fun setStats(text: String) {
        stats.setText(text)
        fitPanel(row, background)
    }
}

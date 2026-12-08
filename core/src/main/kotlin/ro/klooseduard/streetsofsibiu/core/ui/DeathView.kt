package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener

class DeathView(ui: UiKit, onRetry: () -> Unit, onMainMenu: () -> Unit) : Group() {
    private val stats: Label = ui.label("", 28, face = Fonts.Face.JETBRAINS_MONO_NL, outline = 3, outlineColor = Color(1f, 0.85882354f, 0f, 1f), lineSpacing = 4)
    private val title: Label = ui.label("YOU DIED", 36, glyphColor = Color(0.8027798f, 0.12820488f, 0.22838837f, 1f), outline = 2, outlineColor = Color.BLACK)
    private val panel = Group()

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        panel.setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        panel.addActor(com.badlogic.gdx.scenes.scene2d.ui.Image(ui.flat(Color(0.1f, 0.1f, 0.1f, 0.6f))).apply { godotCentered(-350f, -315f, 350f, 315f) })
        val buttons = Table()
        fun button(text: String, action: () -> Unit) = ui.godotDefaultButton(text, 32).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
        buttons.add(title).center().row()
        buttons.add(button("Retry", onRetry)).fillX().padTop(80f).row()
        buttons.add(button("Main Menu", onMainMenu)).fillX().padTop(80f).row()
        val row = Table().apply { godotCentered(-350f, -315f, 350f, 315f) }
        row.add().width(15f)
        row.add(buttons).center()
        row.add(com.badlogic.gdx.scenes.scene2d.ui.Image(StyleBoxLine(Color(0.5f, 0.5f, 0.5f, 1f), 1f, ui.white, vertical = true))).width(20f).growY().padTop(4f).padBottom(4f)
        row.add(stats).expandX().center()
        row.add().width(20f)
        panel.addActor(row)
        addActor(panel)
        isVisible = false
    }

    var panelAlpha: Float
        get() = panel.color.a
        set(value) {
            panel.color.a = value
        }

    fun setup(text: String, isWin: Boolean) {
        title.setText(if (isWin) "YOU WIN" else "YOU DIED")
        title.color = if (isWin) Color(0f, 1f, 0f, 1f) else Color.WHITE
        stats.setText(text)
        isVisible = true
    }
}

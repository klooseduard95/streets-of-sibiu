package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.utils.Align

class EndlessChoiceView(ui: UiKit, onFinish: () -> Unit, onContinue: () -> Unit) : Group() {
    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        touchable = Touchable.enabled
        addActor(Image(ui.color(Color(0f, 0f, 0f, 0.85f))).apply { setSize(UiKit.VIEW_W, UiKit.VIEW_H) })
        fun button(text: String, action: () -> Unit) = ui.godotDefaultButton(text, 40).apply {
            addListener(object : ChangeListener() {
                override fun changed(event: ChangeEvent?, actor: Actor?) {
                    this@EndlessChoiceView.isVisible = false
                    action()
                }
            })
        }
        val buttons = Table().apply {
            add(button("Finish", onFinish)).size(360f, 110f).padRight(80f)
            add(button("Keep going", onContinue)).size(360f, 110f)
        }
        addActor(Table().apply {
            setSize(UiKit.VIEW_W, UiKit.VIEW_H)
            add(ui.label("YOU WIN", 72, color = Color(0f, 1f, 0f, 1f), outline = 4, outlineColor = Color.BLACK)).row()
            add(ui.label(TEXT, UiKit.HINT_FONT_SIZE).apply { setAlignment(Align.center) }).padTop(40f).row()
            add(buttons).padTop(70f)
        })
        isVisible = false
    }

    private companion object {
        const val TEXT = "King Rotta is defeated. Finish here, or keep going?\n\nEndless mode: enemies get stronger every level\nand a boss waits on every fourth one.\nYour win and your points stay, whatever happens."
    }
}

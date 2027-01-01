package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.utils.Align

class ConfirmView(ui: UiKit, title: String, text: String, confirmText: String, onConfirm: () -> Unit) : Group() {
    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        touchable = Touchable.enabled
        addActor(Image(ui.color(Color(0f, 0f, 0f, 0.97f))).apply { setSize(UiKit.VIEW_W, UiKit.VIEW_H) })
        fun button(label: String, action: () -> Unit) = ui.godotDefaultButton(label, 40).apply {
            addListener(object : ChangeListener() {
                override fun changed(event: ChangeEvent?, actor: Actor?) {
                    this@ConfirmView.isVisible = false
                    action()
                }
            })
        }
        val buttons = Table().apply {
            add(button("Cancel") {}).size(360f, 110f).padRight(80f)
            add(button(confirmText, onConfirm)).size(360f, 110f)
        }
        addActor(Table().apply {
            setSize(UiKit.VIEW_W, UiKit.VIEW_H)
            add(ui.label(title, 56)).row()
            add(ui.label(text, UiKit.HINT_FONT_SIZE).apply { setAlignment(Align.center) }).padTop(40f).row()
            add(buttons).padTop(70f)
        })
        isVisible = false
    }
}

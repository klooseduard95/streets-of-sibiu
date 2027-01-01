package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.utils.Align
import ro.klooseduard.streetsofsibiu.core.platform.Leaderboard
import ro.klooseduard.streetsofsibiu.core.platform.LeaderboardResult

class LeaderboardView(ui: UiKit) : Group() {
    private val title: Label = ui.label("LEADERBOARD", 48)
    private val content: Label = ui.label("", 32, face = Fonts.Face.JETBRAINS_MONO_NL, lineSpacing = 8)

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        touchable = Touchable.enabled
        addActor(Image(ui.color(Color(0f, 0f, 0f, 0.9f))).apply { setSize(UiKit.VIEW_W, UiKit.VIEW_H) })
        addActor(Table().apply {
            setSize(UiKit.VIEW_W, UiKit.VIEW_H)
            add(title).padBottom(40f).row()
            add(content).minHeight(500f).row()
            add(ui.godotDefaultButton("Close", 32).apply {
                addListener(object : ChangeListener() {
                    override fun changed(event: ChangeEvent?, actor: Actor?) {
                        this@LeaderboardView.isVisible = false
                    }
                })
            }).size(220f, 80f).padTop(40f)
        })
        isVisible = false
    }

    fun showLoading() {
        title.setText("LEADERBOARD")
        message("Loading...")
        isVisible = true
    }

    fun show(result: LeaderboardResult) {
        isVisible = true
        when (result) {
            is LeaderboardResult.Loaded -> {
                title.setText(if (result.rank > 0) "LEADERBOARD - YOUR PLACE: ${result.rank}" else "LEADERBOARD")
                content.setAlignment(Align.left)
                content.setText(Leaderboard.table(result.top))
            }
            is LeaderboardResult.Failed -> message(result.message)
        }
    }

    private fun message(text: String) {
        content.setAlignment(Align.center)
        content.setText(text)
    }
}

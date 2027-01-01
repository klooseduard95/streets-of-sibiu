package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import ro.klooseduard.streetsofsibiu.logic.world.RunScore

class DeathView(ui: UiKit, onRetry: () -> Unit, onMainMenu: () -> Unit, onFeedback: (() -> Unit)? = null, onSubmitScore: (() -> Unit)? = null) : Group() {
    private val stats: Label = ui.label("", 28, face = Fonts.Face.JETBRAINS_MONO_NL, outline = 3, outlineColor = Color(1f, 0.85882354f, 0f, 1f), lineSpacing = 4)
    private val title: Label = ui.label("YOU DIED", 36, glyphColor = Color(0.8027798f, 0.12820488f, 0.22838837f, 1f), outline = 2, outlineColor = Color.BLACK)
    private val panel = Group()
    private val background: com.badlogic.gdx.scenes.scene2d.ui.Image
    private val row = Table()
    private val submitButton = onSubmitScore?.let { action ->
        ui.godotDefaultButton(SUBMIT_TEXT, 32).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
    }
    private val scoreTitle: Label = ui.label("", 56, outline = 4, outlineColor = Color.BLACK)
    private val scoreDetails: Label = ui.label("", UiKit.HINT_FONT_SIZE, outline = 3, outlineColor = Color.BLACK)

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        panel.setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        background = com.badlogic.gdx.scenes.scene2d.ui.Image(ui.flat(PANEL_COLOR, corner = 3))
        panel.addActor(background)
        val buttons = Table()
        fun button(text: String, action: () -> Unit) = ui.godotDefaultButton(text, 32).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
        buttons.add(title).center().row()
        buttons.add(button("Retry", onRetry)).fillX().padTop(80f).row()
        buttons.add(button("Main Menu", onMainMenu)).fillX().padTop(80f).row()
        if (onFeedback != null) buttons.add(button("Feedback", onFeedback)).fillX().padTop(80f).row()
        buildPanelRow(ui, row, buttons, stats)
        panel.addActor(row)
        fitPanel(row, background)
        val scoreBox = Table().apply {
            background = ui.flat(PANEL_COLOR, corner = 3)
            godotCentered(-PANEL_MIN_W, -510f, PANEL_MIN_W, -335f)
            add(Table().apply {
                add(scoreTitle).row()
                add(scoreDetails).padTop(8f)
            }).expandX()
            if (submitButton != null) add(submitButton).size(300f, 90f).padRight(30f)
        }
        panel.addActor(scoreBox)
        addActor(panel)
        isVisible = false
    }

    var panelAlpha: Float
        get() = panel.color.a
        set(value) {
            panel.color.a = value
        }

    fun setSubmitState(text: String, enabled: Boolean) {
        submitButton?.setText(text)
        submitButton?.isDisabled = !enabled
    }

    fun setScore(score: RunScore, best: Int, isRecord: Boolean) {
        scoreTitle.setText(if (isRecord) "SCORE ${score.points} - NEW RECORD!" else "SCORE ${score.points}")
        scoreTitle.color = if (isRecord) Color(1f, 0.85882354f, 0f, 1f) else Color.WHITE
        scoreDetails.setText("Kills: ${score.kills}   Time: ${score.timeText}   Best: $best")
    }

    fun setup(text: String, isWin: Boolean, isEndless: Boolean = false) {
        title.setText(if (isEndless) "RUN OVER" else if (isWin) "YOU WIN" else "YOU DIED")
        title.color = if (isWin) Color(0f, 1f, 0f, 1f) else Color.WHITE
        stats.setText(text)
        fitPanel(row, background)
        isVisible = true
    }
}

const val SUBMIT_TEXT = "Submit score"
val PANEL_COLOR = Color(0.1f, 0.1f, 0.1f, 0.6f)
private const val PANEL_MIN_W = 700f
private const val PANEL_HALF_H = 315f

fun buildPanelRow(ui: UiKit, row: Table, buttons: Table, stats: Label) {
    row.defaults().space(4f)
    row.add().width(15f)
    row.add(buttons).center()
    row.add(com.badlogic.gdx.scenes.scene2d.ui.Image(StyleBoxLine(Color(0.5f, 0.5f, 0.5f, 1f), 1f, ui.white, vertical = true))).width(20f).growY().padTop(4f).padBottom(4f)
    row.add(Table().apply { background = ui.flat(PANEL_COLOR, corner = 3); add(stats) }).expandX().center()
    row.add().width(20f)
}

fun fitPanel(row: Table, background: Actor) {
    row.invalidateHierarchy()
    val half = maxOf(PANEL_MIN_W, row.prefWidth) / 2f
    background.godotCentered(-half, -PANEL_HALF_H, half, PANEL_HALF_H)
    row.godotCentered(-half, -PANEL_HALF_H, half, PANEL_HALF_H)
    row.validate()
}

package ro.klooseduard.streetsofsibiu.core.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.ScreenUtils
import ro.klooseduard.streetsofsibiu.core.StreetsOfSibiuGame
import ro.klooseduard.streetsofsibiu.core.render.CrtOverlay
import ro.klooseduard.streetsofsibiu.core.render.WideViewport
import ro.klooseduard.streetsofsibiu.core.ui.ConfirmView
import ro.klooseduard.streetsofsibiu.core.ui.CoverImage
import ro.klooseduard.streetsofsibiu.core.ui.Fonts
import ro.klooseduard.streetsofsibiu.core.ui.LeaderboardView
import ro.klooseduard.streetsofsibiu.core.ui.ShadowedLabel
import ro.klooseduard.streetsofsibiu.core.ui.UiKit
import ro.klooseduard.streetsofsibiu.core.ui.coverScreen
import ro.klooseduard.streetsofsibiu.core.ui.godotBounds
import ro.klooseduard.streetsofsibiu.core.ui.godotCentered

class MainMenuScreen(private val game: StreetsOfSibiuGame) : ScreenAdapter() {
    private val ui = game.ui
    private val stage = Stage(WideViewport())
    private val content = Group()
    private val tutorial = Group()
    private val leaderboardView = LeaderboardView(game.ui)
    private val savedRun = game.runs.load()
    private val confirmNewRun = savedRun?.let { run ->
        ConfirmView(game.ui, "START A NEW GAME?", "Your saved run (level ${run.level}, ${run.points} points) will be lost.", "New game") { tutorial.isVisible = true }
    }
    private var crt: CrtOverlay? = null
    var crtVisible = false
        private set

    init {
        stage.addActor(content)
        content.addActor(CoverImage(game.texture("menu.png")))

        content.addActor(
            ShadowedLabel("Streets of Sibiu", game.fonts.get(Fonts.Face.MONTSERRAT, 100, lineSpacing = 3), Color.WHITE, Color.BLACK, 17, 0f, 5f)
                .apply { godotCentered(-412.25f, -422f, 412.25f, -149f) },
        )

        val buttonHeight = (269.5f - 2 * 26f) / 3f
        val extraHeight = if (savedRun != null) buttonHeight + 26f else 0f
        val buttons = Table().apply { godotCentered(-314.5f, -134.75f, 314.5f, 134.75f + extraHeight) }
        fun menu(text: String, action: () -> Unit) = ui.menuButton(text).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = action() })
        }
        savedRun?.let { run ->
            buttons.add(menu("Continue - Level ${run.level}") { game.continueGame() }).size(629f, buttonHeight).padBottom(26f).row()
        }
        buttons.add(menu("Start Game") { (confirmNewRun ?: tutorial).isVisible = true }).size(629f, buttonHeight).row()
        buttons.add(menu("Options") { game.showOptions() }).size(629f, buttonHeight).padTop(26f).row()
        buttons.add(menu("Exit") { Gdx.app.exit() }).size(629f, buttonHeight).padTop(26f).row()
        content.addActor(buttons)
        if (game.records.bestScore > 0) {
            content.addActor(ui.label("Best score: ${game.records.bestScore} (level ${game.records.bestLevel})", UiKit.HINT_FONT_SIZE, outline = 4, outlineColor = Color.BLACK).apply {
                setAlignment(Align.center)
                godotCentered(-400f, 165f + extraHeight, 400f, 215f + extraHeight)
            })
        }

        content.addActor(menu("Cool thingo") { toggleCrt() }.apply {
            val w = maxOf(190f, prefWidth)
            godotBounds(1604f, 942f, w, 49f)
        })
        if (game.feedbackEnabled) {
            content.addActor(menu("Feedback") { game.openFeedback() }.apply {
                val w = maxOf(190f, prefWidth)
                godotBounds(UiKit.VIEW_W - 1604f - w, 942f, w, 49f)
            })
        }

        game.leaderboard?.let { board ->
            content.addActor(menu("Leaderboard") {
                leaderboardView.showLoading()
                board.load(leaderboardView::show)
            }.apply {
                val w = prefWidth + 40f
                godotBounds((UiKit.VIEW_W - w) / 2, 942f, w, 49f)
            })
        }

        tutorial.setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        tutorial.isVisible = false
        tutorial.addActor(Image(ui.color(Color(0f, 0f, 0f, 0.23529412f))).apply { coverScreen() })
        tutorial.addActor(Image(ui.color(Color(0f, 0f, 0f, 0.9f))).apply { godotCentered(-550f, -350f, 550f, 350f) })
        val box = Table().apply { godotCentered(-530f, -330f, 530f, 330f); top(); defaults().spaceBottom(4f) }
        box.add().height(30f).row()
        box.add(ui.label(TUTORIAL_TEXT, UiKit.HINT_FONT_SIZE).apply { setAlignment(Align.center) }).center().row()
        box.add().height(30f).row()
        box.add(ui.godotDefaultButton("Start", 30).apply {
            addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = game.showGame() })
        }).size(150f, 75f).center().row()
        tutorial.addActor(box)
        stage.addActor(tutorial)
        stage.addActor(leaderboardView)
        confirmNewRun?.let(stage::addActor)
    }

    fun showTutorial() {
        tutorial.isVisible = true
    }

    fun toggleCrt() {
        crtVisible = !crtVisible
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(0f, 0f, 0f, 1f)
        stage.act(delta)
        stage.viewport.apply()
        if (!crtVisible) {
            stage.draw()
            return
        }
        val overlay = crt ?: CrtOverlay().also { crt = it }
        overlay.update(delta)
        val tutorialShown = tutorial.isVisible
        tutorial.isVisible = false
        overlay.capture(stage.viewport) { stage.draw() }
        tutorial.isVisible = tutorialShown
        overlay.draw()
        if (tutorialShown) {
            content.isVisible = false
            stage.viewport.apply()
            stage.draw()
            content.isVisible = true
        }
    }

    override fun resize(width: Int, height: Int) = stage.viewport.update(width, height, true)

    override fun dispose() {
        stage.dispose()
        crt?.dispose()
    }

    companion object {
        const val TUTORIAL_TEXT = "TUTORIAL\n\n-Left side: drag to move\n-Right side: drag to aim and shoot, tap for one shot\n" +
            "-DASH for a burst of speed, PARRY once unlocked\n-Tap a slot to select it, hold it for details\n-Tap a potion twice to use it\n" +
            "-E to interact\n-R to reload\n-Top right button to pause\n-Map: orange is you, find the exit"
    }
}

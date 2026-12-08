package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import ro.klooseduard.streetsofsibiu.logic.data.UpgradeCard

class UpgradeWindow(private val ui: UiKit, private val textures: (String) -> Texture, private val onChosen: (UpgradeCard) -> Unit) : Group() {
    private val content = Group()
    private val cards = List(3) { Card() }
    private var accepting = false

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        content.setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        content.addActor(Image(ui.color(Color(1f, 1f, 1f, 0.17254902f))).apply { setSize(UiKit.VIEW_W, UiKit.VIEW_H) })
        cards.forEach { content.addActor(it) }
        addActor(content)
        isVisible = false
    }

    var contentAlpha: Float
        get() = content.color.a
        set(value) {
            content.color.a = value
        }

    fun show(choices: List<UpgradeCard>) {
        cards.forEach { it.isVisible = false }
        val shown = choices.take(cards.size)
        val total = shown.size * CARD_W + (shown.size - 1).coerceAtLeast(0) * SEPARATION
        var x = (UiKit.VIEW_W - total) / 2
        shown.forEachIndexed { i, card ->
            cards[i].setup(card)
            cards[i].godotBounds(x, (UiKit.VIEW_H - CARD_H) / 2, CARD_W, CARD_H)
            cards[i].isVisible = true
            x += CARD_W + SEPARATION
        }
        isVisible = true
        accepting = true
    }

    fun hide() {
        isVisible = false
        accepting = false
    }

    private inner class Card : Group() {
        private val icon = Image().apply { setScaling(Scaling.fit); setAlign(Align.center) }
        private val title = ui.label("", 16, color = Color(1f, 0.49803922f, 0.3137255f, 1f)).apply { setAlignment(Align.center); wrap = true }
        private val text = ui.label("", 16).apply { setAlignment(Align.center); wrap = true }
        private val textBox = Table()
        private val hover = Image(ui.flat(Color(1f, 1f, 1f, 0f), corner = 10, border = 6, borderColor = Color.WHITE, drawCenter = false, expand = 6f))
        private val pressed = Image(ui.flat(Color(1f, 1f, 1f, 0.31764707f), corner = 10, border = 6, borderColor = Color.WHITE, shadowSize = 0, shadowOffsetY = 5f, shadowColor = Color(0f, 0f, 0f, 0.76862746f)))
        private var data: UpgradeCard? = null

        init {
            setSize(CARD_W, CARD_H)
            addActor(Image(ui.flat(Color(0.2509804f, 0.2509804f, 0.2509804f, 0.5372549f), corner = 10, border = 3, borderColor = Color.BLACK)).apply { setSize(CARD_W, CARD_H) })
            val inner = Color(0.14333999f, 0.14333999f, 0.14333999f, 0.49803922f)
            val innerBorder = Color(0.105882354f, 0.105882354f, 0.105882354f, 0.68235296f)
            addActor(Image(ui.flat(inner, border = 5, borderColor = innerBorder)).apply { godotBounds(41f, 35f, 318.3125f, 169f, CARD_H) })
            addActor(Image(ui.flat(inner, border = 5, borderColor = innerBorder)).apply { godotBounds(14.13f, 223f, 371.74f, 264f, CARD_H) })
            addActor(icon.apply { godotBounds(50f, 44f, 300f, 150f, CARD_H) })
            textBox.top()
            textBox.add(title).width(343f).row()
            textBox.add(text).width(343f).row()
            addActor(textBox.apply { godotBounds(28.5f, 235f, 343f, 240f, CARD_H) })
            hover.isVisible = false
            pressed.isVisible = false
            addActor(hover.apply { setSize(CARD_W, CARD_H) })
            addActor(pressed.apply { setSize(CARD_W, CARD_H) })
            touchable = Touchable.enabled
            children.forEach { it.touchable = Touchable.disabled }
            addListener(object : ClickListener() {
                override fun enter(event: InputEvent?, x: Float, y: Float, pointer: Int, fromActor: Actor?) {
                    super.enter(event, x, y, pointer, fromActor)
                    if (pointer == -1) hover.isVisible = true
                }

                override fun exit(event: InputEvent?, x: Float, y: Float, pointer: Int, toActor: Actor?) {
                    super.exit(event, x, y, pointer, toActor)
                    if (pointer == -1) hover.isVisible = false
                }

                override fun touchDown(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                    pressed.isVisible = true
                    return super.touchDown(event, x, y, pointer, button)
                }

                override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                    pressed.isVisible = false
                    super.touchUp(event, x, y, pointer, button)
                }

                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    val chosen = data ?: return
                    if (!accepting) return
                    accepting = false
                    hover.isVisible = false
                    onChosen(chosen)
                }
            })
        }

        fun setup(card: UpgradeCard) {
            data = card
            hover.isVisible = false
            pressed.isVisible = false
            when (card) {
                is UpgradeCard.WeaponCard -> {
                    icon.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(textures(card.item.icon))
                    title.setText(card.item.name)
                    title.isVisible = true
                    text.setText(card.item.description)
                    text.color = Color(0.9607843f, 1f, 0.98039216f, 1f)
                }
                is UpgradeCard.ConsumableCard -> {
                    icon.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(textures(card.item.icon))
                    title.setText(card.item.name)
                    title.isVisible = true
                    text.setText(card.item.description)
                    text.color = Color(0.9607843f, 1f, 0.98039216f, 1f)
                }
                else -> {
                    icon.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(textures(card.icon))
                    title.setText("")
                    title.isVisible = false
                    text.setText(card.desc)
                    text.color = Color.WHITE
                }
            }
            textBox.invalidate()
        }
    }

    companion object {
        const val CARD_W = 400f
        const val CARD_H = 500f
        const val SEPARATION = 60f
    }
}

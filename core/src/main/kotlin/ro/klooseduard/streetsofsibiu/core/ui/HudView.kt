package ro.klooseduard.streetsofsibiu.core.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling

data class InventorySlot(val icon: String, val name: String, val description: String)

class HudView(private val ui: UiKit, textures: (String) -> Texture, private val onSlotTapped: (Int) -> Unit = {}) : Group() {
    private val hpLabel: Label
    private val shieldLabel: Label
    private val ammoLabel: Label
    var hpBarValue = 0.0
    var hpBarMax = 100.0
    private val slotImages = mutableListOf<Image>()
    private val emptySlot = textures("item/item_assets/item icons/invslot.png")
    private val iconFor = textures
    private val slotTooltips = arrayOfNulls<InventorySlot>(5)
    private val tooltip = Group()
    private val tooltipBg = Image(ui.flat(Color(0f, 0f, 0f, 0.5f), corner = 3))
    private val tooltipTitle = ui.label("", 16, color = CORAL).apply { setAlignment(Align.center); wrap = true }
    private val tooltipText = ui.label("", 16, color = MINT_CREAM).apply { setAlignment(Align.center); wrap = true }
    private var hoverSlot = -1
    private var hoverTime = 0f
    private var pressSlot = -1
    private var longPressed = false
    private val pointerAt = Vector2()

    init {
        setSize(UiKit.VIEW_W, UiKit.VIEW_H)
        addActor(Image(ui.color(Color(0.5019608f, 0.5019608f, 0.5019608f, 0.5019608f))).apply { godotBounds(0f, 0f, 410f, 115f) })
        addActor(object : com.badlogic.gdx.scenes.scene2d.Actor() {
            val bg = ui.flat(Color(0.2665752f, 0.26657522f, 0.26657507f, 1f))
            val fill = ui.flat(Color(0.9582167f, 0.180915f, 0.21840319f, 1f))
            override fun draw(batch: Batch, parentAlpha: Float) {
                bg.draw(batch, x, y, width, height)
                val w = (width * (hpBarValue / hpBarMax).coerceIn(0.0, 1.0)).toFloat()
                if (w > 0) fill.draw(batch, x, y, w, height)
            }
        }.apply { godotBounds(5f, 10f, 400f, 20f) })
        hpLabel = ui.label("", 16).apply { godotBounds(155f, 8.5f, 100f, 23f); setAlignment(Align.left) }
        addActor(hpLabel)
        addActor(Image(StyleBoxLine(Color(0.5f, 0.5f, 0.5f, 1f), 1f, ui.white)).apply { godotBounds(9f, 34f, 392f, 20f) })
        addActor(Image(textures("item/item_assets/item icons/Shield.png")).apply { setScaling(Scaling.fit); godotBounds(5f, 58f, 100f, 50f) })
        shieldLabel = ui.label("", 16).apply { godotBounds(109f, 58f, 120f, 50f); setAlignment(Align.left) }
        addActor(shieldLabel)
        ammoLabel = ui.label("", 16).apply { godotBounds(240f, 58f, 160f, 50f); setAlignment(Align.left); isVisible = false }
        addActor(ammoLabel)

        val s = 0.75f
        fun place(img: Image, x: Float, y: Float, w: Float, h: Float) {
            img.godotBounds(30f * s + x * s, 1080f - 290f * s + y * s, w * s, h * s)
            addActor(img)
        }
        for (i in 0..2) {
            val img = Image(emptySlot).apply { setScaling(Scaling.fit) }
            slotImages += img
            place(img, i * 132f, 132f, 128f, 128f)
        }
        place(Image(StyleBoxLine(Color(0.5f, 0.5f, 0.5f, 1f), 1f, ui.white, vertical = true)), 396f, 4f, 75f, 252f)
        for (i in 0..1) {
            val img = Image(emptySlot)
            slotImages += img
            place(img, 475f, i * 132f, 125f, 128f)
        }
    }

    init {
        slotImages.forEachIndexed { i, img ->
            img.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (longPressed) longPressed = false else onSlotTapped(i)
                }
            })
            img.addListener(object : InputListener() {
                override fun enter(event: InputEvent, x: Float, y: Float, pointer: Int, fromActor: Actor?) {
                    if (pointer != -1 || hoverSlot == i) return
                    hoverSlot = i
                    hoverTime = 0f
                    stageToLocalCoordinates(pointerAt.set(event.stageX, event.stageY))
                }

                override fun exit(event: InputEvent, x: Float, y: Float, pointer: Int, toActor: Actor?) {
                    if (pointer != -1 || hoverSlot != i || toActor?.isDescendantOf(img) == true) return
                    hoverSlot = -1
                    if (pressSlot < 0) tooltip.isVisible = false
                }

                override fun mouseMoved(event: InputEvent, x: Float, y: Float): Boolean {
                    if (hoverSlot == i && !tooltip.isVisible) stageToLocalCoordinates(pointerAt.set(event.stageX, event.stageY))
                    return false
                }
            })
            img.addListener(object : ActorGestureListener(20f, 0.4f, LONG_PRESS_SECONDS, 0.15f) {
                override fun longPress(actor: Actor, x: Float, y: Float): Boolean {
                    if (slotTooltips[i] == null) return false
                    pressSlot = i
                    longPressed = true
                    showTooltip(i, img.localToActorCoordinates(this@HudView, Vector2(x, y)), above = true)
                    return true
                }

                override fun touchUp(event: InputEvent, x: Float, y: Float, pointer: Int, button: Int) {
                    if (pressSlot != i) return
                    pressSlot = -1
                    tooltip.isVisible = false
                }
            })
        }
        tooltip.isVisible = false
        tooltip.touchable = com.badlogic.gdx.scenes.scene2d.Touchable.disabled
        tooltip.addActor(tooltipBg)
        tooltip.addActor(tooltipTitle)
        tooltip.addActor(tooltipText)
        addActor(tooltip)
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (hoverSlot < 0 || tooltip.isVisible) return
        hoverTime += delta
        if (hoverTime >= TOOLTIP_DELAY) showTooltip(hoverSlot, pointerAt, above = false)
    }

    private fun showTooltip(slot: Int, at: Vector2, above: Boolean) {
        val data = slotTooltips[slot] ?: return
        tooltipTitle.setText(data.name)
        tooltipText.setText(data.description)
        tooltipTitle.width = TOOLTIP_TEXT_W
        tooltipText.width = TOOLTIP_TEXT_W
        val titleH = tooltipTitle.prefHeight
        val textH = tooltipText.prefHeight
        val w = TOOLTIP_TEXT_W + 2 * TOOLTIP_MARGIN_X
        val h = titleH + textH + 2 * TOOLTIP_MARGIN_Y
        tooltip.setSize(w, h)
        tooltipBg.setSize(w, h)
        tooltipText.setBounds(TOOLTIP_MARGIN_X, TOOLTIP_MARGIN_Y, TOOLTIP_TEXT_W, textH)
        tooltipTitle.setBounds(TOOLTIP_MARGIN_X, TOOLTIP_MARGIN_Y + textH, TOOLTIP_TEXT_W, titleH)
        val right = UiKit.VIEW_W - x
        var tx = at.x + TOOLTIP_OFFSET
        if (tx + w > right) tx = right - w
        var ty = if (above) at.y + TOUCH_LIFT else at.y - TOOLTIP_OFFSET - h
        if (ty < -y) ty = at.y + TOOLTIP_OFFSET
        if (ty + h > UiKit.VIEW_H - y) ty = UiKit.VIEW_H - y - h
        tooltip.setPosition(maxOf(-x, tx), ty)
        tooltip.toFront()
        tooltip.isVisible = true
    }

    fun setStats(hp: Double, maxHp: Double, shield: Double) {
        hpLabel.setText("HP: %d / %d".format(java.util.Locale.ROOT, hp.toInt(), maxHp.toInt()))
        hpBarMax = maxHp
        shieldLabel.setText("Shield: %d".format(java.util.Locale.ROOT, shield.toInt()))
    }

    fun setAmmo(text: String?) {
        ammoLabel.isVisible = text != null
        if (text != null && ammoLabel.text.toString() != text) ammoLabel.setText(text)
    }

    fun setInventory(slots: List<InventorySlot?>, selected: Int) {
        slots.forEachIndexed { i, slot ->
            val img = slotImages[i]
            if (slot != null) {
                img.drawable = TextureRegionDrawable(iconFor(slot.icon))
                img.color = Color(1f, 1f, 1f, 1f)
                slotTooltips[i] = slot
            } else {
                img.drawable = TextureRegionDrawable(emptySlot)
                img.color = Color(1f, 1f, 1f, 0.2f)
            }
            if (i == selected) img.color = Color(1f, 1f, 0f, 1f)
        }
    }

    companion object {
        val CORAL = Color(1f, 0.49803922f, 0.3137255f, 1f)
        val MINT_CREAM = Color(0.9607843f, 1f, 0.98039216f, 1f)
        const val TOOLTIP_DELAY = 0.1f
        const val TOOLTIP_TEXT_W = 400f
        const val TOOLTIP_MARGIN_X = 8f
        const val TOOLTIP_MARGIN_Y = 2f
        const val TOOLTIP_OFFSET = 10f
        const val TOUCH_LIFT = 60f
        const val LONG_PRESS_SECONDS = 0.4f
    }
}

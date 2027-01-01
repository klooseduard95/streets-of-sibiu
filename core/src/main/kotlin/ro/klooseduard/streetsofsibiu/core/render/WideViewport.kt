package ro.klooseduard.streetsofsibiu.core.render

import com.badlogic.gdx.utils.viewport.ExtendViewport
import ro.klooseduard.streetsofsibiu.core.ui.UiKit

class WideViewport : ExtendViewport(UiKit.VIEW_W, UiKit.VIEW_H) {
    override fun update(screenWidth: Int, screenHeight: Int, centerCamera: Boolean) {
        super.update(screenWidth, screenHeight, false)
        camera.position.set(UiKit.VIEW_W / 2, UiKit.VIEW_H / 2, 0f)
        camera.update()
    }
}

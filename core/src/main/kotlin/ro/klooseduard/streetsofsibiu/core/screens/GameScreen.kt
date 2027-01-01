package ro.klooseduard.streetsofsibiu.core.screens

import com.badlogic.gdx.Application
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import ro.klooseduard.streetsofsibiu.core.StreetsOfSibiuGame
import ro.klooseduard.streetsofsibiu.core.input.AimInput
import ro.klooseduard.streetsofsibiu.core.input.KeyboardInput
import ro.klooseduard.streetsofsibiu.core.input.TouchStick
import ro.klooseduard.streetsofsibiu.core.platform.SafeArea
import ro.klooseduard.streetsofsibiu.core.render.GodotView
import ro.klooseduard.streetsofsibiu.core.render.PaddedTileAtlas
import ro.klooseduard.streetsofsibiu.core.render.RoomRenderer
import ro.klooseduard.streetsofsibiu.core.render.WideViewport
import ro.klooseduard.streetsofsibiu.core.ui.HudView
import ro.klooseduard.streetsofsibiu.core.ui.InventorySlot
import ro.klooseduard.streetsofsibiu.core.ui.PauseView
import ro.klooseduard.streetsofsibiu.core.ui.textureOf
import ro.klooseduard.streetsofsibiu.core.ui.SettingsView
import ro.klooseduard.streetsofsibiu.core.ui.UiKit
import ro.klooseduard.streetsofsibiu.core.ui.coverScreen
import ro.klooseduard.streetsofsibiu.core.ui.godotBounds
import ro.klooseduard.streetsofsibiu.logic.data.ItemType
import ro.klooseduard.streetsofsibiu.logic.data.Perk
import ro.klooseduard.streetsofsibiu.logic.data.Elite
import ro.klooseduard.streetsofsibiu.logic.data.Loot
import ro.klooseduard.streetsofsibiu.logic.data.DashType
import ro.klooseduard.streetsofsibiu.logic.data.ParryType
import ro.klooseduard.streetsofsibiu.logic.data.PlayerDefs
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomCatalog
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomDef
import ro.klooseduard.streetsofsibiu.logic.data.rooms.RoomTileSet
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.physics.StaticWorld
import ro.klooseduard.streetsofsibiu.logic.runtime.ActionInput
import ro.klooseduard.streetsofsibiu.logic.runtime.EaseType
import ro.klooseduard.streetsofsibiu.logic.runtime.SceneNode
import ro.klooseduard.streetsofsibiu.logic.runtime.TransitionType
import ro.klooseduard.streetsofsibiu.logic.world.Action
import ro.klooseduard.streetsofsibiu.logic.world.CameraRig
import ro.klooseduard.streetsofsibiu.logic.data.Consumables
import ro.klooseduard.streetsofsibiu.logic.data.ItemDef
import ro.klooseduard.streetsofsibiu.logic.data.Weapons
import ro.klooseduard.streetsofsibiu.logic.world.GameItem
import ro.klooseduard.streetsofsibiu.logic.world.Enemy
import ro.klooseduard.streetsofsibiu.logic.world.EnemyProjectile
import ro.klooseduard.streetsofsibiu.logic.world.EnemySystem
import ro.klooseduard.streetsofsibiu.logic.data.EnemyTypes
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.nav.RoomNav
import ro.klooseduard.streetsofsibiu.logic.world.Bullet
import ro.klooseduard.streetsofsibiu.logic.world.HeldConsumable
import ro.klooseduard.streetsofsibiu.logic.world.HeldWeapon
import ro.klooseduard.streetsofsibiu.logic.world.HitEffects
import ro.klooseduard.streetsofsibiu.logic.world.DamageKind
import ro.klooseduard.streetsofsibiu.logic.world.Player
import ro.klooseduard.streetsofsibiu.logic.world.PlayerSound
import ro.klooseduard.streetsofsibiu.logic.world.Rgba
import ro.klooseduard.streetsofsibiu.logic.world.RunSave
import ro.klooseduard.streetsofsibiu.logic.world.RunScore
import ro.klooseduard.streetsofsibiu.logic.world.RoomCollision
import ro.klooseduard.streetsofsibiu.logic.world.Level
import ro.klooseduard.streetsofsibiu.logic.world.LevelDoor
import ro.klooseduard.streetsofsibiu.logic.world.LevelGenerator
import ro.klooseduard.streetsofsibiu.logic.world.LevelMap
import ro.klooseduard.streetsofsibiu.logic.world.LevelRoom
import ro.klooseduard.streetsofsibiu.logic.world.RoomInstance
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.data.RewardPool
import ro.klooseduard.streetsofsibiu.logic.data.UpgradeCard
import ro.klooseduard.streetsofsibiu.logic.data.UpgradePools
import ro.klooseduard.streetsofsibiu.logic.runtime.ProcessMode
import ro.klooseduard.streetsofsibiu.core.ui.MiniMapView
import ro.klooseduard.streetsofsibiu.core.ui.UpgradeWindow
import ro.klooseduard.streetsofsibiu.core.ui.DeathView
import ro.klooseduard.streetsofsibiu.core.ui.EndlessChoiceView
import ro.klooseduard.streetsofsibiu.core.ui.LeaderboardView
import ro.klooseduard.streetsofsibiu.core.ui.SUBMIT_TEXT
import ro.klooseduard.streetsofsibiu.core.platform.LeaderboardResult
import ro.klooseduard.streetsofsibiu.core.platform.ScoreSubmission
import ro.klooseduard.streetsofsibiu.logic.world.PlayerStatsText
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sqrt

class GameScreen(private val game: StreetsOfSibiuGame, resumed: RunSave? = null) : LoopScreen() {
    private val view = GodotView()
    private val batch = SpriteBatch()
    private val atlas = PaddedTileAtlas(Gdx.files.internal(RoomTileSet.TEXTURE), RoomTileSet.TILE_SIZE, RoomTileSet.ATLAS_COLUMNS, RoomTileSet.ATLAS_ROWS)
    private val roomRenderer = RoomRenderer(atlas)
    private val playerFrames: Array<TextureRegion>
    private val circle: Texture
    private val rangedRegion: TextureRegion
    private val meleeRegions = HashMap<String, TextureRegion>()
    private val itemRegions = HashMap<String, TextureRegion>()

    private val actions = ActionInput<Action>(runtime)
    private val mainBackground = SceneNode()
    private val player = Player(Vec2(996f, 545f), runtime, mainBackground)
    private val camera = CameraRig()
    private val generator = LevelGenerator(runtime.random)
    private var level: Level? = null
    private val instances = LinkedHashMap<LevelRoom, RoomInstance>()
    private var active: RoomInstance? = null
    private val enemies: EnemySystem get() = active?.enemies ?: idleEnemies
    val enemyCount: Int get() = enemies.enemies.size
    private val idleEnemies = EnemySystem(runtime, player)
    private var canWarp = true
    private var warping = false
    private val rewardQueue = ArrayDeque<Pair<RewardPool, (() -> Unit)?>>()
    private var rewardShowing = false
    private var rewardAfter: (() -> Unit)? = null
    private val uiNode = SceneNode(ProcessMode.ALWAYS)
    private val upgradeWindow = UpgradeWindow(game.ui, game::texture, ::chooseUpgrade)
    private val deathView = DeathView(game.ui, onRetry = { Gdx.app.postRunnable { game.showGame() } }, onMainMenu = ::toMainMenu, onFeedback = if (game.feedbackEnabled) game::openFeedback else null, onSubmitScore = if (game.leaderboard != null && !game.isDevRun) ::askNickname else null)
    private val leaderboardView = LeaderboardView(game.ui)
    private val endlessChoice = EndlessChoiceView(game.ui, onFinish = { showEndScreen(LevelRules.LEVEL_COUNT, isWin = true) }, onContinue = ::keepGoing)
    private var isRecord = false
    private var submission: ScoreSubmission? = null
    private val score = RunScore()
    private val runs = if (game.isDevRun) null else game.runs
    private val runId = resumed?.runId ?: UUID.randomUUID().toString()
    private val hitEffects = HitEffects()
    private val loot = Loot(runtime.random)
    private val damageFonts by lazy {
        mapOf(
            DamageKind.NORMAL to game.fonts.get(size = 34, outline = 6, outlineColor = Color.BLACK),
            DamageKind.CRITICAL to game.fonts.get(size = 52, color = CRITICAL_COLOR, outline = 6, outlineColor = Color.BLACK),
            DamageKind.PLAYER to game.fonts.get(size = 40, color = PLAYER_DAMAGE_COLOR, outline = 6, outlineColor = Color.BLACK),
        )
    }
    private var ended = false
    private var devHooksApplied = false
    private val enemyRegions = HashMap<EnemyType, Array<TextureRegion>>()
    private val projectileRegions = HashMap<String, TextureRegion>()
    private var room: RoomDef? = null
    private var world = StaticWorld(emptyList())

    var currentLevel = 0; private set
    private var isInTransition = false
    private var blackAlpha = 1.0

    private val stage = Stage(WideViewport())
    private val blackScreen = Image(game.ui.color(Color.BLACK)).apply { coverScreen() }
    private val interactLabel = game.ui.label("", UiKit.HINT_FONT_SIZE, outline = 6, outlineColor = Color.BLACK).apply { setAlignment(com.badlogic.gdx.utils.Align.center); isVisible = false }
    private val hud = HudView(game.ui, game::texture, ::tapSlot)
    private var dashButton: Actor? = null
    private var parryButton: Actor? = null
    private var reloadButton: Actor? = null
    private var interactButton: Actor? = null
    private var pauseButton: Actor? = null
    private val crosshair: Texture
    private val settingsView: SettingsView = SettingsView(game.ui, game.texture("menu.png"), game.buses, game.effects, game.music::applyVolumes) { hideSettings() }
    private val pauseView: PauseView = PauseView(game.ui, onResume = ::resumeFromPause, onSettings = { settingsView.isVisible = true }, onMainMenu = ::leaveRun, onFinishRun = ::finishRun)
    private val stick = TouchStick(actions, stage.viewport)
    private val aimInput = AimInput(actions, stage.viewport, { runtime.physicsFrames })

    val isTreePaused: Boolean get() = runtime.paused

    init {
        val sheet = game.texture(PlayerDefs.SPRITE_SHEET)
        val fw = sheet.width / PlayerDefs.SPRITE_HFRAMES
        val fh = sheet.height / PlayerDefs.SPRITE_VFRAMES
        playerFrames = Array(PlayerDefs.SPRITE_HFRAMES * PlayerDefs.SPRITE_VFRAMES) { i ->
            TextureRegion(sheet, (i % PlayerDefs.SPRITE_HFRAMES) * fw, (i / PlayerDefs.SPRITE_HFRAMES) * fh, fw, fh).apply { flip(false, true) }
        }
        rangedRegion = flipped(game.texture(RANGED_TEXTURE))
        circle = textureOf(Pixmap(128, 128, Pixmap.Format.RGBA8888).apply { setColor(Color.WHITE); fillCircle(64, 64, 63) })
        crosshair = textureOf(crosshairPixmap()).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }

        stage.addActor(blackScreen)
        stage.addActor(hud)
        stage.addActor(interactLabel)
        stage.addActor(upgradeWindow)
        pauseView.isVisible = false
        settingsView.isVisible = false
        stage.addActor(pauseView)
        stage.addActor(deathView)
        stage.addActor(settingsView)
        stage.addActor(leaderboardView)
        stage.addActor(endlessChoice)
        if (Gdx.app.type == Application.ApplicationType.Android) {
            pauseButton = game.ui.godotDefaultButton("II", 32).apply {
                godotBounds(1820f, 20f, 80f, 80f)
                addListener(object : ChangeListener() { override fun changed(event: ChangeEvent?, actor: Actor?) = togglePause() })
            }
            stage.addActor(pauseButton)
        }
        if (Gdx.app.type == Application.ApplicationType.Android) addActionButtons()
        game.devDash?.let { player.selectedDash = DashType.valueOf(it.uppercase()) }
        game.devParry?.let { player.selectedParry = ParryType.entries.firstOrNull { p -> p.name.equals(it, ignoreCase = true) } }
        player.mousePosition = ::aimWorldPosition
        player.onSound = ::playPlayerSound
        player.onStatsChanged = ::updateHealthUi
        player.onDamaged = { damage, isFatal ->
            hitEffects.playerHit(player.position, damage)
            game.effects.vibrate(if (isFatal) DEATH_VIBRATION_MS else HIT_VIBRATION_MS)
        }
        player.onDeath = { runs?.clear() }
        player.onDeathAnimationFinished = { showEndScreen(currentLevel, isWin = score.isWon) }
        player.onWeaponSound = game::playSfx
        player.bullets.targets = { enemies.bulletTargets }
        player.inventory.onChanged = ::refreshInventory
        player.inventory.selected = PUNCH_SLOT
        game.devItems?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.forEach { id ->
            Weapons.all.firstOrNull { it.id == id || it.name.equals(id, ignoreCase = true) }?.let(player.inventory::addItem)
        }
        resumed?.restore(player, score)
        refreshInventory()
        updateHealthUi()

        camera.enterTree()
        camera.update(player.position, TICK)
        game.devLevel?.toIntOrNull()?.let { currentLevel = (it - 1).coerceIn(0, 98) }
        resumed?.let { currentLevel = it.level - 1 }
        finishLevel()
    }

    private fun addActionButtons() {
        dashButton = actionButton("DASH", Action.BLINK, 1700f, 740f, 180f)
        parryButton = actionButton("PARRY", Action.PARRY, 1500f, 820f, 150f)
        reloadButton = actionButton("R", Action.RELOAD, 1320f, 840f, 120f)
        interactButton = actionButton("E", Action.INTERACT, 1180f, 840f, 120f)
    }

    private fun layoutControls() {
        val safe = SafeArea.inView(stage.viewport, Gdx.graphics.width, Gdx.graphics.height, UiKit.VIEW_W, UiKit.VIEW_H)
        val r = safe.right - CONTROL_MARGIN
        val b = safe.bottom - CONTROL_MARGIN
        pauseButton?.godotBounds(r - 80f, safe.top + CONTROL_MARGIN, 80f, 80f)
        dashButton?.godotBounds(r - 180f, b - 300f, 180f, 180f)
        parryButton?.godotBounds(r - 380f, b - 190f, 150f, 150f)
        reloadButton?.godotBounds(r - 560f, b - 160f, 120f, 120f)
        interactButton?.godotBounds(r - 700f, b - 160f, 120f, 120f)
        hud.setPosition(safe.left + HUD_MARGIN_X, -safe.top - HUD_MARGIN_Y)
        hud.layoutSlots(r, b - 300f - SLOTS_ABOVE_DASH)
    }

    private fun actionButton(text: String, action: Action, x: Float, y: Float, size: Float): Actor =
        game.ui.godotDefaultButton(text, 30).also { button ->
            button.godotBounds(x, y, size, size)
            button.addListener(object : InputListener() {
                override fun touchDown(event: InputEvent?, bx: Float, by: Float, pointer: Int, buttonCode: Int): Boolean {
                    actions.press(action)
                    return true
                }

                override fun touchUp(event: InputEvent?, bx: Float, by: Float, pointer: Int, buttonCode: Int) = actions.release(action)
            })
            stage.addActor(button)
        }

    private fun crosshairPixmap() = Pixmap(128, 128, Pixmap.Format.RGBA8888).apply {
        for ((color, edge) in listOf(Color.BLACK to 4, CROSSHAIR_COLOR to 0)) {
            setColor(color)
            for (y in 0 until 128) for (x in 0 until 128) {
                val dx = abs(x - 63.5f)
                val dy = abs(y - 63.5f)
                val r = sqrt(dx * dx + dy * dy)
                val ring = r >= 38 - edge && r <= 46 + edge
                val bars = minOf(dx, dy) <= 4 + edge && maxOf(dx, dy) >= 26 - edge && maxOf(dx, dy) <= 59 + edge
                if (ring || bars || r <= 7 + edge) drawPixel(x, y)
            }
        }
    }

    private val frameTopLeft: Vec2 get() = Vec2(camera.screenCenter.x - UiKit.VIEW_W / 2, camera.screenCenter.y - UiKit.VIEW_H / 2)

    private fun aimWorldPosition(): Vec2 {
        if (aimInput.usesStick) {
            val p = player.position
            val distance = aimInput.distance((player.heldItem as? HeldWeapon)?.def?.maxRange)
            return Vec2(p.x + aimInput.direction.x * distance, p.y + aimInput.direction.y * distance)
        }
        val topLeft = frameTopLeft
        return Vec2(topLeft.x + aimInput.aim.x, topLeft.y + aimInput.aim.y)
    }

    private fun playPlayerSound(sound: PlayerSound) = game.playSfx(
        when (sound) {
            PlayerSound.DASH -> "Music/Dash.mp3"
            PlayerSound.PARRY -> "Music/Parry.mp3"
            PlayerSound.DEATH -> "Music/PlayerDeath.mp3"
            PlayerSound.POTION -> "Music/PotionGulp.mp3"
        },
    )

    private fun showEndScreen(levelNumber: Int, isWin: Boolean) {
        if (ended) return
        ended = true
        runs?.clear()
        runtime.paused = true
        saveRecord(levelNumber)
        deathView.setup(PlayerStatsText.format(player, levelNumber), isWin, isEndless = levelNumber > LevelRules.LEVEL_COUNT)
        deathView.setScore(score, game.records.bestScore, isRecord)
        submission = ScoreSubmission(score.points, levelNumber, score.kills, score.seconds.toInt(), isWin, score.winSeconds ?: score.seconds.toInt(), runId)
        if (score.points == 0) deathView.setSubmitState("No points", enabled = false)
        deathView.panelAlpha = 0f
        runtime.createTween(uiNode).setTrans(TransitionType.SINE)
            .tweenProperty({ deathView.panelAlpha.toDouble() }, { deathView.panelAlpha = it.toFloat() }, 1.0, 1.0)
    }

    private fun saveRecord(levelNumber: Int) {
        if (!game.isDevRun && game.records.submit(score.points, levelNumber)) isRecord = true
    }

    private fun offerEndless() {
        score.gameWon()
        saveRecord(currentLevel)
        saveRun(currentLevel + 1)
        runtime.paused = true
        endlessChoice.isVisible = true
    }

    private fun keepGoing() {
        runtime.paused = false
        finishLevel()
    }

    private fun leaveRun() {
        savePlayedTime()
        toMainMenu()
    }

    private fun finishRun() {
        pauseView.isVisible = false
        showEndScreen(currentLevel, isWin = true)
    }

    private fun saveRun(level: Int) {
        if (level > 1 && player.hp >= 1) runs?.save(RunSave.capture(runId, level, player, score))
    }

    private fun savePlayedTime() {
        runs?.addPlayedTime(runId, score.seconds)
    }

    private fun askNickname() {
        val run = submission ?: return
        Gdx.input.getTextInput(object : Input.TextInputListener {
            override fun input(text: String) = submitScore(text.trim(), run)
            override fun canceled() = Unit
        }, "Nickname (visible to everyone)", game.records.nickname, "2-16 letters or digits")
    }

    private fun submitScore(nickname: String, run: ScoreSubmission) {
        val board = game.leaderboard ?: return
        deathView.setSubmitState("Sending...", enabled = false)
        board.submit(nickname, run) { result ->
            val sent = result is LeaderboardResult.Loaded
            if (sent) game.records.nickname = nickname
            deathView.setSubmitState(if (sent) "Score sent" else SUBMIT_TEXT, enabled = !sent)
            leaderboardView.show(result)
        }
    }

    private fun finishLevel() {
        currentLevel++
        saveRun(currentLevel)
        val tween = runtime.createTween(mainBackground)
        tween.tweenProperty({ blackAlpha }, { blackAlpha = it }, 1.0, 0.25)
        tween.onFinished { generateLevel() }
    }

    private fun generateLevel() {
        isInTransition = true
        runtime.callDeferred {
            player.interaction.clearItems()
            instances.values.forEach { it.setActive(false) }
            instances.clear()
            val generated = generator.generate(currentLevel)
            level = generated
            loot.startLevel()
            hud.miniMap.map = LevelMap(generated, MiniMapView.MAP_W, MiniMapView.MAP_H)
            for (r in generated.rooms) {
                val inst = RoomInstance(r, runtime, player, currentLevel)
                inst.enemies.onEnemySound = ::playEnemySound
                inst.enemies.onEnemyHit = { enemy, damage, isCritical -> hitEffects.enemyHit(enemy.position, damage, isCritical) }
                inst.enemies.onEnemyKilled = {
                    score.enemyKilled(it.type, it.summoned, it.elite != null)
                    player.enemyKilled(it.summoned)
                    val drop = when {
                        it.type == EnemyType.PIGEON_KING -> Consumables.HEALTH
                        it.elite?.dropsPotion == true -> loot.takePotion()
                        else -> loot.roll(it.type, it.summoned)
                    }
                    drop?.let { potion -> player.interaction.spawn(GameItem(it.position, potion)) }
                    val isBoss = it.type == EnemyType.KING_ROTTA || it.type == EnemyType.PIGEON_KING
                    hitEffects.enemyKilled(isBoss)
                    if (isBoss) game.effects.vibrate(DEATH_VIBRATION_MS)
                }
                inst.onCleared = ::roomCleared
                inst.setActive(false)
                instances[r] = inst
                inst.spawnFinisherContent(onConsumable = { showRewards(listOf(RewardPool.CONSUMABLES)) {} }, onBoss = { spawnBoss(inst) })
            }
            val spawnInst = instances.getValue(generated.spawnRoom)
            enterRoom(spawnInst)
            spawnInst.setActive(true)
            val spawn = generated.spawnRoom.def
            val dev = !devHooksApplied
            devHooksApplied = true
            if (dev) spawnDevEnemies(spawn.moduleBox.center)
            camera.resetSmoothing(player.position, TICK)
            player.body.position = spawn.moduleBox.center
            camera.resetSmoothing(player.position, TICK)
            spawnInst.markInside(player.position, PLAYER_RADIUS, PLAYER_HALF_SEGMENT)
            if (dev) spawnDevGround(spawn.moduleBox.center)
            isInTransition = false
            if (dev && game.startRoom == "exit") generated.exitRoom?.let { instances[it] }?.let { exitInst ->
                spawnInst.setActive(false)
                player.body.position = exitInst.room.center
                enterRoom(exitInst)
                exitInst.setActive(true)
                exitInst.enemies.enemies.toList().forEach { it.takeDamage(1e9) }
                runtime.callDeferred { exitInst.enemies.enemies.toList().forEach { it.takeDamage(1e9) } }
            }
            if (dev) game.devReward?.let { name -> RewardPool.entries.firstOrNull { it.godotName == name }?.let { showRewards(listOf(it)) {} } }
            val fadeOut = runtime.createTween(mainBackground)
            fadeOut.tweenProperty({ blackAlpha }, { blackAlpha = it }, 0.0, 0.25)
            fadeOut.onFinished {
                if (pauseRequested) {
                    pauseRequested = false
                    togglePause()
                }
            }
        }
    }

    private fun enterRoom(inst: RoomInstance) {
        active = inst
        room = inst.room.def
        hud.miniMap.map?.enter(inst.room)
        world = inst.world
        player.bullets.clear()
        hitEffects.clear()
        player.bullets.world = inst.world
        player.interaction.items = inst.items
        player.interaction.fixtures = inst.fixtures.map { it.interactable }
        camera.setLimitsFromModuleBox(inst.room.def.moduleBox)
        camera.resetSmoothing(player.position, TICK)
    }

    private fun refreshFixtures() {
        active?.let { player.interaction.fixtures = it.fixtures.map { f -> f.interactable } }
    }

    private fun spawnBoss(inst: RoomInstance) {
        inst.enemies.spawn(EnemyType.KING_ROTTA, currentLevel, inst.room.center)
    }

    private fun roomCleared(inst: RoomInstance) {
        runtime.createTimer(1.0, processAlways = false).onTimeout {
            val r = inst.room
            if (r.isExitRoom) {
                showRewards(LevelRules.exitRewards(currentLevel)) {
                    inst.addExit {
                        score.levelCleared(currentLevel)
                        if (currentLevel == LevelRules.LEVEL_COUNT) offerEndless() else finishLevel()
                    }
                    refreshFixtures()
                    inst.enableWarps()
                }
            } else {
                val pool = r.type?.let(LevelRules::roomReward)
                showRewards(listOfNotNull(pool)) {}
                inst.enableWarps()
            }
        }
    }

    private fun showRewards(pools: List<RewardPool>, then: () -> Unit) {
        if (pools.isEmpty()) {
            then()
            return
        }
        pools.forEachIndexed { i, p -> rewardQueue.addLast(p to if (i == pools.lastIndex) then else null) }
        if (!rewardShowing) nextReward()
    }

    private fun nextReward() {
        val (pool, after) = rewardQueue.removeFirstOrNull() ?: return
        rewardShowing = true
        rewardAfter = after
        val cards = UpgradePools.pool(pool).toMutableList()
        if (pool.shuffle) runtime.random.shuffle(cards)
        upgradeWindow.show(withPerk(pool, cards.take(pool.numChoices)))
        runtime.paused = true
        upgradeWindow.contentAlpha = 0f
        runtime.createTween(uiNode).setTrans(TransitionType.SINE)
            .tweenProperty({ upgradeWindow.contentAlpha.toDouble() }, { upgradeWindow.contentAlpha = it.toFloat() }, 1.0, 0.3)
    }

    private fun withPerk(pool: RewardPool, cards: List<UpgradeCard>): List<UpgradeCard> {
        if (pool != RewardPool.BIG_UPGRADES || runtime.random.randf() >= Perk.OFFER_CHANCE) return cards
        val hasGun = player.inventory.items.any { (it as? HeldWeapon)?.def?.type == ItemType.PRIMARY }
        val perks = Perk.available(player.perks, hasGun, player.selectedDash != DashType.NONE)
        if (perks.isEmpty()) return cards
        return cards.dropLast(1) + UpgradeCard.PerkCard(perks[runtime.random.randiRange(0, perks.size - 1)])
    }

    private fun chooseUpgrade(card: UpgradeCard) {
        when (card) {
            is UpgradeCard.WeaponCard -> player.interaction.spawn(GameItem(player.position, card.item))
            is UpgradeCard.ConsumableCard -> player.interaction.spawn(GameItem(player.position, card.item))
            is UpgradeCard.PerkCard -> player.perks += card.perk
            is UpgradeCard.DashCard -> player.selectedDash = card.dash
            is UpgradeCard.ParryCard -> player.selectedParry = card.parry
            is UpgradeCard.StatCard -> player.addPermanentBuff(card.modifiers.mapKeys { it.key.godotName })
        }
        val fadeOut = runtime.createTween(uiNode).setTrans(TransitionType.SINE)
        fadeOut.tweenProperty({ upgradeWindow.contentAlpha.toDouble() }, { upgradeWindow.contentAlpha = it.toFloat() }, 0.0, 0.3)
        fadeOut.onFinished {
            upgradeWindow.hide()
            runtime.paused = false
            val after = rewardAfter
            rewardAfter = null
            runtime.createTimer(0.1, processAlways = false).onTimeout {
                rewardShowing = false
                after?.invoke()
                if (!rewardShowing) nextReward()
            }
        }
    }

    private fun doWarpSequence(target: LevelDoor) {
        val targetInst = instances[target.room] ?: return
        canWarp = false
        player.canTakeDmg = true
        warping = true
        targetInst.setActive(false)
        val fadeIn = runtime.createTween(mainBackground)
        fadeIn.tweenProperty({ blackAlpha }, { blackAlpha = it }, 1.0, 0.25)
        fadeIn.onFinished {
            player.body.position = target.def.arrival
            active?.setActive(false)
            enterRoom(targetInst)
            targetInst.markInside(player.position, PLAYER_RADIUS, PLAYER_HALF_SEGMENT)
            val fadeOut = runtime.createTween(mainBackground)
            fadeOut.tweenProperty({ blackAlpha }, { blackAlpha = it }, 0.0, 0.25)
            fadeOut.onFinished {
                targetInst.setActive(true)
                warping = false
                canWarp = true
            }
        }
    }

    private fun spawnDevEnemies(center: Vec2) {
        game.devEnemies?.split(';')?.map { it.trim() }?.filter { it.isNotEmpty() }?.forEach { entry ->
            val parts = entry.split('@')
            val type = EnemyType.entries.firstOrNull { it.godotName == parts[0] } ?: return@forEach
            val (dx, dy) = (parts.getOrNull(1) ?: "0,0").split(',').map { it.trim().toFloat() }
            enemies.spawn(type, currentLevel, Vec2(center.x + dx, center.y + dy), elite = if (parts.getOrNull(2) == "elite") Elite.of(type) else null)
        }
    }

    private fun playEnemySound(type: EnemyType, roll: Long) {
        val sound = when (type) {
            EnemyType.RAT -> "Music/Rat.mp3"
            EnemyType.PIGEON, EnemyType.PIGEON_KING -> "Music/Pigeon.mp3"
            EnemyType.MARSHMALLOW -> "Music/EnemySpawner.mp3"
            EnemyType.GHOST, EnemyType.KING_ROTTA -> return
            else -> if (roll in 0..2) "Music/CeTelefonAi.mp3" else "Music/Grunt.mp3"
        }
        game.playSfx(sound)
    }

    private fun enemyFrames(type: EnemyType): Array<TextureRegion>? {
        val looks = EnemyTypes.looks(type) ?: return null
        return enemyRegions.getOrPut(type) {
            val texture = game.texture(looks.texture)
            val fw = texture.width / looks.hframes
            val fh = texture.height / looks.vframes
            Array(looks.hframes * looks.vframes) { i ->
                TextureRegion(texture, (i % looks.hframes) * fw, (i / looks.hframes) * fh, fw, fh).apply { flip(false, true) }
            }
        }
    }

    private fun drawCentered(region: TextureRegion, cx: Float, cy: Float, scale: Float) {
        val w = region.regionWidth * scale
        val h = region.regionHeight * scale
        batch.draw(region, cx - w / 2, cy - h / 2, w, h)
    }

    private fun sineInOut(t: Double): Double = -(kotlin.math.cos(Math.PI * t) - 1) / 2

    private fun bob(elapsed: Double, limit: Double): Float {
        val t = elapsed % 2.0
        return (if (t < 1.0) limit * sineInOut(t) else limit * (1 - sineInOut(t - 1.0))).toFloat()
    }

    private fun drawEnemy(enemy: Enemy) {
        val s = enemy.sizeModifier.toFloat()
        val shape = enemy.shape
        val px = enemy.position.x
        val py = enemy.position.y
        if (enemy.buffSeconds > 0) {
            val a = (enemy.alpha * minOf(enemy.buffSeconds / 0.5, 1.0)).toFloat()
            batch.setColor(0.16f, 0.16f, 0.18f, 0.75f * a)
            batch.draw(circle, px - BUFF_AURA_RADIUS * s, py - BUFF_AURA_RADIUS * s, BUFF_AURA_RADIUS * 2 * s, BUFF_AURA_RADIUS * 2 * s)
            val inner = BUFF_AURA_RADIUS * s - 5f
            batch.setColor(0.72f, 0.72f, 0.74f, 0.85f * a)
            batch.draw(circle, px - inner, py - inner, inner * 2, inner * 2)
        }
        enemy.elite?.let {
            val c = if (it == Elite.GOLDEN) GOLDEN_AURA else SWIFT_AURA
            batch.setColor(c.r, c.g, c.b, c.a * enemy.alpha.toFloat())
            batch.draw(circle, px - AURA_RADIUS * s, py - AURA_RADIUS * s, AURA_RADIUS * 2 * s, AURA_RADIUS * 2 * s)
        }
        batch.setColor(1f, 1f, 1f, enemy.alpha.toFloat())
        if (enemy.type == EnemyType.KING_ROTTA) {
            drawCentered(regionFor(EnemyTypes.KING_SHADOW_TEXTURE), px, py + 120f * s, 2.6093745f * s)
            val frames = kingFrames ?: run {
                val t = game.texture(EnemyTypes.KING_TEXTURE)
                Array(2) { i -> TextureRegion(t, i * t.width / 2, 0, t.width / 2, t.height).apply { flip(false, true) } }.also { kingFrames = it }
            }
            drawCentered(frames[if (enemy.facesRight) 1 else 0], px, py + bob(enemy.elapsed, 5.0) * s, shape.spriteScale.toFloat() * s)
            drawCentered(regionFor(EnemyTypes.KING_CROWN_TEXTURE), px, py + (-139f + bob(enemy.elapsed, 10.0)) * s, 2.2916665f * s)
        } else {
            val frames = enemyFrames(enemy.type) ?: return
            val region = frames[enemy.frame.coerceIn(0, frames.size - 1)]
            if (enemy.isWindingUp) batch.setColor(1f, 0.35f, 0.35f, enemy.alpha.toFloat())
            drawCentered(region, px, py + shape.spriteOffsetY.toFloat() * s, shape.spriteScale.toFloat() * s)
            if (enemy.type == EnemyType.PIGEON_KING) drawCentered(regionFor(EnemyTypes.KING_CROWN_TEXTURE), px, py - 130f + bob(enemy.elapsed, 8.0), 2f)
        }
        if (enemy.healthBarAlpha > 0 && enemy.maxHp > 0) {
            val fill = (enemy.healthBarValue / enemy.maxHp).coerceIn(0.0, 1.0).toFloat()
            batch.setColor(1f, 0f, 0f, (enemy.healthBarAlpha * enemy.alpha).toFloat())
            batch.draw(game.ui.white, px + shape.barX.toFloat() * s, py + shape.barY.toFloat() * s, shape.barW.toFloat() * s * fill, shape.barH.toFloat() * s)
        }
        batch.setColor(1f, 1f, 1f, 1f)
    }

    private var kingFrames: Array<TextureRegion>? = null

    private fun drawEnemyProjectile(p: EnemyProjectile) {
        val kind = p.params.kind
        val region = projectileRegions.getOrPut(kind.texture) { flipped(game.texture(kind.texture)) }
        val w = region.regionWidth.toFloat()
        val h = region.regionHeight.toFloat()
        if (p.isHeld) {
            val share = p.heldShare.toFloat()
            val r = w / 2 * (0.5f + 0.5f * share) + 12f
            batch.setColor(1f, 0.2f, 0.15f, 0.35f + 0.5f * share)
            batch.draw(circle, p.x.toFloat() - r, p.y.toFloat() - r, r * 2, r * 2)
            batch.setColor(1f, 1f, 1f, 1f)
            drawCentered(region, p.x.toFloat(), p.y.toFloat(), 0.5f + 0.5f * share)
            return
        }
        batch.draw(region, p.x.toFloat() - w / 2, p.y.toFloat() - h / 2, w / 2, h / 2, w, h, 1f, 1f, Math.toDegrees(p.angle).toFloat() + kind.spriteRotationDeg.toFloat())
    }

    private fun spawnDevGround(center: Vec2) {
        val all: List<ItemDef> = Weapons.all + Consumables.all
        game.devGround?.split(';')?.map { it.trim() }?.filter { it.isNotEmpty() }?.forEach { entry ->
            val (id, offset) = entry.split('@').let { it[0] to it.getOrElse(1) { "0,0" } }
            val (dx, dy) = offset.split(',').map { it.trim().toFloat() }
            all.firstOrNull { it.id == id || it.name.equals(id, ignoreCase = true) }
                ?.let { player.interaction.spawn(GameItem(Vec2(center.x + dx, center.y + dy), it)) }
        }
    }

    private fun tapSlot(index: Int) {
        if (runtime.paused) return
        if (index == player.inventory.selected && player.heldItem is HeldConsumable) player.useHeldConsumable() else selectSlot(index)
    }

    private fun selectSlot(index: Int) {
        if (runtime.paused) return
        player.inventory.selected = index
    }

    private fun refreshInventory() {
        hud.setInventory(
            player.inventory.items.map { item ->
                when (item) {
                    is HeldWeapon -> item.def
                    is HeldConsumable -> item.def
                    null -> null
                }?.let { InventorySlot(it.icon, it.name, it.description) }
            },
            player.inventory.selected,
        )
    }

    private fun ammoText(): String? {
        val item = player.heldItem as? HeldWeapon ?: return null
        return when {
            item.ammoCapacity == -1 -> "Ammo: ∞"
            item.isReloading -> "Reloading..."
            else -> "Ammo: %d / %d".format(java.util.Locale.ROOT, item.currentAmmo, item.totalCapacity(player))
        }
    }

    private fun updateHealthUi() {
        hud.setStats(player.hp, player.stat("max_hp", player.maxHp), player.shield)
        runtime.createTween(mainBackground).setTrans(TransitionType.SINE).setEase(EaseType.OUT)
            .tweenProperty({ hud.hpBarValue }, { hud.hpBarValue = it }, player.hp, 0.2)
    }

    private fun togglePause() {
        if (isInTransition || rewardShowing || ended) return
        if (pauseView.isVisible) {
            resumeFromPause()
        } else if (!runtime.paused) {
            pauseView.setup(PlayerStatsText.format(player, currentLevel), isSaved = runs != null && currentLevel > 1, canFinish = score.isWon)
            pauseView.isVisible = true
            runtime.paused = true
        }
    }

    private var pauseRequested = false

    fun pauseWhenReady() {
        pauseRequested = true
    }

    private fun hideSettings() {
        settingsView.isVisible = false
    }

    private fun resumeFromPause() {
        settingsView.isVisible = false
        pauseView.isVisible = false
        runtime.paused = false
    }

    private fun toMainMenu() {
        runtime.paused = false
        game.showMainMenu()
    }

    override fun flushPhysicsQueries() {
        if (runtime.paused) return
        val inst = active
        if (inst != null && !warping) {
            val door = inst.doorEntered(player.position, PLAYER_RADIUS, PLAYER_HALF_SEGMENT)
            if (door != null && canWarp) door.connection?.let(::doWarpSequence)
        }
        player.bullets.flushPhysicsQueries()
        player.interaction.flushPhysicsQueries()
        enemies.flushPhysicsQueries()
    }

    override fun physicsProcess(delta: Double) {
        if (!runtime.paused) {
            if (!isInTransition) score.tick(delta)
            val p = player.body.position
            player.body.position = Vec2(
                p.x.coerceIn(camera.limitLeft + 40f, camera.limitRight - 40f),
                p.y.coerceIn(camera.limitTop + 40f, camera.limitBottom - 40f),
            )
            if (!warping) player.physicsProcess(actions, world, delta)
            player.bullets.physicsProcess(delta)
            if (!warping) enemies.physicsProcess(delta)
        }
        camera.update(player.position, delta.toFloat())
    }

    override fun process(delta: Double) {
        if (runtime.paused) return
        hitEffects.update(delta)
        if (!warping) {
            player.process(delta)
            enemies.process(delta)
        }
        if (actions.isJustPressed(Action.INTERACT)) player.interaction.interactPressed()
        player.interaction.process()
    }

    override fun draw() {
        view.clear()
        val shake = if (runtime.paused || !game.effects.screenShake) Vec2.ZERO else hitEffects.shakeOffset
        view.lookAt(Vec2(camera.screenCenter.x + shake.x, camera.screenCenter.y + shake.y))
        batch.projectionMatrix = view.camera.combined
        batch.begin()
        room?.let {
            val topLeft = Vec2(camera.screenTopLeft.x + shake.x, camera.screenTopLeft.y + shake.y)
            roomRenderer.drawSurroundings(batch, it, topLeft, view.width, view.height)
            roomRenderer.draw(batch, it, Vec2.ZERO, topLeft, view.width, view.height, skipVoid = true)
        }
        active?.let { inst ->
            val cone = regionFor(CONE_TEXTURE)
            for (r in inst.room.barricadeRects) batch.draw(cone, r.x, r.y, r.width, r.height)
            for (f in inst.fixtures) {
                val region = regionFor(f.kind.texture)
                batch.setColor(1f, 1f, 1f, f.alpha.toFloat())
                batch.draw(region, f.position.x - region.regionWidth / 2f, f.position.y - region.regionHeight / 2f)
                batch.setColor(1f, 1f, 1f, 1f)
            }
        }
        for (enemy in enemies.enemies) drawEnemy(enemy)
        for (p in enemies.projectiles) drawEnemyProjectile(p)
        for (item in player.interaction.items) {
            val region = itemRegions.getOrPut(item.def.icon) { flipped(game.texture(item.def.icon)) }
            batch.draw(region, item.x - region.regionWidth / 2f, item.y - region.regionHeight / 2f)
        }
        for (bullet in player.bullets.bullets) drawBullet(bullet)
        for (ghost in player.ghosts) {
            val c = Rgba.GHOST_GREY
            drawPlayerSprite(ghost.frame, ghost.position, ghost.scale, c.r, c.g, c.b, ghost.alpha)
        }
        val m = player.modulate
        drawPlayerSprite(player.animator.frame, player.position, player.spriteScale, m.r, m.g, m.b, m.a)
        batch.end()

        blackScreen.color.a = blackAlpha.toFloat()
        hud.setAmmo(ammoText())
        hud.miniMap.playerPosition = player.position
        hud.miniMap.isVisible = !runtime.paused
        val inter = player.interaction
        interactLabel.isVisible = inter.labelVisible && !runtime.paused
        if (interactLabel.isVisible) {
            if (interactLabel.text.toString() != inter.labelText) interactLabel.setText(inter.labelText)
            val topLeft = frameTopLeft
            val w = interactLabel.prefWidth
            val h = interactLabel.prefHeight
            val x = (player.position.x - topLeft.x - w / 2).coerceIn(0f, UiKit.VIEW_W - w)
            val y = (player.position.y - topLeft.y + 54f).coerceAtMost(UiKit.VIEW_H - h)
            interactLabel.godotBounds(x, y, w, h)
        }
        dashButton?.isVisible = !runtime.paused
        parryButton?.isVisible = !runtime.paused
        reloadButton?.isVisible = !runtime.paused
        interactButton?.isVisible = !runtime.paused
        layoutControls()
        stage.act(Gdx.graphics.deltaTime)
        stage.viewport.apply()
        drawDamageNumbers()
        stage.draw()
        aimInput.update(Gdx.graphics.deltaTime)
        stage.batch.begin()
        stick.draw(stage.batch, circle)
        aimInput.draw(stage.batch, circle)
        if (aimInput.isTouching && !runtime.paused) {
            val target = aimWorldPosition()
            val topLeft = frameTopLeft
            val view = stage.camera
            val halfW = view.viewportWidth / 2 - CROSSHAIR_SIZE / 2
            val halfH = view.viewportHeight / 2 - CROSSHAIR_SIZE / 2
            val shown = AimInput.keepInView(
                Vector2(player.position.x - topLeft.x, UiKit.VIEW_H - (player.position.y - topLeft.y)),
                Vector2(target.x - topLeft.x, UiKit.VIEW_H - (target.y - topLeft.y)),
                view.position.x - halfW, view.position.y - halfH, view.position.x + halfW, view.position.y + halfH,
            )
            stage.batch.setColor(1f, 1f, 1f, 1f)
            stage.batch.draw(crosshair, shown.x - CROSSHAIR_SIZE / 2, shown.y - CROSSHAIR_SIZE / 2, CROSSHAIR_SIZE, CROSSHAIR_SIZE)
        }
        stage.batch.end()
    }

    private fun drawDamageNumbers() {
        if (hitEffects.numbers.isEmpty()) return
        val topLeft = frameTopLeft
        stage.batch.projectionMatrix = stage.camera.combined
        stage.batch.begin()
        for (number in hitEffects.numbers) {
            val font = damageFonts.getValue(number.kind)
            font.color.a = number.alpha
            font.draw(stage.batch, number.text, number.x - topLeft.x - 100f, UiKit.VIEW_H - (number.y - topLeft.y), 200f, com.badlogic.gdx.utils.Align.center, false)
            font.color.a = 1f
        }
        stage.batch.end()
    }

    private fun drawBullet(bullet: Bullet) {
        val region = if (bullet.isMelee) {
            meleeRegions.getOrPut(bullet.weaponIcon ?: MELEE_TEXTURE) { flipped(game.texture(bullet.weaponIcon ?: MELEE_TEXTURE)) }
        } else rangedRegion
        val w = region.regionWidth.toFloat()
        val h = region.regionHeight.toFloat()
        val extra = if (bullet.isMelee) 90f else 0f
        batch.draw(region, bullet.x.toFloat() - w / 2, bullet.y.toFloat() - h / 2, w / 2, h / 2, w, h, 1f, 1f, Math.toDegrees(bullet.rotation).toFloat() + extra)
    }

    private fun flipped(texture: Texture) = TextureRegion(texture).apply { flip(false, true) }

    private fun regionFor(path: String) = itemRegions.getOrPut(path) { flipped(game.texture(path)) }

    private fun drawPlayerSprite(frameIndex: Int, at: Vec2, scale: Double, r: Double, g: Double, b: Double, a: Double) {
        val frame = playerFrames[frameIndex]
        val w = frame.regionWidth * scale.toFloat()
        val h = frame.regionHeight * scale.toFloat()
        batch.setColor(r.toFloat().coerceIn(0f, 1f), g.toFloat().coerceIn(0f, 1f), b.toFloat().coerceIn(0f, 1f), a.toFloat().coerceIn(0f, 1f))
        batch.draw(frame, at.x - w / 2f, at.y - h / 2f, w, h)
        batch.setColor(1f, 1f, 1f, 1f)
    }

    override fun show() {
        Gdx.input.inputProcessor = InputMultiplexer(stage, KeyboardInput(actions, ::togglePause, ::selectSlot), stick, aimInput)
    }

    override fun hide() {
        stick.releaseAll()
        aimInput.releaseAll()
        actions.releaseAll()
    }

    override fun pause() {
        savePlayedTime()
        stick.releaseAll()
        aimInput.releaseAll()
        actions.releaseAll()
        if (isInTransition) pauseRequested = true else if (!runtime.paused) togglePause()
    }

    override fun resize(width: Int, height: Int) {
        view.resize(width, height)
        camera.screenWidth = view.width
        camera.screenHeight = view.height
        camera.overscrollSide = OVERSCROLL_SIDE + (view.width - UiKit.VIEW_W) / 2
        camera.overscrollTop = (view.height - UiKit.VIEW_H) / 2
        camera.overscrollBottom = OVERSCROLL_BOTTOM + (view.height - UiKit.VIEW_H) / 2
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        batch.dispose()
        atlas.dispose()
        circle.dispose()
        crosshair.dispose()
        stage.dispose()
        settingsView.disposeTextures()
    }

    companion object {
        private const val TICK = (1.0 / 60).toFloat()
        private const val CONTROL_MARGIN = 24f
        private const val HUD_MARGIN_X = 40f
        private const val HUD_MARGIN_Y = 16f
        private const val OVERSCROLL_SIDE = 480f
        private const val OVERSCROLL_BOTTOM = 300f
        private const val HIT_VIBRATION_MS = 40
        private const val AURA_RADIUS = 46f
        private const val BUFF_AURA_RADIUS = 58f
        private val GOLDEN_AURA = Color(1f, 0.8f, 0.1f, 0.55f)
        private val SWIFT_AURA = Color(1f, 0.15f, 0.15f, 0.5f)
        private const val DEATH_VIBRATION_MS = 250
        private val CRITICAL_COLOR = Color(1f, 0.75f, 0.1f, 1f)
        private val PLAYER_DAMAGE_COLOR = Color(1f, 0.3f, 0.3f, 1f)
        private const val PUNCH_SLOT = 2
        private const val SLOTS_ABOVE_DASH = 20f
        private const val PLAYER_RADIUS = 30.0
        private const val PLAYER_HALF_SEGMENT = 12.5
        private const val CROSSHAIR_SIZE = 104f
        private val CROSSHAIR_COLOR = Color(0.2f, 1f, 0.3f, 1f)
        private const val CONE_TEXTURE = "cone.png"
        private const val RANGED_TEXTURE = "item/item_assets/bullet_player.png"
        private const val MELEE_TEXTURE = "item/item_assets/lines.png"
    }
}

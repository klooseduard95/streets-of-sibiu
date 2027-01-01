package ro.klooseduard.streetsofsibiu.logic.world

import ro.klooseduard.streetsofsibiu.logic.data.AttackParams
import ro.klooseduard.streetsofsibiu.logic.data.Elite
import ro.klooseduard.streetsofsibiu.logic.data.EnemyAttacks
import ro.klooseduard.streetsofsibiu.logic.data.EnemyStats
import ro.klooseduard.streetsofsibiu.logic.data.EnemyType
import ro.klooseduard.streetsofsibiu.logic.data.EnemyTypes
import ro.klooseduard.streetsofsibiu.logic.data.LevelRules
import ro.klooseduard.streetsofsibiu.logic.math.Vec2
import ro.klooseduard.streetsofsibiu.logic.nav.NavAgent
import ro.klooseduard.streetsofsibiu.logic.physics.BodyShape
import ro.klooseduard.streetsofsibiu.logic.physics.DVec
import ro.klooseduard.streetsofsibiu.logic.physics.DynamicCollider
import ro.klooseduard.streetsofsibiu.logic.physics.KinematicBody
import ro.klooseduard.streetsofsibiu.logic.physics.MotionMode
import ro.klooseduard.streetsofsibiu.logic.runtime.SceneNode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Enemy(
    val type: EnemyType,
    private val system: EnemySystem,
    base: EnemyStats,
    level: Int,
    spawnPos: Vec2?,
    val summoned: Boolean = false,
    val elite: Elite? = null,
) : SceneNode(parent = system.root) {
    var hp = base.hp; private set
    var maxHp = base.hp; private set
    var dmg = base.dmg; private set
    var walkSpeed = base.walkSpeed; private set
    private val baseDmgMult = base.dmgMult.toDouble()
    private var buffMult = baseDmgMult
    var buffSeconds = 0.0; private set
    val dmgMult: Double get() = if (buffSeconds > 0) buffMult else baseDmgMult
    val reach = base.reach
    val hitCooldown = base.hitCooldown
    val hitWindup = base.hitWindup
    var sizeModifier = base.sizeModifier; private set
    var visionRange = base.visionRange; private set

    val body: KinematicBody
    var isDead = false; private set
    var alpha = 1.0; private set
    var healthBarAlpha = 0.0; private set
    var healthBarValue = 0.0; private set
    var frame = 0; private set
    var agro = 0; private set
    var isIdle = false; private set
    var hitRangeDisabled = false; private set
    private var hitRangeInside = false

    private var row: Int? = null
    private var col: Int? = null
    private var currentTimeToFrame = 0

    private val agent: NavAgent
    val collider: DynamicCollider?
    val shape = EnemyTypes.shape(type)
    val isBasic = type == EnemyType.RAT || type == EnemyType.PIGEON || type == EnemyType.THIEF || type == EnemyType.CRIMINAL
    private val level = level
    var phase = 1; private set
    private var timeBetweenAttacks = 3.0
    private var chargeSpeed = 0.0
    private var chargeDx = 0.0
    private var chargeDy = 0.0
    var elapsed = 0.0; private set
    var isWindingUp = false; private set
    private var chargeHit = false
    private var ticksToRetarget = 0

    val position: Vec2 get() = body.position

    init {
        val random = system.runtime.random
        var start = Vec2(0f, 0f)
        val offsetRadius = random.randiRange(1, 5)
        val offsetAngle = Math.toRadians(random.randiRange(1, 360).toDouble())
        start = Vec2((offsetRadius * cos(offsetAngle)).toFloat(), (offsetRadius * sin(offsetAngle)).toFloat())
        if (spawnPos != null) start = spawnPos
        system.enemyCount++
        applyLevelScaling(level)
        rollForSize()
        hp *= LevelRules.endlessHpFactor(level)
        dmg *= LevelRules.endlessDamageFactor(level)
        if (elite != null) {
            hp *= elite.hpFactor
            walkSpeed *= elite.speedFactor
        }
        maxHp = hp
        healthBarValue = hp
        visionRange *= 10
        frame = when (type) {
            EnemyType.THIEF, EnemyType.CRIMINAL -> 5
            else -> 0
        }
        val bodyRadius = (shape.bodyRadius ?: 10.0) * sizeModifier
        body = KinematicBody(BodyShape(bodyRadius, bodyRadius * 2), start, MotionMode.FLOATING).also {
            it.wallMinSlideAngle = 0.0
            it.floorBlockOnWall = false
            it.owner = this
        }
        collider = shape.bodyRadius?.let { DynamicCollider(this, { body.position }, it * sizeModifier) }
        agent = NavAgent(system.query, { body.position })
        val runtime = system.runtime
        when (type) {
            EnemyType.GHOST -> runtime.createNodeTimer(this, 1.0, oneShot = false, autostart = true).onTimeout { ghostTick() }
            EnemyType.MARSHMALLOW -> {
                spawnMinions()
                runtime.createNodeTimer(this, hitCooldown, oneShot = false, autostart = true).onTimeout { if (!isDead) spawnMinions() }
            }
            EnemyType.KING_ROTTA -> {
                lateinit var timer: ro.klooseduard.streetsofsibiu.logic.runtime.NodeTimer
                timer = runtime.createNodeTimer(this, 1.0, oneShot = true, autostart = true).onTimeout { kingAttack(timer) }
            }
            EnemyType.PIGEON_KING -> {
                lateinit var timer: ro.klooseduard.streetsofsibiu.logic.runtime.NodeTimer
                timer = runtime.createNodeTimer(this, 1.5, oneShot = true, autostart = true).onTimeout { pigeonKingAct(timer) }
            }
            else -> runtime.createNodeTimer(this, 1.0, oneShot = false, autostart = true).onTimeout { agroCheck() }
        }
    }

    fun buff(mult: Double) {
        buffMult = mult
        buffSeconds = EnemyAttacks.GHOST_BUFF_SECONDS
    }

    private fun ghostTick() {
        if (isFreed || isDead) return
        val r = reach * sizeModifier
        for (other in system.enemies) {
            if (!other.isBasic || other.isFreed || other.isDead) continue
            val dx = (other.position.x - position.x).toDouble()
            val dy = (other.position.y - position.y).toDouble()
            if (sqrt(dx * dx + dy * dy) <= r + 10.0 * other.sizeModifier) {
                system.spawnProjectile(EnemyAttacks.GHOST_BUFF, atan2(dy, dx), EnemyAttacks.GHOST_BUFF_VALUE, position)
            }
        }
    }

    private fun spawnMinions() {
        val random = system.runtime.random
        system.onEnemySound(type, 0)
        val rng = random.randiRange(1, 10)
        val amount = if (rng <= 5) 2 else if (rng <= 8) 1 else 3
        repeat(amount) {
            val kind = if (random.randiRange(0, 1) == 0) EnemyType.RAT else EnemyType.PIGEON
            val angle = Math.toRadians(random.randiRange(1, 360).toDouble())
            val pos = Vec2((position.x + reach * cos(angle)).toFloat(), (position.y + reach * sin(angle)).toFloat())
            system.spawn(kind, level, pos, summoned = true)
        }
    }

    private fun kingAttack(timer: ro.klooseduard.streetsofsibiu.logic.runtime.NodeTimer) {
        if (isFreed) return
        val random = system.runtime.random
        if (hp <= maxHp / 2 && phase < 2) {
            timeBetweenAttacks = 2.0
            phase = 2
            for (i in 0 until 6) {
                val a = Math.toRadians(60.0 * i)
                system.spawn(EnemyType.RAT, level, Vec2((position.x + 50 * cos(a)).toFloat(), (position.y + 50 * sin(a)).toFloat()))
            }
        }
        if (random.randiRange(1, 10) <= 3) {
            val p = system.player.position
            val dx = (p.x - position.x).toDouble()
            val dy = (p.y - position.y).toDouble()
            val len = sqrt(dx * dx + dy * dy)
            chargeDx = if (len > 0) dx / len else 0.0
            chargeDy = if (len > 0) dy / len else 0.0
            chargeSpeed = 1500.0
            system.runtime.createTween(this).tweenProperty({ chargeSpeed }, { chargeSpeed = it }, 0.0, 0.7)
            timer.start(1.0)
        } else {
            shotgun()
            timer.start(timeBetweenAttacks)
        }
    }

    private fun pigeonKingAct(timer: ro.klooseduard.streetsofsibiu.logic.runtime.NodeTimer) {
        if (isFreed || isDead) return
        if (hp <= maxHp / 2) phase = 2
        val flock = system.enemies.count { it.type == EnemyType.PIGEON && !it.isDead }
        if (flock <= PIGEON_KING_MAX_FLOCK - PIGEON_KING_FLOCK && system.runtime.random.randiRange(1, 10) <= 4) {
            system.onEnemySound(type, 0)
            for (i in 0 until PIGEON_KING_FLOCK) {
                val a = Math.toRadians(360.0 / PIGEON_KING_FLOCK * i)
                system.spawn(EnemyType.PIGEON, level, Vec2((position.x + 50 * cos(a)).toFloat(), (position.y + 50 * sin(a)).toFloat()), summoned = true)
            }
            timer.start(if (phase == 1) 2.5 else 1.5)
        } else {
            swoop(if (phase == 1) 1 else 2)
            timer.start(if (phase == 1) 3.0 else 4.0)
        }
    }

    private fun swoop(times: Int) {
        if (isFreed || isDead) return
        val p = system.player.position
        val dx = (p.x - position.x).toDouble()
        val dy = (p.y - position.y).toDouble()
        val len = sqrt(dx * dx + dy * dy)
        chargeDx = if (len > 0) dx / len else 0.0
        chargeDy = if (len > 0) dy / len else 0.0
        isWindingUp = true
        system.onEnemySound(type, 0)
        system.runtime.createTimer(hitWindup, processAlways = false).onTimeout {
            if (isFreed || isDead) return@onTimeout
            isWindingUp = false
            chargeHit = false
            chargeSpeed = PIGEON_KING_CHARGE
            val tween = system.runtime.createTween(this)
            tween.tweenProperty({ chargeSpeed }, { chargeSpeed = it }, 0.0, 0.8)
            tween.onFinished { if (times > 1) swoop(times - 1) }
        }
    }

    private fun pigeonKingPhysics(delta: Double) {
        animate()
        currentTimeToFrame += 1
        if (isDead || isWindingUp) {
            body.velocity = DVec.ZERO
            return
        }
        if (chargeSpeed > 0) {
            val speed = chargeSpeed * system.player.slownEnemy
            body.velocity = DVec(chargeDx * speed, chargeDy * speed)
            body.moveAndSlide(system.world, delta)
            if (!chargeHit && speed > 0 && system.playerOverlapsCircle(position.x.toDouble(), position.y.toDouble(), shape.hitboxRadius * sizeModifier * 0.8)) {
                chargeHit = true
                system.player.takeDmg(dmg, 0.5)
            }
            return
        }
        if (ticksToRetarget-- <= 0) {
            ticksToRetarget = 30
            agent.setTarget(system.player.position)
        }
        pathFind(delta)
    }

    private fun orbWave(offsets: List<Double>) {
        if (isFreed || isDead) return
        val p = system.player.position
        val dx = (p.x - position.x).toDouble()
        val dy = (p.y - position.y).toDouble()
        val main = atan2(dy, dx)
        val radius = (sqrt(dx * dx + dy * dy) - EnemyAttacks.KING_RING_GAP).coerceIn(EnemyAttacks.KING_RING_SMALLEST, EnemyAttacks.KING_RING_RADIUS)
        for (k in offsets) {
            val angle = main + Math.toRadians(EnemyAttacks.KING_RING_SPREAD * k)
            system.spawnHeldProjectile(EnemyAttacks.KING_RING_ORB, angle, dmg * dmgMult, this, radius, EnemyAttacks.KING_RING_HOLD)
        }
    }

    private fun shotgun() {
        if (phase == 1) {
            orbWave(listOf(-1.0, 0.0, 1.0))
        } else {
            orbWave(listOf(-2.0, -1.0, 0.0, 1.0, 2.0))
            system.runtime.createTimer(EnemyAttacks.KING_SECOND_WAVE, processAlways = false).onTimeout { orbWave(listOf(-1.5, -0.5, 0.5, 1.5)) }
        }
    }

    val facesRight: Boolean get() = position.x < system.player.position.x

    private fun applyLevelScaling(level: Int) {
        val n = level - 1
        when (type) {
            EnemyType.RAT -> { hp += 3 * n; dmg += 1 * n }
            EnemyType.PIGEON -> { hp += 2 * n; dmg += 1 * n }
            EnemyType.THIEF -> { hp += 3 * n; dmg += 1.5 * n }
            EnemyType.CRIMINAL -> { hp += 3 * n; dmg += 1.5 * n }
            else -> {}
        }
    }

    private fun rollForSize() {
        val random = system.runtime.random
        if (sizeModifier == 1.0) {
            val rng = random.randiRange(1, 100)
            if (rng <= 10) {
                return
            } else if (rng <= 85) {
                sizeModifier = 1.25
                hp += 20.0 / 100 * hp
                dmg += 10.0 / 100 * dmg
            } else {
                sizeModifier = 1.5
                hp += 40.0 / 100 * hp
                dmg += 20.0 / 100 * dmg
            }
        }
        if (sizeModifier == 1.25) {
            val rng = random.randiRange(1, 100)
            if (rng <= 85) {
                return
            } else {
                sizeModifier = 1.5
                hp += 30.0 / 100 * hp
                dmg += 15.0 / 100 * dmg
            }
        }
    }

    fun physicsProcess(delta: Double) {
        if (isFreed) return
        elapsed += delta
        buffSeconds = maxOf(buffSeconds - delta, 0.0)
        if (type == EnemyType.KING_ROTTA) {
            body.velocity = DVec(chargeDx * chargeSpeed, chargeDy * chargeSpeed)
            body.moveAndSlide(system.world, delta)
            return
        }
        if (type == EnemyType.PIGEON_KING) {
            pigeonKingPhysics(delta)
            return
        }
        if (!isBasic) return
        animate()
        currentTimeToFrame += 1
        if (!isIdle) pathFind(delta)
    }

    private fun pathFind(delta: Double) {
        val next = agent.nextPathPosition()
        val dx = (next.x - body.position.x).toDouble()
        val dy = (next.y - body.position.y).toDouble()
        val len = sqrt(dx * dx + dy * dy)
        val speed = walkSpeed * system.player.slownEnemy
        body.velocity = if (len > 0) DVec(dx / len * speed, dy / len * speed) else DVec.ZERO
        body.moveAndSlide(system.world, delta)
    }

    private fun animate() {
        val v = body.velocity
        val moving = v.x != 0.0 || v.y != 0.0
        when (type) {
            EnemyType.RAT -> if (moving && currentTimeToFrame > TIME_TO_FRAME) {
                col = if (v.x > 0) 1 else 0
                row = if (row == 1) 0 else 1
                frame = row!! * 2 + col!!
                currentTimeToFrame = 0
            }
            EnemyType.PIGEON, EnemyType.PIGEON_KING -> if (currentTimeToFrame > TIME_TO_FRAME) {
                col = if (v.x > 0) 1 else 0
                row = if (row == 1) 0 else 1
                frame = row!! * 2 + col!!
                currentTimeToFrame = 0
            }
            EnemyType.THIEF, EnemyType.CRIMINAL -> if (moving && currentTimeToFrame > TIME_TO_FRAME) {
                row = if (v.x >= 0) {
                    if (v.y >= 0) { if (v.x > v.y) 3 else 1 } else { if (v.x > abs(v.y)) 3 else 0 }
                } else {
                    if (v.y >= 0) { if (abs(v.x) > v.y) 2 else 1 } else { if (abs(v.x) > abs(v.y)) 2 else 0 }
                }
                col = if (col == 0) 1 else 0
                frame = row!! * 3 + col!!
                currentTimeToFrame = 0
            } else if (!moving) {
                if (row == null || row == 0) row = 1
                col = 2
                currentTimeToFrame = 0
                frame = row!! * 3 + col!!
            }
            else -> {}
        }
    }

    private fun agroCheck() {
        if (isFreed) return
        val player = system.player
        val inRange = system.playerOverlapsCircle(position.x.toDouble(), position.y.toDouble(), visionRange * sizeModifier)
        val hasSight = inRange && hasLineOfSight()
        if (hasSight) {
            agro += (11 - agro) / 3
            isIdle = false
        } else if (agro > 0) {
            agro -= 1
        } else {
            isIdle = true
        }
        if (agro > 0 && inRange) agent.setTarget(player.position)
    }

    private fun hasLineOfSight(): Boolean {
        val p = system.player.position
        val dx = (p.x - position.x).toDouble()
        val dy = (p.y - position.y).toDouble()
        if (sqrt(dx * dx + dy * dy) > visionRange) return false
        return system.firstHitIsPlayer(position, p, this)
    }

    fun takeDamage(amount: Double, isCritical: Boolean = false) {
        if (hp > 0) {
            system.onEnemyHit(this, amount, isCritical)
            hp -= amount
            if (hp <= 0) {
                hp = 0.0
                die()
            }
            updateHealthBar()
        }
    }

    private fun updateHealthBar() {
        if (healthBarValue == maxHp) healthBarAlpha = 1.0
        val tween = system.runtime.createTween(this)
        tween.tweenProperty({ healthBarValue }, { healthBarValue = it }, hp, 0.4)
    }

    private fun die() {
        isDead = true
        system.onEnemyKilled(this)
        system.enemyCount--
        dmg = 0.0
        walkSpeed = 0.0
        val tween = system.runtime.createTween(this)
        tween.tweenProperty({ alpha }, { alpha = it }, 0.0, 0.3)
        tween.onFinished { system.remove(this) }
    }

    internal fun flushHitRange() {
        if (isFreed || type == EnemyType.GHOST) return
        val overlapping = !hitRangeDisabled && system.playerOverlapsCircle(position.x.toDouble(), position.y.toDouble(), reach * sizeModifier)
        if (overlapping && !hitRangeInside) {
            hitRangeInside = true
            attack()
        } else if (!overlapping) {
            hitRangeInside = false
        }
    }

    private fun attack() {
        if (isDead) return
        val runtime = system.runtime
        runtime.callDeferred { hitRangeDisabled = true }
        val auxSpeed = walkSpeed
        walkSpeed = 0.0
        runtime.createTimer(hitWindup, processAlways = false).onTimeout {
            if (isFreed) return@onTimeout
            val target = system.player.position
            val angle = atan2((target.y - position.y).toDouble(), (target.x - position.x).toDouble())
            val params: AttackParams = EnemyAttacks.forType(type) ?: return@onTimeout
            system.spawnProjectile(params, angle, dmg * dmgMult, position)
            val roll = if (type == EnemyType.THIEF || type == EnemyType.CRIMINAL) runtime.random.randi() % 10 else 0L
            system.onEnemySound(type, roll)
            runtime.createTimer(hitCooldown, processAlways = false).onTimeout {
                if (isFreed) return@onTimeout
                runtime.callDeferred { hitRangeDisabled = false }
                walkSpeed = auxSpeed
            }
        }
    }

    companion object {
        const val TIME_TO_FRAME = 15
        const val PIGEON_KING_FLOCK = 3
        const val PIGEON_KING_MAX_FLOCK = 6
        const val PIGEON_KING_CHARGE = 1400.0

        fun statsFor(type: EnemyType): EnemyStats = EnemyTypes.of(type)
    }
}

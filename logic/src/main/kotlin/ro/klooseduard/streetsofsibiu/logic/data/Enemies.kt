package ro.klooseduard.streetsofsibiu.logic.data

enum class EnemyType(val godotName: String) {
    RAT("rat"), PIGEON("pigeon"), THIEF("thief"), CRIMINAL("criminal"),
    GHOST("ghost"), MARSHMALLOW("marshmallow"), KING_ROTTA("king_rotta"),
    PIGEON_KING("pigeon_king"),
}

data class EnemyStats(
    val type: EnemyType,
    val visionRange: Double = 300.0,
    val hp: Double = 100.0,
    val dmg: Double = 5.0,
    val walkSpeed: Double = 50.0,
    val reach: Double = 50.0,
    val hitCooldown: Double = 0.2,
    val hitWindup: Double = 0.1,
    val sizeModifier: Double = 1.0,
    val dmgMult: Int = 1,
)

object EnemyTypes {
    val RAT = EnemyStats(EnemyType.RAT, hp = 10.0, walkSpeed = 300.0, hitCooldown = 0.7)
    val PIGEON = EnemyStats(EnemyType.PIGEON, hp = 5.0, dmg = 2.0, walkSpeed = 400.0, reach = 75.0, hitCooldown = 0.4)
    val THIEF = EnemyStats(EnemyType.THIEF, hp = 30.0, walkSpeed = 300.0, reach = 300.0, hitCooldown = 0.9, sizeModifier = 1.25)
    val CRIMINAL = EnemyStats(
        EnemyType.CRIMINAL, hp = 60.0, dmg = 20.0, walkSpeed = 250.0, reach = 100.0,
        hitCooldown = 1.5, hitWindup = 0.4, sizeModifier = 1.5,
    )
    val GHOST = EnemyStats(
        EnemyType.GHOST, visionRange = 0.0, hp = 30.0, dmg = 0.0, walkSpeed = 0.0, reach = 300.0,
        hitCooldown = 0.0, hitWindup = 0.0, sizeModifier = 1.5,
    )
    val MARSHMALLOW = EnemyStats(
        EnemyType.MARSHMALLOW, visionRange = 0.0, hp = 60.0, dmg = 0.0, walkSpeed = 0.0,
        hitCooldown = 10.0, hitWindup = 0.0, sizeModifier = 1.5,
    )
    val KING_ROTTA = EnemyStats(
        EnemyType.KING_ROTTA, visionRange = 0.0, hp = 2000.0, dmg = 40.0, walkSpeed = 0.0, reach = 0.0,
        hitCooldown = 10.0, hitWindup = 0.0, sizeModifier = 1.5,
    )
    val PIGEON_KING = EnemyStats(
        EnemyType.PIGEON_KING, visionRange = 0.0, hp = 300.0, dmg = 15.0, walkSpeed = 110.0, reach = 0.0,
        hitCooldown = 0.0, hitWindup = 0.6, sizeModifier = 2.5,
    )

    fun of(type: EnemyType): EnemyStats = when (type) {
        EnemyType.RAT -> RAT
        EnemyType.PIGEON -> PIGEON
        EnemyType.THIEF -> THIEF
        EnemyType.CRIMINAL -> CRIMINAL
        EnemyType.GHOST -> GHOST
        EnemyType.MARSHMALLOW -> MARSHMALLOW
        EnemyType.KING_ROTTA -> KING_ROTTA
        EnemyType.PIGEON_KING -> PIGEON_KING
    }

    data class Looks(val texture: String, val hframes: Int, val vframes: Int, val initialFrame: Int)

    fun looks(type: EnemyType): Looks? = when (type) {
        EnemyType.RAT -> Looks("enemy/enemy_assets/Rat Spritesheet.png", 2, 2, 0)
        EnemyType.PIGEON, EnemyType.PIGEON_KING -> Looks("enemy/enemy_assets/PigeonSpritesheet.png", 2, 2, 0)
        EnemyType.THIEF -> Looks("enemy/enemy_assets/thiefAssets.png", 3, 4, 5)
        EnemyType.CRIMINAL -> Looks("enemy/enemy_assets/criminalAssets.png", 3, 4, 5)
        EnemyType.MARSHMALLOW -> Looks("enemy/enemy_assets/manhole.png", 1, 1, 0)
        EnemyType.GHOST -> Looks("enemy/enemy_assets/ghost.png", 1, 1, 0)
        EnemyType.KING_ROTTA -> null
    }

    data class Shape(
        val hitboxRadius: Double,
        val bodyRadius: Double?,
        val spriteScale: Double,
        val spriteOffsetY: Double,
        val barX: Double,
        val barY: Double,
        val barW: Double,
        val barH: Double,
    )

    fun shape(type: EnemyType): Shape = when (type) {
        EnemyType.GHOST -> Shape(21.264227, null, 1.0, -6.8480043, -36.36526, 23.14153, 35.8849324 * 2.0300024, 3.955016 * 2.0300024)
        EnemyType.MARSHMALLOW -> Shape(33.38165, null, 0.4657585, 0.0, -30.0, 35.0, 18.0 * 3.2244675, 2.0 * 3.2244675)
        EnemyType.KING_ROTTA -> Shape(146.5776, 103.04368, 2.0949874, 0.0, -134.00002, 171.0, 270.0, 30.0)
        else -> Shape(27.0, 10.0, 1.0, 0.0, -38.0, 19.0, 76.5, 8.5)
    }

    const val KING_TEXTURE = "enemy/enemy_assets/KingRotta.png"
    const val KING_CROWN_TEXTURE = "enemy/enemy_assets/floating_crown.png"
    const val KING_SHADOW_TEXTURE = "enemy/enemy_assets/rat_shadow.png"

    data class LevelScaling(val hpPerLevel: Double, val dmgPerLevel: Double)

    fun levelScaling(type: EnemyType): LevelScaling? = when (type) {
        EnemyType.RAT -> LevelScaling(3.0, 1.0)
        EnemyType.PIGEON -> LevelScaling(2.0, 1.0)
        EnemyType.THIEF -> LevelScaling(3.0, 1.5)
        EnemyType.CRIMINAL -> LevelScaling(3.0, 1.5)
        else -> null
    }
}

enum class AttackKind(val godotName: String, val texture: String, val spriteRotationDeg: Double, val width: Double, val height: Double) {
    BASIC_SLASH("BASIC_SLASH", "enemy/enemy_projectile/enemy_projectile_assets/claw.png", 45.0, 128.0, 120.0),
    BASIC_BULLET("BASIC_BULLET", "enemy/enemy_projectile/enemy_projectile_assets/bullet.png", 0.0, 70.0, 30.0),
    KING_ROTTA_BULLET("KING_ROTTA_BULLET", "enemy/enemy_projectile/enemy_projectile_assets/the_orb.png", 0.0, 100.0, 100.0),
    GHOST_BULLET("GHOST_BULLET", "enemy/enemy_projectile/enemy_projectile_assets/the_orb_GHOST.png", 0.0, 100.0, 100.0),
    CRIMINAL_SLASH("CRIMINAL_SLASH", "item/item_assets/item icons/knife.png", 90.0, 100.0, 100.0),
}

data class AttackParams(val kind: AttackKind, val travelTime: Double, val speedPerTick: Double, val piercing: Boolean, val isSupport: Boolean)

object EnemyAttacks {
    val SLASH = AttackParams(AttackKind.BASIC_SLASH, 0.1, 0.0, piercing = true, isSupport = false)
    val THIEF_BULLET = AttackParams(AttackKind.BASIC_BULLET, 6.0, 7.0, piercing = false, isSupport = false)
    val CRIMINAL_SLASH = AttackParams(AttackKind.CRIMINAL_SLASH, 0.5, 5.0, piercing = false, isSupport = false)
    val KING_ORB = AttackParams(AttackKind.KING_ROTTA_BULLET, 4.0, 30.0, piercing = false, isSupport = false)
    val GHOST_BUFF = AttackParams(AttackKind.GHOST_BULLET, 2.0, 4.0, piercing = true, isSupport = true)
    val KING_RING_ORB = KING_ORB.copy(speedPerTick = 14.0)
    const val KING_RING_SMALLEST = 200.0
    const val KING_RING_GAP = 120.0
    const val KING_RING_RADIUS = 320.0
    const val KING_RING_HOLD = 0.8
    const val KING_RING_SPREAD = 45.0
    const val KING_SECOND_WAVE = 0.9
    const val GHOST_BUFF_VALUE = 1.3
    const val GHOST_BUFF_SECONDS = 3.0

    fun forType(type: EnemyType): AttackParams? = when (type) {
        EnemyType.RAT, EnemyType.PIGEON -> SLASH
        EnemyType.THIEF -> THIEF_BULLET
        EnemyType.CRIMINAL -> CRIMINAL_SLASH
        EnemyType.KING_ROTTA -> KING_ORB
        EnemyType.GHOST -> GHOST_BUFF
        EnemyType.MARSHMALLOW, EnemyType.PIGEON_KING -> null
    }
}

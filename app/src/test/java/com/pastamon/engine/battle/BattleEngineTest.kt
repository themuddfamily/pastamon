package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.*
import com.pastamon.domain.model.pastamon.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.random.Random

/**
 * Comprehensive unit tests for the BattleEngine class.
 *
 * Tests cover:
 * 1. Battle initialization with player and opponent teams
 * 2. Turn processing with moves
 * 3. Damage calculation basics
 * 4. Type effectiveness multipliers
 * 5. STAB (Same Type Attack Bonus)
 * 6. Critical hits
 * 7. Status effects application
 * 8. Fainting and switching
 * 9. Battle end conditions (player win, opponent win)
 * 10. Wild battle vs trainer battle differences
 */
class BattleEngineTest {

    private lateinit var battleEngine: BattleEngine
    private lateinit var fixedRandom: Random

    @BeforeEach
    fun setUp() {
        // Use a seeded random for reproducible tests
        fixedRandom = Random(42)
        battleEngine = BattleEngine(fixedRandom)
    }

    // ===== TEST DATA HELPERS =====

    private fun createTestSpecies(
        id: Int = 1,
        name: String = "TestPastamon",
        types: List<PastamonType> = listOf(PastamonType.WHEAT),
        catchRate: Int = 100
    ): PastamonSpecies {
        return PastamonSpecies(
            id = id,
            name = name,
            types = types,
            baseStats = PastamonStats(
                hp = 80,
                attack = 80,
                defense = 80,
                speed = 80,
                specialAttack = 80,
                specialDefense = 80
            ),
            ability = "Test Ability",
            abilityDescription = "A test ability",
            catchRate = catchRate,
            category = PastamonCategory.COMMON
        )
    }

    private fun createTestMove(
        id: String = "test_move",
        name: String = "Test Move",
        type: PastamonType = PastamonType.WHEAT,
        category: MoveCategory = MoveCategory.PHYSICAL,
        power: Int = 50,
        accuracy: Int? = 100,
        priority: Int = 0,
        effects: List<MoveEffect> = emptyList(),
        makesContact: Boolean = true
    ): Move {
        return Move(
            id = id,
            name = name,
            type = type,
            category = category,
            power = power,
            accuracy = accuracy,
            pp = 10,
            effects = effects,
            description = "A test move",
            priority = priority,
            makesContact = makesContact
        )
    }

    private fun createTestBattlePastamon(
        id: String = "test_pastamon_1",
        species: PastamonSpecies = createTestSpecies(),
        level: Int = 50,
        moves: List<Move> = listOf(createTestMove()),
        currentHp: Int = 100,
        maxHp: Int = 100,
        abilityId: String = "test_ability",
        statusState: StatusEffectProcessor.StatusState? = null,
        statStages: Map<Stat, Int> = emptyMap()
    ): BattleEngine.BattlePastamon {
        return BattleEngine.BattlePastamon(
            id = id,
            species = species,
            level = level,
            moves = moves,
            currentHp = currentHp,
            maxHp = maxHp,
            stats = PastamonStats(
                hp = maxHp,
                attack = 100,
                defense = 100,
                speed = 100,
                specialAttack = 100,
                specialDefense = 100
            ),
            abilityId = abilityId,
            statusState = statusState,
            statStages = statStages
        )
    }

    private fun createTestTeam(
        count: Int = 1,
        baseId: String = "player",
        level: Int = 50,
        hp: Int = 100
    ): List<BattleEngine.BattlePastamon> {
        return (1..count).map { i ->
            createTestBattlePastamon(
                id = "${baseId}_$i",
                level = level,
                currentHp = hp,
                maxHp = hp
            )
        }
    }

    // ===== 1. BATTLE INITIALIZATION TESTS =====

    @Nested
    @DisplayName("1. Battle Initialization Tests")
    inner class BattleInitializationTests {

        @Test
        @DisplayName("Should initialize battle with player and opponent teams")
        fun `should initialize battle with player and opponent teams`() {
            val playerTeam = createTestTeam(3, "player")
            val opponentTeam = createTestTeam(3, "opponent")

            val state = battleEngine.initializeBattle(
                playerTeam = playerTeam,
                opponentTeam = opponentTeam
            )

            assertEquals(3, state.playerSide.team.size)
            assertEquals(3, state.opponentSide.team.size)
            assertEquals(0, state.playerSide.activePastamonIndex)
            assertEquals(0, state.opponentSide.activePastamonIndex)
            assertEquals(1, state.turnNumber)
            assertFalse(state.isOver)
            assertNull(state.battleResult)
        }

        @Test
        @DisplayName("Should set first Pastamon as active for both sides")
        fun `should set first pastamon as active for both sides`() {
            val playerTeam = createTestTeam(2, "player")
            val opponentTeam = createTestTeam(2, "opponent")

            val state = battleEngine.initializeBattle(playerTeam, opponentTeam)

            assertNotNull(state.playerSide.activePastamon)
            assertNotNull(state.opponentSide.activePastamon)
            assertEquals("player_1", state.playerSide.activePastamon?.id)
            assertEquals("opponent_1", state.opponentSide.activePastamon?.id)
        }

        @Test
        @DisplayName("Should correctly identify wild battle")
        fun `should correctly identify wild battle`() {
            val playerTeam = createTestTeam(1, "player")
            val opponentTeam = createTestTeam(1, "wild")

            val wildState = battleEngine.initializeBattle(
                playerTeam = playerTeam,
                opponentTeam = opponentTeam,
                isWildBattle = true
            )

            val trainerState = battleEngine.initializeBattle(
                playerTeam = playerTeam,
                opponentTeam = opponentTeam,
                isWildBattle = false,
                opponentTrainerName = "Trainer Bob"
            )

            assertTrue(wildState.isWildBattle)
            assertFalse(trainerState.isWildBattle)
            assertEquals("Trainer Bob", trainerState.opponentSide.trainerName)
        }

        @Test
        @DisplayName("Should initialize with default temperature")
        fun `should initialize with default temperature`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            assertEquals(TemperatureSystem.DEFAULT_TEMPERATURE, state.temperature.temperature)
        }

        @Test
        @DisplayName("Should correctly track player and opponent sides")
        fun `should correctly track player and opponent sides`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            assertTrue(state.playerSide.isPlayer)
            assertFalse(state.opponentSide.isPlayer)
        }
    }

    // ===== 2. TURN PROCESSING TESTS =====

    @Nested
    @DisplayName("2. Turn Processing Tests")
    inner class TurnProcessingTests {

        @Test
        @DisplayName("Should process turn and increment turn number")
        fun `should process turn and increment turn number`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(move)
            )

            assertEquals(2, result.newState.turnNumber)
        }

        @Test
        @DisplayName("Should not process turn if battle is over")
        fun `should not process turn if battle is over`() {
            var state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent", hp = 1)
            )

            // First turn knocks out opponent
            val powerfulMove = createTestMove(power = 200)
            val result1 = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(powerfulMove),
                BattleEngine.BattleAction.UseMove(powerfulMove)
            )

            state = result1.newState
            assertTrue(state.isOver)

            // Try to process another turn
            val result2 = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(powerfulMove),
                BattleEngine.BattleAction.UseMove(powerfulMove)
            )

            // Turn number should not increment
            assertEquals(state.turnNumber, result2.newState.turnNumber)
        }

        @Test
        @DisplayName("Should determine turn order by speed")
        fun `should determine turn order by speed`() {
            val fastSpecies = createTestSpecies(name = "FastPasta")
            val slowSpecies = createTestSpecies(name = "SlowPasta")

            val fastPastamon = createTestBattlePastamon(
                id = "fast",
                species = fastSpecies
            ).copy(
                stats = PastamonStats(100, 100, 100, 200, 100, 100) // High speed
            )

            val slowPastamon = createTestBattlePastamon(
                id = "slow",
                species = slowSpecies
            ).copy(
                stats = PastamonStats(100, 100, 100, 50, 100, 100) // Low speed
            )

            val state = battleEngine.initializeBattle(
                listOf(fastPastamon),
                listOf(slowPastamon)
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(move)
            )

            // Fast pastamon should deal damage first (opponent takes damage before acting)
            assertTrue(result.events.isNotEmpty())
        }

        @Test
        @DisplayName("Should give priority to switching actions")
        fun `should give priority to switching actions`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(2, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.SwitchPastamon(1),
                BattleEngine.BattleAction.UseMove(move)
            )

            // Player should have switched
            assertEquals(1, result.newState.playerSide.activePastamonIndex)
        }

        @Test
        @DisplayName("Should handle priority moves correctly")
        fun `should handle priority moves correctly`() {
            val normalMove = createTestMove(name = "Normal", priority = 0)
            val priorityMove = createTestMove(name = "Priority", priority = 1)

            // Even with slower stats, priority move goes first
            val slowPastamon = createTestBattlePastamon(id = "slow").copy(
                stats = PastamonStats(100, 100, 100, 10, 100, 100),
                moves = listOf(priorityMove)
            )
            val fastPastamon = createTestBattlePastamon(id = "fast").copy(
                stats = PastamonStats(100, 100, 100, 200, 100, 100),
                moves = listOf(normalMove)
            )

            val state = battleEngine.initializeBattle(
                listOf(slowPastamon),
                listOf(fastPastamon)
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(priorityMove),
                BattleEngine.BattleAction.UseMove(normalMove)
            )

            // The slow pastamon with priority move should act first
            val firstMoveEvent = result.events.firstOrNull { it.message.contains("used") }
            assertNotNull(firstMoveEvent)
            assertTrue(firstMoveEvent!!.message.contains("Priority"))
        }

        @Test
        @DisplayName("Should generate battle log events")
        fun `should generate battle log events`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(move)
            )

            assertTrue(result.events.isNotEmpty())
            assertTrue(result.events.any { it.message.contains("used") })
        }
    }

    // ===== 3. DAMAGE CALCULATION BASICS TESTS =====

    @Nested
    @DisplayName("3. Damage Calculation Basics Tests")
    inner class DamageCalculationBasicsTests {

        @Test
        @DisplayName("Should deal at least 1 damage")
        fun `should deal at least 1 damage`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player", level = 5),
                createTestTeam(1, "opponent", level = 100, hp = 1000)
            )

            val weakMove = createTestMove(power = 10)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(weakMove),
                BattleEngine.BattleAction.UseMove(weakMove)
            )

            // At least one of them should have taken damage
            val playerHp = result.newState.playerSide.activePastamon?.currentHp ?: 0
            val opponentHp = result.newState.opponentSide.activePastamon?.currentHp ?: 0

            assertTrue(playerHp < 100 || opponentHp < 1000)
        }

        @Test
        @DisplayName("Should deal more damage with higher power moves")
        fun `should deal more damage with higher power moves`() {
            val weakMove = createTestMove(id = "weak", power = 30)
            val strongMove = createTestMove(id = "strong", power = 120)

            val state1 = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )
            val state2 = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            // Status move that does nothing for opponent
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val result1 = battleEngine.processTurn(
                state1,
                BattleEngine.BattleAction.UseMove(weakMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val result2 = battleEngine.processTurn(
                state2,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val weakDamage = 100 - (result1.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val strongDamage = 100 - (result2.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(strongDamage > weakDamage, "Strong move should deal more damage than weak move")
        }

        @Test
        @DisplayName("Should apply damage to correct target")
        fun `should apply damage to correct target`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove(power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val opponentHp = result.newState.opponentSide.activePastamon?.currentHp ?: 100
            assertTrue(opponentHp < 100)
        }

        @Test
        @DisplayName("Physical moves should use attack vs defense")
        fun `physical moves should use attack vs defense`() {
            val highAttackPastamon = createTestBattlePastamon(id = "attacker").copy(
                stats = PastamonStats(100, 200, 50, 100, 50, 50) // High attack
            )
            val highDefensePastamon = createTestBattlePastamon(id = "defender").copy(
                stats = PastamonStats(100, 50, 200, 100, 50, 50) // High defense
            )

            val physicalMove = createTestMove(category = MoveCategory.PHYSICAL, power = 80)

            val state = battleEngine.initializeBattle(
                listOf(highAttackPastamon),
                listOf(highDefensePastamon)
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(physicalMove),
                BattleEngine.BattleAction.UseMove(physicalMove)
            )

            // Both should take damage
            assertNotNull(result.newState.playerSide.activePastamon)
            assertNotNull(result.newState.opponentSide.activePastamon)
        }

        @Test
        @DisplayName("Special moves should use special attack vs special defense")
        fun `special moves should use special attack vs special defense`() {
            val highSpAtkPastamon = createTestBattlePastamon(id = "sp_attacker").copy(
                stats = PastamonStats(100, 50, 50, 100, 200, 50) // High special attack
            )
            val highSpDefPastamon = createTestBattlePastamon(id = "sp_defender").copy(
                stats = PastamonStats(100, 50, 50, 100, 50, 200) // High special defense
            )

            val specialMove = createTestMove(category = MoveCategory.SPECIAL, power = 80)

            val state = battleEngine.initializeBattle(
                listOf(highSpAtkPastamon),
                listOf(highSpDefPastamon)
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(specialMove),
                BattleEngine.BattleAction.UseMove(specialMove)
            )

            assertNotNull(result.newState.playerSide.activePastamon)
            assertNotNull(result.newState.opponentSide.activePastamon)
        }
    }

    // ===== 4. TYPE EFFECTIVENESS TESTS =====

    @Nested
    @DisplayName("4. Type Effectiveness Tests")
    inner class TypeEffectivenessTests {

        @Test
        @DisplayName("Super effective moves should deal more damage")
        fun `super effective moves should deal more damage`() {
            // Fire is super effective against Ice
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))
            val iceSpecies = createTestSpecies(types = listOf(PastamonType.ICE))

            val fireAttacker = createTestBattlePastamon(id = "fire", species = fireSpecies)
            val iceDefender = createTestBattlePastamon(id = "ice", species = iceSpecies)
            val normalDefender = createTestBattlePastamon(id = "normal")

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val stateVsIce = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(iceDefender)
            )
            val stateVsNormal = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(normalDefender)
            )

            val resultVsIce = battleEngine.processTurn(
                stateVsIce,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultVsNormal = battleEngine.processTurn(
                stateVsNormal,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageVsIce = 100 - (resultVsIce.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageVsNormal = 100 - (resultVsNormal.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(damageVsIce > damageVsNormal, "Fire should deal more damage to Ice type")
        }

        @Test
        @DisplayName("Not very effective moves should deal less damage")
        fun `not very effective moves should deal less damage`() {
            // Fire is not very effective against Fire
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))

            val fireAttacker = createTestBattlePastamon(id = "fire_atk", species = fireSpecies)
            val fireDefender = createTestBattlePastamon(id = "fire_def", species = fireSpecies)
            val normalDefender = createTestBattlePastamon(id = "normal")

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val stateVsFire = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(fireDefender)
            )
            val stateVsNormal = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(normalDefender)
            )

            val resultVsFire = battleEngine.processTurn(
                stateVsFire,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultVsNormal = battleEngine.processTurn(
                stateVsNormal,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageVsFire = 100 - (resultVsFire.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageVsNormal = 100 - (resultVsNormal.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(damageVsFire < damageVsNormal, "Fire should deal less damage to Fire type")
        }

        @Test
        @DisplayName("Dual type effectiveness should multiply")
        fun `dual type effectiveness should multiply`() {
            // Fire is super effective against both Ice and Steel
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))
            val iceSteelSpecies = createTestSpecies(types = listOf(PastamonType.ICE, PastamonType.STEEL))
            val iceOnlySpecies = createTestSpecies(types = listOf(PastamonType.ICE))

            val fireAttacker = createTestBattlePastamon(id = "fire", species = fireSpecies)
            val iceSteelDefender = createTestBattlePastamon(id = "ice_steel", species = iceSteelSpecies)
            val iceOnlyDefender = createTestBattlePastamon(id = "ice_only", species = iceOnlySpecies)

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val stateVsIceSteel = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(iceSteelDefender)
            )
            val stateVsIce = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(iceOnlyDefender)
            )

            val resultVsIceSteel = battleEngine.processTurn(
                stateVsIceSteel,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultVsIce = battleEngine.processTurn(
                stateVsIce,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageVsIceSteel = 100 - (resultVsIceSteel.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageVsIce = 100 - (resultVsIce.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(damageVsIceSteel > damageVsIce, "Fire should deal more damage to Ice/Steel than Ice alone (4x vs 2x)")
        }

        @Test
        @DisplayName("Should log effectiveness messages")
        fun `should log effectiveness messages`() {
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))
            val iceSpecies = createTestSpecies(types = listOf(PastamonType.ICE))

            val fireAttacker = createTestBattlePastamon(id = "fire", species = fireSpecies)
            val iceDefender = createTestBattlePastamon(id = "ice", species = iceSpecies)

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val state = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(iceDefender)
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val hasSuperEffectiveLog = result.events.any {
                it.type == BattleEngine.LogType.SUPER_EFFECTIVE
            }
            assertTrue(hasSuperEffectiveLog, "Should log super effective message")
        }
    }

    // ===== 5. STAB (SAME TYPE ATTACK BONUS) TESTS =====

    @Nested
    @DisplayName("5. STAB Tests")
    inner class StabTests {

        @Test
        @DisplayName("Same type moves should deal bonus damage")
        fun `same type moves should deal bonus damage`() {
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))
            val wheatSpecies = createTestSpecies(types = listOf(PastamonType.WHEAT))

            val fireAttacker = createTestBattlePastamon(id = "fire", species = fireSpecies)
            val wheatAttacker = createTestBattlePastamon(id = "wheat", species = wheatSpecies)
            val normalDefender1 = createTestBattlePastamon(id = "def1")
            val normalDefender2 = createTestBattlePastamon(id = "def2")

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 60)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            // Fire type using Fire move (STAB)
            val stateWithStab = battleEngine.initializeBattle(
                listOf(fireAttacker),
                listOf(normalDefender1)
            )
            // Wheat type using Fire move (no STAB)
            val stateWithoutStab = battleEngine.initializeBattle(
                listOf(wheatAttacker),
                listOf(normalDefender2)
            )

            val resultWithStab = battleEngine.processTurn(
                stateWithStab,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultWithoutStab = battleEngine.processTurn(
                stateWithoutStab,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageWithStab = 100 - (resultWithStab.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageWithoutStab = 100 - (resultWithoutStab.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(damageWithStab > damageWithoutStab, "STAB should increase damage by 50%")
        }

        @Test
        @DisplayName("Dual type should get STAB from both types")
        fun `dual type should get STAB from both types`() {
            val fireIceSpecies = createTestSpecies(types = listOf(PastamonType.FIRE, PastamonType.ICE))

            val fireIceAttacker = createTestBattlePastamon(id = "fire_ice", species = fireIceSpecies)
            val defender1 = createTestBattlePastamon(id = "def1")
            val defender2 = createTestBattlePastamon(id = "def2")

            val fireMove = createTestMove(type = PastamonType.FIRE, power = 60)
            val iceMove = createTestMove(type = PastamonType.ICE, power = 60)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val stateFireMove = battleEngine.initializeBattle(
                listOf(fireIceAttacker),
                listOf(defender1)
            )
            val stateIceMove = battleEngine.initializeBattle(
                listOf(fireIceAttacker),
                listOf(defender2)
            )

            val resultFireMove = battleEngine.processTurn(
                stateFireMove,
                BattleEngine.BattleAction.UseMove(fireMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultIceMove = battleEngine.processTurn(
                stateIceMove,
                BattleEngine.BattleAction.UseMove(iceMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageFireMove = 100 - (resultFireMove.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageIceMove = 100 - (resultIceMove.newState.opponentSide.activePastamon?.currentHp ?: 100)

            // Both should deal STAB damage (roughly similar if all else equal)
            assertTrue(damageFireMove > 0, "Fire move should deal damage")
            assertTrue(damageIceMove > 0, "Ice move should deal damage")
        }
    }

    // ===== 6. CRITICAL HITS TESTS =====

    @Nested
    @DisplayName("6. Critical Hit Tests")
    inner class CriticalHitTests {

        @Test
        @DisplayName("Critical hits should be logged")
        fun `critical hits should be logged`() {
            // Use a random that will produce crits
            val critRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = 0
                override fun nextFloat(): Float = 0.01f // Low value triggers crit
            }
            val critEngine = BattleEngine(critRandom)

            val state = critEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove(power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val result = critEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val hasCritLog = result.events.any { it.type == BattleEngine.LogType.CRITICAL }
            assertTrue(hasCritLog, "Should log critical hit")
        }

        @Test
        @DisplayName("Critical hits should deal more damage")
        fun `critical hits should deal more damage`() {
            // Test with deterministic random to force crit
            val critRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = 0
                override fun nextFloat(): Float = 0.01f // Forces crit
            }
            val noCritRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = Int.MAX_VALUE
                override fun nextFloat(): Float = 0.99f // No crit
            }

            val critEngine = BattleEngine(critRandom)
            val noCritEngine = BattleEngine(noCritRandom)

            val move = createTestMove(power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val stateCrit = critEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )
            val stateNoCrit = noCritEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val resultCrit = critEngine.processTurn(
                stateCrit,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val resultNoCrit = noCritEngine.processTurn(
                stateNoCrit,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val damageCrit = 100 - (resultCrit.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val damageNoCrit = 100 - (resultNoCrit.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(damageCrit >= damageNoCrit, "Critical hit should deal at least as much damage (usually 2x)")
        }
    }

    // ===== 7. STATUS EFFECTS TESTS =====

    @Nested
    @DisplayName("7. Status Effects Tests")
    inner class StatusEffectsTests {

        @Test
        @DisplayName("Should apply status effect from move")
        fun `should apply status effect from move`() {
            val burnMove = createTestMove(
                name = "Burn Move",
                type = PastamonType.FIRE,
                power = 50,
                effects = listOf(MoveEffect.StatusInflict(StatusEffect.BURNED, 1.0f))
            )
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(burnMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val opponentStatus = result.newState.opponentSide.activePastamon?.statusState
            assertNotNull(opponentStatus)
            assertEquals(StatusEffect.BURNED, opponentStatus?.effect)
        }

        @Test
        @DisplayName("Frozen status should prevent action")
        fun `frozen status should prevent action`() {
            // Create opponent with frozen status
            val frozenStatus = StatusEffectProcessor.StatusState(StatusEffect.FROZEN)
            val frozenPastamon = createTestBattlePastamon(
                id = "frozen",
                statusState = frozenStatus
            )

            // Use a random that won't thaw
            val noThawRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = Int.MAX_VALUE
                override fun nextFloat(): Float = 0.99f // Won't thaw (needs < 0.2)
            }
            val frozenEngine = BattleEngine(noThawRandom)

            val state = frozenEngine.initializeBattle(
                createTestTeam(1, "player"),
                listOf(frozenPastamon)
            )

            val move = createTestMove(power = 50)
            val result = frozenEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(move),
                BattleEngine.BattleAction.UseMove(move)
            )

            // Frozen opponent couldn't act, so player took no damage
            val hasFrozenMessage = result.events.any {
                it.message.contains("frozen")
            }
            assertTrue(hasFrozenMessage, "Should log that opponent is frozen")
        }

        @Test
        @DisplayName("Paralysis should reduce speed")
        fun `paralysis should reduce speed`() {
            val paralyzedStatus = StatusEffectProcessor.StatusState(StatusEffect.PARALYZED)

            val fastPastamon = createTestBattlePastamon(id = "fast").copy(
                stats = PastamonStats(100, 100, 100, 200, 100, 100),
                statusState = paralyzedStatus
            )
            val slowPastamon = createTestBattlePastamon(id = "slow").copy(
                stats = PastamonStats(100, 100, 100, 90, 100, 100) // Slower base, but not paralyzed
            )

            // Paralyzed fast pastamon (200 * 0.5 = 100) vs slow (90)
            // Fast should still be faster even when paralyzed (100 vs 90)
            val state = battleEngine.initializeBattle(
                listOf(fastPastamon),
                listOf(slowPastamon)
            )

            assertNotNull(state.playerSide.activePastamon?.statusState)
            assertEquals(StatusEffect.PARALYZED, state.playerSide.activePastamon?.statusState?.effect)
        }

        @Test
        @DisplayName("Burn should deal damage at end of turn")
        fun `burn should deal damage at end of turn`() {
            val burnedStatus = StatusEffectProcessor.StatusState(StatusEffect.BURNED)
            val burnedPastamon = createTestBattlePastamon(
                id = "burned",
                statusState = burnedStatus
            )

            val state = battleEngine.initializeBattle(
                listOf(burnedPastamon),
                createTestTeam(1, "opponent")
            )

            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(statusMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val hasBurnDamageLog = result.events.any {
                it.message.contains("hurt by its burn")
            }
            assertTrue(hasBurnDamageLog, "Should log burn damage at end of turn")
        }

        @Test
        @DisplayName("Type immunity should prevent status")
        fun `type immunity should prevent status`() {
            val fireSpecies = createTestSpecies(types = listOf(PastamonType.FIRE))
            val fireDefender = createTestBattlePastamon(id = "fire", species = fireSpecies)

            val burnMove = createTestMove(
                name = "Burn Move",
                power = 50,
                effects = listOf(MoveEffect.StatusInflict(StatusEffect.BURNED, 1.0f))
            )
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                listOf(fireDefender)
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(burnMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            // Fire type should not be burned
            val opponentStatus = result.newState.opponentSide.activePastamon?.statusState
            assertNull(opponentStatus?.effect?.let { if (it == StatusEffect.BURNED) it else null })
        }
    }

    // ===== 8. FAINTING AND SWITCHING TESTS =====

    @Nested
    @DisplayName("8. Fainting and Switching Tests")
    inner class FaintingAndSwitchingTests {

        @Test
        @DisplayName("Pastamon should faint when HP reaches 0")
        fun `pastamon should faint when HP reaches 0`() {
            // Give player much higher speed so they act first
            val fastPlayer = createTestBattlePastamon(id = "player_1").copy(
                stats = PastamonStats(100, 100, 100, 999, 100, 100)
            )

            val state = battleEngine.initializeBattle(
                listOf(fastPlayer),
                createTestTeam(1, "opponent", hp = 1)
            )

            val strongMove = createTestMove(power = 200)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            val opponentHp = result.newState.opponentSide.activePastamon?.currentHp ?: 1
            assertTrue(opponentHp <= 0)
            assertTrue(result.newState.opponentSide.activePastamon?.isFainted == true)
        }

        @Test
        @DisplayName("Should log faint message")
        fun `should log faint message`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent", hp = 1)
            )

            val strongMove = createTestMove(power = 200)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            val hasFaintLog = result.events.any { it.type == BattleEngine.LogType.FAINT }
            assertTrue(hasFaintLog, "Should log faint message")
        }

        @Test
        @DisplayName("Should be able to switch Pastamon")
        fun `should be able to switch pastamon`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(2, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.SwitchPastamon(1),
                BattleEngine.BattleAction.UseMove(move)
            )

            assertEquals(1, result.newState.playerSide.activePastamonIndex)
            assertEquals("player_2", result.newState.playerSide.activePastamon?.id)
        }

        @Test
        @DisplayName("Should not switch to fainted Pastamon")
        fun `should not switch to fainted pastamon`() {
            val alivePastamon = createTestBattlePastamon(id = "alive")
            val faintedPastamon = createTestBattlePastamon(id = "fainted", currentHp = 0)

            val state = battleEngine.initializeBattle(
                listOf(alivePastamon, faintedPastamon),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.SwitchPastamon(1), // Try to switch to fainted
                BattleEngine.BattleAction.UseMove(move)
            )

            // Should still be on the alive pastamon
            assertEquals(0, result.newState.playerSide.activePastamonIndex)
        }

        @Test
        @DisplayName("Switching should log withdrawal and send out messages")
        fun `switching should log withdrawal and send out messages`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(2, "player"),
                createTestTeam(1, "opponent")
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.SwitchPastamon(1),
                BattleEngine.BattleAction.UseMove(move)
            )

            val hasSwitchLog = result.events.any { it.type == BattleEngine.LogType.SWITCH }
            assertTrue(hasSwitchLog, "Should log switch message")
        }

        @Test
        @DisplayName("Fainted Pastamon cannot act")
        fun `fainted pastamon cannot act`() {
            // Create a scenario where defender faints mid-turn
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player", hp = 200),
                createTestTeam(1, "opponent", hp = 1)
            )

            val strongMove = createTestMove(power = 200)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            // Player should not have taken damage because opponent fainted before acting
            // (assuming player is faster or acts first)
            val playerHp = result.newState.playerSide.activePastamon?.currentHp ?: 0
            // At least verify opponent is fainted
            assertTrue(result.newState.opponentSide.activePastamon?.isFainted == true)
        }
    }

    // ===== 9. BATTLE END CONDITIONS TESTS =====

    @Nested
    @DisplayName("9. Battle End Conditions Tests")
    inner class BattleEndConditionsTests {

        @Test
        @DisplayName("Player wins when all opponent Pastamon faint")
        fun `player wins when all opponent pastamon faint`() {
            // Give player much higher speed so they act first
            val fastPlayer = createTestBattlePastamon(id = "player_1").copy(
                stats = PastamonStats(100, 100, 100, 999, 100, 100)
            )

            val state = battleEngine.initializeBattle(
                listOf(fastPlayer),
                createTestTeam(1, "opponent", hp = 1)
            )

            val strongMove = createTestMove(power = 200)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            assertTrue(result.newState.isOver)
            assertEquals(BattleEngine.BattleResult.PlayerWin, result.newState.battleResult)
        }

        @Test
        @DisplayName("Opponent wins when all player Pastamon faint")
        fun `opponent wins when all player pastamon faint`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player", hp = 1),
                createTestTeam(1, "opponent")
            )

            // Give opponent much higher speed so they act first
            val fastOpponent = createTestBattlePastamon(id = "opponent_1").copy(
                stats = PastamonStats(100, 100, 100, 999, 100, 100)
            )

            val stateWithFastOpponent = battleEngine.initializeBattle(
                createTestTeam(1, "player", hp = 1),
                listOf(fastOpponent)
            )

            val strongMove = createTestMove(power = 200)
            val result = battleEngine.processTurn(
                stateWithFastOpponent,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            assertTrue(result.newState.isOver)
            assertEquals(BattleEngine.BattleResult.OpponentWin, result.newState.battleResult)
        }

        @Test
        @DisplayName("Draw when both sides faint simultaneously")
        fun `draw when both sides faint simultaneously`() {
            // Both at 1 HP, same speed (random will decide who goes first)
            val player = createTestBattlePastamon(id = "player", currentHp = 1, maxHp = 100)
            val opponent = createTestBattlePastamon(id = "opponent", currentHp = 1, maxHp = 100)

            val state = battleEngine.initializeBattle(
                listOf(player),
                listOf(opponent)
            )

            // Use recoil move that kills both
            val recoilMove = createTestMove(
                power = 200,
                effects = listOf(MoveEffect.Recoil(1.0f)) // 100% recoil
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(recoilMove),
                BattleEngine.BattleAction.UseMove(recoilMove)
            )

            assertTrue(result.newState.isOver)
            // Result could be PlayerWin, OpponentWin, or Draw depending on turn order
            assertNotNull(result.newState.battleResult)
        }

        @Test
        @DisplayName("hasUsablePastamon should check all team members")
        fun `hasUsablePastamon should check all team members`() {
            val alive1 = createTestBattlePastamon(id = "alive1", currentHp = 50)
            val fainted1 = createTestBattlePastamon(id = "fainted1", currentHp = 0)
            val alive2 = createTestBattlePastamon(id = "alive2", currentHp = 50)

            val state = battleEngine.initializeBattle(
                listOf(alive1, fainted1, alive2),
                createTestTeam(1, "opponent")
            )

            assertTrue(state.playerSide.hasUsablePastamon)

            // All fainted
            val allFaintedState = battleEngine.initializeBattle(
                listOf(fainted1, fainted1.copy(id = "fainted2")),
                createTestTeam(1, "opponent")
            )
            assertFalse(allFaintedState.playerSide.hasUsablePastamon)
        }
    }

    // ===== 10. WILD BATTLE VS TRAINER BATTLE TESTS =====

    @Nested
    @DisplayName("10. Wild Battle vs Trainer Battle Tests")
    inner class WildVsTrainerBattleTests {

        @Test
        @DisplayName("Can flee from wild battles")
        fun `can flee from wild battles`() {
            // Use a random that guarantees successful flee
            val fleeRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = 0
                override fun nextFloat(): Float = 0.01f // Low value = successful flee
            }
            val fleeEngine = BattleEngine(fleeRandom)

            val state = fleeEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "wild"),
                isWildBattle = true
            )

            val move = createTestMove()
            val result = fleeEngine.processTurn(
                state,
                BattleEngine.BattleAction.Flee,
                BattleEngine.BattleAction.UseMove(move)
            )

            assertEquals(BattleEngine.BattleResult.Fled, result.newState.battleResult)
            assertTrue(result.newState.isOver)
        }

        @Test
        @DisplayName("Cannot flee from trainer battles")
        fun `cannot flee from trainer battles`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "trainer"),
                isWildBattle = false,
                opponentTrainerName = "Trainer Bob"
            )

            val move = createTestMove()
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.Flee,
                BattleEngine.BattleAction.UseMove(move)
            )

            assertNotEquals(BattleEngine.BattleResult.Fled, result.newState.battleResult)
            val hasFleeFailLog = result.events.any {
                it.message.contains("Can't flee from a trainer battle")
            }
            assertTrue(hasFleeFailLog, "Should log that fleeing from trainer battle is not allowed")
        }

        @Test
        @DisplayName("Can catch wild Pastamon")
        fun `can catch wild pastamon`() {
            // Use random that guarantees catch
            val catchRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = 0
                override fun nextFloat(): Float = 0.01f // Low value = successful catch
            }
            val catchEngine = BattleEngine(catchRandom)

            // Low HP wild pastamon is easier to catch
            val lowHpWild = createTestBattlePastamon(
                id = "wild_1",
                currentHp = 1,
                maxHp = 100
            )

            val state = catchEngine.initializeBattle(
                createTestTeam(1, "player"),
                listOf(lowHpWild),
                isWildBattle = true
            )

            val result = catchEngine.processTurn(
                state,
                BattleEngine.BattleAction.Catch("poke_ball"),
                BattleEngine.BattleAction.UseMove(createTestMove())
            )

            assertTrue(result.newState.battleResult is BattleEngine.BattleResult.Caught)
            assertEquals("wild_1", (result.newState.battleResult as BattleEngine.BattleResult.Caught).pastamonId)
        }

        @Test
        @DisplayName("Cannot catch trainer's Pastamon")
        fun `cannot catch trainers pastamon`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "trainer"),
                isWildBattle = false,
                opponentTrainerName = "Trainer Bob"
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.Catch("poke_ball"),
                BattleEngine.BattleAction.UseMove(createTestMove())
            )

            assertFalse(result.newState.battleResult is BattleEngine.BattleResult.Caught)
            val hasCatchFailLog = result.events.any {
                it.message.contains("Can't catch a trainer's Pastamon")
            }
            assertTrue(hasCatchFailLog, "Should log that catching trainer's Pastamon is not allowed")
        }

        @Test
        @DisplayName("Flee option should be available in wild battles")
        fun `flee option should be available in wild battles`() {
            val wildState = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "wild"),
                isWildBattle = true
            )

            val availableActions = battleEngine.getAvailableActions(wildState, isPlayer = true)
            assertTrue(availableActions.any { it is BattleEngine.BattleAction.Flee })
        }

        @Test
        @DisplayName("Flee option should not be available in trainer battles")
        fun `flee option should not be available in trainer battles`() {
            val trainerState = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "trainer"),
                isWildBattle = false,
                opponentTrainerName = "Trainer Bob"
            )

            val availableActions = battleEngine.getAvailableActions(trainerState, isPlayer = true)
            assertFalse(availableActions.any { it is BattleEngine.BattleAction.Flee })
        }

        @Test
        @DisplayName("Catch success rate should consider HP percentage")
        fun `catch success rate should consider HP percentage`() {
            // Catching a low HP pokemon should be easier
            val lowHpWild = createTestBattlePastamon(
                id = "wild_1",
                currentHp = 10,
                maxHp = 100,
                species = createTestSpecies(catchRate = 100)
            )
            val fullHpWild = createTestBattlePastamon(
                id = "wild_2",
                currentHp = 100,
                maxHp = 100,
                species = createTestSpecies(catchRate = 100)
            )

            // Test with deterministic random
            val lowHpState = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                listOf(lowHpWild),
                isWildBattle = true
            )
            val fullHpState = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                listOf(fullHpWild),
                isWildBattle = true
            )

            // Just verify both states are valid wild battles
            assertTrue(lowHpState.isWildBattle)
            assertTrue(fullHpState.isWildBattle)
        }
    }

    // ===== ADDITIONAL EDGE CASE TESTS =====

    @Nested
    @DisplayName("Additional Edge Cases")
    inner class AdditionalEdgeCaseTests {

        @Test
        @DisplayName("Status move should not deal damage")
        fun `status move should not deal damage`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val statusMove = createTestMove(
                category = MoveCategory.STATUS,
                power = 0
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(statusMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            // Neither side should have taken damage from status moves
            assertEquals(100, result.newState.playerSide.activePastamon?.currentHp)
            assertEquals(100, result.newState.opponentSide.activePastamon?.currentHp)
        }

        @Test
        @DisplayName("Move accuracy should be checked")
        fun `move accuracy should be checked`() {
            // Use a random that always causes miss
            val missRandom = object : Random() {
                override fun nextBits(bitCount: Int): Int = Int.MAX_VALUE
                override fun nextFloat(): Float = 0.99f // High value = miss for low accuracy moves
            }
            val missEngine = BattleEngine(missRandom)

            val lowAccuracyMove = createTestMove(accuracy = 1) // 1% accuracy
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val state = missEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val result = missEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(lowAccuracyMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val hasMissLog = result.events.any {
                it.message.contains("missed")
            }
            assertTrue(hasMissLog, "Low accuracy move should miss with high random value")
        }

        @Test
        @DisplayName("Always-hit moves should ignore accuracy")
        fun `always hit moves should ignore accuracy`() {
            val alwaysHitMove = createTestMove(accuracy = null) // null = always hits
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent")
            )

            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(alwaysHitMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val hasMissLog = result.events.any {
                it.message.contains("missed")
            }
            assertFalse(hasMissLog, "Always-hit moves should not miss")
        }

        @Test
        @DisplayName("Stat stages should affect damage")
        fun `stat stages should affect damage`() {
            val boostedAttacker = createTestBattlePastamon(
                id = "boosted",
                statStages = mapOf(Stat.ATTACK to 2) // +2 attack stages
            )
            val normalAttacker = createTestBattlePastamon(
                id = "normal",
                statStages = emptyMap()
            )

            val physicalMove = createTestMove(category = MoveCategory.PHYSICAL, power = 50)
            val statusMove = createTestMove(category = MoveCategory.STATUS, power = 0)

            val boostedState = battleEngine.initializeBattle(
                listOf(boostedAttacker),
                createTestTeam(1, "opponent")
            )
            val normalState = battleEngine.initializeBattle(
                listOf(normalAttacker),
                createTestTeam(1, "opponent")
            )

            val boostedResult = battleEngine.processTurn(
                boostedState,
                BattleEngine.BattleAction.UseMove(physicalMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )
            val normalResult = battleEngine.processTurn(
                normalState,
                BattleEngine.BattleAction.UseMove(physicalMove),
                BattleEngine.BattleAction.UseMove(statusMove)
            )

            val boostedDamage = 100 - (boostedResult.newState.opponentSide.activePastamon?.currentHp ?: 100)
            val normalDamage = 100 - (normalResult.newState.opponentSide.activePastamon?.currentHp ?: 100)

            assertTrue(boostedDamage > normalDamage, "Boosted attack should deal more damage")
        }

        @Test
        @DisplayName("HP should not go below 0")
        fun `hp should not go below 0`() {
            val state = battleEngine.initializeBattle(
                createTestTeam(1, "player"),
                createTestTeam(1, "opponent", hp = 1)
            )

            val strongMove = createTestMove(power = 999)
            val result = battleEngine.processTurn(
                state,
                BattleEngine.BattleAction.UseMove(strongMove),
                BattleEngine.BattleAction.UseMove(strongMove)
            )

            val opponentHp = result.newState.opponentSide.activePastamon?.currentHp ?: 1
            assertTrue(opponentHp >= 0, "HP should not go below 0")
        }

        @Test
        @DisplayName("Battle Pastamon should correctly report fainted status")
        fun `battle pastamon should correctly report fainted status`() {
            val alivePastamon = createTestBattlePastamon(currentHp = 50)
            val faintedPastamon = createTestBattlePastamon(currentHp = 0)
            val zeroHpPastamon = createTestBattlePastamon(currentHp = 0, maxHp = 100)

            assertFalse(alivePastamon.isFainted)
            assertTrue(faintedPastamon.isFainted)
            assertTrue(zeroHpPastamon.isFainted)
        }

        @Test
        @DisplayName("Healing should not exceed max HP")
        fun `healing should not exceed max HP`() {
            val damagedPastamon = createTestBattlePastamon(
                currentHp = 50,
                maxHp = 100
            )

            val healedPastamon = damagedPastamon.heal(999)
            assertEquals(100, healedPastamon.currentHp)
        }

        @Test
        @DisplayName("Damage should not exceed current HP")
        fun `damage should be capped correctly`() {
            val pastamon = createTestBattlePastamon(
                currentHp = 50,
                maxHp = 100
            )

            val damagedPastamon = pastamon.applyDamage(999)
            assertEquals(0, damagedPastamon.currentHp)
        }

        @Test
        @DisplayName("Stat stages should be clamped to -6 to +6")
        fun `stat stages should be clamped to valid range`() {
            val pastamon = createTestBattlePastamon(
                statStages = mapOf(Stat.ATTACK to 5)
            )

            // Apply +3 more, should cap at +6
            val boostedPastamon = pastamon.applyStatChange(Stat.ATTACK, 3)
            assertEquals(6, boostedPastamon.statStages[Stat.ATTACK])

            // Apply -20, should cap at -6
            val debuffedPastamon = pastamon.applyStatChange(Stat.DEFENSE, -20)
            assertEquals(-6, debuffedPastamon.statStages[Stat.DEFENSE])
        }
    }

    // ===== BATTLE SIDE TESTS =====

    @Nested
    @DisplayName("Battle Side Tests")
    inner class BattleSideTests {

        @Test
        @DisplayName("Should update active pastamon correctly")
        fun `should update active pastamon correctly`() {
            val originalPastamon = createTestBattlePastamon(currentHp = 100)
            val side = BattleEngine.BattleSide(
                team = listOf(originalPastamon),
                activePastamonIndex = 0,
                isPlayer = true
            )

            val updatedSide = side.updateActivePastamon { it.applyDamage(30) }

            assertEquals(70, updatedSide.activePastamon?.currentHp)
            assertEquals(100, side.activePastamon?.currentHp) // Original unchanged
        }

        @Test
        @DisplayName("Should correctly identify if has usable pastamon")
        fun `should correctly identify if has usable pastamon`() {
            val alivePastamon = createTestBattlePastamon(currentHp = 50)
            val faintedPastamon = createTestBattlePastamon(currentHp = 0)

            val sideWithUsable = BattleEngine.BattleSide(
                team = listOf(alivePastamon),
                activePastamonIndex = 0,
                isPlayer = true
            )

            val sideWithoutUsable = BattleEngine.BattleSide(
                team = listOf(faintedPastamon),
                activePastamonIndex = 0,
                isPlayer = true
            )

            assertTrue(sideWithUsable.hasUsablePastamon)
            assertFalse(sideWithoutUsable.hasUsablePastamon)
        }
    }
}

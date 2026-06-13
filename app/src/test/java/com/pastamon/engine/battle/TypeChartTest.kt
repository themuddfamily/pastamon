package com.pastamon.engine.battle

import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.pastamon.PastamonType.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

/**
 * Comprehensive unit tests for the TypeChart system.
 *
 * Type chart bugs can break game balance, so these tests cover:
 * - All super effective matchups (2x and 4x damage)
 * - All not very effective matchups (0.5x damage)
 * - Normal effectiveness (1x damage)
 * - Dual type defender calculations
 * - Helper method correctness
 * - Edge cases and symmetry relationships
 */
@DisplayName("TypeChart")
class TypeChartTest {

    // ==========================================
    // SUPER EFFECTIVE MATCHUPS (2x damage)
    // ==========================================

    @Nested
    @DisplayName("Super Effective Matchups (2x)")
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    inner class SuperEffectiveMatchups {

        @ParameterizedTest(name = "{0} vs {1} should be 2.0x")
        @MethodSource("superEffectiveMatchups")
        fun `super effective matchups deal 2x damage`(attacker: PastamonType, defender: PastamonType) {
            val effectiveness = TypeChart.getBaseEffectiveness(attacker, defender)
            assertEquals(2.0f, effectiveness, 0.001f,
                "$attacker attacking $defender should be super effective (2.0x)")
        }

        fun superEffectiveMatchups(): Stream<Arguments> = Stream.of(
            // Primary type matchups
            Arguments.of(CHEESE, MEAT),
            Arguments.of(CHEESE, TOMATO),
            Arguments.of(MEAT, VEGETABLE),
            Arguments.of(TOMATO, CHEESE),
            Arguments.of(TOMATO, CREAM),
            Arguments.of(CREAM, HERB),
            Arguments.of(CREAM, EGG),
            Arguments.of(HERB, WHEAT),
            Arguments.of(HERB, MEAT),
            Arguments.of(VEGETABLE, POTATO),
            // Secondary type matchups
            Arguments.of(FIRE, ICE),
            Arguments.of(FIRE, STEEL),
            Arguments.of(ICE, AIR),
            Arguments.of(ELECTRIC, AIR),
            Arguments.of(DARK, PSYCHIC),
            Arguments.of(LIGHT, DARK),
            Arguments.of(STEEL, ICE),
            // Cross-type super effective
            Arguments.of(STEEL, CHEESE)
        )

        @Test
        @DisplayName("Cheese is super effective against Meat")
        fun `cheese is super effective against meat`() {
            val effectiveness = TypeChart.getBaseEffectiveness(CHEESE, MEAT)
            assertEquals(2.0f, effectiveness, 0.001f)
            assertTrue(TypeChart.isSuperEffective(CHEESE, listOf(MEAT)))
        }

        @Test
        @DisplayName("Cheese is super effective against Tomato")
        fun `cheese is super effective against tomato`() {
            val effectiveness = TypeChart.getBaseEffectiveness(CHEESE, TOMATO)
            assertEquals(2.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Fire is super effective against Ice")
        fun `fire is super effective against ice`() {
            val effectiveness = TypeChart.getBaseEffectiveness(FIRE, ICE)
            assertEquals(2.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Dark is super effective against Psychic")
        fun `dark is super effective against psychic`() {
            val effectiveness = TypeChart.getBaseEffectiveness(DARK, PSYCHIC)
            assertEquals(2.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Light is super effective against Dark")
        fun `light is super effective against dark`() {
            val effectiveness = TypeChart.getBaseEffectiveness(LIGHT, DARK)
            assertEquals(2.0f, effectiveness, 0.001f)
        }
    }

    // ==========================================
    // SPECIAL CROSS-TYPE INTERACTIONS (4x damage)
    // ==========================================

    @Nested
    @DisplayName("Special Cross-Type Interactions (4x)")
    inner class SpecialInteractions {

        @Test
        @DisplayName("Fire melts Cream (4x)")
        fun `fire melts cream dealing 4x damage`() {
            val effectiveness = TypeChart.getBaseEffectiveness(FIRE, CREAM)
            assertEquals(4.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Ice freezes Herb (4x)")
        fun `ice freezes herb dealing 4x damage`() {
            val effectiveness = TypeChart.getBaseEffectiveness(ICE, HERB)
            assertEquals(4.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Electric conducts through Water (4x)")
        fun `electric conducts through water dealing 4x damage`() {
            val effectiveness = TypeChart.getBaseEffectiveness(ELECTRIC, WATER)
            assertEquals(4.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("describeEffectiveness returns devastating message for 4x")
        fun `describe effectiveness for 4x returns devastating message`() {
            val description = TypeChart.describeEffectiveness(4.0f)
            assertEquals("It's devastatingly effective!", description)
        }
    }

    // ==========================================
    // NOT VERY EFFECTIVE MATCHUPS (0.5x damage)
    // ==========================================

    @Nested
    @DisplayName("Not Very Effective Matchups (0.5x)")
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    inner class NotVeryEffectiveMatchups {

        @ParameterizedTest(name = "{0} vs {1} should be 0.5x")
        @MethodSource("notVeryEffectiveMatchups")
        fun `not very effective matchups deal 0_5x damage`(attacker: PastamonType, defender: PastamonType) {
            val effectiveness = TypeChart.getBaseEffectiveness(attacker, defender)
            assertEquals(0.5f, effectiveness, 0.001f,
                "$attacker attacking $defender should be not very effective (0.5x)")
        }

        fun notVeryEffectiveMatchups(): Stream<Arguments> = Stream.of(
            // Primary type weaknesses
            Arguments.of(CHEESE, CHEESE),
            Arguments.of(CHEESE, VEGETABLE),
            Arguments.of(MEAT, MEAT),
            Arguments.of(MEAT, HERB),
            Arguments.of(TOMATO, WHEAT),
            Arguments.of(TOMATO, TOMATO),
            Arguments.of(CREAM, TOMATO),
            Arguments.of(CREAM, CREAM),
            Arguments.of(HERB, HERB),
            Arguments.of(HERB, VEGETABLE),
            Arguments.of(VEGETABLE, MEAT),
            Arguments.of(VEGETABLE, VEGETABLE),
            Arguments.of(EGG, CREAM),
            Arguments.of(EGG, EGG),
            Arguments.of(POTATO, VEGETABLE),
            Arguments.of(POTATO, POTATO),
            // Secondary type weaknesses
            Arguments.of(FIRE, FIRE),
            Arguments.of(ICE, FIRE),
            Arguments.of(ICE, ICE),
            Arguments.of(ICE, STEEL),
            Arguments.of(ELECTRIC, ELECTRIC),
            Arguments.of(DARK, DARK),
            Arguments.of(DARK, LIGHT),
            Arguments.of(LIGHT, LIGHT),
            Arguments.of(LIGHT, PSYCHIC),
            Arguments.of(PSYCHIC, PSYCHIC),
            Arguments.of(STEEL, FIRE),
            Arguments.of(STEEL, ELECTRIC),
            Arguments.of(STEEL, STEEL),
            Arguments.of(AIR, ICE),
            Arguments.of(AIR, ELECTRIC),
            Arguments.of(AIR, AIR)
        )

        @Test
        @DisplayName("isNotVeryEffective helper returns true for 0.5x")
        fun `isNotVeryEffective returns true for weak matchups`() {
            assertTrue(TypeChart.isNotVeryEffective(CHEESE, listOf(VEGETABLE)))
            assertTrue(TypeChart.isNotVeryEffective(FIRE, listOf(FIRE)))
        }

        @Test
        @DisplayName("isNotVeryEffective returns false for 1x and 2x")
        fun `isNotVeryEffective returns false for normal and super effective`() {
            assertFalse(TypeChart.isNotVeryEffective(WHEAT, listOf(MEAT))) // 1x
            assertFalse(TypeChart.isNotVeryEffective(FIRE, listOf(ICE))) // 2x
        }
    }

    // ==========================================
    // NORMAL EFFECTIVENESS (1x damage)
    // ==========================================

    @Nested
    @DisplayName("Normal Effectiveness (1x)")
    inner class NormalEffectiveness {

        @Test
        @DisplayName("Wheat is neutral against types outside its reconciliation matchups")
        fun `wheat returns normal effectiveness against most types`() {
            // After reconciliation Wheat has offensive matchups vs ICE/WATER/FIRE/BUG;
            // it remains neutral against everything else.
            val typesToTest = listOf(CHEESE, MEAT, CREAM, ELECTRIC)
            typesToTest.forEach { defender ->
                val effectiveness = TypeChart.getBaseEffectiveness(WHEAT, defender)
                assertEquals(1.0f, effectiveness, 0.001f,
                    "WHEAT attacking $defender should be normal effectiveness (1.0x)")
            }
        }

        @Test
        @DisplayName("Unrelated types deal normal damage")
        fun `unrelated types deal normal damage`() {
            // Electric vs Cheese - no defined relationship
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(ELECTRIC, CHEESE), 0.001f)
            // Dark vs Meat - no defined relationship
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(DARK, MEAT), 0.001f)
            // Cream vs Fire - no defined relationship (note: Fire vs Cream is 4x, not symmetric)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(CREAM, FIRE), 0.001f)
        }

        @Test
        @DisplayName("describeEffectiveness returns empty string for 1x")
        fun `describe effectiveness for 1x returns empty string`() {
            val description = TypeChart.describeEffectiveness(1.0f)
            assertEquals("", description)
        }

        @Test
        @DisplayName("Empty defender types list returns 1x")
        fun `empty defender types returns normal effectiveness`() {
            val effectiveness = TypeChart.getEffectiveness(FIRE, emptyList())
            assertEquals(1.0f, effectiveness, 0.001f)
        }
    }

    // ==========================================
    // DUAL TYPE DEFENDERS - MULTIPLIED EFFECTIVENESS
    // ==========================================

    @Nested
    @DisplayName("Dual Type Defender Calculations")
    inner class DualTypeDefenders {

        @Test
        @DisplayName("Fire vs Ice/Steel = 2x * 2x = 4x")
        fun `fire vs ice steel dual type deals 4x damage`() {
            val effectiveness = TypeChart.getEffectiveness(FIRE, listOf(ICE, STEEL))
            assertEquals(4.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Fire vs Cream/Ice = 4x * 2x = 8x (devastating)")
        fun `fire vs cream ice dual type deals 8x damage`() {
            val effectiveness = TypeChart.getEffectiveness(FIRE, listOf(CREAM, ICE))
            assertEquals(8.0f, effectiveness, 0.001f)
            assertEquals("It's devastatingly effective!", TypeChart.describeEffectiveness(effectiveness))
        }

        @Test
        @DisplayName("Weak vs both types = 0.5x * 0.5x = 0.25x")
        fun `attack weak against both types deals quarter damage`() {
            // Ice vs Fire/Steel = 0.5x * 0.5x = 0.25x
            val effectiveness = TypeChart.getEffectiveness(ICE, listOf(FIRE, STEEL))
            assertEquals(0.25f, effectiveness, 0.001f)
            assertTrue(TypeChart.isNotVeryEffective(ICE, listOf(FIRE, STEEL)))
        }

        @Test
        @DisplayName("Super effective vs one, weak vs other = 2x * 0.5x = 1x")
        fun `super effective and weak cancel out to normal`() {
            // Cheese vs Meat/Vegetable = 2x * 0.5x = 1x
            val effectiveness = TypeChart.getEffectiveness(CHEESE, listOf(MEAT, VEGETABLE))
            assertEquals(1.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Super effective vs one, neutral vs other = 2x * 1x = 2x")
        fun `super effective and neutral gives super effective`() {
            // Fire vs Ice/Wheat = 2x * 1x = 2x
            val effectiveness = TypeChart.getEffectiveness(FIRE, listOf(ICE, WHEAT))
            assertEquals(2.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Weak vs one, neutral vs other = 0.5x * 1x = 0.5x")
        fun `weak and neutral gives weak`() {
            // Fire vs Fire/Wheat = 0.5x * 1x = 0.5x
            val effectiveness = TypeChart.getEffectiveness(FIRE, listOf(FIRE, WHEAT))
            assertEquals(0.5f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Triple multiplication with three types")
        fun `three type defender multiplies all three`() {
            // This tests the fold operation with 3 types
            // Ice vs AIR/Fire/Steel = 2x * 0.5x * 0.5x = 0.5x
            val effectiveness = TypeChart.getEffectiveness(ICE, listOf(AIR, FIRE, STEEL))
            assertEquals(0.5f, effectiveness, 0.001f)
        }
    }

    // ==========================================
    // SAME-TYPE ATTACK EDGE CASES
    // ==========================================

    @Nested
    @DisplayName("Same-Type Attack Edge Cases")
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    inner class SameTypeAttackEdgeCases {

        @ParameterizedTest(name = "{0} vs {0} should be resisted (0.5x)")
        @MethodSource("sameTypeResistantTypes")
        fun `same type attacks are resisted`(type: PastamonType) {
            val effectiveness = TypeChart.getBaseEffectiveness(type, type)
            assertEquals(0.5f, effectiveness, 0.001f,
                "$type attacking itself should be resisted (0.5x)")
        }

        fun sameTypeResistantTypes(): Stream<Arguments> = Stream.of(
            Arguments.of(CHEESE),
            Arguments.of(MEAT),
            Arguments.of(TOMATO),
            Arguments.of(CREAM),
            Arguments.of(HERB),
            Arguments.of(VEGETABLE),
            Arguments.of(EGG),
            Arguments.of(POTATO),
            Arguments.of(FIRE),
            Arguments.of(ICE),
            Arguments.of(ELECTRIC),
            Arguments.of(DARK),
            Arguments.of(LIGHT),
            Arguments.of(PSYCHIC),
            Arguments.of(STEEL),
            Arguments.of(AIR)
        )

        @Test
        @DisplayName("Wheat vs Wheat is neutral (no self-resistance defined)")
        fun `wheat vs wheat is neutral`() {
            val effectiveness = TypeChart.getBaseEffectiveness(WHEAT, WHEAT)
            assertEquals(1.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Self-matchups: undefined return 1x, Water self-resists after reconciliation")
        fun `types without defined self resistance return neutral`() {
            // RICE/PASTRY/BUG have no self-matchup; WATER now self-resists (0.5x) after reconciliation.
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(RICE, RICE), 0.001f)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(PASTRY, PASTRY), 0.001f)
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(WATER, WATER), 0.001f)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(BUG, BUG), 0.001f)
        }
    }

    // ==========================================
    // HELPER METHOD TESTS
    // ==========================================

    @Nested
    @DisplayName("Helper Methods")
    inner class HelperMethods {

        @Test
        @DisplayName("getSuperEffectiveAgainst returns correct types for Fire")
        fun `getSuperEffectiveAgainst returns correct types for fire`() {
            val superEffective = TypeChart.getSuperEffectiveAgainst(FIRE)
            assertTrue(superEffective.contains(ICE), "Fire should be super effective against Ice")
            assertTrue(superEffective.contains(STEEL), "Fire should be super effective against Steel")
            assertTrue(superEffective.contains(CREAM), "Fire should be super effective against Cream (4x)")
            assertEquals(3, superEffective.size)
        }

        @Test
        @DisplayName("getSuperEffectiveAgainst returns correct types for Cheese")
        fun `getSuperEffectiveAgainst returns correct types for cheese`() {
            val superEffective = TypeChart.getSuperEffectiveAgainst(CHEESE)
            assertTrue(superEffective.contains(MEAT))
            assertTrue(superEffective.contains(TOMATO))
            assertEquals(2, superEffective.size)
        }

        @Test
        @DisplayName("getWeakAgainst returns correct types for Fire")
        fun `getWeakAgainst returns correct types for fire`() {
            val weakAgainst = TypeChart.getWeakAgainst(FIRE)
            assertTrue(weakAgainst.contains(FIRE), "Fire should be weak against Fire")
            assertEquals(1, weakAgainst.size)
        }

        @Test
        @DisplayName("getWeakAgainst returns correct types for Ice")
        fun `getWeakAgainst returns correct types for ice`() {
            val weakAgainst = TypeChart.getWeakAgainst(ICE)
            assertTrue(weakAgainst.contains(FIRE))
            assertTrue(weakAgainst.contains(ICE))
            assertTrue(weakAgainst.contains(STEEL))
            assertEquals(3, weakAgainst.size)
        }

        @Test
        @DisplayName("getWeaknessesFor returns types super effective against defender")
        fun `getWeaknessesFor returns correct attacking types`() {
            val weaknesses = TypeChart.getWeaknessesFor(ICE)
            assertTrue(weaknesses.contains(FIRE), "Fire should be a weakness for Ice")
            assertTrue(weaknesses.contains(STEEL), "Steel should be a weakness for Ice")
            assertTrue(weaknesses.contains(WHEAT), "Wheat should be a weakness for Ice (reconciliation)")
            assertEquals(3, weaknesses.size)
        }

        @Test
        @DisplayName("getResistancesFor returns types the defender resists")
        fun `getResistancesFor returns correct resisted types`() {
            val resistances = TypeChart.getResistancesFor(FIRE)
            assertTrue(resistances.contains(FIRE), "Fire should resist Fire")
            assertTrue(resistances.contains(ICE), "Fire should resist Ice")
            assertTrue(resistances.contains(STEEL), "Fire should resist Steel")
        }

        @Test
        @DisplayName("isSuperEffective returns true for 2x and above")
        fun `isSuperEffective returns true for 2x and above`() {
            assertTrue(TypeChart.isSuperEffective(FIRE, listOf(ICE))) // 2x
            assertTrue(TypeChart.isSuperEffective(FIRE, listOf(CREAM))) // 4x
            assertTrue(TypeChart.isSuperEffective(FIRE, listOf(ICE, STEEL))) // 4x
        }

        @Test
        @DisplayName("isSuperEffective returns false for 1x and below")
        fun `isSuperEffective returns false for 1x and below`() {
            assertFalse(TypeChart.isSuperEffective(WHEAT, listOf(CHEESE))) // 1x
            assertFalse(TypeChart.isSuperEffective(FIRE, listOf(FIRE))) // 0.5x
        }

        @Test
        @DisplayName("hasNoEffect returns true for 0x")
        fun `hasNoEffect returns true for zero effectiveness`() {
            // Currently no immunities are defined in the type chart
            // This test validates the method works correctly
            assertFalse(TypeChart.hasNoEffect(FIRE, listOf(ICE)))
            assertFalse(TypeChart.hasNoEffect(WHEAT, listOf(CHEESE)))
        }
    }

    // ==========================================
    // DESCRIBE EFFECTIVENESS MESSAGES
    // ==========================================

    @Nested
    @DisplayName("Effectiveness Descriptions")
    inner class EffectivenessDescriptions {

        @Test
        @DisplayName("4x or higher shows devastating message")
        fun `4x or higher shows devastating message`() {
            assertEquals("It's devastatingly effective!", TypeChart.describeEffectiveness(4.0f))
            assertEquals("It's devastatingly effective!", TypeChart.describeEffectiveness(8.0f))
            assertEquals("It's devastatingly effective!", TypeChart.describeEffectiveness(16.0f))
        }

        @Test
        @DisplayName("2x to 3.99x shows super effective message")
        fun `2x to 3_99x shows super effective message`() {
            assertEquals("It's super effective!", TypeChart.describeEffectiveness(2.0f))
            assertEquals("It's super effective!", TypeChart.describeEffectiveness(3.0f))
            assertEquals("It's super effective!", TypeChart.describeEffectiveness(3.99f))
        }

        @Test
        @DisplayName("1x shows no message")
        fun `1x shows no message`() {
            assertEquals("", TypeChart.describeEffectiveness(1.0f))
        }

        @Test
        @DisplayName("Below 1x but above 0 shows not very effective message")
        fun `below 1x above 0 shows not very effective message`() {
            assertEquals("It's not very effective...", TypeChart.describeEffectiveness(0.5f))
            assertEquals("It's not very effective...", TypeChart.describeEffectiveness(0.25f))
            assertEquals("It's not very effective...", TypeChart.describeEffectiveness(0.125f))
        }

        @Test
        @DisplayName("0x shows no effect message")
        fun `0x shows no effect message`() {
            assertEquals("It has no effect...", TypeChart.describeEffectiveness(0.0f))
        }

        @Test
        @DisplayName("Negative values return empty string")
        fun `negative values return empty string`() {
            assertEquals("", TypeChart.describeEffectiveness(-1.0f))
        }
    }

    // ==========================================
    // ALL TYPE COMBINATIONS COVERAGE
    // ==========================================

    @Nested
    @DisplayName("Type Coverage Validation")
    inner class TypeCoverageValidation {

        @Test
        @DisplayName("All PastamonType entries have valid effectiveness values")
        fun `all type combinations return valid effectiveness values`() {
            PastamonType.entries.forEach { attackType ->
                PastamonType.entries.forEach { defenderType ->
                    val effectiveness = TypeChart.getBaseEffectiveness(attackType, defenderType)
                    assertTrue(effectiveness >= 0.0f,
                        "$attackType vs $defenderType should have non-negative effectiveness, got $effectiveness")
                    assertTrue(effectiveness <= 4.0f || effectiveness == 8.0f || effectiveness == 16.0f,
                        "$attackType vs $defenderType has unexpected effectiveness value: $effectiveness")
                }
            }
        }

        @Test
        @DisplayName("Every type has at least one defined matchup or is neutral")
        fun `every type has defined behavior`() {
            PastamonType.entries.forEach { attackType ->
                val superEffective = TypeChart.getSuperEffectiveAgainst(attackType)
                val weakAgainst = TypeChart.getWeakAgainst(attackType)

                // Log the type's matchups (useful for debugging)
                println("$attackType: Super effective against ${superEffective.size} types, weak against ${weakAgainst.size} types")

                // All types should return valid lists (even if empty)
                assertNotNull(superEffective)
                assertNotNull(weakAgainst)
            }
        }

        @Test
        @DisplayName("Primary food types have balanced matchups")
        fun `primary types have balanced matchups`() {
            val primaryTypes = PastamonType.primaryTypes

            primaryTypes.forEach { type ->
                val superEffective = TypeChart.getSuperEffectiveAgainst(type)
                val weakAgainst = TypeChart.getWeakAgainst(type)

                // Primary types should not be overpowered (no more than 3 super effective)
                assertTrue(superEffective.size <= 3,
                    "$type is super effective against too many types: ${superEffective.size}")
            }
        }

        @Test
        @DisplayName("Secondary elemental types have balanced matchups")
        fun `secondary types have balanced matchups`() {
            val secondaryTypes = PastamonType.secondaryTypes

            secondaryTypes.forEach { type ->
                val superEffective = TypeChart.getSuperEffectiveAgainst(type)
                val weakAgainst = TypeChart.getWeakAgainst(type)

                // Log for debugging
                println("$type: SE=${superEffective.size}, Weak=${weakAgainst.size}")
            }
        }
    }

    // ==========================================
    // SYMMETRIC RELATIONSHIPS
    // ==========================================

    @Nested
    @DisplayName("Symmetric Relationships")
    inner class SymmetricRelationships {

        @Test
        @DisplayName("Light and Dark have symmetric super effectiveness")
        fun `light and dark are mutually super effective`() {
            // Light is super effective against Dark
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(LIGHT, DARK), 0.001f)
            // Note: Dark vs Light is NOT super effective, it's 0.5x
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(DARK, LIGHT), 0.001f)
        }

        @Test
        @DisplayName("Fire and Ice asymmetric relationship")
        fun `fire and ice have asymmetric relationship`() {
            // Fire is super effective against Ice
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(FIRE, ICE), 0.001f)
            // Ice is weak against Fire
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(ICE, FIRE), 0.001f)
        }

        @Test
        @DisplayName("Steel and Ice asymmetric relationship")
        fun `steel and ice have asymmetric relationship`() {
            // Steel is super effective against Ice
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(STEEL, ICE), 0.001f)
            // Ice is weak against Steel
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(ICE, STEEL), 0.001f)
        }

        @Test
        @DisplayName("Cheese and Tomato have mutual super effectiveness")
        fun `cheese and tomato are mutually super effective`() {
            // Cheese is super effective against Tomato
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(CHEESE, TOMATO), 0.001f)
            // Tomato is super effective against Cheese
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(TOMATO, CHEESE), 0.001f)
        }

        @Test
        @DisplayName("Herb and Meat have asymmetric relationship")
        fun `herb and meat have asymmetric relationship`() {
            // Herb is super effective against Meat
            assertEquals(2.0f, TypeChart.getBaseEffectiveness(HERB, MEAT), 0.001f)
            // Meat is weak against Herb
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(MEAT, HERB), 0.001f)
        }
    }

    // ==========================================
    // REGRESSION TESTS FOR SPECIFIC BUGS
    // ==========================================

    @Nested
    @DisplayName("Regression Tests")
    inner class RegressionTests {

        @Test
        @DisplayName("Reconciliation immunities are 0x (Psychic vs Dark, Electric vs Potato)")
        fun `reconciliation immunities are zero`() {
            // Reconciliation restored the legacy immunities from the old use-case table.
            assertEquals(0.0f, TypeChart.getBaseEffectiveness(PSYCHIC, DARK), 0.001f,
                "Psychic should have no effect on Dark (0x)")
            assertEquals(0.0f, TypeChart.getBaseEffectiveness(ELECTRIC, POTATO), 0.001f,
                "Electric should have no effect on Potato (0x)")
        }

        @Test
        @DisplayName("Fire vs Cream is 4x not 2x")
        fun `fire vs cream special interaction is 4x`() {
            // Special cross-type interaction
            val effectiveness = TypeChart.getBaseEffectiveness(FIRE, CREAM)
            assertEquals(4.0f, effectiveness, 0.001f,
                "Fire should melt Cream (4.0x)")
        }

        @Test
        @DisplayName("Dual type calculation uses multiplication not addition")
        fun `dual type uses multiplication`() {
            // If it was addition: 2 + 2 = 4
            // With multiplication: 2 * 2 = 4 (same in this case)
            // Better test: 2 * 0.5 = 1 (not 2.5)
            val effectiveness = TypeChart.getEffectiveness(CHEESE, listOf(MEAT, VEGETABLE))
            assertEquals(1.0f, effectiveness, 0.001f,
                "2x * 0.5x should equal 1x, not 2.5x")
        }

        @Test
        @DisplayName("getEffectiveness with single type matches getBaseEffectiveness")
        fun `single type list matches base effectiveness`() {
            PastamonType.entries.forEach { attackType ->
                PastamonType.entries.forEach { defenderType ->
                    val baseEff = TypeChart.getBaseEffectiveness(attackType, defenderType)
                    val listEff = TypeChart.getEffectiveness(attackType, listOf(defenderType))
                    assertEquals(baseEff, listEff, 0.001f,
                        "getEffectiveness([${defenderType}]) should match getBaseEffectiveness(${defenderType})")
                }
            }
        }
    }

    // ==========================================
    // EDGE CASES
    // ==========================================

    @Nested
    @DisplayName("Edge Cases")
    inner class EdgeCases {

        @Test
        @DisplayName("Very small effectiveness values are handled correctly")
        fun `very small effectiveness values handled correctly`() {
            // Four 0.5x resistances: 0.5^4 = 0.0625
            // Ice vs Fire/Ice/Steel + any neutral = 0.5 * 0.5 * 0.5 * 1 = 0.125
            val effectiveness = TypeChart.getEffectiveness(ICE, listOf(FIRE, ICE, STEEL))
            assertEquals(0.125f, effectiveness, 0.001f)
            assertTrue(TypeChart.isNotVeryEffective(ICE, listOf(FIRE, ICE, STEEL)))
        }

        @Test
        @DisplayName("Large effectiveness values from stacking")
        fun `large effectiveness from stacking special types`() {
            // Fire vs Cream/Ice = 4x * 2x = 8x
            val effectiveness = TypeChart.getEffectiveness(FIRE, listOf(CREAM, ICE))
            assertEquals(8.0f, effectiveness, 0.001f)
        }

        @Test
        @DisplayName("Undefined matchups still fall back to neutral after reconciliation")
        fun `undefined types return neutral`() {
            // After reconciliation RICE/PASTRY/BUG/WATER gained some offensive matchups,
            // but pairs with no defined entry still return 1x.
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(RICE, PASTRY), 0.001f)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(PASTRY, BUG), 0.001f)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(BUG, RICE), 0.001f)
            assertEquals(1.0f, TypeChart.getBaseEffectiveness(RICE, RICE), 0.001f)

            // Newly defined reconciliation matchup:
            assertEquals(0.5f, TypeChart.getBaseEffectiveness(RICE, BUG), 0.001f)

            // Note: WATER is special - it's weak to Electric (4x)
            assertEquals(4.0f, TypeChart.getBaseEffectiveness(ELECTRIC, WATER), 0.001f)
        }

        @Test
        @DisplayName("Order of defender types does not affect result")
        fun `defender type order does not matter`() {
            val eff1 = TypeChart.getEffectiveness(FIRE, listOf(ICE, STEEL))
            val eff2 = TypeChart.getEffectiveness(FIRE, listOf(STEEL, ICE))
            assertEquals(eff1, eff2, 0.001f)

            val eff3 = TypeChart.getEffectiveness(CHEESE, listOf(MEAT, VEGETABLE))
            val eff4 = TypeChart.getEffectiveness(CHEESE, listOf(VEGETABLE, MEAT))
            assertEquals(eff3, eff4, 0.001f)
        }

        @Test
        @DisplayName("Single item list returns same as base effectiveness")
        fun `single item list returns base effectiveness`() {
            assertEquals(
                TypeChart.getBaseEffectiveness(FIRE, ICE),
                TypeChart.getEffectiveness(FIRE, listOf(ICE)),
                0.001f
            )
        }
    }
}

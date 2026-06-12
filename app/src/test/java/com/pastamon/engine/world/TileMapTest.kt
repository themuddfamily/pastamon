package com.pastamon.engine.world

import com.pastamon.domain.model.world.MapMetadata
import com.pastamon.domain.model.world.TileMapData
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.Weather
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource

@DisplayName("TileMap Tests")
class TileMapTest {

    private lateinit var defaultMetadata: MapMetadata

    @BeforeEach
    fun setup() {
        defaultMetadata = MapMetadata(
            name = "Test Map",
            musicTrack = "test_music",
            weather = Weather.CLEAR
        )
    }

    @Nested
    @DisplayName("TileMap Creation")
    inner class TileMapCreation {

        @Test
        @DisplayName("should create TileMap with correct dimensions")
        fun createWithCorrectDimensions() {
            val tileMap = TileMap(10, 20, defaultMetadata)

            assertEquals(10, tileMap.width)
            assertEquals(20, tileMap.height)
        }

        @Test
        @DisplayName("should initialize all tiles as GROUND by default")
        fun initializesWithGroundTiles() {
            val tileMap = TileMap(5, 5, defaultMetadata)

            for (y in 0 until 5) {
                for (x in 0 until 5) {
                    val tile = tileMap.getTile(x, y)
                    assertNotNull(tile)
                    assertEquals(TileType.GROUND, tile?.type)
                }
            }
        }

        @Test
        @DisplayName("should store metadata correctly")
        fun storesMetadataCorrectly() {
            val metadata = MapMetadata(
                name = "Custom Map",
                musicTrack = "custom_music",
                weather = Weather.RAIN,
                isIndoors = true,
                allowBicycle = false,
                allowFly = false,
                allowDig = true
            )
            val tileMap = TileMap(5, 5, metadata)

            assertEquals("Custom Map", tileMap.metadata.name)
            assertEquals("custom_music", tileMap.metadata.musicTrack)
            assertEquals(Weather.RAIN, tileMap.metadata.weather)
            assertTrue(tileMap.metadata.isIndoors)
            assertFalse(tileMap.metadata.allowBicycle)
            assertFalse(tileMap.metadata.allowFly)
            assertTrue(tileMap.metadata.allowDig)
        }

        @Test
        @DisplayName("should create 1x1 map correctly")
        fun createOneByOneMap() {
            val tileMap = TileMap(1, 1, defaultMetadata)

            assertEquals(1, tileMap.width)
            assertEquals(1, tileMap.height)
            assertNotNull(tileMap.getTile(0, 0))
        }

        @Test
        @DisplayName("should create large map correctly")
        fun createLargeMap() {
            val tileMap = TileMap(100, 100, defaultMetadata)

            assertEquals(100, tileMap.width)
            assertEquals(100, tileMap.height)
            assertNotNull(tileMap.getTile(0, 0))
            assertNotNull(tileMap.getTile(99, 99))
            assertNotNull(tileMap.getTile(50, 50))
        }

        @Test
        @DisplayName("createEmpty should create map with ground tiles")
        fun createEmptyMap() {
            val tileMap = TileMap.createEmpty(8, 8, "Empty Test")

            assertEquals(8, tileMap.width)
            assertEquals(8, tileMap.height)
            assertEquals("Empty Test", tileMap.metadata.name)
            assertEquals("default_overworld", tileMap.metadata.musicTrack)
            assertEquals(Weather.CLEAR, tileMap.metadata.weather)
        }
    }

    @Nested
    @DisplayName("getTile")
    inner class GetTile {

        @Test
        @DisplayName("should return correct tile at valid coordinates")
        fun returnsTileAtValidCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.GRASS)

            val tile = tileMap.getTile(5, 5)

            assertNotNull(tile)
            assertEquals(TileType.GRASS, tile?.type)
            assertEquals(5, tile?.x)
            assertEquals(5, tile?.y)
        }

        @Test
        @DisplayName("should return null for negative x coordinate")
        fun returnsNullForNegativeX() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(-1, 5))
        }

        @Test
        @DisplayName("should return null for negative y coordinate")
        fun returnsNullForNegativeY() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(5, -1))
        }

        @Test
        @DisplayName("should return null for x equal to width")
        fun returnsNullForXEqualToWidth() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(10, 5))
        }

        @Test
        @DisplayName("should return null for y equal to height")
        fun returnsNullForYEqualToHeight() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(5, 10))
        }

        @Test
        @DisplayName("should return null for x greater than width")
        fun returnsNullForXGreaterThanWidth() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(100, 5))
        }

        @Test
        @DisplayName("should return null for y greater than height")
        fun returnsNullForYGreaterThanHeight() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNull(tileMap.getTile(5, 100))
        }

        @ParameterizedTest
        @CsvSource(
            "0, 0",
            "9, 0",
            "0, 9",
            "9, 9",
            "5, 5"
        )
        @DisplayName("should return valid tile for boundary and interior coordinates")
        fun returnsTileForBoundaryCoordinates(x: Int, y: Int) {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertNotNull(tileMap.getTile(x, y))
        }
    }

    @Nested
    @DisplayName("setTile and setTileType")
    inner class SetTile {

        @Test
        @DisplayName("setTile should update tile at valid coordinates")
        fun setTileAtValidCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            val newTile = Tile(TileType.WATER, 3, 4)

            tileMap.setTile(3, 4, newTile)

            val retrievedTile = tileMap.getTile(3, 4)
            assertEquals(TileType.WATER, retrievedTile?.type)
        }

        @Test
        @DisplayName("setTile should not crash for out-of-bounds coordinates")
        fun setTileOutOfBounds() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            val newTile = Tile(TileType.WATER, -1, 5)

            // Should not throw
            tileMap.setTile(-1, 5, newTile)
            tileMap.setTile(10, 5, newTile)
            tileMap.setTile(5, -1, newTile)
            tileMap.setTile(5, 10, newTile)
        }

        @Test
        @DisplayName("setTileType should update tile type at valid coordinates")
        fun setTileTypeAtValidCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            tileMap.setTileType(3, 4, TileType.WALL)

            assertEquals(TileType.WALL, tileMap.getTile(3, 4)?.type)
        }

        @Test
        @DisplayName("setTileType should preserve tile coordinates")
        fun setTileTypePreservesCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            tileMap.setTileType(3, 4, TileType.GRASS)

            val tile = tileMap.getTile(3, 4)
            assertEquals(3, tile?.x)
            assertEquals(4, tile?.y)
        }
    }

    @Nested
    @DisplayName("isInBounds")
    inner class IsInBounds {

        @Test
        @DisplayName("should return true for valid interior coordinates")
        fun returnsTrueForInteriorCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertTrue(tileMap.isInBounds(5, 5))
        }

        @Test
        @DisplayName("should return true for origin (0, 0)")
        fun returnsTrueForOrigin() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertTrue(tileMap.isInBounds(0, 0))
        }

        @Test
        @DisplayName("should return true for max valid coordinates (width-1, height-1)")
        fun returnsTrueForMaxCoordinates() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertTrue(tileMap.isInBounds(9, 9))
        }

        @Test
        @DisplayName("should return false for negative x")
        fun returnsFalseForNegativeX() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.isInBounds(-1, 5))
        }

        @Test
        @DisplayName("should return false for negative y")
        fun returnsFalseForNegativeY() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.isInBounds(5, -1))
        }

        @Test
        @DisplayName("should return false for x equal to width")
        fun returnsFalseForXEqualToWidth() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.isInBounds(10, 5))
        }

        @Test
        @DisplayName("should return false for y equal to height")
        fun returnsFalseForYEqualToHeight() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.isInBounds(5, 10))
        }

        @Test
        @DisplayName("should work correctly for 1x1 map")
        fun worksForOneByOneMap() {
            val tileMap = TileMap(1, 1, defaultMetadata)

            assertTrue(tileMap.isInBounds(0, 0))
            assertFalse(tileMap.isInBounds(1, 0))
            assertFalse(tileMap.isInBounds(0, 1))
            assertFalse(tileMap.isInBounds(-1, 0))
        }
    }

    @Nested
    @DisplayName("isWalkable")
    inner class IsWalkable {

        @Test
        @DisplayName("should return true for walkable tile types")
        fun returnsTrueForWalkableTiles() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            val walkableTypes = listOf(
                TileType.GROUND, TileType.GRASS, TileType.PATH, TileType.DOOR,
                TileType.BRIDGE, TileType.SAND, TileType.SNOW, TileType.ICE,
                TileType.WARP, TileType.STAIRS_UP, TileType.STAIRS_DOWN,
                TileType.HIDDEN_ITEM, TileType.LEDGE
            )

            walkableTypes.forEachIndexed { index, type ->
                val x = index % tileMap.width
                val y = index / tileMap.width
                tileMap.setTileType(x, y, type)
                assertTrue(tileMap.isWalkable(x, y), "Expected $type to be walkable")
            }
        }

        @Test
        @DisplayName("should return false for non-walkable tile types")
        fun returnsFalseForNonWalkableTiles() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            val nonWalkableTypes = listOf(
                TileType.WATER, TileType.WALL, TileType.LAVA, TileType.COUNTER,
                TileType.SIGN, TileType.CUT_TREE, TileType.ROCK_SMASH, TileType.STRENGTH_ROCK
            )

            nonWalkableTypes.forEachIndexed { index, type ->
                val x = index % tileMap.width
                val y = index / tileMap.width
                tileMap.setTileType(x, y, type)
                assertFalse(tileMap.isWalkable(x, y), "Expected $type to not be walkable")
            }
        }

        @Test
        @DisplayName("should return false for out-of-bounds coordinates")
        fun returnsFalseForOutOfBounds() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.isWalkable(-1, 5))
            assertFalse(tileMap.isWalkable(10, 5))
            assertFalse(tileMap.isWalkable(5, -1))
            assertFalse(tileMap.isWalkable(5, 10))
        }
    }

    @Nested
    @DisplayName("canTriggerEncounter")
    inner class CanTriggerEncounter {

        @Test
        @DisplayName("should return true for GRASS tiles")
        fun returnsTrueForGrass() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.GRASS)

            assertTrue(tileMap.canTriggerEncounter(5, 5))
        }

        @Test
        @DisplayName("should return true for WATER tiles")
        fun returnsTrueForWater() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.WATER)

            assertTrue(tileMap.canTriggerEncounter(5, 5))
        }

        @Test
        @DisplayName("should return false for non-encounter tile types")
        fun returnsFalseForNonEncounterTiles() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            val nonEncounterTypes = listOf(
                TileType.GROUND, TileType.PATH, TileType.WALL, TileType.DOOR,
                TileType.BRIDGE, TileType.SAND, TileType.SNOW, TileType.ICE
            )

            nonEncounterTypes.forEachIndexed { index, type ->
                tileMap.setTileType(index, 0, type)
                assertFalse(
                    tileMap.canTriggerEncounter(index, 0),
                    "Expected $type to not trigger encounters"
                )
            }
        }

        @Test
        @DisplayName("should return false for out-of-bounds coordinates")
        fun returnsFalseForOutOfBounds() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertFalse(tileMap.canTriggerEncounter(-1, 5))
            assertFalse(tileMap.canTriggerEncounter(10, 5))
        }
    }

    @Nested
    @DisplayName("getEncounterRate")
    inner class GetEncounterRate {

        @Test
        @DisplayName("should return 0.1 for GRASS tiles")
        fun returnsCorrectRateForGrass() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.GRASS)

            assertEquals(0.1f, tileMap.getEncounterRate(5, 5), 0.001f)
        }

        @Test
        @DisplayName("should return 0.05 for WATER tiles")
        fun returnsCorrectRateForWater() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.WATER)

            assertEquals(0.05f, tileMap.getEncounterRate(5, 5), 0.001f)
        }

        @Test
        @DisplayName("should return 0 for non-encounter tiles")
        fun returnsZeroForNonEncounterTiles() {
            val tileMap = TileMap(10, 10, defaultMetadata)
            tileMap.setTileType(5, 5, TileType.GROUND)

            assertEquals(0f, tileMap.getEncounterRate(5, 5), 0.001f)
        }

        @Test
        @DisplayName("should return 0 for out-of-bounds coordinates")
        fun returnsZeroForOutOfBounds() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            assertEquals(0f, tileMap.getEncounterRate(-1, 5), 0.001f)
        }
    }

    @Nested
    @DisplayName("fillRect")
    inner class FillRect {

        @Test
        @DisplayName("should fill rectangular region with specified tile type")
        fun fillsRectangularRegion() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            tileMap.fillRect(2, 2, 5, 5, TileType.GRASS)

            for (y in 2..5) {
                for (x in 2..5) {
                    assertEquals(
                        TileType.GRASS,
                        tileMap.getTile(x, y)?.type,
                        "Expected GRASS at ($x, $y)"
                    )
                }
            }
        }

        @Test
        @DisplayName("should not affect tiles outside the rectangle")
        fun doesNotAffectOutsideTiles() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            tileMap.fillRect(2, 2, 5, 5, TileType.GRASS)

            assertEquals(TileType.GROUND, tileMap.getTile(0, 0)?.type)
            assertEquals(TileType.GROUND, tileMap.getTile(1, 2)?.type)
            assertEquals(TileType.GROUND, tileMap.getTile(6, 5)?.type)
        }

        @Test
        @DisplayName("should handle single tile rectangle")
        fun handlesSingleTileRectangle() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            tileMap.fillRect(3, 3, 3, 3, TileType.WALL)

            assertEquals(TileType.WALL, tileMap.getTile(3, 3)?.type)
            assertEquals(TileType.GROUND, tileMap.getTile(2, 3)?.type)
            assertEquals(TileType.GROUND, tileMap.getTile(4, 3)?.type)
        }

        @Test
        @DisplayName("should handle partial out-of-bounds fill")
        fun handlesPartialOutOfBoundsFill() {
            val tileMap = TileMap(10, 10, defaultMetadata)

            // Should not crash, only fill valid tiles
            tileMap.fillRect(8, 8, 12, 12, TileType.WATER)

            assertEquals(TileType.WATER, tileMap.getTile(8, 8)?.type)
            assertEquals(TileType.WATER, tileMap.getTile(9, 9)?.type)
        }
    }

    @Nested
    @DisplayName("toTileMapData and fromTileMapData")
    inner class Serialization {

        @Test
        @DisplayName("fromTileMapData should create correct TileMap")
        fun fromTileMapDataCreatesCorrectMap() {
            val tileTypes = listOf(
                listOf(TileType.WALL, TileType.WALL, TileType.WALL),
                listOf(TileType.GROUND, TileType.GRASS, TileType.GROUND),
                listOf(TileType.WATER, TileType.WATER, TileType.WATER)
            )
            val data = TileMapData(3, 3, tileTypes, defaultMetadata)

            val tileMap = TileMap.fromTileMapData(data)

            assertEquals(3, tileMap.width)
            assertEquals(3, tileMap.height)
            assertEquals(TileType.WALL, tileMap.getTile(0, 0)?.type)
            assertEquals(TileType.WALL, tileMap.getTile(1, 0)?.type)
            assertEquals(TileType.GRASS, tileMap.getTile(1, 1)?.type)
            assertEquals(TileType.WATER, tileMap.getTile(0, 2)?.type)
        }

        @Test
        @DisplayName("toTileMapData should serialize map correctly")
        fun toTileMapDataSerializesCorrectly() {
            val tileMap = TileMap(3, 3, defaultMetadata)
            tileMap.setTileType(0, 0, TileType.WALL)
            tileMap.setTileType(1, 1, TileType.GRASS)
            tileMap.setTileType(2, 2, TileType.WATER)

            val data = tileMap.toTileMapData()

            assertEquals(3, data.width)
            assertEquals(3, data.height)
            assertEquals(TileType.WALL, data.tiles[0][0])
            assertEquals(TileType.GRASS, data.tiles[1][1])
            assertEquals(TileType.WATER, data.tiles[2][2])
            assertEquals(defaultMetadata, data.metadata)
        }

        @Test
        @DisplayName("round-trip serialization should preserve map data")
        fun roundTripPreservesData() {
            val originalMap = TileMap(5, 5, defaultMetadata)
            originalMap.setTileType(0, 0, TileType.WALL)
            originalMap.setTileType(2, 2, TileType.GRASS)
            originalMap.setTileType(4, 4, TileType.WATER)
            originalMap.fillRect(1, 3, 3, 4, TileType.PATH)

            val data = originalMap.toTileMapData()
            val restoredMap = TileMap.fromTileMapData(data)

            assertEquals(originalMap.width, restoredMap.width)
            assertEquals(originalMap.height, restoredMap.height)
            for (y in 0 until originalMap.height) {
                for (x in 0 until originalMap.width) {
                    assertEquals(
                        originalMap.getTile(x, y)?.type,
                        restoredMap.getTile(x, y)?.type,
                        "Tile type mismatch at ($x, $y)"
                    )
                }
            }
        }

        @Test
        @DisplayName("fromTileMapData should handle 1x1 map")
        fun fromTileMapDataHandlesOneByOne() {
            val tileTypes = listOf(listOf(TileType.GRASS))
            val data = TileMapData(1, 1, tileTypes, defaultMetadata)

            val tileMap = TileMap.fromTileMapData(data)

            assertEquals(1, tileMap.width)
            assertEquals(1, tileMap.height)
            assertEquals(TileType.GRASS, tileMap.getTile(0, 0)?.type)
        }

        @Test
        @DisplayName("fromTileMapData should preserve metadata")
        fun fromTileMapDataPreservesMetadata() {
            val metadata = MapMetadata(
                name = "Special Map",
                musicTrack = "boss_battle",
                weather = Weather.HEAVY_RAIN,
                isIndoors = true,
                allowBicycle = false
            )
            val tileTypes = listOf(listOf(TileType.GROUND))
            val data = TileMapData(1, 1, tileTypes, metadata)

            val tileMap = TileMap.fromTileMapData(data)

            assertEquals("Special Map", tileMap.metadata.name)
            assertEquals("boss_battle", tileMap.metadata.musicTrack)
            assertEquals(Weather.HEAVY_RAIN, tileMap.metadata.weather)
            assertTrue(tileMap.metadata.isIndoors)
            assertFalse(tileMap.metadata.allowBicycle)
        }
    }
}

@DisplayName("Tile Tests")
class TileTest {

    @Nested
    @DisplayName("isWalkable")
    inner class IsWalkable {

        @ParameterizedTest
        @EnumSource(TileType::class)
        @DisplayName("should correctly determine walkability for all tile types")
        fun checkWalkabilityForAllTypes(type: TileType) {
            val tile = Tile(type, 0, 0)

            val expectedWalkable = when (type) {
                TileType.GROUND -> true
                TileType.GRASS -> true
                TileType.PATH -> true
                TileType.DOOR -> true
                TileType.BRIDGE -> true
                TileType.SAND -> true
                TileType.SNOW -> true
                TileType.ICE -> true
                TileType.WARP -> true
                TileType.STAIRS_UP -> true
                TileType.STAIRS_DOWN -> true
                TileType.HIDDEN_ITEM -> true
                TileType.LEDGE -> true
                TileType.WATER -> false
                TileType.WALL -> false
                TileType.LAVA -> false
                TileType.COUNTER -> false
                TileType.SIGN -> false
                TileType.CUT_TREE -> false
                TileType.ROCK_SMASH -> false
                TileType.STRENGTH_ROCK -> false
            }

            assertEquals(expectedWalkable, tile.isWalkable(), "Walkability mismatch for $type")
        }
    }

    @Nested
    @DisplayName("canTriggerEncounter")
    inner class CanTriggerEncounter {

        @Test
        @DisplayName("should return true for GRASS")
        fun returnsTrueForGrass() {
            val tile = Tile(TileType.GRASS, 0, 0)
            assertTrue(tile.canTriggerEncounter())
        }

        @Test
        @DisplayName("should return true for WATER")
        fun returnsTrueForWater() {
            val tile = Tile(TileType.WATER, 0, 0)
            assertTrue(tile.canTriggerEncounter())
        }

        @ParameterizedTest
        @EnumSource(
            TileType::class,
            names = ["GRASS", "WATER"],
            mode = EnumSource.Mode.EXCLUDE
        )
        @DisplayName("should return false for all other tile types")
        fun returnsFalseForOtherTypes(type: TileType) {
            val tile = Tile(type, 0, 0)
            assertFalse(tile.canTriggerEncounter(), "$type should not trigger encounters")
        }
    }

    @Nested
    @DisplayName("encounterRate")
    inner class EncounterRate {

        @Test
        @DisplayName("should have default encounter rate of 0.1 for GRASS")
        fun grassHasCorrectDefaultRate() {
            val tile = Tile(TileType.GRASS, 0, 0)
            assertEquals(0.1f, tile.encounterRate, 0.001f)
        }

        @Test
        @DisplayName("should have default encounter rate of 0.05 for WATER")
        fun waterHasCorrectDefaultRate() {
            val tile = Tile(TileType.WATER, 0, 0)
            assertEquals(0.05f, tile.encounterRate, 0.001f)
        }

        @Test
        @DisplayName("should have encounter rate of 0 for GROUND")
        fun groundHasZeroEncounterRate() {
            val tile = Tile(TileType.GROUND, 0, 0)
            assertEquals(0f, tile.encounterRate, 0.001f)
        }

        @Test
        @DisplayName("should allow custom encounter rate")
        fun allowsCustomEncounterRate() {
            val tile = Tile(TileType.GRASS, 0, 0, encounterRate = 0.5f)
            assertEquals(0.5f, tile.encounterRate, 0.001f)
        }
    }

    @Nested
    @DisplayName("getRequiredAbility")
    inner class GetRequiredAbility {

        @Test
        @DisplayName("should return SURF for WATER tiles")
        fun returnsSurfForWater() {
            val tile = Tile(TileType.WATER, 0, 0)
            assertEquals(TraversalAbility.SURF, tile.getRequiredAbility())
        }

        @Test
        @DisplayName("should return CUT for CUT_TREE tiles")
        fun returnsCutForCutTree() {
            val tile = Tile(TileType.CUT_TREE, 0, 0)
            assertEquals(TraversalAbility.CUT, tile.getRequiredAbility())
        }

        @Test
        @DisplayName("should return ROCK_SMASH for ROCK_SMASH tiles")
        fun returnsRockSmashForRockSmash() {
            val tile = Tile(TileType.ROCK_SMASH, 0, 0)
            assertEquals(TraversalAbility.ROCK_SMASH, tile.getRequiredAbility())
        }

        @Test
        @DisplayName("should return STRENGTH for STRENGTH_ROCK tiles")
        fun returnsStrengthForStrengthRock() {
            val tile = Tile(TileType.STRENGTH_ROCK, 0, 0)
            assertEquals(TraversalAbility.STRENGTH, tile.getRequiredAbility())
        }

        @Test
        @DisplayName("should return null for walkable tiles")
        fun returnsNullForWalkableTiles() {
            val walkableTypes = listOf(
                TileType.GROUND, TileType.GRASS, TileType.PATH, TileType.DOOR
            )
            walkableTypes.forEach { type ->
                val tile = Tile(type, 0, 0)
                assertNull(tile.getRequiredAbility(), "$type should not require ability")
            }
        }
    }

    @Nested
    @DisplayName("isTransitionTile")
    inner class IsTransitionTile {

        @Test
        @DisplayName("should return true for transition tiles")
        fun returnsTrueForTransitionTiles() {
            val transitionTypes = listOf(
                TileType.DOOR, TileType.STAIRS_UP, TileType.STAIRS_DOWN, TileType.WARP
            )
            transitionTypes.forEach { type ->
                val tile = Tile(type, 0, 0)
                assertTrue(tile.isTransitionTile(), "$type should be a transition tile")
            }
        }

        @Test
        @DisplayName("should return false for non-transition tiles")
        fun returnsFalseForNonTransitionTiles() {
            val nonTransitionTypes = listOf(
                TileType.GROUND, TileType.GRASS, TileType.WATER, TileType.WALL
            )
            nonTransitionTypes.forEach { type ->
                val tile = Tile(type, 0, 0)
                assertFalse(tile.isTransitionTile(), "$type should not be a transition tile")
            }
        }
    }

    @Nested
    @DisplayName("isInteractable")
    inner class IsInteractable {

        @Test
        @DisplayName("should return true for SIGN tiles")
        fun returnsTrueForSign() {
            val tile = Tile(TileType.SIGN, 0, 0)
            assertTrue(tile.isInteractable())
        }

        @Test
        @DisplayName("should return true for COUNTER tiles")
        fun returnsTrueForCounter() {
            val tile = Tile(TileType.COUNTER, 0, 0)
            assertTrue(tile.isInteractable())
        }

        @Test
        @DisplayName("should return true for DOOR tiles")
        fun returnsTrueForDoor() {
            val tile = Tile(TileType.DOOR, 0, 0)
            assertTrue(tile.isInteractable())
        }

        @Test
        @DisplayName("should return true for HIDDEN_ITEM tiles")
        fun returnsTrueForHiddenItem() {
            val tile = Tile(TileType.HIDDEN_ITEM, 0, 0)
            assertTrue(tile.isInteractable())
        }

        @Test
        @DisplayName("should return true when tile has eventTriggerId")
        fun returnsTrueWithEventTriggerId() {
            val tile = Tile(TileType.GROUND, 0, 0, eventTriggerId = "event_001")
            assertTrue(tile.isInteractable())
        }

        @Test
        @DisplayName("should return false for regular ground tile")
        fun returnsFalseForRegularGround() {
            val tile = Tile(TileType.GROUND, 0, 0)
            assertFalse(tile.isInteractable())
        }
    }

    @Nested
    @DisplayName("getMovementCost")
    inner class GetMovementCost {

        @Test
        @DisplayName("should return 1 for ICE (fast sliding)")
        fun returnsOneForIce() {
            val tile = Tile(TileType.ICE, 0, 0)
            assertEquals(1, tile.getMovementCost())
        }

        @Test
        @DisplayName("should return 2 for SAND (slower movement)")
        fun returnsTwoForSand() {
            val tile = Tile(TileType.SAND, 0, 0)
            assertEquals(2, tile.getMovementCost())
        }

        @Test
        @DisplayName("should return 2 for SNOW (slower movement)")
        fun returnsTwoForSnow() {
            val tile = Tile(TileType.SNOW, 0, 0)
            assertEquals(2, tile.getMovementCost())
        }

        @Test
        @DisplayName("should return 1 for GRASS")
        fun returnsOneForGrass() {
            val tile = Tile(TileType.GRASS, 0, 0)
            assertEquals(1, tile.getMovementCost())
        }

        @Test
        @DisplayName("should return 1 for GROUND")
        fun returnsOneForGround() {
            val tile = Tile(TileType.GROUND, 0, 0)
            assertEquals(1, tile.getMovementCost())
        }
    }

    @Nested
    @DisplayName("Tile data class features")
    inner class TileDataClass {

        @Test
        @DisplayName("should store coordinates correctly")
        fun storesCoordinatesCorrectly() {
            val tile = Tile(TileType.GROUND, 5, 10)

            assertEquals(5, tile.x)
            assertEquals(10, tile.y)
        }

        @Test
        @DisplayName("should store custom properties")
        fun storesCustomProperties() {
            val customProps = mapOf("special" to true, "damage" to 10)
            val tile = Tile(
                TileType.LAVA, 0, 0,
                customProperties = customProps
            )

            assertEquals(true, tile.customProperties["special"])
            assertEquals(10, tile.customProperties["damage"])
        }

        @Test
        @DisplayName("should store warp destination")
        fun storesWarpDestination() {
            val destination = WarpDestination("town_01", 5, 5)
            val tile = Tile(TileType.WARP, 0, 0, warpDestination = destination)

            assertNotNull(tile.warpDestination)
            assertEquals("town_01", tile.warpDestination?.locationId)
            assertEquals(5, tile.warpDestination?.x)
            assertEquals(5, tile.warpDestination?.y)
        }

        @Test
        @DisplayName("copy should preserve values")
        fun copyPreservesValues() {
            val original = Tile(
                TileType.GRASS, 5, 10,
                encounterRate = 0.2f,
                eventTriggerId = "event_001"
            )

            val copy = original.copy(type = TileType.WATER)

            assertEquals(TileType.WATER, copy.type)
            assertEquals(5, copy.x)
            assertEquals(10, copy.y)
            assertEquals(0.2f, copy.encounterRate)
            assertEquals("event_001", copy.eventTriggerId)
        }
    }
}

@DisplayName("WarpDestination Tests")
class WarpDestinationTest {

    @Test
    @DisplayName("should store all properties correctly")
    fun storesPropertiesCorrectly() {
        val destination = WarpDestination("route_02", 15, 20)

        assertEquals("route_02", destination.locationId)
        assertEquals(15, destination.x)
        assertEquals(20, destination.y)
    }

    @Test
    @DisplayName("equals should work correctly")
    fun equalsWorksCorrectly() {
        val destination1 = WarpDestination("town_01", 5, 5)
        val destination2 = WarpDestination("town_01", 5, 5)
        val destination3 = WarpDestination("town_02", 5, 5)

        assertEquals(destination1, destination2)
        assertNotEquals(destination1, destination3)
    }
}

@DisplayName("TraversalAbility Enum Tests")
class TraversalAbilityTest {

    @Test
    @DisplayName("should have all expected abilities")
    fun hasAllExpectedAbilities() {
        val abilities = TraversalAbility.values()

        assertEquals(6, abilities.size)
        assertTrue(abilities.contains(TraversalAbility.SURF))
        assertTrue(abilities.contains(TraversalAbility.CUT))
        assertTrue(abilities.contains(TraversalAbility.ROCK_SMASH))
        assertTrue(abilities.contains(TraversalAbility.STRENGTH))
        assertTrue(abilities.contains(TraversalAbility.WATERFALL))
        assertTrue(abilities.contains(TraversalAbility.DIVE))
    }
}

package com.pastamon.data.datasource

import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.TileType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for LocationDataSource.
 * These tests verify data integrity to prevent movement bugs and encounter issues.
 */
class LocationDataSourceTest {

    private lateinit var allLocations: List<Location>
    private lateinit var validPastamonIds: Set<String>

    @Before
    fun setup() {
        allLocations = LocationDataSource.getAllLocations()
        // Valid Pastamon IDs are 1-108 based on PastamonDataSource
        validPastamonIds = (1..108).map { it.toString() }.toSet()
    }

    // ==================== getById tests ====================

    @Test
    fun `getById returns correct location for valid ID`() {
        val location = LocationDataSource.getById("tagliatelle_town")

        assertNotNull(location)
        assertEquals("tagliatelle_town", location?.id)
        assertEquals("Tagliatelle Town", location?.name)
        assertEquals("tagliatelle_territory", location?.regionId)
    }

    @Test
    fun `getById returns null for invalid ID`() {
        val location = LocationDataSource.getById("nonexistent_location")

        assertNull(location)
    }

    @Test
    fun `getById returns null for empty string`() {
        val location = LocationDataSource.getById("")

        assertNull(location)
    }

    @Test
    fun `getById is case sensitive`() {
        val location = LocationDataSource.getById("TAGLIATELLE_TOWN")

        assertNull(location)
    }

    // ==================== MapData validity tests ====================

    @Test
    fun `all locations have valid mapData with non-empty tiles`() {
        allLocations.forEach { location ->
            assertNotNull("Location ${location.id} has null mapData", location.mapData)
            assertTrue(
                "Location ${location.id} has empty tiles array",
                location.mapData.tiles.isNotEmpty()
            )
            location.mapData.tiles.forEach { row ->
                assertTrue(
                    "Location ${location.id} has empty row in tiles",
                    row.isNotEmpty()
                )
            }
        }
    }

    @Test
    fun `map dimensions are valid - width greater than 0`() {
        allLocations.forEach { location ->
            assertTrue(
                "Location ${location.id} has invalid width: ${location.mapData.width}",
                location.mapData.width > 0
            )
        }
    }

    @Test
    fun `map dimensions are valid - height greater than 0`() {
        allLocations.forEach { location ->
            assertTrue(
                "Location ${location.id} has invalid height: ${location.mapData.height}",
                location.mapData.height > 0
            )
        }
    }

    @Test
    fun `tiles array matches declared dimensions`() {
        allLocations.forEach { location ->
            val mapData = location.mapData

            // Check row count matches height
            assertEquals(
                "Location ${location.id}: tiles row count (${mapData.tiles.size}) " +
                        "does not match declared height (${mapData.height})",
                mapData.height,
                mapData.tiles.size
            )

            // Check each row width matches declared width
            mapData.tiles.forEachIndexed { rowIndex, row ->
                assertEquals(
                    "Location ${location.id}: row $rowIndex has ${row.size} columns, " +
                            "expected ${mapData.width}",
                    mapData.width,
                    row.size
                )
            }
        }
    }

    // ==================== Route map encounter tests ====================

    @Test
    fun `route maps with encounters have GRASS tiles`() {
        val routeLocations = allLocations.filter {
            it.encounterTable.isNotEmpty() && !it.mapData.metadata.isIndoors
        }

        routeLocations.forEach { location ->
            val hasGrassTiles = location.mapData.tiles.any { row ->
                row.any { tile -> tile == TileType.GRASS }
            }
            assertTrue(
                "Route ${location.id} has encounters but no GRASS tiles",
                hasGrassTiles
            )
        }
    }

    @Test
    fun `cave maps with encounters have GRASS tiles for encounter zones`() {
        val caveLocations = allLocations.filter {
            it.encounterTable.isNotEmpty() && it.mapData.metadata.isIndoors
        }

        caveLocations.forEach { location ->
            val hasGrassTiles = location.mapData.tiles.any { row ->
                row.any { tile -> tile == TileType.GRASS }
            }
            assertTrue(
                "Cave ${location.id} has encounters but no GRASS tiles for encounters",
                hasGrassTiles
            )
        }
    }

    // ==================== Town map tests ====================

    @Test
    fun `town maps without encounters do not have GRASS tiles`() {
        val townLocations = allLocations.filter {
            it.encounterTable.isEmpty() && !it.mapData.metadata.isIndoors
        }

        townLocations.forEach { location ->
            val hasGrassTiles = location.mapData.tiles.any { row ->
                row.any { tile -> tile == TileType.GRASS }
            }
            assertFalse(
                "Town ${location.id} has no encounters but contains GRASS tiles " +
                        "(potential misleading encounter zones)",
                hasGrassTiles
            )
        }
    }

    // ==================== NPC position validity tests ====================

    @Test
    fun `NPCs have valid positions within map bounds`() {
        allLocations.forEach { location ->
            val mapData = location.mapData

            location.npcs.forEach { npc ->
                assertTrue(
                    "NPC ${npc.id} in ${location.id} has negative x position: ${npc.position.x}",
                    npc.position.x >= 0
                )
                assertTrue(
                    "NPC ${npc.id} in ${location.id} has negative y position: ${npc.position.y}",
                    npc.position.y >= 0
                )
                assertTrue(
                    "NPC ${npc.id} in ${location.id} has x position (${npc.position.x}) " +
                            "outside map width (${mapData.width})",
                    npc.position.x < mapData.width
                )
                assertTrue(
                    "NPC ${npc.id} in ${location.id} has y position (${npc.position.y}) " +
                            "outside map height (${mapData.height})",
                    npc.position.y < mapData.height
                )
            }
        }
    }

    @Test
    fun `NPCs are not positioned on WALL tiles`() {
        allLocations.forEach { location ->
            val mapData = location.mapData

            location.npcs.forEach { npc ->
                val tileAtPosition = mapData.tiles.getOrNull(npc.position.y)
                    ?.getOrNull(npc.position.x)

                if (tileAtPosition != null) {
                    assertNotEquals(
                        "NPC ${npc.id} in ${location.id} is positioned on a WALL tile",
                        TileType.WALL,
                        tileAtPosition
                    )
                }
            }
        }
    }

    @Test
    fun `no two NPCs occupy the same position`() {
        allLocations.forEach { location ->
            val positions = location.npcs.map { "${it.position.x},${it.position.y}" }
            val uniquePositions = positions.toSet()

            assertEquals(
                "Location ${location.id} has overlapping NPC positions",
                positions.size,
                uniquePositions.size
            )
        }
    }

    // ==================== Encounter table validity tests ====================

    @Test
    fun `encounter tables reference valid Pastamon IDs`() {
        allLocations.forEach { location ->
            location.encounterTable.forEach { entry ->
                assertTrue(
                    "Location ${location.id} has invalid Pastamon ID: ${entry.pastamonId}. " +
                            "Valid range is 1-108",
                    entry.pastamonId in validPastamonIds
                )
            }
        }
    }

    @Test
    fun `encounter rates are within valid range 0 to 1`() {
        allLocations.forEach { location ->
            location.encounterTable.forEach { entry ->
                assertTrue(
                    "Location ${location.id} has invalid encounter rate for Pastamon ${entry.pastamonId}: " +
                            "${entry.encounterRate}. Must be between 0.0 and 1.0",
                    entry.encounterRate >= 0f && entry.encounterRate <= 1f
                )
            }
        }
    }

    @Test
    fun `encounter level ranges are valid - minLevel less than or equal to maxLevel`() {
        allLocations.forEach { location ->
            location.encounterTable.forEach { entry ->
                assertTrue(
                    "Location ${location.id} has invalid level range for Pastamon ${entry.pastamonId}: " +
                            "minLevel (${entry.minLevel}) > maxLevel (${entry.maxLevel})",
                    entry.minLevel <= entry.maxLevel
                )
            }
        }
    }

    @Test
    fun `encounter levels are positive`() {
        allLocations.forEach { location ->
            location.encounterTable.forEach { entry ->
                assertTrue(
                    "Location ${location.id} has non-positive minLevel for Pastamon ${entry.pastamonId}: " +
                            "${entry.minLevel}",
                    entry.minLevel > 0
                )
                assertTrue(
                    "Location ${location.id} has non-positive maxLevel for Pastamon ${entry.pastamonId}: " +
                            "${entry.maxLevel}",
                    entry.maxLevel > 0
                )
            }
        }
    }

    @Test
    fun `no duplicate Pastamon IDs in same location encounter table`() {
        allLocations.forEach { location ->
            val pastamonIds = location.encounterTable.map { it.pastamonId }
            val uniqueIds = pastamonIds.toSet()

            assertEquals(
                "Location ${location.id} has duplicate Pastamon IDs in encounter table",
                pastamonIds.size,
                uniqueIds.size
            )
        }
    }

    // ==================== Trainer NPC validity tests ====================

    @Test
    fun `trainer NPCs reference valid Pastamon IDs in their teams`() {
        allLocations.forEach { location ->
            location.npcs.filter { it.trainerInfo != null }.forEach { npc ->
                npc.trainerInfo?.team?.forEach { trainerPastamon ->
                    assertTrue(
                        "Trainer ${npc.id} in ${location.id} has invalid Pastamon ID: " +
                                "${trainerPastamon.pastamonId}",
                        trainerPastamon.pastamonId in validPastamonIds
                    )
                }
            }
        }
    }

    @Test
    fun `trainer Pastamon have positive levels`() {
        allLocations.forEach { location ->
            location.npcs.filter { it.trainerInfo != null }.forEach { npc ->
                npc.trainerInfo?.team?.forEach { trainerPastamon ->
                    assertTrue(
                        "Trainer ${npc.id} in ${location.id} has Pastamon ${trainerPastamon.pastamonId} " +
                                "with invalid level: ${trainerPastamon.level}",
                        trainerPastamon.level > 0
                    )
                }
            }
        }
    }

    @Test
    fun `trainer NPCs have non-empty teams`() {
        allLocations.forEach { location ->
            location.npcs.filter { it.trainerInfo != null }.forEach { npc ->
                assertTrue(
                    "Trainer ${npc.id} in ${location.id} has empty team",
                    npc.trainerInfo?.team?.isNotEmpty() == true
                )
            }
        }
    }

    // ==================== Region consistency tests ====================

    @Test
    fun `all locations reference existing regions`() {
        val validRegionIds = LocationDataSource.getAllRegions().map { it.id }.toSet()

        allLocations.forEach { location ->
            assertTrue(
                "Location ${location.id} references non-existent region: ${location.regionId}",
                location.regionId in validRegionIds
            )
        }
    }

    @Test
    fun `all locations have unique IDs`() {
        val locationIds = allLocations.map { it.id }
        val uniqueIds = locationIds.toSet()

        assertEquals(
            "Duplicate location IDs found",
            locationIds.size,
            uniqueIds.size
        )
    }

    // ==================== MapMetadata validity tests ====================

    @Test
    fun `all locations have non-empty map names in metadata`() {
        allLocations.forEach { location ->
            assertTrue(
                "Location ${location.id} has blank map name in metadata",
                location.mapData.metadata.name.isNotBlank()
            )
        }
    }

    @Test
    fun `all locations have non-empty music tracks`() {
        allLocations.forEach { location ->
            assertTrue(
                "Location ${location.id} has blank music track",
                location.mapData.metadata.musicTrack.isNotBlank()
            )
        }
    }
}

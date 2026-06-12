package com.pastamon.data.datasource

// Location data for all game areas
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.world.Climate
import com.pastamon.domain.model.world.EncounterEntry
import com.pastamon.domain.model.world.EventAction
import com.pastamon.domain.model.world.EventTrigger
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.TriggerType
import com.pastamon.domain.model.world.MapMetadata
import com.pastamon.domain.model.world.Region
import com.pastamon.domain.model.world.TileMapData
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.TrainerInfo
import com.pastamon.domain.model.world.TrainerPastamon
// Import NPC and Position from Location.kt (they are defined there)
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position

object LocationDataSource {

    // Helper function to create a town map with paths and structure.
    // Towns have no wild encounters, so the base layer uses GROUND instead of
    // GRASS (GRASS tiles carry an encounter rate and visually signal encounter
    // zones to the player).
    private fun townMapData(name: String, width: Int = 30, height: Int = 25): TileMapData {
        val tiles = MutableList(height) { MutableList(width) { TileType.GROUND } }

        // Create main path through town (horizontal)
        for (x in 0 until width) {
            tiles[height / 2][x] = TileType.PATH
            tiles[height / 2 + 1][x] = TileType.PATH
        }

        // Create vertical path
        for (y in 0 until height) {
            tiles[y][width / 2] = TileType.PATH
            tiles[y][width / 2 + 1] = TileType.PATH
        }

        // Add some ground patches (plazas)
        for (y in (height / 2 - 2)..(height / 2 + 3)) {
            for (x in (width / 2 - 2)..(width / 2 + 3)) {
                if (y in 0 until height && x in 0 until width) {
                    tiles[y][x] = TileType.GROUND
                }
            }
        }

        // Add exit door at bottom of map leading to Route 1
        tiles[height - 1][width / 2] = TileType.PATH
        tiles[height - 1][width / 2 + 1] = TileType.PATH

        return TileMapData(
            width = width,
            height = height,
            tiles = tiles.map { it.toList() },
            metadata = MapMetadata(
                name = name,
                musicTrack = "town_theme",
                isIndoors = false
            )
        )
    }

    // Helper function to create a simple indoor area
    private fun indoorMapData(name: String, width: Int = 12, height: Int = 10): TileMapData {
        val tiles = MutableList(height) { y ->
            MutableList(width) { x ->
                // Walls around edges
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    TileType.WALL
                } else {
                    TileType.GROUND
                }
            }
        }

        // Add door at bottom center
        tiles[height - 1][width / 2] = TileType.DOOR

        // Add some furniture (counters)
        if (width > 4 && height > 4) {
            tiles[2][2] = TileType.COUNTER
            tiles[2][width - 3] = TileType.COUNTER
        }

        return TileMapData(
            width = width,
            height = height,
            tiles = tiles.map { it.toList() },
            metadata = MapMetadata(
                name = name,
                musicTrack = "indoor_theme",
                isIndoors = true
            )
        )
    }

    // Helper function to create a route map with grass patches for wild encounters
    private fun routeMapData(name: String, width: Int = 30, height: Int = 20): TileMapData {
        // Create a map with grass patches in certain areas
        val tiles = MutableList(height) { y ->
            MutableList(width) { x ->
                // Create grass patches in the middle section (avoiding edges)
                val inGrassZone = y in 3..(height - 4) && x in 3..(width - 4)
                // Make ~60% of the grass zone actually grass
                if (inGrassZone && ((x + y) % 3 != 0)) {
                    TileType.GRASS
                } else {
                    TileType.GROUND
                }
            }
        }

        // Add a vertical path through the center for navigation
        for (y in 0 until height) {
            tiles[y][width / 2] = TileType.PATH
            tiles[y][width / 2 + 1] = TileType.PATH
        }

        return TileMapData(
            width = width,
            height = height,
            tiles = tiles.map { it.toList() },
            metadata = MapMetadata(
                name = name,
                musicTrack = "route_theme",
                isIndoors = false
            )
        )
    }

    // Helper function for cave/dungeon maps with encounters
    private fun caveMapData(name: String, width: Int = 25, height: Int = 25): TileMapData {
        val tiles = List(height) { y ->
            List(width) { x ->
                // Walls around edges
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    TileType.WALL
                }
                // Some grass patches for encounters
                else if ((x + y) % 4 == 0 && x > 2 && y > 2) {
                    TileType.GRASS
                } else {
                    TileType.GROUND
                }
            }
        }
        return TileMapData(
            width = width,
            height = height,
            tiles = tiles,
            metadata = MapMetadata(
                name = name,
                musicTrack = "cave_theme",
                isIndoors = true
            )
        )
    }

    private val locations = listOf(
        // TAGLIATELLE TERRITORY (Starting region)
        Location(
            id = "tagliatelle_town",
            name = "Tagliatelle Town",
            regionId = "tagliatelle_territory",
            mapData = townMapData("Tagliatelle Town", width = 30, height = 25),
            encounterTable = emptyList(), // No wild encounters in town
            npcs = listOf(
                NPC(
                    id = "nonna_lucia",
                    name = "Nonna Lucia",
                    position = Position(16, 10),
                    spriteId = "nonna",
                    dialogue = listOf(
                        "Welcome, dear! Ready to start your journey?",
                        "Head south to Route 1 to find wild Pastamon!",
                        "Remember to keep your Pastamon fresh!"
                    ),
                    trainerInfo = null
                ),
                NPC(
                    id = "mom",
                    name = "Mom",
                    position = Position(12, 14),
                    spriteId = "mom",
                    dialogue = listOf(
                        "Don't forget to eat your pasta!",
                        "I packed some Fresh Herbs in your bag.",
                        "Be careful out there!"
                    ),
                    trainerInfo = null
                ),
                NPC(
                    id = "town_guide",
                    name = "Guide",
                    position = Position(18, 14),
                    spriteId = "townsperson",
                    dialogue = listOf(
                        "Welcome to Tagliatelle Town!",
                        "This is where all great Pasta Chefs begin.",
                        "Walk south to reach Route 1 and the Wheat Fields!"
                    ),
                    trainerInfo = null
                )
            ),
            events = listOf(
                // South exit to Route 1
                EventTrigger(
                    id = "exit_south_route1",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(15, 24),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("wheat_fields_route1", 15, 1)
                ),
                EventTrigger(
                    id = "exit_south_route1_2",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(16, 24),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("wheat_fields_route1", 16, 1)
                )
            )
        ),
        Location(
            id = "wheat_fields_route1",
            name = "Route 1 - Wheat Fields",
            regionId = "tagliatelle_territory",
            mapData = routeMapData("Route 1 - Wheat Fields", width = 30, height = 40),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "10", minLevel = 2, maxLevel = 5, encounterRate = 0.40f), // Macaroodle
                EncounterEntry(pastamonId = "12", minLevel = 2, maxLevel = 5, encounterRate = 0.30f), // Farfallino
                EncounterEntry(pastamonId = "14", minLevel = 3, maxLevel = 6, encounterRate = 0.20f), // Linguini
                EncounterEntry(pastamonId = "18", minLevel = 4, maxLevel = 6, encounterRate = 0.10f, isRare = true)  // Vermicelli
            ),
            npcs = listOf(
                NPC(
                    id = "route1_youngster",
                    name = "Youngster Marco",
                    position = Position(15, 15),
                    spriteId = "youngster",
                    dialogue = listOf("I love catching Pastamon in the tall grass!"),
                    trainerInfo = TrainerInfo(
                        trainerClass = "Youngster",
                        team = listOf(
                            TrainerPastamon(pastamonId = "10", level = 4)
                        ),
                        defeatDialogue = "Wow, you're good!",
                        rematchable = true
                    ),
                    lineOfSight = 3
                )
            ),
            events = listOf(
                // North exit back to Tagliatelle Town
                EventTrigger(
                    id = "exit_north_town",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(15, 0),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("tagliatelle_town", 15, 23)
                ),
                EventTrigger(
                    id = "exit_north_town_2",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(16, 0),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("tagliatelle_town", 16, 23)
                ),
                // South exit to Antipasto City
                EventTrigger(
                    id = "exit_south_antipasto",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(15, 39),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("antipasto_city", 15, 1)
                )
            )
        ),
        Location(
            id = "antipasto_city",
            name = "Antipasto City",
            regionId = "tagliatelle_territory",
            mapData = townMapData("Antipasto City", width = 35, height = 30),
            encounterTable = emptyList(),
            npcs = listOf(
                NPC(
                    id = "gym_bruschetta",
                    name = "Sous Chef Bruschetta",
                    position = Position(17, 12),
                    spriteId = "gym_leader",
                    dialogue = listOf("Welcome to my Kitchen! Let's see your skills!"),
                    trainerInfo = TrainerInfo(
                        trainerClass = "Gym Leader",
                        team = listOf(
                            TrainerPastamon(pastamonId = "10", level = 12),
                            TrainerPastamon(pastamonId = "14", level = 14)
                        ),
                        defeatDialogue = "Well cooked!",
                        rematchable = false,
                        prizeItem = null
                    ),
                    lineOfSight = 4
                ),
                NPC(
                    id = "antipasto_nurse",
                    name = "Nurse Risotto",
                    position = Position(20, 18),
                    spriteId = "nurse",
                    dialogue = listOf(
                        "Welcome to the Pastamon Kitchen!",
                        "Let me freshen up your Pastamon!",
                        "Your team has been fully restored!"
                    ),
                    trainerInfo = null
                )
            ),
            events = listOf(
                // North exit back to Route 1
                EventTrigger(
                    id = "exit_north_route1",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(17, 0),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("wheat_fields_route1", 15, 38)
                ),
                EventTrigger(
                    id = "exit_north_route1_2",
                    triggerType = TriggerType.STEP_ON,
                    triggerPosition = Position(18, 0),
                    isOneTime = false,
                    eventAction = EventAction.WarpTo("wheat_fields_route1", 16, 38)
                )
            )
        ),

        // FORMAGGIO FIELDS
        Location(
            id = "cheese_caves",
            name = "Aged Caves",
            regionId = "formaggio_fields",
            mapData = caveMapData("Aged Caves"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "24", minLevel = 8, maxLevel = 12, encounterRate = 0.35f),  // Tortellino
                EncounterEntry(pastamonId = "29", minLevel = 10, maxLevel = 14, encounterRate = 0.25f), // Mezzeluno
                EncounterEntry(pastamonId = "31", minLevel = 10, maxLevel = 14, encounterRate = 0.20f), // Cappelletto
                EncounterEntry(pastamonId = "84", minLevel = 12, maxLevel = 16, encounterRate = 0.10f), // Caciolino
                EncounterEntry(pastamonId = "47", minLevel = 14, maxLevel = 18, encounterRate = 0.05f, isRare = true)   // Lasagnite (rare)
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // CARNIVORO CANYON
        Location(
            id = "carnivoro_canyon",
            name = "Carnivoro Canyon",
            regionId = "carnivoro_canyon",
            mapData = routeMapData("Carnivoro Canyon"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "27", minLevel = 15, maxLevel = 20, encounterRate = 0.40f), // Agnolotto
                EncounterEntry(pastamonId = "49", minLevel = 18, maxLevel = 22, encounterRate = 0.25f), // Cannellonite
                EncounterEntry(pastamonId = "80", minLevel = 20, maxLevel = 25, encounterRate = 0.15f), // Bolognite
                EncounterEntry(pastamonId = "63", minLevel = 22, maxLevel = 26, encounterRate = 0.10f)  // Rigatoni
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // POMODORO PLAINS
        Location(
            id = "tomato_gardens",
            name = "San Marzano Gardens",
            regionId = "pomodoro_plains",
            mapData = routeMapData("San Marzano Gardens"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "71", minLevel = 20, maxLevel = 25, encounterRate = 0.40f), // Marinarion
                EncounterEntry(pastamonId = "76", minLevel = 22, maxLevel = 28, encounterRate = 0.30f), // Arrabiato
                EncounterEntry(pastamonId = "78", minLevel = 24, maxLevel = 28, encounterRate = 0.20f), // Vodkini
                EncounterEntry(pastamonId = "81", minLevel = 25, maxLevel = 30, encounterRate = 0.10f)  // Agliolino
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // BIANCO PEAKS
        Location(
            id = "bianco_summit",
            name = "Bianco Summit",
            regionId = "bianco_peaks",
            mapData = routeMapData("Bianco Summit"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "75", minLevel = 30, maxLevel = 35, encounterRate = 0.30f), // Alfredo
                EncounterEntry(pastamonId = "94", minLevel = 28, maxLevel = 34, encounterRate = 0.35f), // Gelatini
                EncounterEntry(pastamonId = "20", minLevel = 32, maxLevel = 38, encounterRate = 0.20f), // Capellini
                EncounterEntry(pastamonId = "99", minLevel = 40, maxLevel = 45, encounterRate = 0.05f, isRare = true) // Alfredoom (postgame)
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // MARE MEDITERRANEO
        Location(
            id = "asian_quarter",
            name = "Fusion District",
            regionId = "mare_mediterraneo",
            mapData = routeMapData("Fusion District"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "38", minLevel = 25, maxLevel = 32, encounterRate = 0.30f), // Ramini
                EncounterEntry(pastamonId = "41", minLevel = 28, maxLevel = 34, encounterRate = 0.25f), // Udono
                EncounterEntry(pastamonId = "43", minLevel = 30, maxLevel = 36, encounterRate = 0.20f), // Sobatta
                EncounterEntry(pastamonId = "45", minLevel = 32, maxLevel = 38, encounterRate = 0.15f), // Phovee
                EncounterEntry(pastamonId = "40", minLevel = 35, maxLevel = 40, encounterRate = 0.05f, isRare = true)   // Ramenlord (rare, evolved form)
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // MOUNT MARINARA (Final dungeon)
        Location(
            id = "mount_marinara_peak",
            name = "Marinara Crater",
            regionId = "mount_marinara",
            mapData = caveMapData("Marinara Crater"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "72", minLevel = 40, maxLevel = 48, encounterRate = 0.30f), // Marinarex
                EncounterEntry(pastamonId = "77", minLevel = 42, maxLevel = 50, encounterRate = 0.25f), // Arrabiarage
                EncounterEntry(pastamonId = "50", minLevel = 45, maxLevel = 52, encounterRate = 0.20f), // Cannellord
                EncounterEntry(pastamonId = "64", minLevel = 48, maxLevel = 55, encounterRate = 0.15f)  // Rigatank
            ),
            npcs = emptyList(),
            events = emptyList()
        ),

        // SACRED KITCHEN (Legendary location)
        Location(
            id = "sacred_kitchen",
            name = "The Sacred Kitchen",
            regionId = "sacred_kitchen",
            mapData = caveMapData("The Sacred Kitchen"),
            encounterTable = listOf(
                EncounterEntry(pastamonId = "96", minLevel = 50, maxLevel = 50, encounterRate = 1.0f, isRare = true),  // Carbonarax
                EncounterEntry(pastamonId = "97", minLevel = 50, maxLevel = 50, encounterRate = 1.0f, isRare = true)   // Primaverus
            ),
            npcs = emptyList(),
            events = emptyList()
        )
    )

    private val regions = listOf(
        Region(
            id = "tagliatelle_territory",
            name = "Tagliatelle Territory",
            description = "Where your journey begins",
            maps = listOf("tagliatelle_town", "wheat_fields_route1", "antipasto_city"),
            climate = Climate.TEMPERATE,
            specialtyTypes = listOf(PastamonType.WHEAT)
        ),
        Region(
            id = "formaggio_fields",
            name = "Formaggio Fields",
            description = "Land of cheese",
            maps = listOf("cheese_caves"),
            climate = Climate.ALPINE,
            specialtyTypes = listOf(PastamonType.CHEESE)
        ),
        Region(
            id = "carnivoro_canyon",
            name = "Carnivoro Canyon",
            description = "Rugged meat country",
            maps = listOf("carnivoro_canyon"),
            climate = Climate.ARID,
            specialtyTypes = listOf(PastamonType.MEAT)
        ),
        Region(
            id = "pomodoro_plains",
            name = "Pomodoro Plains",
            description = "Sun-soaked tomato farms",
            maps = listOf("tomato_gardens"),
            climate = Climate.MEDITERRANEAN,
            specialtyTypes = listOf(PastamonType.TOMATO)
        ),
        Region(
            id = "bianco_peaks",
            name = "Bianco Peaks",
            description = "Frozen cream mountains",
            maps = listOf("bianco_summit"),
            climate = Climate.ALPINE,
            specialtyTypes = listOf(PastamonType.CREAM, PastamonType.ICE)
        ),
        Region(
            id = "erbe_enclave",
            name = "Erbe Enclave",
            description = "Lush herb gardens",
            maps = emptyList(),
            climate = Climate.TROPICAL,
            specialtyTypes = listOf(PastamonType.HERB)
        ),
        Region(
            id = "verdura_valley",
            name = "Verdura Valley",
            description = "Vegetable paradise",
            maps = emptyList(),
            climate = Climate.TEMPERATE,
            specialtyTypes = listOf(PastamonType.VEGETABLE)
        ),
        Region(
            id = "mare_mediterraneo",
            name = "Mare Mediterraneo",
            description = "Coastal fusion cuisine",
            maps = listOf("asian_quarter"),
            climate = Climate.COASTAL,
            specialtyTypes = listOf(PastamonType.RICE)
        ),
        Region(
            id = "mount_marinara",
            name = "Mount Marinara",
            description = "Volcanic final challenge",
            maps = listOf("mount_marinara_peak"),
            climate = Climate.ARID,
            specialtyTypes = listOf(PastamonType.FIRE)
        ),
        Region(
            id = "sacred_kitchen",
            name = "Sacred Kitchen",
            description = "Mythical floating island",
            maps = listOf("sacred_kitchen"),
            climate = Climate.URBAN,
            specialtyTypes = listOf(PastamonType.LIGHT)
        )
    )

    fun getAllLocations(): List<Location> = locations
    fun getById(id: String): Location? = locations.find { it.id == id }
    fun getByRegion(regionId: String): List<Location> = locations.filter { it.regionId == regionId }
    fun getAllRegions(): List<Region> = regions
    fun getRegionById(id: String): Region? = regions.find { it.id == id }
}

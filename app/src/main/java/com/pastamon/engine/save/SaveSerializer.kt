package com.pastamon.engine.save

import com.pastamon.data.local.database.entities.*
import com.pastamon.domain.model.pastamon.*
import com.pastamon.domain.model.player.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaveSerializer @Inject constructor() {

    private val gson = Gson()

    fun playerToEntity(player: Player): PlayerEntity = PlayerEntity(
        id = player.id,
        name = player.name,
        gender = player.gender.name,
        skinTone = player.appearance.skinTone,
        hairColor = player.appearance.hairColor,
        hairStyle = player.appearance.hairStyle,
        outfit = player.appearance.outfit,
        money = player.money,
        badges = gson.toJson(player.badges.map { it.id }),
        currentLocation = player.currentLocation,
        playTime = player.playTimeSeconds,
        storyProgress = player.storyProgress,
        lastSaveTime = System.currentTimeMillis()
    )

    fun entityToPlayer(entity: PlayerEntity): Player {
        val badgeIds: List<String> = gson.fromJson(
            entity.badges,
            object : TypeToken<List<String>>() {}.type
        )
        val badges = badgeIds.mapNotNull { id -> Badges.ALL.find { it.id == id } }

        return Player(
            id = entity.id,
            name = entity.name,
            gender = Gender.valueOf(entity.gender),
            appearance = PlayerAppearance(
                skinTone = entity.skinTone,
                hairColor = entity.hairColor,
                hairStyle = entity.hairStyle,
                outfit = entity.outfit
            ),
            money = entity.money,
            badges = badges,
            currentLocation = entity.currentLocation,
            playTimeSeconds = entity.playTime,
            storyProgress = entity.storyProgress,
            lastSaveTime = entity.lastSaveTime
        )
    }

    fun pastamonToEntity(pastamon: PastamonInstance): SavedPastamonEntity = SavedPastamonEntity(
        id = pastamon.id,
        speciesId = pastamon.speciesId,
        nickname = pastamon.nickname,
        level = pastamon.level,
        experience = pastamon.experience,
        currentHp = pastamon.currentHp,
        freshness = pastamon.freshness,
        natureId = pastamon.nature.name,
        ivHp = pastamon.ivs.hp,
        ivAtk = pastamon.ivs.attack,
        ivDef = pastamon.ivs.defense,
        ivSpd = pastamon.ivs.speed,
        ivSpecAtk = pastamon.ivs.specialAttack,
        ivSpecDef = pastamon.ivs.specialDefense,
        evHp = pastamon.evs.hp,
        evAtk = pastamon.evs.attack,
        evDef = pastamon.evs.defense,
        evSpd = pastamon.evs.speed,
        evSpecAtk = pastamon.evs.specialAttack,
        evSpecDef = pastamon.evs.specialDefense,
        move1 = pastamon.moves.getOrNull(0),
        move2 = pastamon.moves.getOrNull(1),
        move3 = pastamon.moves.getOrNull(2),
        move4 = pastamon.moves.getOrNull(3),
        heldItem = pastamon.heldItem,
        friendship = pastamon.friendship,
        caughtLocation = pastamon.caughtLocation,
        caughtTime = pastamon.caughtTime,
        originalTrainer = pastamon.originalTrainer,
        isShiny = pastamon.isShiny,
        statusCondition = pastamon.statusCondition?.name,
        isInParty = false,
        partyPosition = null,
        lastFreshnessUpdate = System.currentTimeMillis()
    )

    fun entityToPastamon(entity: SavedPastamonEntity): PastamonInstance = PastamonInstance(
        id = entity.id,
        speciesId = entity.speciesId,
        nickname = entity.nickname,
        level = entity.level,
        experience = entity.experience,
        currentHp = entity.currentHp,
        freshness = entity.freshness,
        nature = PastamonNature.valueOf(entity.natureId),
        ivs = PastamonStats(
            hp = entity.ivHp,
            attack = entity.ivAtk,
            defense = entity.ivDef,
            speed = entity.ivSpd,
            specialAttack = entity.ivSpecAtk,
            specialDefense = entity.ivSpecDef
        ),
        evs = PastamonStats(
            hp = entity.evHp,
            attack = entity.evAtk,
            defense = entity.evDef,
            speed = entity.evSpd,
            specialAttack = entity.evSpecAtk,
            specialDefense = entity.evSpecDef
        ),
        moves = listOfNotNull(entity.move1, entity.move2, entity.move3, entity.move4),
        heldItem = entity.heldItem,
        friendship = entity.friendship,
        caughtLocation = entity.caughtLocation,
        caughtTime = entity.caughtTime,
        originalTrainer = entity.originalTrainer,
        isShiny = entity.isShiny,
        statusCondition = entity.statusCondition?.let { StatusCondition.valueOf(it) }
    )

    fun entitiesToInventory(entities: List<InventoryEntity>): Inventory {
        val items = entities.associate { it.itemId to it.quantity }
        return Inventory(items = items)
    }

    fun entityToProgress(entity: ProgressEntity): GameProgress {
        return GameProgress(
            pastadexSeen = gson.fromJson(entity.pastadexSeen, object : TypeToken<Set<Int>>() {}.type),
            pastadexCaught = gson.fromJson(entity.pastadexCaught, object : TypeToken<Set<Int>>() {}.type),
            defeatedTrainers = gson.fromJson(entity.defeatedTrainers, object : TypeToken<Set<String>>() {}.type),
            visitedLocations = gson.fromJson(entity.visitedLocations, object : TypeToken<Set<String>>() {}.type),
            completedEvents = gson.fromJson(entity.completedEvents, object : TypeToken<Set<String>>() {}.type)
        )
    }
}

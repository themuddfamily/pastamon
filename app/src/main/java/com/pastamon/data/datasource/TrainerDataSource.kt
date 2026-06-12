package com.pastamon.data.datasource

import com.pastamon.domain.model.world.Trainer
import com.pastamon.domain.model.world.TrainerClass
import com.pastamon.domain.model.world.TrainerPastamon

object TrainerDataSource {

    private val trainers = listOf(
        // === GYM LEADERS (Sous Chefs) ===
        Trainer(
            id = "gym_bruschetta",
            name = "Sous Chef Bruschetta",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "10", level = 12, moves = listOf("flour_puff", "dough_punch", "carb_load")), // Macaroodle
                TrainerPastamon(pastamonId = "14", level = 14, moves = listOf("flour_puff", "wheat_whip", "noodle_wrap"))      // Linguini
            ),
            defeatQuote = "Your technique is impressive! Take the Appetizer Badge!",
            prizeMoney = 1400
        ),
        Trainer(
            id = "gym_parmigiano",
            name = "Sous Chef Parmigiano",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "24", level = 18, moves = listOf("cheese_throw", "melted_splash", "string_pull")), // Tortellino
                TrainerPastamon(pastamonId = "84", level = 19, moves = listOf("cheese_throw", "aged_assault")),               // Caciolino
                TrainerPastamon(pastamonId = "25", level = 21, moves = listOf("fondue_wave", "pecorino_shield", "cheese_wheel")) // Tortelloni
            ),
            defeatQuote = "Magnificent! The Curdled Badge is yours!",
            prizeMoney = 2100
        ),
        Trainer(
            id = "gym_prosciutto",
            name = "Sous Chef Prosciutto",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "27", level = 24, moves = listOf("sausage_slap", "prosciutto_slash", "protein_punch")), // Agnolotto
                TrainerPastamon(pastamonId = "49", level = 25, moves = listOf("sausage_slap", "bacon_blast")),                       // Cannellonite
                TrainerPastamon(pastamonId = "28", level = 27, moves = listOf("carnivore_crunch", "iron_defense", "feast_frenzy")) // Agnolotitan
            ),
            defeatQuote = "Well done! Take the Carnivore Badge!",
            prizeMoney = 2700
        ),
        Trainer(
            id = "gym_sanmarzano",
            name = "Sous Chef San Marzano",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "71", level = 30), // Marinarion
                TrainerPastamon(pastamonId = "76", level = 31), // Arrabiato
                TrainerPastamon(pastamonId = "78", level = 32), // Vodkini
                TrainerPastamon(pastamonId = "72", level = 34)  // Marinarex
            ),
            defeatQuote = "Saucy victory! The Sauce Badge is yours!",
            prizeMoney = 3400
        ),
        Trainer(
            id = "gym_bechamel",
            name = "Sous Chef Bechamel",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "75", level = 36), // Alfredo
                TrainerPastamon(pastamonId = "94", level = 37), // Gelatini
                TrainerPastamon(pastamonId = "17", level = 38), // Fettuccine
                TrainerPastamon(pastamonId = "95", level = 40)  // Gelatitan
            ),
            defeatQuote = "Smooth as cream! Take the Bianco Badge!",
            prizeMoney = 4000
        ),
        Trainer(
            id = "gym_basilico",
            name = "Sous Chef Basilico",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "73", level = 42), // Pestoid
                TrainerPastamon(pastamonId = "81", level = 43), // Agliolino
                TrainerPastamon(pastamonId = "82", level = 44), // Agliomega
                TrainerPastamon(pastamonId = "74", level = 46)  // Pestoking
            ),
            defeatQuote = "Aromatic victory! The Aromatic Badge is yours!",
            prizeMoney = 4600
        ),
        Trainer(
            id = "gym_primavera",
            name = "Sous Chef Primavera",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "45", level = 48), // Phovee
                TrainerPastamon(pastamonId = "46", level = 49), // Phominal
                TrainerPastamon(pastamonId = "36", level = 50), // Spätzlite
                TrainerPastamon(pastamonId = "37", level = 52)  // Spätzlord
            ),
            defeatQuote = "Fresh and wonderful! Take the Garden Badge!",
            prizeMoney = 5200
        ),
        Trainer(
            id = "gym_tiramisu",
            name = "Sous Chef Tiramisu",
            trainerClass = TrainerClass.GYM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "86", level = 52), // Cannolion
                TrainerPastamon(pastamonId = "88", level = 53), // Tiramisini
                TrainerPastamon(pastamonId = "90", level = 54), // Panettono
                TrainerPastamon(pastamonId = "87", level = 55), // Cannolord
                TrainerPastamon(pastamonId = "89", level = 57)  // Tiramisoul
            ),
            defeatQuote = "Sweet victory! The Dolce Badge completes your collection!",
            prizeMoney = 5700
        ),

        // === TEAM OVERCOOKED ===
        Trainer(
            id = "grunt_001",
            name = "Team Overcooked Grunt",
            trainerClass = TrainerClass.TEAM_GRUNT,
            team = listOf(
                TrainerPastamon(pastamonId = "55", level = 15) // Fusillisk
            ),
            defeatQuote = "Chef Mushy will hear about this!",
            prizeMoney = 600
        ),
        Trainer(
            id = "admin_soggy",
            name = "Admin Soggy",
            trainerClass = TrainerClass.TEAM_ADMIN,
            team = listOf(
                TrainerPastamon(pastamonId = "41", level = 35), // Udono
                TrainerPastamon(pastamonId = "23", level = 36), // Bucatitan
                TrainerPastamon(pastamonId = "42", level = 38)  // Udoninja
            ),
            defeatQuote = "You've made me all soggy with rage!",
            prizeMoney = 3800
        ),
        Trainer(
            id = "admin_bland",
            name = "Admin Bland",
            trainerClass = TrainerClass.TEAM_ADMIN,
            team = listOf(
                TrainerPastamon(pastamonId = "36", level = 40), // Spätzlite
                TrainerPastamon(pastamonId = "62", level = 42), // Gemellord
                TrainerPastamon(pastamonId = "37", level = 44)  // Spätzlord
            ),
            defeatQuote = "My calculations were... off.",
            prizeMoney = 4400
        ),
        Trainer(
            id = "admin_burnt",
            name = "Admin Burnt",
            trainerClass = TrainerClass.TEAM_ADMIN,
            team = listOf(
                TrainerPastamon(pastamonId = "8", level = 42),  // Pennoni
                TrainerPastamon(pastamonId = "77", level = 44), // Arrabiarage
                TrainerPastamon(pastamonId = "9", level = 46)   // Pennihilator
            ),
            defeatQuote = "BURNED OUT! But I'll be back!",
            prizeMoney = 4600
        ),
        Trainer(
            id = "chef_mushy",
            name = "Chef Mushy",
            trainerClass = TrainerClass.TEAM_LEADER,
            team = listOf(
                TrainerPastamon(pastamonId = "56", level = 48), // Fusillord
                TrainerPastamon(pastamonId = "66", level = 49), // Paccheroid
                TrainerPastamon(pastamonId = "64", level = 50), // Rigatank
                TrainerPastamon(pastamonId = "48", level = 52), // Lasagnoth
                TrainerPastamon(pastamonId = "98", level = 55)  // Bolognox (corrupted)
            ),
            defeatQuote = "No... my perfect recipe... ruined!",
            prizeMoney = 10000
        ),

        // === ELITE FOUR ===
        Trainer(
            id = "elite_antipasto",
            name = "Chef Antipasto",
            trainerClass = TrainerClass.ELITE_FOUR,
            team = listOf(
                TrainerPastamon(pastamonId = "26", level = 58), // Tortellord
                TrainerPastamon(pastamonId = "6", level = 58),  // Raviolord
                TrainerPastamon(pastamonId = "28", level = 60), // Agnolotitan
                TrainerPastamon(pastamonId = "32", level = 60), // Cappellacci
                TrainerPastamon(pastamonId = "35", level = 62)  // Gnoccitank
            ),
            defeatQuote = "A fine appetizer to your championship journey!",
            prizeMoney = 6200
        ),
        Trainer(
            id = "elite_secondo",
            name = "Chef Secondo",
            trainerClass = TrainerClass.ELITE_FOUR,
            team = listOf(
                TrainerPastamon(pastamonId = "48", level = 60), // Lasagnoth
                TrainerPastamon(pastamonId = "50", level = 60), // Cannellord
                TrainerPastamon(pastamonId = "64", level = 62), // Rigatank
                TrainerPastamon(pastamonId = "70", level = 62), // Tagliatelle
                TrainerPastamon(pastamonId = "54", level = 64)  // Zititan
            ),
            defeatQuote = "Your main course was delicious!",
            prizeMoney = 6400
        ),
        Trainer(
            id = "elite_contorno",
            name = "Chef Contorno",
            trainerClass = TrainerClass.ELITE_FOUR,
            team = listOf(
                TrainerPastamon(pastamonId = "74", level = 62), // Pestoking
                TrainerPastamon(pastamonId = "46", level = 62), // Phominal
                TrainerPastamon(pastamonId = "82", level = 64), // Agliomega
                TrainerPastamon(pastamonId = "101", level = 64), // Orecchioracle
                TrainerPastamon(pastamonId = "85", level = 66)  // Caciocavallo
            ),
            defeatQuote = "You complemented your dishes well!",
            prizeMoney = 6600
        ),
        Trainer(
            id = "elite_digestivo",
            name = "Chef Digestivo",
            trainerClass = TrainerClass.ELITE_FOUR,
            team = listOf(
                TrainerPastamon(pastamonId = "89", level = 64), // Tiramisoul
                TrainerPastamon(pastamonId = "91", level = 64), // Panettongel
                TrainerPastamon(pastamonId = "95", level = 66), // Gelatitan
                TrainerPastamon(pastamonId = "87", level = 66), // Cannolord
                TrainerPastamon(pastamonId = "93", level = 68)  // Biscottitan
            ),
            defeatQuote = "A sweet ending to your Elite Four challenge!",
            prizeMoney = 6800
        ),

        // === CHAMPION ===
        Trainer(
            id = "champion_alfredo",
            name = "Grandmaster Alfredo",
            trainerClass = TrainerClass.CHAMPION,
            team = listOf(
                TrainerPastamon(pastamonId = "3", level = 68),  // Spaghettitan
                TrainerPastamon(pastamonId = "6", level = 68),  // Raviolord
                TrainerPastamon(pastamonId = "9", level = 70),  // Pennihilator
                TrainerPastamon(pastamonId = "48", level = 70), // Lasagnoth
                TrainerPastamon(pastamonId = "40", level = 72), // Ramenlord
                TrainerPastamon(pastamonId = "99", level = 75)  // Alfredoom
            ),
            defeatQuote = "Magnifico! You are the new Champion of Il Regno di Pasta!",
            prizeMoney = 15000
        )
    )

    fun getAllTrainers(): List<Trainer> = trainers
    fun getById(id: String): Trainer? = trainers.find { it.id == id }
    fun getByClass(trainerClass: TrainerClass): List<Trainer> = trainers.filter { it.trainerClass == trainerClass }
    fun getGymLeaders(): List<Trainer> = getByClass(TrainerClass.GYM_LEADER)
    fun getEliteFour(): List<Trainer> = getByClass(TrainerClass.ELITE_FOUR)
}

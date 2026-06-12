package com.pastamon.data.datasource

import com.pastamon.domain.model.pastamon.*

/**
 * Data source providing all 108 Pastamon species.
 * This is the master Pastadex data containing every Pastamon in the game.
 */
object PastamonDataSource {

    val allPastamon: List<PastamonSpecies> by lazy {
        listOf(
            // ==================== STARTERS (001-009) ====================

            // Spaghetti Line (Wheat Starter)
            PastamonSpecies(
                id = 1,
                name = "Spaghettini",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 45, attack = 49, defense = 49, speed = 65, specialAttack = 50, specialDefense = 50),
                ability = "Al Dente",
                abilityDescription = "Boosts Speed by 50% when HP falls below 1/3.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 2, level = 16),
                category = PastamonCategory.STARTER,
                description = "A thin, agile pasta that whips its noodle body with surprising speed."
            ),
            PastamonSpecies(
                id = 2,
                name = "Spaghettoni",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 60, attack = 62, defense = 63, speed = 80, specialAttack = 65, specialDefense = 65),
                ability = "Al Dente",
                abilityDescription = "Boosts Speed by 50% when HP falls below 1/3.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 3, level = 36),
                category = PastamonCategory.STARTER,
                description = "Its thicker strands pack more power, able to ensnare foes with ease."
            ),
            PastamonSpecies(
                id = 3,
                name = "Spaghettitan",
                types = listOf(PastamonType.WHEAT, PastamonType.STEEL),
                baseStats = PastamonStats(hp = 80, attack = 82, defense = 83, speed = 100, specialAttack = 85, specialDefense = 85),
                ability = "Pasta Perfection",
                abilityDescription = "All pasta-type moves get a 30% power boost.",
                catchRate = 45,
                evolutionChain = null,
                category = PastamonCategory.STARTER,
                description = "A legendary pasta warrior whose steel-infused strands can cut through anything."
            ),

            // Ravioli Line (Wheat/Cheese Starter)
            PastamonSpecies(
                id = 4,
                name = "Raviolito",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 50, attack = 52, defense = 55, speed = 43, specialAttack = 55, specialDefense = 55),
                ability = "Stuffed Shield",
                abilityDescription = "Reduces damage from first hit each battle by 50%.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 5, level = 16),
                category = PastamonCategory.STARTER,
                description = "A small dumpling-like Pastamon with a soft cheese filling."
            ),
            PastamonSpecies(
                id = 5,
                name = "Raviolion",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 65, attack = 70, defense = 75, speed = 55, specialAttack = 72, specialDefense = 72),
                ability = "Stuffed Shield",
                abilityDescription = "Reduces damage from first hit each battle by 50%.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 6, level = 36),
                category = PastamonCategory.STARTER,
                description = "Its larger form can store more filling, making it tougher in battle."
            ),
            PastamonSpecies(
                id = 6,
                name = "Raviolord",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 85, attack = 92, defense = 100, speed = 65, specialAttack = 95, specialDefense = 95),
                ability = "Filling Fury",
                abilityDescription = "Changes type based on the filling used; gains STAB on filling-type moves.",
                catchRate = 45,
                evolutionChain = null,
                category = PastamonCategory.STARTER,
                description = "The ultimate stuffed pasta, able to change its filling mid-battle."
            ),

            // Penne Line (Wheat/Fire Starter)
            PastamonSpecies(
                id = 7,
                name = "Pennette",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 44, attack = 58, defense = 44, speed = 61, specialAttack = 48, specialDefense = 48),
                ability = "Tube Rush",
                abilityDescription = "Contact moves have 20% chance to trap the opponent for 2-3 turns.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 8, level = 16),
                category = PastamonCategory.STARTER,
                description = "Its tube-shaped body allows sauce to flow through it like fuel."
            ),
            PastamonSpecies(
                id = 8,
                name = "Pennoni",
                types = listOf(PastamonType.WHEAT, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 59, attack = 78, defense = 59, speed = 76, specialAttack = 62, specialDefense = 62),
                ability = "Tube Rush",
                abilityDescription = "Contact moves have 20% chance to trap the opponent for 2-3 turns.",
                catchRate = 45,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 9, level = 36),
                category = PastamonCategory.STARTER,
                description = "Spicy sauce flows through its tubes, making it burn with intensity."
            ),
            PastamonSpecies(
                id = 9,
                name = "Pennihilator",
                types = listOf(PastamonType.WHEAT, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 79, attack = 103, defense = 74, speed = 101, specialAttack = 82, specialDefense = 82),
                ability = "Arrabiata Mode",
                abilityDescription = "Fire moves gain +50% power but user takes 10% recoil damage.",
                catchRate = 45,
                evolutionChain = null,
                category = PastamonCategory.STARTER,
                description = "The spiciest Pastamon alive. Its tubes glow red-hot in battle."
            ),

            // ==================== COMMON WHEAT FAMILY (010-023) ====================

            // Fettuccine Line
            PastamonSpecies(
                id = 10,
                name = "Fettuccino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 40, attack = 45, defense = 40, speed = 50, specialAttack = 45, specialDefense = 45),
                ability = "Ribbon Form",
                abilityDescription = "Evasion increases by 10% each turn in battle.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 11, level = 18),
                category = PastamonCategory.COMMON,
                description = "A ribbon-shaped pasta that dances gracefully in the wind."
            ),
            PastamonSpecies(
                id = 11,
                name = "Fettuccine",
                types = listOf(PastamonType.WHEAT, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 65, attack = 70, defense = 65, speed = 75, specialAttack = 70, specialDefense = 70),
                ability = "Ribbon Form",
                abilityDescription = "Evasion increases by 10% each turn in battle.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its wide ribbons can slice through the air with precision."
            ),

            // Linguine Line
            PastamonSpecies(
                id = 12,
                name = "Linguini",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 42, attack = 48, defense = 42, speed = 55, specialAttack = 42, specialDefense = 42),
                ability = "Tongue Tied",
                abilityDescription = "Opponents have 20% chance to fail moves due to confusion.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 13, level = 20),
                category = PastamonCategory.COMMON,
                description = "A tongue-shaped pasta known for confusing its opponents."
            ),
            PastamonSpecies(
                id = 13,
                name = "Linguinox",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 67, attack = 73, defense = 67, speed = 80, specialAttack = 67, specialDefense = 67),
                ability = "Tongue Tied",
                abilityDescription = "Opponents have 20% chance to fail moves due to confusion.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its psychic waves resemble the shape of its flat, tongue-like body."
            ),

            // Tagliatelle Line
            PastamonSpecies(
                id = 14,
                name = "Tagliatini",
                types = listOf(PastamonType.WHEAT, PastamonType.EGG),
                baseStats = PastamonStats(hp = 44, attack = 44, defense = 44, speed = 44, specialAttack = 52, specialDefense = 52),
                ability = "Egg Enriched",
                abilityDescription = "Healing moves restore 25% more HP.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 15, level = 22),
                category = PastamonCategory.COMMON,
                description = "Made with fresh egg pasta, it has a golden, healthy glow."
            ),
            PastamonSpecies(
                id = 15,
                name = "Tagliatelle",
                types = listOf(PastamonType.WHEAT, PastamonType.EGG),
                baseStats = PastamonStats(hp = 69, attack = 69, defense = 69, speed = 69, specialAttack = 77, specialDefense = 77),
                ability = "Egg Enriched",
                abilityDescription = "Healing moves restore 25% more HP.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "The egg-rich pasta emits a warm, nurturing aura."
            ),

            // Pappardelle Line
            PastamonSpecies(
                id = 16,
                name = "Papparino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 50, attack = 55, defense = 55, speed = 35, specialAttack = 40, specialDefense = 40),
                ability = "Wide Stance",
                abilityDescription = "Cannot be flinched; immune to forced switching.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 17, level = 24),
                category = PastamonCategory.COMMON,
                description = "A wide, flat pasta that refuses to budge from its position."
            ),
            PastamonSpecies(
                id = 17,
                name = "Pappardelle",
                types = listOf(PastamonType.WHEAT, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 85, attack = 85, defense = 85, speed = 50, specialAttack = 60, specialDefense = 60),
                ability = "Wide Stance",
                abilityDescription = "Cannot be flinched; immune to forced switching.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its wide ribbons are perfect for holding hearty meat sauces."
            ),

            // Orzo Line
            PastamonSpecies(
                id = 18,
                name = "Orzino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 35, attack = 35, defense = 35, speed = 70, specialAttack = 40, specialDefense = 40),
                ability = "Grain Swarm",
                abilityDescription = "Summons 2-3 copies that each take one hit before disappearing.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 19, level = 16),
                category = PastamonCategory.COMMON,
                description = "A tiny rice-shaped pasta that travels in swarms."
            ),
            PastamonSpecies(
                id = 19,
                name = "Orzo",
                types = listOf(PastamonType.WHEAT, PastamonType.RICE),
                baseStats = PastamonStats(hp = 55, attack = 55, defense = 55, speed = 95, specialAttack = 60, specialDefense = 60),
                ability = "Grain Swarm",
                abilityDescription = "Summons 2-3 copies that each take one hit before disappearing.",
                catchRate = 150,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Commands vast swarms of grain-shaped pasta in battle."
            ),

            // Capellini Line
            PastamonSpecies(
                id = 20,
                name = "Capellino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 30, attack = 35, defense = 30, speed = 80, specialAttack = 45, specialDefense = 45),
                ability = "Angel Hair",
                abilityDescription = "Immune to Ground-type moves; can float.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 21, level = 18),
                category = PastamonCategory.COMMON,
                description = "The thinnest of all pasta, light enough to float on a breeze."
            ),
            PastamonSpecies(
                id = 21,
                name = "Capellini",
                types = listOf(PastamonType.WHEAT, PastamonType.AIR),
                baseStats = PastamonStats(hp = 50, attack = 55, defense = 50, speed = 110, specialAttack = 70, specialDefense = 70),
                ability = "Angel Hair",
                abilityDescription = "Immune to Ground-type moves; can float.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "So light it seems to dance on the air itself."
            ),

            // Vermicelli Line
            PastamonSpecies(
                id = 22,
                name = "Vermicellito",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 38, attack = 42, defense = 38, speed = 58, specialAttack = 48, specialDefense = 48),
                ability = "Wormy Wriggle",
                abilityDescription = "Has 25% chance to dodge physical attacks.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 23, level = 20),
                category = PastamonCategory.COMMON,
                description = "A worm-like pasta that wriggles to avoid attacks."
            ),
            PastamonSpecies(
                id = 23,
                name = "Vermicelli",
                types = listOf(PastamonType.WHEAT, PastamonType.BUG),
                baseStats = PastamonStats(hp = 60, attack = 67, defense = 60, speed = 83, specialAttack = 73, specialDefense = 73),
                ability = "Wormy Wriggle",
                abilityDescription = "Has 25% chance to dodge physical attacks.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its worm-like movements are hypnotic and evasive."
            ),

            // ==================== STUFFED FAMILY (024-032) ====================

            // Tortellini Line
            PastamonSpecies(
                id = 24,
                name = "Tortellino",
                types = listOf(PastamonType.WHEAT, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 48, attack = 52, defense = 58, speed = 38, specialAttack = 48, specialDefense = 48),
                ability = "Belly Full",
                abilityDescription = "Immune to hunger-based status effects; HP draining moves heal 25% more.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 25, level = 20),
                category = PastamonCategory.COMMON,
                description = "A ring-shaped stuffed pasta with a savory meat filling."
            ),
            PastamonSpecies(
                id = 25,
                name = "Tortellini",
                types = listOf(PastamonType.WHEAT, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 73, attack = 77, defense = 83, speed = 53, specialAttack = 73, specialDefense = 73),
                ability = "Belly Full",
                abilityDescription = "Immune to hunger-based status effects; HP draining moves heal 25% more.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Legend says its shape was inspired by the goddess Venus."
            ),

            // Cappelletti Line
            PastamonSpecies(
                id = 26,
                name = "Cappellettino",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 46, attack = 46, defense = 52, speed = 42, specialAttack = 56, specialDefense = 56),
                ability = "Little Hat",
                abilityDescription = "Reduces damage from aerial and falling attacks by 50%.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 27, level = 22),
                category = PastamonCategory.COMMON,
                description = "A hat-shaped pasta that protects itself with its domed top."
            ),
            PastamonSpecies(
                id = 27,
                name = "Cappelletti",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 71, attack = 71, defense = 77, speed = 57, specialAttack = 81, specialDefense = 81),
                ability = "Little Hat",
                abilityDescription = "Reduces damage from aerial and falling attacks by 50%.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its hat-like shape can deflect attacks from above."
            ),

            // Agnolotti Line
            PastamonSpecies(
                id = 28,
                name = "Agnolottino",
                types = listOf(PastamonType.WHEAT, PastamonType.VEGETABLE),
                baseStats = PastamonStats(hp = 50, attack = 45, defense = 50, speed = 40, specialAttack = 60, specialDefense = 60),
                ability = "Veggie Boost",
                abilityDescription = "Grass and Vegetable-type moves deal 25% more damage.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 29, level = 24),
                category = PastamonCategory.COMMON,
                description = "A small pillow pasta stuffed with fresh vegetables."
            ),
            PastamonSpecies(
                id = 29,
                name = "Agnolotti",
                types = listOf(PastamonType.WHEAT, PastamonType.VEGETABLE),
                baseStats = PastamonStats(hp = 75, attack = 70, defense = 75, speed = 55, specialAttack = 85, specialDefense = 85),
                ability = "Veggie Boost",
                abilityDescription = "Grass and Vegetable-type moves deal 25% more damage.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its vegetable filling gives it a connection to nature."
            ),

            // Mezzelune Line
            PastamonSpecies(
                id = 30,
                name = "Mezzalunino",
                types = listOf(PastamonType.WHEAT, PastamonType.DARK),
                baseStats = PastamonStats(hp = 45, attack = 55, defense = 45, speed = 55, specialAttack = 55, specialDefense = 55),
                ability = "Half Moon",
                abilityDescription = "Power increases by 30% at night; decreases by 15% during day.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 31, level = 26),
                category = PastamonCategory.COMMON,
                description = "A crescent-shaped pasta that draws power from the moon."
            ),
            PastamonSpecies(
                id = 31,
                name = "Mezzelune",
                types = listOf(PastamonType.WHEAT, PastamonType.DARK),
                baseStats = PastamonStats(hp = 70, attack = 80, defense = 70, speed = 80, specialAttack = 80, specialDefense = 80),
                ability = "Half Moon",
                abilityDescription = "Power increases by 30% at night; decreases by 15% during day.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Said to be most powerful under the light of a half moon."
            ),

            // Culurgiones
            PastamonSpecies(
                id = 32,
                name = "Culurgiones",
                types = listOf(PastamonType.WHEAT, PastamonType.POTATO),
                baseStats = PastamonStats(hp = 80, attack = 75, defense = 80, speed = 45, specialAttack = 70, specialDefense = 70),
                ability = "Sardinian Spirit",
                abilityDescription = "Immune to status effects from non-contact moves.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "A braided Sardinian pasta with potato and mint filling."
            ),

            // ==================== POTATO FAMILY (033-037) ====================

            // Gnocchi Line
            PastamonSpecies(
                id = 33,
                name = "Gnocchino",
                types = listOf(PastamonType.POTATO),
                baseStats = PastamonStats(hp = 55, attack = 50, defense = 55, speed = 30, specialAttack = 45, specialDefense = 45),
                ability = "Pillowy Bounce",
                abilityDescription = "Reduces damage from contact moves by 25%.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 34, level = 18),
                category = PastamonCategory.COMMON,
                description = "A small, bouncy potato dumpling with a soft exterior."
            ),
            PastamonSpecies(
                id = 34,
                name = "Gnocchi",
                types = listOf(PastamonType.POTATO),
                baseStats = PastamonStats(hp = 80, attack = 75, defense = 80, speed = 45, specialAttack = 70, specialDefense = 70),
                ability = "Pillowy Bounce",
                abilityDescription = "Reduces damage from contact moves by 25%.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its ridged surface helps it grip sauces and deflect attacks."
            ),

            // Gnudi Line
            PastamonSpecies(
                id = 35,
                name = "Gnudino",
                types = listOf(PastamonType.CHEESE, PastamonType.VEGETABLE),
                baseStats = PastamonStats(hp = 50, attack = 40, defense = 50, speed = 35, specialAttack = 60, specialDefense = 60),
                ability = "Naked Dough",
                abilityDescription = "Takes 25% less damage from special attacks but 25% more from physical.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 36, level = 22),
                category = PastamonCategory.COMMON,
                description = "A naked ravioli made of ricotta and spinach."
            ),
            PastamonSpecies(
                id = 36,
                name = "Gnudi",
                types = listOf(PastamonType.CHEESE, PastamonType.VEGETABLE),
                baseStats = PastamonStats(hp = 75, attack = 60, defense = 75, speed = 50, specialAttack = 90, specialDefense = 90),
                ability = "Naked Dough",
                abilityDescription = "Takes 25% less damage from special attacks but 25% more from physical.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its soft, unarmored body is deceptively powerful."
            ),

            // Malfatti
            PastamonSpecies(
                id = 37,
                name = "Malfatti",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 70, attack = 65, defense = 70, speed = 55, specialAttack = 75, specialDefense = 75),
                ability = "Misshapen",
                abilityDescription = "Opponent's accuracy is reduced by 10% against this Pastamon.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "An intentionally misshapen pasta that's hard to target."
            ),

            // ==================== RICE/ASIAN NOODLE FAMILY (038-046) ====================

            // Risotto Line
            PastamonSpecies(
                id = 38,
                name = "Risottino",
                types = listOf(PastamonType.RICE),
                baseStats = PastamonStats(hp = 48, attack = 42, defense = 48, speed = 38, specialAttack = 58, specialDefense = 58),
                ability = "Creamy Coating",
                abilityDescription = "Status moves have 30% chance to miss.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 39, level = 20),
                category = PastamonCategory.COMMON,
                description = "A small mound of creamy rice with a protective coating."
            ),
            PastamonSpecies(
                id = 39,
                name = "Risotto",
                types = listOf(PastamonType.RICE, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 73, attack = 62, defense = 73, speed = 53, specialAttack = 88, specialDefense = 88),
                ability = "Creamy Coating",
                abilityDescription = "Status moves have 30% chance to miss.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its creamy consistency makes it resistant to many ailments."
            ),

            // Arancini Line
            PastamonSpecies(
                id = 40,
                name = "Arancinino",
                types = listOf(PastamonType.RICE, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 52, attack = 58, defense = 52, speed = 42, specialAttack = 52, specialDefense = 52),
                ability = "Fried Armor",
                abilityDescription = "Physical defense increases by 50% but takes 2x damage from Water-type.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 41, level = 22),
                category = PastamonCategory.COMMON,
                description = "A small fried rice ball with a crispy, protective shell."
            ),
            PastamonSpecies(
                id = 41,
                name = "Arancini",
                types = listOf(PastamonType.RICE, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 77, attack = 88, defense = 77, speed = 57, specialAttack = 77, specialDefense = 77),
                ability = "Fried Armor",
                abilityDescription = "Physical defense increases by 50% but takes 2x damage from Water-type.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its golden fried exterior can withstand tremendous force."
            ),

            // Ramen Line
            PastamonSpecies(
                id = 42,
                name = "Ramenling",
                types = listOf(PastamonType.WHEAT, PastamonType.WATER),
                baseStats = PastamonStats(hp = 45, attack = 50, defense = 40, speed = 60, specialAttack = 55, specialDefense = 55),
                ability = "Broth Bath",
                abilityDescription = "Restores 1/16 HP each turn in rain or water.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 43, level = 24),
                category = PastamonCategory.COMMON,
                description = "A noodle that thrives in warm, soupy environments."
            ),
            PastamonSpecies(
                id = 43,
                name = "Ramenator",
                types = listOf(PastamonType.WHEAT, PastamonType.WATER),
                baseStats = PastamonStats(hp = 70, attack = 80, defense = 65, speed = 85, specialAttack = 80, specialDefense = 80),
                ability = "Broth Bath",
                abilityDescription = "Restores 1/16 HP each turn in rain or water.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Commands the power of rich, flavorful broth."
            ),

            // Udon Line
            PastamonSpecies(
                id = 44,
                name = "Udonling",
                types = listOf(PastamonType.WHEAT, PastamonType.ICE),
                baseStats = PastamonStats(hp = 55, attack = 55, defense = 55, speed = 40, specialAttack = 55, specialDefense = 55),
                ability = "Cold Noodle",
                abilityDescription = "Ice-type moves gain 25% power; immune to Freeze status.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 45, level = 26),
                category = PastamonCategory.COMMON,
                description = "A thick, chewy noodle often served cold."
            ),
            PastamonSpecies(
                id = 45,
                name = "Udontitan",
                types = listOf(PastamonType.WHEAT, PastamonType.ICE),
                baseStats = PastamonStats(hp = 85, attack = 85, defense = 85, speed = 55, specialAttack = 85, specialDefense = 85),
                ability = "Cold Noodle",
                abilityDescription = "Ice-type moves gain 25% power; immune to Freeze status.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its thick, frozen strands can withstand extreme cold."
            ),

            // Soba
            PastamonSpecies(
                id = 46,
                name = "Sobaken",
                types = listOf(PastamonType.WHEAT, PastamonType.HERB),
                baseStats = PastamonStats(hp = 65, attack = 65, defense = 65, speed = 80, specialAttack = 75, specialDefense = 75),
                ability = "Buckwheat Boost",
                abilityDescription = "Speed increases by one stage when switching in.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Made from buckwheat, this noodle is fast and nutritious."
            ),

            // ==================== BAKED FAMILY (047-054) ====================

            // Lasagna Line
            PastamonSpecies(
                id = 47,
                name = "Lasagnino",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 60, attack = 55, defense = 65, speed = 25, specialAttack = 50, specialDefense = 50),
                ability = "Layered Defense",
                abilityDescription = "Each hit reduces damage by 5% (stacks up to 5 times).",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 48, level = 28),
                category = PastamonCategory.COMMON,
                description = "A small layered pasta that builds up defensive power."
            ),
            PastamonSpecies(
                id = 48,
                name = "Lasagna",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 95, attack = 80, defense = 100, speed = 35, specialAttack = 75, specialDefense = 75),
                ability = "Layered Defense",
                abilityDescription = "Each hit reduces damage by 5% (stacks up to 5 times).",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its many layers make it incredibly difficult to defeat."
            ),

            // Cannelloni Line
            PastamonSpecies(
                id = 49,
                name = "Cannellini",
                types = listOf(PastamonType.WHEAT, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 55, attack = 60, defense = 55, speed = 35, specialAttack = 55, specialDefense = 55),
                ability = "Rolled Up",
                abilityDescription = "Can use Rollout without needing to charge.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 50, level = 26),
                category = PastamonCategory.COMMON,
                description = "A rolled tube pasta filled with savory meat."
            ),
            PastamonSpecies(
                id = 50,
                name = "Cannelloni",
                types = listOf(PastamonType.WHEAT, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 80, attack = 90, defense = 80, speed = 50, specialAttack = 80, specialDefense = 80),
                ability = "Rolled Up",
                abilityDescription = "Can use Rollout without needing to charge.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its large rolled form can steamroll through opponents."
            ),

            // Manicotti Line
            PastamonSpecies(
                id = 51,
                name = "Manicottino",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 50, attack = 45, defense = 50, speed = 40, specialAttack = 65, specialDefense = 65),
                ability = "Stuffed Sleeves",
                abilityDescription = "Can hold two items instead of one.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 52, level = 28),
                category = PastamonCategory.COMMON,
                description = "A tube pasta whose sleeves can hold extra items."
            ),
            PastamonSpecies(
                id = 52,
                name = "Manicotti",
                types = listOf(PastamonType.WHEAT, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 75, attack = 65, defense = 75, speed = 55, specialAttack = 95, specialDefense = 95),
                ability = "Stuffed Sleeves",
                abilityDescription = "Can hold two items instead of one.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its large sleeves can store powerful items."
            ),

            // Pastitsio Line
            PastamonSpecies(
                id = 53,
                name = "Pastitsino",
                types = listOf(PastamonType.WHEAT, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 58, attack = 58, defense = 58, speed = 32, specialAttack = 58, specialDefense = 58),
                ability = "Bechamel Barrier",
                abilityDescription = "Creates a barrier that absorbs the first special attack.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 54, level = 30),
                category = PastamonCategory.COMMON,
                description = "A Greek-style baked pasta with a creamy topping."
            ),
            PastamonSpecies(
                id = 54,
                name = "Pastitsio",
                types = listOf(PastamonType.WHEAT, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 88, attack = 88, defense = 88, speed = 42, specialAttack = 88, specialDefense = 88),
                ability = "Bechamel Barrier",
                abilityDescription = "Creates a barrier that absorbs the first special attack.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its thick bechamel layer provides excellent protection."
            ),

            // ==================== SPIRAL FAMILY (055-062) ====================

            // Fusilli Line
            PastamonSpecies(
                id = 55,
                name = "Fusillino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 42, attack = 55, defense = 42, speed = 65, specialAttack = 45, specialDefense = 45),
                ability = "Spiral Power",
                abilityDescription = "Attack power increases by 10% each consecutive hit.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 56, level = 18),
                category = PastamonCategory.COMMON,
                description = "A small corkscrew pasta that spins into battle."
            ),
            PastamonSpecies(
                id = 56,
                name = "Fusilli",
                types = listOf(PastamonType.WHEAT, PastamonType.ELECTRIC),
                baseStats = PastamonStats(hp = 62, attack = 80, defense = 62, speed = 90, specialAttack = 65, specialDefense = 65),
                ability = "Spiral Power",
                abilityDescription = "Attack power increases by 10% each consecutive hit.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its spinning motion generates static electricity."
            ),

            // Rotini Line
            PastamonSpecies(
                id = 57,
                name = "Rotinino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 44, attack = 52, defense = 48, speed = 58, specialAttack = 48, specialDefense = 48),
                ability = "Tight Twist",
                abilityDescription = "Cannot be trapped or bound by moves.",
                catchRate = 255,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 58, level = 20),
                category = PastamonCategory.COMMON,
                description = "A tightly twisted pasta that's hard to hold onto."
            ),
            PastamonSpecies(
                id = 58,
                name = "Rotini",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 69, attack = 77, defense = 73, speed = 83, specialAttack = 73, specialDefense = 73),
                ability = "Tight Twist",
                abilityDescription = "Cannot be trapped or bound by moves.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its complex twists confuse those who try to understand it."
            ),

            // Cavatappi Line
            PastamonSpecies(
                id = 59,
                name = "Cavatappino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 46, attack = 56, defense = 46, speed = 52, specialAttack = 52, specialDefense = 52),
                ability = "Corkscrew",
                abilityDescription = "Piercing moves deal 25% more damage.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 60, level = 22),
                category = PastamonCategory.COMMON,
                description = "A corkscrew-shaped pasta that drills through defenses."
            ),
            PastamonSpecies(
                id = 60,
                name = "Cavatappi",
                types = listOf(PastamonType.WHEAT, PastamonType.STEEL),
                baseStats = PastamonStats(hp = 71, attack = 86, defense = 71, speed = 72, specialAttack = 77, specialDefense = 77),
                ability = "Corkscrew",
                abilityDescription = "Piercing moves deal 25% more damage.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its steel-reinforced spiral can pierce through armor."
            ),

            // Gemelli Line
            PastamonSpecies(
                id = 61,
                name = "Gemellino",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 40, attack = 40, defense = 40, speed = 60, specialAttack = 60, specialDefense = 60),
                ability = "Twin Bond",
                abilityDescription = "In double battles, both Gemelli share damage equally.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 62, level = 24),
                category = PastamonCategory.COMMON,
                description = "Two twisted strands that share a psychic bond."
            ),
            PastamonSpecies(
                id = 62,
                name = "Gemelli",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 65, attack = 65, defense = 65, speed = 85, specialAttack = 90, specialDefense = 90),
                ability = "Twin Bond",
                abilityDescription = "In double battles, both Gemelli share damage equally.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "The twin strands move in perfect synchronization."
            ),

            // ==================== RIDGED FAMILY (063-066) ====================

            // Rigatoni Line
            PastamonSpecies(
                id = 63,
                name = "Rigatino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 55, attack = 60, defense = 60, speed = 35, specialAttack = 45, specialDefense = 45),
                ability = "Ridged Grip",
                abilityDescription = "Grappling moves always hit and deal 25% more damage.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 64, level = 24),
                category = PastamonCategory.COMMON,
                description = "A ridged tube pasta with an excellent grip."
            ),
            PastamonSpecies(
                id = 64,
                name = "Rigatoni",
                types = listOf(PastamonType.WHEAT, PastamonType.STEEL),
                baseStats = PastamonStats(hp = 80, attack = 90, defense = 90, speed = 50, specialAttack = 65, specialDefense = 65),
                ability = "Ridged Grip",
                abilityDescription = "Grappling moves always hit and deal 25% more damage.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its steel-reinforced ridges can hold anything."
            ),

            // Paccheri Line
            PastamonSpecies(
                id = 65,
                name = "Paccherino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 60, attack = 50, defense = 55, speed = 30, specialAttack = 55, specialDefense = 55),
                ability = "Big Tube",
                abilityDescription = "Can swallow projectile attacks and reflect them back.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 66, level = 26),
                category = PastamonCategory.COMMON,
                description = "A large tube pasta that can swallow attacks whole."
            ),
            PastamonSpecies(
                id = 66,
                name = "Paccheri",
                types = listOf(PastamonType.WHEAT, PastamonType.WATER),
                baseStats = PastamonStats(hp = 90, attack = 75, defense = 80, speed = 45, specialAttack = 80, specialDefense = 80),
                ability = "Big Tube",
                abilityDescription = "Can swallow projectile attacks and reflect them back.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its massive tube can swallow and redirect powerful attacks."
            ),

            // ==================== SHEET FAMILY (067-070) ====================

            // Lasagnette Line
            PastamonSpecies(
                id = 67,
                name = "Lasagnettino",
                types = listOf(PastamonType.WHEAT),
                baseStats = PastamonStats(hp = 48, attack = 45, defense = 52, speed = 50, specialAttack = 52, specialDefense = 52),
                ability = "Thin Sheet",
                abilityDescription = "Takes 25% less damage from spread moves.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 68, level = 20),
                category = PastamonCategory.COMMON,
                description = "A thin sheet of pasta that disperses impact damage."
            ),
            PastamonSpecies(
                id = 68,
                name = "Lasagnette",
                types = listOf(PastamonType.WHEAT, PastamonType.AIR),
                baseStats = PastamonStats(hp = 73, attack = 70, defense = 77, speed = 75, specialAttack = 77, specialDefense = 77),
                ability = "Thin Sheet",
                abilityDescription = "Takes 25% less damage from spread moves.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "So thin it can glide on air currents."
            ),

            // Mafaldine Line
            PastamonSpecies(
                id = 69,
                name = "Mafaldino",
                types = listOf(PastamonType.WHEAT, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 45, attack = 45, defense = 45, speed = 55, specialAttack = 65, specialDefense = 65),
                ability = "Regal Ribbon",
                abilityDescription = "Special attacks have 20% chance to lower opponent's Special Defense.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 70, level = 28),
                category = PastamonCategory.COMMON,
                description = "A ribbon pasta with ruffled edges fit for royalty."
            ),
            PastamonSpecies(
                id = 70,
                name = "Mafaldine",
                types = listOf(PastamonType.WHEAT, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 70, attack = 70, defense = 70, speed = 80, specialAttack = 95, specialDefense = 95),
                ability = "Regal Ribbon",
                abilityDescription = "Special attacks have 20% chance to lower opponent's Special Defense.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Named after a princess, it radiates elegant light."
            ),

            // ==================== SAUCE PASTAMON (071-085) ====================

            // Tomato Line
            PastamonSpecies(
                id = 71,
                name = "Pomodorino",
                types = listOf(PastamonType.TOMATO),
                baseStats = PastamonStats(hp = 45, attack = 45, defense = 45, speed = 55, specialAttack = 60, specialDefense = 60),
                ability = "Fresh Sauce",
                abilityDescription = "Tomato-type moves restore 10% HP on hit.",
                catchRate = 200,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 72, level = 18),
                category = PastamonCategory.COMMON,
                description = "A small, fresh tomato bursting with flavor."
            ),
            PastamonSpecies(
                id = 72,
                name = "Marinara",
                types = listOf(PastamonType.TOMATO, PastamonType.HERB),
                baseStats = PastamonStats(hp = 70, attack = 70, defense = 70, speed = 80, specialAttack = 90, specialDefense = 90),
                ability = "Fresh Sauce",
                abilityDescription = "Tomato-type moves restore 10% HP on hit.",
                catchRate = 100,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "A classic sauce Pastamon with garlic and herb accents."
            ),

            // Bolognese Line
            PastamonSpecies(
                id = 73,
                name = "Bolognino",
                types = listOf(PastamonType.TOMATO, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 55, attack = 65, defense = 55, speed = 40, specialAttack = 55, specialDefense = 55),
                ability = "Meaty Sauce",
                abilityDescription = "Attack increases by 20% but Speed decreases by 10%.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 74, level = 24),
                category = PastamonCategory.COMMON,
                description = "A hearty meat sauce that packs a powerful punch."
            ),
            PastamonSpecies(
                id = 74,
                name = "Bolognese",
                types = listOf(PastamonType.TOMATO, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 85, attack = 100, defense = 80, speed = 55, specialAttack = 80, specialDefense = 80),
                ability = "Meaty Sauce",
                abilityDescription = "Attack increases by 20% but Speed decreases by 10%.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "A rich, slow-cooked sauce with incredible power."
            ),

            // Pesto Line
            PastamonSpecies(
                id = 75,
                name = "Pestino",
                types = listOf(PastamonType.HERB),
                baseStats = PastamonStats(hp = 40, attack = 40, defense = 40, speed = 70, specialAttack = 65, specialDefense = 65),
                ability = "Basil Burst",
                abilityDescription = "Herb-type moves have 30% chance to confuse.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 76, level = 22),
                category = PastamonCategory.COMMON,
                description = "A fragrant basil-based sauce with a zesty personality."
            ),
            PastamonSpecies(
                id = 76,
                name = "Pesto",
                types = listOf(PastamonType.HERB, PastamonType.VEGETABLE),
                baseStats = PastamonStats(hp = 65, attack = 60, defense = 60, speed = 100, specialAttack = 95, specialDefense = 95),
                ability = "Basil Burst",
                abilityDescription = "Herb-type moves have 30% chance to confuse.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Its pungent aroma can overwhelm opponents' senses."
            ),

            // Alfredo Line
            PastamonSpecies(
                id = 77,
                name = "Alfredino",
                types = listOf(PastamonType.CREAM, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 50, attack = 35, defense = 50, speed = 35, specialAttack = 70, specialDefense = 70),
                ability = "Creamy Dream",
                abilityDescription = "Special Defense increases by 50% in hail or snow.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 78, level = 26),
                category = PastamonCategory.COMMON,
                description = "A rich, creamy sauce with a dreamy texture."
            ),
            PastamonSpecies(
                id = 78,
                name = "Alfredo",
                types = listOf(PastamonType.CREAM, PastamonType.CHEESE),
                baseStats = PastamonStats(hp = 80, attack = 50, defense = 80, speed = 50, specialAttack = 105, specialDefense = 105),
                ability = "Creamy Dream",
                abilityDescription = "Special Defense increases by 50% in hail or snow.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "The ultimate cream sauce, rich and luxurious."
            ),

            // Carbonara Line
            PastamonSpecies(
                id = 79,
                name = "Carbonino",
                types = listOf(PastamonType.EGG, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 48, attack = 58, defense = 48, speed = 48, specialAttack = 58, specialDefense = 58),
                ability = "Smoky Flavor",
                abilityDescription = "Fire-type moves deal 25% less damage to this Pastamon.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 80, level = 28),
                category = PastamonCategory.COMMON,
                description = "A smoky, egg-based sauce with crispy meat bits."
            ),
            PastamonSpecies(
                id = 80,
                name = "Carbonara",
                types = listOf(PastamonType.EGG, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 78, attack = 88, defense = 78, speed = 68, specialAttack = 88, specialDefense = 88),
                ability = "Smoky Flavor",
                abilityDescription = "Fire-type moves deal 25% less damage to this Pastamon.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "The perfect balance of egg, cheese, and smoky meat."
            ),

            // Arrabiata
            PastamonSpecies(
                id = 81,
                name = "Arrabiata",
                types = listOf(PastamonType.TOMATO, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 65, attack = 70, defense = 60, speed = 90, specialAttack = 95, specialDefense = 60),
                ability = "Angry Sauce",
                abilityDescription = "Attack and Special Attack increase by 50% when HP falls below 25%.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "An angry, spicy sauce that burns with fury."
            ),

            // Amatriciana
            PastamonSpecies(
                id = 82,
                name = "Amatriciana",
                types = listOf(PastamonType.TOMATO, PastamonType.MEAT),
                baseStats = PastamonStats(hp = 75, attack = 85, defense = 70, speed = 65, specialAttack = 75, specialDefense = 70),
                ability = "Roman Pride",
                abilityDescription = "Immune to stat-lowering effects from opponents.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "A proud Roman sauce with guanciale and pecorino."
            ),

            // Cacio e Pepe
            PastamonSpecies(
                id = 83,
                name = "Caciopepe",
                types = listOf(PastamonType.CHEESE, PastamonType.DARK),
                baseStats = PastamonStats(hp = 70, attack = 60, defense = 70, speed = 70, specialAttack = 90, specialDefense = 90),
                ability = "Simple Perfection",
                abilityDescription = "Moves with no secondary effects deal 50% more damage.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "A deceptively simple sauce of cheese and pepper."
            ),

            // Aglio e Olio
            PastamonSpecies(
                id = 84,
                name = "Aglioolio",
                types = listOf(PastamonType.HERB, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 60, attack = 65, defense = 55, speed = 95, specialAttack = 85, specialDefense = 60),
                ability = "Garlic Guard",
                abilityDescription = "Opponents' contact moves have 20% chance to miss due to pungent aroma.",
                catchRate = 120,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "Garlic and oil sizzle together with intense heat."
            ),

            // Putanesca
            PastamonSpecies(
                id = 85,
                name = "Puttanesca",
                types = listOf(PastamonType.TOMATO, PastamonType.DARK),
                baseStats = PastamonStats(hp = 70, attack = 75, defense = 65, speed = 80, specialAttack = 85, specialDefense = 65),
                ability = "Bold Flavor",
                abilityDescription = "Super effective moves deal an additional 20% damage.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "A bold, briny sauce with olives, capers, and anchovies."
            ),

            // ==================== DESSERT PASTAMON (086-095) ====================

            // Cannoli Line
            PastamonSpecies(
                id = 86,
                name = "Cannolino",
                types = listOf(PastamonType.PASTRY, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 45, attack = 40, defense = 50, speed = 55, specialAttack = 60, specialDefense = 60),
                ability = "Sweet Shell",
                abilityDescription = "Takes 25% less damage from Dark-type moves.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 87, level = 24),
                category = PastamonCategory.COMMON,
                description = "A small, sweet tube pastry filled with cream."
            ),
            PastamonSpecies(
                id = 87,
                name = "Cannoli",
                types = listOf(PastamonType.PASTRY, PastamonType.CREAM),
                baseStats = PastamonStats(hp = 70, attack = 60, defense = 75, speed = 80, specialAttack = 90, specialDefense = 90),
                ability = "Sweet Shell",
                abilityDescription = "Takes 25% less damage from Dark-type moves.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "A crispy shell filled with sweet ricotta cream."
            ),

            // Tiramisu Line
            PastamonSpecies(
                id = 88,
                name = "Tiramisino",
                types = listOf(PastamonType.PASTRY, PastamonType.DARK),
                baseStats = PastamonStats(hp = 50, attack = 45, defense = 45, speed = 50, specialAttack = 70, specialDefense = 70),
                ability = "Pick Me Up",
                abilityDescription = "Restores 25% HP when switched out of battle.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 89, level = 28),
                category = PastamonCategory.COMMON,
                description = "A coffee-soaked dessert that energizes all who taste it."
            ),
            PastamonSpecies(
                id = 89,
                name = "Tiramisu",
                types = listOf(PastamonType.PASTRY, PastamonType.DARK),
                baseStats = PastamonStats(hp = 80, attack = 65, defense = 70, speed = 70, specialAttack = 100, specialDefense = 100),
                ability = "Pick Me Up",
                abilityDescription = "Restores 25% HP when switched out of battle.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its coffee-infused layers can revitalize the weary."
            ),

            // Panna Cotta Line
            PastamonSpecies(
                id = 90,
                name = "Pannacottino",
                types = listOf(PastamonType.CREAM, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 55, attack = 35, defense = 55, speed = 45, specialAttack = 65, specialDefense = 65),
                ability = "Wobbly Form",
                abilityDescription = "Physical attacks have 20% chance to miss due to jiggly body.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 91, level = 26),
                category = PastamonCategory.COMMON,
                description = "A jiggly, wobbly cream dessert that's hard to hit."
            ),
            PastamonSpecies(
                id = 91,
                name = "Pannacotta",
                types = listOf(PastamonType.CREAM, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 85, attack = 50, defense = 85, speed = 60, specialAttack = 95, specialDefense = 95),
                ability = "Wobbly Form",
                abilityDescription = "Physical attacks have 20% chance to miss due to jiggly body.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its luminous, wobbly form confounds attackers."
            ),

            // Gelato Line
            PastamonSpecies(
                id = 92,
                name = "Gelatino",
                types = listOf(PastamonType.CREAM, PastamonType.ICE),
                baseStats = PastamonStats(hp = 45, attack = 40, defense = 45, speed = 60, specialAttack = 70, specialDefense = 70),
                ability = "Frozen Treat",
                abilityDescription = "Ice-type moves restore HP instead of dealing damage.",
                catchRate = 180,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 93, level = 22),
                category = PastamonCategory.COMMON,
                description = "A small scoop of frozen cream with a cold demeanor."
            ),
            PastamonSpecies(
                id = 93,
                name = "Gelato",
                types = listOf(PastamonType.CREAM, PastamonType.ICE),
                baseStats = PastamonStats(hp = 70, attack = 60, defense = 70, speed = 85, specialAttack = 100, specialDefense = 100),
                ability = "Frozen Treat",
                abilityDescription = "Ice-type moves restore HP instead of dealing damage.",
                catchRate = 90,
                evolutionChain = null,
                category = PastamonCategory.COMMON,
                description = "A frozen dessert that absorbs cold to grow stronger."
            ),

            // Sfogliatella Line
            PastamonSpecies(
                id = 94,
                name = "Sfogliatellino",
                types = listOf(PastamonType.PASTRY, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 48, attack = 55, defense = 58, speed = 48, specialAttack = 55, specialDefense = 55),
                ability = "Crispy Layers",
                abilityDescription = "Defense increases by one stage when hit by a physical move.",
                catchRate = 150,
                evolutionChain = EvolutionInfo.levelUp(evolvesTo = 95, level = 30),
                category = PastamonCategory.COMMON,
                description = "A layered pastry with a warm, crispy shell."
            ),
            PastamonSpecies(
                id = 95,
                name = "Sfogliatella",
                types = listOf(PastamonType.PASTRY, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 78, attack = 85, defense = 93, speed = 63, specialAttack = 85, specialDefense = 85),
                ability = "Crispy Layers",
                abilityDescription = "Defense increases by one stage when hit by a physical move.",
                catchRate = 75,
                evolutionChain = null,
                category = PastamonCategory.RARE,
                description = "Its many crispy layers make it extremely durable."
            ),

            // ==================== LEGENDARY PASTAMON (096-105) ====================

            // Primo Trio (Legendary Trio)
            PastamonSpecies(
                id = 96,
                name = "Primavera",
                types = listOf(PastamonType.VEGETABLE, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 90, attack = 85, defense = 85, speed = 100, specialAttack = 110, specialDefense = 110),
                ability = "Spring's Blessing",
                abilityDescription = "All Vegetable-type moves on the field gain 30% power; heals status at end of each turn.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "The legendary Pastamon of spring, bringing new growth and vitality."
            ),
            PastamonSpecies(
                id = 97,
                name = "Estivora",
                types = listOf(PastamonType.TOMATO, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 85, attack = 110, defense = 85, speed = 100, specialAttack = 90, specialDefense = 110),
                ability = "Summer's Fury",
                abilityDescription = "Fire and Tomato-type moves gain 30% power in harsh sunlight; summons sun when entering battle.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "The legendary Pastamon of summer, radiating intense heat and energy."
            ),
            PastamonSpecies(
                id = 98,
                name = "Autunnora",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 90, attack = 90, defense = 100, speed = 90, specialAttack = 110, specialDefense = 100),
                ability = "Harvest Moon",
                abilityDescription = "At the end of each turn, 10% chance to duplicate held berry; boosts Wheat-type moves by 30%.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "The legendary Pastamon of autumn, embodying the harvest season."
            ),

            // Secondo Duo (Legendary Duo)
            PastamonSpecies(
                id = 99,
                name = "Formagius",
                types = listOf(PastamonType.CHEESE, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 100, attack = 80, defense = 100, speed = 80, specialAttack = 120, specialDefense = 120),
                ability = "Aged Wisdom",
                abilityDescription = "Special moves gain 10% power for each turn in battle (max 50%); immune to Psychic-type moves.",
                catchRate = 5,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "An ancient cheese deity said to have aged for millennia."
            ),
            PastamonSpecies(
                id = 100,
                name = "Carnivorus",
                types = listOf(PastamonType.MEAT, PastamonType.DARK),
                baseStats = PastamonStats(hp = 100, attack = 120, defense = 100, speed = 80, specialAttack = 80, specialDefense = 120),
                ability = "Predator's Instinct",
                abilityDescription = "Physical moves gain 10% power for each turn in battle (max 50%); immune to Dark-type moves.",
                catchRate = 5,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "A primal meat deity representing the hunter's spirit."
            ),

            // Regional Legends
            PastamonSpecies(
                id = 101,
                name = "Napolitano",
                types = listOf(PastamonType.TOMATO, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 95, attack = 95, defense = 95, speed = 95, specialAttack = 100, specialDefense = 100),
                ability = "Neapolitan Soul",
                abilityDescription = "In sunlight, all stats increase by 20%; immune to burns.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "Guardian spirit of Naples, radiating warmth and passion."
            ),
            PastamonSpecies(
                id = 102,
                name = "Bolognarus",
                types = listOf(PastamonType.MEAT, PastamonType.STEEL),
                baseStats = PastamonStats(hp = 100, attack = 110, defense = 110, speed = 70, specialAttack = 85, specialDefense = 85),
                ability = "Emilian Strength",
                abilityDescription = "Physical attacks that would KO this Pastamon leave it with 1 HP once per battle; immune to flinching.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "Guardian spirit of Bologna, embodying culinary tradition."
            ),
            PastamonSpecies(
                id = 103,
                name = "Sicilianus",
                types = listOf(PastamonType.WHEAT, PastamonType.FIRE),
                baseStats = PastamonStats(hp = 90, attack = 100, defense = 85, speed = 100, specialAttack = 100, specialDefense = 85),
                ability = "Volcanic Fury",
                abilityDescription = "When HP falls below 50%, Fire-type moves gain 50% power; immune to Ground-type moves.",
                catchRate = 10,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "Guardian spirit of Sicily, born from volcanic fire."
            ),

            // Creation Trio
            PastamonSpecies(
                id = 104,
                name = "Pastagenesis",
                types = listOf(PastamonType.WHEAT, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 120, attack = 100, defense = 100, speed = 100, specialAttack = 130, specialDefense = 130),
                ability = "Creator's Touch",
                abilityDescription = "Once per battle, can transform any Pastamon into its final evolution temporarily.",
                catchRate = 3,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "The creator of all Pastamon, from whose body all pasta was born."
            ),
            PastamonSpecies(
                id = 105,
                name = "Saucethulhu",
                types = listOf(PastamonType.TOMATO, PastamonType.DARK),
                baseStats = PastamonStats(hp = 130, attack = 130, defense = 100, speed = 80, specialAttack = 100, specialDefense = 140),
                ability = "Sauce of Madness",
                abilityDescription = "Opponents have 30% chance to hit themselves in confusion each turn; immune to status effects.",
                catchRate = 3,
                evolutionChain = null,
                category = PastamonCategory.LEGENDARY,
                description = "An eldritch sauce being from beyond the kitchen dimension."
            ),

            // ==================== MYTHICAL PASTAMON (106-108) ====================

            PastamonSpecies(
                id = 106,
                name = "Nonnamia",
                types = listOf(PastamonType.WHEAT, PastamonType.PSYCHIC),
                baseStats = PastamonStats(hp = 100, attack = 80, defense = 100, speed = 80, specialAttack = 120, specialDefense = 120),
                ability = "Grandmother's Love",
                abilityDescription = "All healing moves restore 50% more HP; ally Pastamon take 25% less damage.",
                catchRate = 3,
                evolutionChain = null,
                category = PastamonCategory.MYTHICAL,
                description = "The spirit of all Italian grandmothers, source of endless love and pasta."
            ),
            PastamonSpecies(
                id = 107,
                name = "Dolcevita",
                types = listOf(PastamonType.PASTRY, PastamonType.LIGHT),
                baseStats = PastamonStats(hp = 100, attack = 70, defense = 90, speed = 110, specialAttack = 110, specialDefense = 120),
                ability = "Sweet Life",
                abilityDescription = "Cannot be afflicted by negative status effects; spreads happiness that prevents allies from being confused.",
                catchRate = 3,
                evolutionChain = null,
                category = PastamonCategory.MYTHICAL,
                description = "The embodiment of life's sweetness, bringing joy wherever it goes."
            ),
            PastamonSpecies(
                id = 108,
                name = "Ultimapasta",
                types = listOf(PastamonType.WHEAT, PastamonType.STEEL),
                baseStats = PastamonStats(hp = 110, attack = 110, defense = 110, speed = 110, specialAttack = 110, specialDefense = 110),
                ability = "Perfect Recipe",
                abilityDescription = "All moves gain STAB bonus regardless of type; immune to critical hits.",
                catchRate = 3,
                evolutionChain = null,
                category = PastamonCategory.MYTHICAL,
                description = "The perfect pasta, said to appear only to those who master the culinary arts."
            )
        )
    }

    /**
     * Returns a Pastamon species by its Pastadex ID.
     * @param id The Pastadex number (1-108)
     * @return The PastamonSpecies if found, null otherwise
     */
    fun getById(id: Int): PastamonSpecies? = allPastamon.find { it.id == id }

    /**
     * Returns all Pastamon of a specific category.
     */
    fun getByCategory(category: PastamonCategory): List<PastamonSpecies> =
        allPastamon.filter { it.category == category }

    /**
     * Returns all Pastamon that have a specific type (primary or secondary).
     */
    fun getByType(type: PastamonType): List<PastamonSpecies> =
        allPastamon.filter { type in it.types }

    /**
     * Returns all Pastamon that can evolve.
     */
    fun getEvolvablePastamon(): List<PastamonSpecies> =
        allPastamon.filter { it.canEvolve }

    /**
     * Returns the starter Pastamon (IDs 1, 4, 7 - the base forms).
     */
    fun getStarters(): List<PastamonSpecies> =
        listOf(1, 4, 7).mapNotNull { getById(it) }

    /**
     * Returns all legendary Pastamon.
     */
    fun getLegendaries(): List<PastamonSpecies> =
        getByCategory(PastamonCategory.LEGENDARY)

    /**
     * Returns all mythical Pastamon.
     */
    fun getMythicals(): List<PastamonSpecies> =
        getByCategory(PastamonCategory.MYTHICAL)
}

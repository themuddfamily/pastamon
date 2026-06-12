package com.pastamon.presentation.screens.dialogue

/**
 * DialogueDataSource - Contains all story dialogue sequences for Pastamon
 *
 * A pasta-themed monster collection adventure set in the Cucina Region,
 * where Pastamon (pasta monsters) are beloved companions.
 */
object DialogueDataSource {

    // ============================================
    // CHAPTER 1: THE BEGINNING
    // ============================================

    /**
     * 1. Professor Barilla's Introduction
     * The player's first encounter with the renowned Pastamon researcher
     */
    fun getProfessorBarillaIntro(): DialogueData = DialogueData(
        id = "professor_barilla_intro",
        lines = listOf(
            DialogueLine(
                text = "Ah, buongiorno! Welcome, welcome!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "I am Professor Barilla, the leading researcher of Pastamon in the Cucina Region!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Pastamon are magnificent creatures born from the ancient art of pasta-making. They've lived alongside us for generations!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Some say when a master chef pours their heart into creating the perfect dish, magic happens...",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "And sometimes, that magic gives birth to a Pastamon!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Now then, you must be the young aspiring trainer I've heard about! What shall I call you?",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            )
        )
    )

    /**
     * 2. Professor Barilla Post-Name
     * After the player enters their name
     */
    fun getProfessorBarillaPostName(playerName: String): DialogueData = DialogueData(
        id = "professor_barilla_post_name",
        lines = listOf(
            DialogueLine(
                text = "$playerName! What a wonderful name! It rolls off the tongue like perfectly cooked linguine!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Your journey as a Pastamon Trainer is about to begin. But first, you'll need a partner!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Head to your Nonna Lucia's house in Antipasto Village. She has been caring for some special Pastamon just for you!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Oh, and $playerName... be careful out there. I've heard rumors of a group called Team Overcooked causing trouble...",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "They believe Pastamon should be... well, let's just say they have dangerous ideas. Stay vigilant!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            )
        )
    )

    /**
     * 3. Nonna Lucia Greeting
     * Meeting the grandmother who will give you your starter
     */
    fun getNonnaLuciaGreeting(): DialogueData = DialogueData(
        id = "nonna_lucia_greeting",
        lines = listOf(
            DialogueLine(
                text = "Oh, mio nipotino! Come in, come in! You've grown so much!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Professor Barilla told me you would be coming. Sit, sit! Have you eaten? You look thin!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Ah, but you're not here for my cooking today, are you? You want to see the Pastamon!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "I've been raising three special little ones, waiting for you to choose your partner.",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Come, come to the garden! They're playing near the tomato plants!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    /**
     * 4. Starter Selection Introduction
     * Nonna presents the three starter Pastamon
     */
    fun getStarterSelectionIntro(): DialogueData = DialogueData(
        id = "starter_selection_intro",
        lines = listOf(
            DialogueLine(
                text = "Here they are! My three precious little ones!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "First, we have Spaghettini! A Fire-type Pastamon, full of passion and energy!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Its body burns with the heat of a wood-fired oven. Handle with care, but it has a warm heart!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Next is Raviolini! A Water-type, as cool and calm as fresh spring water.",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Its plump body is filled with delicious broth. It's gentle but can create powerful waves!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "And finally, little Tortellino! A Grass-type filled with the essence of fresh herbs!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "It loves basil and oregano, and can make plants grow with its special powers!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "So, which one speaks to your heart?",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    /**
     * 5. Spaghettini Selection
     */
    fun getSpaghettiniSelection(): DialogueData = DialogueData(
        id = "spaghettini_selection",
        lines = listOf(
            DialogueLine(
                text = "Spaghettini it is! A bold choice!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "This little one has fire in its soul! It will protect you with its burning passion!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Spaghetti! Spaghet!",
                speaker = "Spaghettini"
            ),
            DialogueLine(
                text = "Look at that! It already loves you! Take good care of each other, yes?",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    /**
     * 6. Raviolini Selection
     */
    fun getRavioliniSelection(): DialogueData = DialogueData(
        id = "raviolini_selection",
        lines = listOf(
            DialogueLine(
                text = "Raviolini! A wise choice for a thoughtful trainer!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "This one is calm and collected, but don't underestimate its power!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Ravi! Ravioliii!",
                speaker = "Raviolini"
            ),
            DialogueLine(
                text = "See how it bounces with joy! You two will make wonderful partners!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    /**
     * 7. Tortellino Selection
     */
    fun getTortellinoSelection(): DialogueData = DialogueData(
        id = "tortellino_selection",
        lines = listOf(
            DialogueLine(
                text = "Tortellino! Ah, you have a nurturing spirit!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "This little herb-lover will fill your journey with fresh, growing things!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Torte! Tortelliii!",
                speaker = "Tortellino"
            ),
            DialogueLine(
                text = "It's already wrapping its little pasta arms around you! Precious!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    /**
     * 8. Nonna's Farewell
     */
    fun getNonnaFarewell(): DialogueData = DialogueData(
        id = "nonna_farewell",
        lines = listOf(
            DialogueLine(
                text = "Before you go, take this! It's a Pasta Dex, given to me by Professor Barilla.",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "It will help you learn about all the Pastamon you encounter on your journey!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "And here, some homemade Marinara Potions. They'll heal your Pastamon when they're hurt.",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Now go! Make your Nonna proud! And remember to eat! Don't skip meals!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Visit whenever you can! I'll always have fresh pasta waiting for you!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            )
        )
    )

    // ============================================
    // CHAPTER 2: FIRST ENCOUNTERS
    // ============================================

    /**
     * 9. First Wild Pastamon Encounter Tutorial
     */
    fun getFirstWildEncounterTutorial(): DialogueData = DialogueData(
        id = "first_wild_encounter_tutorial",
        lines = listOf(
            DialogueLine(
                text = "Oh! A wild Pastamon appeared!"
            ),
            DialogueLine(
                text = "This is your first battle! Don't worry, I'll guide you through it.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Your Pastamon can use moves to attack or defend. Each move has a type, just like Pastamon!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Some types are strong against others. Fire beats Grass, Grass beats Water, Water beats Fire!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "If you want to add this Pastamon to your team, weaken it first, then use a Pasta Ball!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Now, show me what you've got! Al dente and ready!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            )
        )
    )

    /**
     * 10. Team Overcooked Grunt First Encounter
     */
    fun getTeamOvercookedFirstEncounter(): DialogueData = DialogueData(
        id = "team_overcooked_first_encounter",
        lines = listOf(
            DialogueLine(
                text = "Hey, you there! Stop right where you are!"
            ),
            DialogueLine(
                text = "Hehehe... fresh meat, I mean, a fresh trainer! Perfect!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "I'm a proud member of Team Overcooked! We believe Pastamon are meant to be... cooked to perfection!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "No more of this 'al dente' nonsense! Overcooked is the only way!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "Hand over your Pastamon, kid, or prepare to battle!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            )
        )
    )

    /**
     * 11. Team Overcooked Grunt Defeat
     */
    fun getTeamOvercookedGruntDefeat(): DialogueData = DialogueData(
        id = "team_overcooked_grunt_defeat",
        lines = listOf(
            DialogueLine(
                text = "No way! My Pastamon got... drained?!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "This isn't over, kid! Chef Bolognese will hear about this!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "When our plan succeeds, all Pastamon will be overcooked! OVERCOOKED!",
                speaker = "Team Overcooked Grunt",
                speakerPortrait = "grunt_overcooked"
            ),
            DialogueLine(
                text = "The grunt ran away, muttering about 'the grand recipe'..."
            ),
            DialogueLine(
                text = "What could Team Overcooked be planning?"
            )
        )
    )

    /**
     * 12. Rival Introduction (Marco)
     */
    fun getRivalIntro(): DialogueData = DialogueData(
        id = "rival_intro",
        lines = listOf(
            DialogueLine(
                text = "Well, well, well! If it isn't the neighborhood's newest trainer!"
            ),
            DialogueLine(
                text = "I'm Marco, and I'm going to be the greatest Pastamon Chef in the world!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "I heard Nonna Lucia gave you a starter too. Let me guess... a weak little noodle?",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "I got MY Pastamon from the famous restaurant in Primo Piatto City! It's WAY stronger!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "What do you say? A quick battle to see who's the better trainer?",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            )
        )
    )

    /**
     * 13. Rival Defeat (First Battle)
     */
    fun getRivalFirstDefeat(): DialogueData = DialogueData(
        id = "rival_first_defeat",
        lines = listOf(
            DialogueLine(
                text = "What?! Impossible! I trained so hard!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "Hmph! You just got lucky! Next time will be different!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "I'm heading to the Primavera Gym! I'll get my first badge before you!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "Don't fall behind, noodle brain!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            )
        )
    )

    // ============================================
    // CHAPTER 3: GYM CHALLENGES
    // ============================================

    /**
     * 14. First Gym Leader - Chef Rosa (Grass Type)
     */
    fun getGymLeaderRosaPreBattle(): DialogueData = DialogueData(
        id = "gym_leader_rosa_pre_battle",
        lines = listOf(
            DialogueLine(
                text = "Welcome to the Primavera Gym, young trainer!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "I am Chef Rosa, master of fresh herbs and Grass-type Pastamon!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "In cooking, fresh ingredients are everything. The same is true in battle!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "My Pastamon are nurtured with love and the finest herbs from my garden!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "Show me your freshness! Let's see if you deserve the Basil Badge!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            )
        )
    )

    /**
     * 15. Chef Rosa Post Battle Victory
     */
    fun getGymLeaderRosaPostBattle(): DialogueData = DialogueData(
        id = "gym_leader_rosa_post_battle",
        lines = listOf(
            DialogueLine(
                text = "Magnifico! Your Pastamon's spirit is truly fresh and vibrant!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "You've earned the Basil Badge! Wear it with pride!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "Obtained the Basil Badge!"
            ),
            DialogueLine(
                text = "This badge will make Pastamon up to level 25 obey you without question.",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "Also, take this TM - Herb Storm! It summons a whirlwind of fresh herbs!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            ),
            DialogueLine(
                text = "Keep growing, young trainer. Your journey has only just begun!",
                speaker = "Chef Rosa",
                speakerPortrait = "gym_leader_rosa"
            )
        )
    )

    /**
     * 16. Second Gym Leader - Chef Fuoco (Fire Type)
     */
    fun getGymLeaderFuocoPreBattle(): DialogueData = DialogueData(
        id = "gym_leader_fuoco_pre_battle",
        lines = listOf(
            DialogueLine(
                text = "You dare enter my kitchen?! The heat alone scares most away!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "I am Chef Fuoco! My Fire-type Pastamon burn with the intensity of a thousand wood-fired ovens!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "In my restaurant, we cook with PASSION! Every dish must have FIRE in its soul!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "Can you handle the heat? Or will you be burned to a crisp?!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "SHOW ME YOUR FLAMES! Fight for the Pepper Badge!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            )
        )
    )

    /**
     * 17. Chef Fuoco Post Battle Victory
     */
    fun getGymLeaderFuocoPostBattle(): DialogueData = DialogueData(
        id = "gym_leader_fuoco_post_battle",
        lines = listOf(
            DialogueLine(
                text = "INCREDIBLE! Your fire burns even brighter than mine!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "You've proven yourself in the heat of battle! Take the Pepper Badge!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "Obtained the Pepper Badge!"
            ),
            DialogueLine(
                text = "With this, Pastamon up to level 40 will follow your commands!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "And here - TM Inferno Sauce! It unleashes a blazing stream of spicy fire!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            ),
            DialogueLine(
                text = "Never let your flames die, trainer! Keep that passion burning!",
                speaker = "Chef Fuoco",
                speakerPortrait = "gym_leader_fuoco"
            )
        )
    )

    /**
     * 18. Third Gym Leader - Chef Marina (Water Type)
     */
    fun getGymLeaderMarinaPreBattle(): DialogueData = DialogueData(
        id = "gym_leader_marina_pre_battle",
        lines = listOf(
            DialogueLine(
                text = "Ah, a visitor to my seaside kitchen. How refreshing.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "I am Chef Marina. My Water-type Pastamon flow like the ocean currents.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "The secret to perfect seafood pasta? Patience and respect for the sea.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "My Pastamon are as calm as a still pond, yet fierce as a tsunami.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "Let us see if you can ride the waves. Battle me for the Anchovy Badge!",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            )
        )
    )

    /**
     * 19. Chef Marina Post Battle Victory
     */
    fun getGymLeaderMarinaPostBattle(): DialogueData = DialogueData(
        id = "gym_leader_marina_post_battle",
        lines = listOf(
            DialogueLine(
                text = "Your battling style flows beautifully, like water finding its path.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "You have earned the Anchovy Badge. May it guide you like the North Star guides sailors.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "Obtained the Anchovy Badge!"
            ),
            DialogueLine(
                text = "Pastamon up to level 55 will now heed your call.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "Please accept this TM - Tidal Broth. It summons healing waters infused with umami.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            ),
            DialogueLine(
                text = "May your journey be as endless and wondrous as the sea.",
                speaker = "Chef Marina",
                speakerPortrait = "gym_leader_marina"
            )
        )
    )

    // ============================================
    // CHAPTER 4: TEAM OVERCOOKED CONFRONTATION
    // ============================================

    /**
     * 20. Team Overcooked Admin Encounter
     */
    fun getTeamOvercookedAdminEncounter(): DialogueData = DialogueData(
        id = "team_overcooked_admin_encounter",
        lines = listOf(
            DialogueLine(
                text = "So YOU'RE the brat who's been causing trouble for my grunts!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "I am Admin Alfredo of Team Overcooked! And you've interfered for the last time!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "You fools don't understand! 'Al dente' is a LIE spread by traditionalists!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "True perfection comes from cooking pasta until it's SOFT! MUSHY! OVERCOOKED!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "Once we capture the Legendary Pastamon, we'll have the power to overcook ALL Pastamon forever!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "But first... I'll make an example of YOU!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            )
        )
    )

    /**
     * 21. Admin Alfredo Defeat
     */
    fun getAdminAlfredoDefeat(): DialogueData = DialogueData(
        id = "admin_alfredo_defeat",
        lines = listOf(
            DialogueLine(
                text = "Impossible! My perfectly overcooked Pastamon... defeated?!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "This changes nothing! Chef Bolognese's plan is already in motion!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "We've located the Legendary Pastamon - Carbonara, the Golden One!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "Soon, its power will be ours! The age of Overcooked will begin!",
                speaker = "Admin Alfredo",
                speakerPortrait = "admin_alfredo"
            ),
            DialogueLine(
                text = "Admin Alfredo fled deeper into the hideout..."
            ),
            DialogueLine(
                text = "Carbonara, the Golden One? You need to warn Professor Barilla!"
            )
        )
    )

    /**
     * 22. Chef Bolognese First Confrontation
     */
    fun getChefBologneseFirstEncounter(): DialogueData = DialogueData(
        id = "chef_bolognese_first_encounter",
        lines = listOf(
            DialogueLine(
                text = "Ah, the young trainer who's been disrupting my beautiful organization.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "I am Chef Bolognese, founder and leader of Team Overcooked.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "You think I'm a villain? No, no... I'm a VISIONARY.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "For too long, this region has been shackled by the tyranny of 'al dente'!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "Pastamon suffer because trainers refuse to let them reach their TRUE potential!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "But I will save them. When I control Carbonara's power, I will LIBERATE all Pastamon!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "You cannot stop progress, child. But you're welcome to TRY.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            )
        )
    )

    // ============================================
    // CHAPTER 5: THE LEGENDARY QUEST
    // ============================================

    /**
     * 23. Professor Barilla Carbonara Revelation
     */
    fun getProfessorBarillaCarbonaraLore(): DialogueData = DialogueData(
        id = "professor_barilla_carbonara_lore",
        lines = listOf(
            DialogueLine(
                text = "Carbonara... so the legends are true.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Long ago, there existed two Legendary Pastamon that created this region.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Carbonara, the Golden One, represents perfect balance - eggs, cheese, and pancetta in harmony.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "And Arrabiata, the Crimson Fury, represents intense passion - the fire of chili and tomato.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Together, they maintain the balance of all Pastamon. If one is corrupted...",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "If Team Overcooked overcooks Carbonara, the balance will shatter!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "You must find the Temple of Al Dente before they do! It's in the mountains beyond the eighth gym!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            )
        )
    )

    /**
     * 24. Temple of Al Dente Entrance
     */
    fun getTempleOfAlDenteEntrance(): DialogueData = DialogueData(
        id = "temple_al_dente_entrance",
        lines = listOf(
            DialogueLine(
                text = "The ancient Temple of Al Dente... it really exists."
            ),
            DialogueLine(
                text = "The carvings on these walls depict the history of Pastamon and humans living together.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Look here! 'Only one who understands true balance may approach the Golden One.'",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "The path ahead is filled with trials. You must prove your understanding of Pastamon.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "I cannot go further - only a true trainer can face these challenges.",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Go! I believe in you! Show them what 'al dente' truly means!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            )
        )
    )

    /**
     * 25. Encountering Carbonara
     */
    fun getCarbonaraEncounter(): DialogueData = DialogueData(
        id = "carbonara_encounter",
        lines = listOf(
            DialogueLine(
                text = "The chamber fills with golden light..."
            ),
            DialogueLine(
                text = "A magnificent Pastamon appears - its body gleams like melted cheese, crowned with golden eggs!"
            ),
            DialogueLine(
                text = "CARBOOOONAAAA!",
                speaker = "Carbonara"
            ),
            DialogueLine(
                text = "The Legendary Pastamon Carbonara gazes at you with ancient wisdom."
            ),
            DialogueLine(
                text = "You who have passed the trials... what do you seek?",
                speaker = "Carbonara"
            ),
            DialogueLine(
                text = "Team Overcooked threatens the balance. They wish to corrupt you!",
                speaker = "???"
            ),
            DialogueLine(
                text = "I have watched your journey, young one. You understand balance. You cherish your Pastamon.",
                speaker = "Carbonara"
            ),
            DialogueLine(
                text = "But to face the coming storm, you must prove your strength. BATTLE ME!",
                speaker = "Carbonara"
            )
        )
    )

    // ============================================
    // CHAPTER 6: THE FINAL CONFRONTATION
    // ============================================

    /**
     * 26. Chef Bolognese Final Battle
     */
    fun getChefBologneseFinalBattle(): DialogueData = DialogueData(
        id = "chef_bolognese_final_battle",
        lines = listOf(
            DialogueLine(
                text = "YOU! You've bonded with Carbonara?! IMPOSSIBLE!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "No matter! I have something even BETTER!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "Behold! The Overcooking Machine! With it, I've corrupted Arrabiata itself!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "A twisted, overcooked version of the Legendary Pastamon emerges from the machine!"
            ),
            DialogueLine(
                text = "ARRRRR... BIATA...",
                speaker = "Corrupted Arrabiata"
            ),
            DialogueLine(
                text = "With this power, I will OVERCOOK THE WORLD!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "Carbonara pulses with energy beside you. This is it - the final battle!"
            )
        )
    )

    /**
     * 27. Chef Bolognese Defeat
     */
    fun getChefBologneseDefeat(): DialogueData = DialogueData(
        id = "chef_bolognese_defeat",
        lines = listOf(
            DialogueLine(
                text = "No... NO! This can't be happening!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "I was going to save them! I was going to FREE all Pastamon!",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "Carbonara and your Pastamon approach Corrupted Arrabiata..."
            ),
            DialogueLine(
                text = "CARBO... NARA...",
                speaker = "Carbonara"
            ),
            DialogueLine(
                text = "Golden light envelops the corrupted Legendary... slowly, it returns to its true form."
            ),
            DialogueLine(
                text = "Arrabiata is saved!"
            ),
            DialogueLine(
                text = "You... you really do understand Pastamon better than I ever could.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            ),
            DialogueLine(
                text = "Perhaps... I was the one who needed to be saved all along.",
                speaker = "Chef Bolognese",
                speakerPortrait = "chef_bolognese"
            )
        )
    )

    /**
     * 28. Ending Celebration
     */
    fun getEndingCelebration(): DialogueData = DialogueData(
        id = "ending_celebration",
        lines = listOf(
            DialogueLine(
                text = "And so, peace returned to the Cucina Region."
            ),
            DialogueLine(
                text = "MAGNIFICO! You've done it! You've saved us all!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "The bond between you and your Pastamon... it's the strongest I've ever seen!",
                speaker = "Professor Barilla",
                speakerPortrait = "professor_barilla"
            ),
            DialogueLine(
                text = "Mio nipotino! I'm so proud of you! Come, I've made your favorite pasta!",
                speaker = "Nonna Lucia",
                speakerPortrait = "nonna_lucia"
            ),
            DialogueLine(
                text = "Hey! Don't think this means I'll go easy on you next time!",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "But... thanks. For saving everyone. Even if you ARE a noodle brain.",
                speaker = "Marco",
                speakerPortrait = "rival_marco"
            ),
            DialogueLine(
                text = "Carbonara and Arrabiata nod to you with respect before returning to their slumber."
            ),
            DialogueLine(
                text = "Your journey in the Cucina Region has come to an end... or has it just begun?"
            ),
            DialogueLine(
                text = "THE END"
            ),
            DialogueLine(
                text = "Thank you for playing! Your Pastamon adventure continues in the post-game!"
            )
        )
    )

    // ============================================
    // ADDITIONAL DIALOGUES
    // ============================================

    /**
     * 29. Pasta Center Nurse Greeting
     */
    fun getPastaCenterNurseGreeting(): DialogueData = DialogueData(
        id = "pasta_center_nurse_greeting",
        lines = listOf(
            DialogueLine(
                text = "Welcome to the Pasta Center!",
                speaker = "Nurse Penne",
                speakerPortrait = "nurse_penne"
            ),
            DialogueLine(
                text = "We'll restore your Pastamon to perfect al dente condition!",
                speaker = "Nurse Penne",
                speakerPortrait = "nurse_penne"
            ),
            DialogueLine(
                text = "Just a moment while we work our magic...",
                speaker = "Nurse Penne",
                speakerPortrait = "nurse_penne"
            ),
            DialogueLine(
                text = "Your Pastamon are fully healed! Buon viaggio!",
                speaker = "Nurse Penne",
                speakerPortrait = "nurse_penne"
            )
        )
    )

    /**
     * 30. Pasta Shop Keeper Greeting
     */
    fun getPastaShopGreeting(): DialogueData = DialogueData(
        id = "pasta_shop_greeting",
        lines = listOf(
            DialogueLine(
                text = "Benvenuto! Welcome to the Pasta Mart!",
                speaker = "Shopkeeper",
                speakerPortrait = "shopkeeper"
            ),
            DialogueLine(
                text = "We have everything a trainer needs - Pasta Balls, Marinara Potions, and more!",
                speaker = "Shopkeeper",
                speakerPortrait = "shopkeeper"
            ),
            DialogueLine(
                text = "Take a look at our selection!",
                speaker = "Shopkeeper",
                speakerPortrait = "shopkeeper"
            )
        )
    )

    /**
     * 31. Evolution Sequence
     */
    fun getEvolutionSequence(pastemonName: String, evolvedName: String): DialogueData = DialogueData(
        id = "evolution_sequence",
        lines = listOf(
            DialogueLine(
                text = "What's happening?! $pastemonName is glowing!"
            ),
            DialogueLine(
                text = "$pastemonName is evolving!"
            ),
            DialogueLine(
                text = "..."
            ),
            DialogueLine(
                text = "Congratulations! Your $pastemonName evolved into $evolvedName!"
            )
        )
    )

    /**
     * 32. Pastamon Caught
     */
    fun getPastamonCaught(pastemonName: String): DialogueData = DialogueData(
        id = "pastamon_caught",
        lines = listOf(
            DialogueLine(
                text = "Gotcha! $pastemonName was caught!"
            ),
            DialogueLine(
                text = "$pastemonName's data has been added to your Pasta Dex!"
            )
        )
    )

    // ============================================
    // HELPER FUNCTIONS
    // ============================================

    /**
     * Get all story dialogues in order for progression tracking
     */
    fun getAllStoryDialogues(): List<String> = listOf(
        "professor_barilla_intro",
        "professor_barilla_post_name",
        "nonna_lucia_greeting",
        "starter_selection_intro",
        "spaghettini_selection",
        "raviolini_selection",
        "tortellino_selection",
        "nonna_farewell",
        "first_wild_encounter_tutorial",
        "team_overcooked_first_encounter",
        "team_overcooked_grunt_defeat",
        "rival_intro",
        "rival_first_defeat",
        "gym_leader_rosa_pre_battle",
        "gym_leader_rosa_post_battle",
        "gym_leader_fuoco_pre_battle",
        "gym_leader_fuoco_post_battle",
        "gym_leader_marina_pre_battle",
        "gym_leader_marina_post_battle",
        "team_overcooked_admin_encounter",
        "admin_alfredo_defeat",
        "chef_bolognese_first_encounter",
        "professor_barilla_carbonara_lore",
        "temple_al_dente_entrance",
        "carbonara_encounter",
        "chef_bolognese_final_battle",
        "chef_bolognese_defeat",
        "ending_celebration"
    )

    /**
     * Get dialogue by ID
     */
    fun getDialogueById(id: String, playerName: String = "Trainer"): DialogueData? {
        return when (id) {
            "professor_barilla_intro" -> getProfessorBarillaIntro()
            "professor_barilla_post_name" -> getProfessorBarillaPostName(playerName)
            "nonna_lucia_greeting" -> getNonnaLuciaGreeting()
            "starter_selection_intro" -> getStarterSelectionIntro()
            "spaghettini_selection" -> getSpaghettiniSelection()
            "raviolini_selection" -> getRavioliniSelection()
            "tortellino_selection" -> getTortellinoSelection()
            "nonna_farewell" -> getNonnaFarewell()
            "first_wild_encounter_tutorial" -> getFirstWildEncounterTutorial()
            "team_overcooked_first_encounter" -> getTeamOvercookedFirstEncounter()
            "team_overcooked_grunt_defeat" -> getTeamOvercookedGruntDefeat()
            "rival_intro" -> getRivalIntro()
            "rival_first_defeat" -> getRivalFirstDefeat()
            "gym_leader_rosa_pre_battle" -> getGymLeaderRosaPreBattle()
            "gym_leader_rosa_post_battle" -> getGymLeaderRosaPostBattle()
            "gym_leader_fuoco_pre_battle" -> getGymLeaderFuocoPreBattle()
            "gym_leader_fuoco_post_battle" -> getGymLeaderFuocoPostBattle()
            "gym_leader_marina_pre_battle" -> getGymLeaderMarinaPreBattle()
            "gym_leader_marina_post_battle" -> getGymLeaderMarinaPostBattle()
            "team_overcooked_admin_encounter" -> getTeamOvercookedAdminEncounter()
            "admin_alfredo_defeat" -> getAdminAlfredoDefeat()
            "chef_bolognese_first_encounter" -> getChefBologneseFirstEncounter()
            "professor_barilla_carbonara_lore" -> getProfessorBarillaCarbonaraLore()
            "temple_al_dente_entrance" -> getTempleOfAlDenteEntrance()
            "carbonara_encounter" -> getCarbonaraEncounter()
            "chef_bolognese_final_battle" -> getChefBologneseFinalBattle()
            "chef_bolognese_defeat" -> getChefBologneseDefeat()
            "ending_celebration" -> getEndingCelebration()
            "pasta_center_nurse_greeting" -> getPastaCenterNurseGreeting()
            "pasta_shop_greeting" -> getPastaShopGreeting()
            else -> null
        }
    }
}

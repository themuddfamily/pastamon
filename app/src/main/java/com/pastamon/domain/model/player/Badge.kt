package com.pastamon.domain.model.player

data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val gymLeader: String,
    val region: String,
    val obtainedTime: Long = 0
)

object Badges {
    val APPETIZER = Badge("appetizer", "Appetizer Badge", "Proof of victory at Antipasto Kitchen", "Bruschetta", "Tagliatelle Territory")
    val CURDLED = Badge("curdled", "Curdled Badge", "Proof of victory at Formaggio Kitchen", "Parmigiano", "Formaggio Fields")
    val CARNIVORE = Badge("carnivore", "Carnivore Badge", "Proof of victory at Carnivoro Kitchen", "Prosciutto", "Carnivoro Canyon")
    val SAUCE = Badge("sauce", "Sauce Badge", "Proof of victory at Pomodoro Kitchen", "San Marzano", "Pomodoro Plains")
    val BIANCO = Badge("bianco", "Bianco Badge", "Proof of victory at Bianco Kitchen", "Bechamel", "Bianco Peaks")
    val AROMATIC = Badge("aromatic", "Aromatic Badge", "Proof of victory at Erbe Kitchen", "Basilico", "Erbe Enclave")
    val GARDEN = Badge("garden", "Garden Badge", "Proof of victory at Verdura Kitchen", "Primavera", "Verdura Valley")
    val DOLCE = Badge("dolce", "Dolce Badge", "Proof of victory at Dolce Kitchen", "Tiramisu", "Mare Mediterraneo")

    val ALL = listOf(APPETIZER, CURDLED, CARNIVORE, SAUCE, BIANCO, AROMATIC, GARDEN, DOLCE)
}

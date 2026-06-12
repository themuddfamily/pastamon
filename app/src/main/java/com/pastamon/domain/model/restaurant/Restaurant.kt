package com.pastamon.domain.model.restaurant

data class Restaurant(
    val id: Long,
    val name: String,
    val location: String,
    val level: Int, // 1-10
    val reputation: Int, // 0-1000
    val facilities: List<Facility>,
    val staff: List<Staff>,
    val menu: Menu,
    val mascot: Long?, // Pastamon ID
    val lastIncomeCollection: Long
) {
    init {
        require(level in 1..10) { "Restaurant level must be between 1 and 10" }
        require(reputation in 0..1000) { "Restaurant reputation must be between 0 and 1000" }
    }
}

package com.pastamon.domain.model.restaurant

enum class StaffRole {
    CHEF,
    WAITER,
    MANAGER
}

data class Staff(
    val id: String,
    val name: String,
    val role: StaffRole,
    val skill: Int, // 1-100
    val salary: Int,
    val specialties: List<String> // dish types they're good at
) {
    init {
        require(skill in 1..100) { "Staff skill must be between 1 and 100" }
    }
}

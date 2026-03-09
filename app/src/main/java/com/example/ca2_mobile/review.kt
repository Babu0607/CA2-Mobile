package com.example.ca2_mobile

//class for review
class HostelReview(
    val locationScore: Float,
    val valueForMoneyScore: Float,
    val staffScore: Float
) {
    fun calculateScore(): Float {
        val locationWeight = locationScore * 0.4f
        val valueWeight = valueForMoneyScore * 0.3f
        val staffWeight = staffScore * 0.3f

        return locationWeight + valueWeight + staffWeight
    }
}
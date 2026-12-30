package com.example.ui.components

import com.example.R

object AssetDrawables {
    val watchSpace = R.drawable.img_watch_space_1798660281895
    val musicWaves = R.drawable.img_music_waves_1798660281006
    val gameIsland = R.drawable.img_game_island_1798660282535
    val roomBackdrop = R.drawable.img_room_backdrop_1798660282942

    fun byKey(key: String): Int? = when (key) {
        "watch_space" -> watchSpace
        "music_waves" -> musicWaves
        "game_island" -> gameIsland
        "room_backdrop" -> roomBackdrop
        else -> null
    }
}

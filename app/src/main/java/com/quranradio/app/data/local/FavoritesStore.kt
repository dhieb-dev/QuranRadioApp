package com.quranradio.app.data.local

import android.content.Context

class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("quran_radio_prefs", Context.MODE_PRIVATE)

    fun getFavoriteRadioIds(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAVORITE_RADIOS, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun toggleFavoriteRadio(id: Int): Set<Int> {
        val current = getFavoriteRadioIds().toMutableSet()
        if (!current.add(id)) {
            current.remove(id)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_RADIOS, current.map { it.toString() }.toSet()).apply()
        return current
    }

    companion object {
        private const val KEY_FAVORITE_RADIOS = "favorite_radio_ids"
    }
}

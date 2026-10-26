package com.politique.comparateur.data.store

import androidx.room.TypeConverter
import com.politique.comparateur.data.model.Chambre
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.data.model.Theme

class Converters {

    @TypeConverter
    fun themeFromString(v: String?): Theme? =
        v?.let { s -> Theme.entries.firstOrNull { it.name == s } }

    @TypeConverter
    fun themeToString(t: Theme?): String? = t?.name

    @TypeConverter
    fun positionFromString(v: String?): PositionVote? =
        v?.let { s -> PositionVote.entries.firstOrNull { it.name == s } }

    @TypeConverter
    fun positionToString(p: PositionVote?): String? = p?.name

    @TypeConverter
    fun chambreFromString(v: String?): Chambre? =
        v?.let { s -> Chambre.entries.firstOrNull { it.name == s } }

    @TypeConverter
    fun chambreToString(c: Chambre?): String? = c?.name
}

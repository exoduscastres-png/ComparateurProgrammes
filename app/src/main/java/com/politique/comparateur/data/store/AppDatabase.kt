package com.politique.comparateur.data.store

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.politique.comparateur.data.model.AlignementVote
import com.politique.comparateur.data.model.Candidat
import com.politique.comparateur.data.model.OddLink
import com.politique.comparateur.data.model.PositionBoussole
import com.politique.comparateur.data.model.Proposition
import com.politique.comparateur.data.model.VoteParlement

@Database(
    entities = [Candidat::class, Proposition::class, VoteParlement::class, PositionBoussole::class, AlignementVote::class, OddLink::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao
}

package com.politique.comparateur.data.store

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.politique.comparateur.data.model.AlignementVote
import com.politique.comparateur.data.model.Candidat
import com.politique.comparateur.data.model.OddLink
import com.politique.comparateur.data.model.PositionBoussole
import com.politique.comparateur.data.model.Proposition
import com.politique.comparateur.data.model.VoteParlement
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandidat(c: Candidat): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPropositions(p: List<Proposition>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVotes(v: List<VoteParlement>)

    @Query("SELECT * FROM votes_parlement WHERE candidatId = :id")
    suspend fun votesBruts(id: Long): List<VoteParlement>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPositionsBoussole(p: List<PositionBoussole>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlignements(a: List<AlignementVote>)

    @Query("SELECT * FROM alignements WHERE candidatId = :id")
    fun observeAlignements(id: Long): Flow<List<AlignementVote>>

    @Query("DELETE FROM alignements WHERE candidatId = :id")
    suspend fun deleteAlignements(id: Long)

    @Query("SELECT * FROM alignements WHERE voteId = :voteId LIMIT 1")
    suspend fun alignementPourVote(voteId: Long): AlignementVote?

    @Query("SELECT * FROM candidats ORDER BY nom")
    fun observeCandidats(): Flow<List<Candidat>>

    @Query("SELECT * FROM candidats WHERE id = :id")
    suspend fun candidat(id: Long): Candidat?

    @Query("SELECT * FROM propositions WHERE candidatId = :id")
    fun observePropositions(id: Long): Flow<List<Proposition>>

    @Query("SELECT * FROM propositions WHERE candidatId = :id")
    suspend fun propositionsBrutes(id: Long): List<Proposition>

    @Query("SELECT * FROM votes_parlement WHERE candidatId = :id ORDER BY dateScrutin DESC")
    fun observeVotes(id: Long): Flow<List<VoteParlement>>

    @Query("SELECT * FROM votes_parlement WHERE candidatId = :id AND theme = :theme ORDER BY dateScrutin DESC")
    fun observeVotesParTheme(id: Long, theme: String): Flow<List<VoteParlement>>

    @Query("SELECT * FROM votes_parlement WHERE candidatId = :id AND theme = :theme")
    suspend fun votesParTheme(id: Long, theme: String): List<VoteParlement>

    @Query("DELETE FROM propositions WHERE candidatId = :candidatId")
    suspend fun deletePropositions(candidatId: Long)

    @Query("DELETE FROM candidats WHERE id = :id")
    suspend fun deleteCandidat(id: Long)

    @Query("DELETE FROM votes_parlement WHERE candidatId = :candidatId")
    suspend fun deleteVotes(candidatId: Long)

    @Query("SELECT COUNT(*) FROM candidats")
    suspend fun countCandidats(): Int

    @Query("SELECT * FROM positions_boussole WHERE candidatId = :candidatId")
    suspend fun positionsBoussole(candidatId: Long): List<PositionBoussole>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOddLink(l: OddLink): Long

    @Query("SELECT * FROM odd_links WHERE propositionId = :id")
    fun observeOddLinksProposition(id: Long): Flow<List<OddLink>>

    @Query("SELECT * FROM odd_links WHERE candidatId = :id")
    fun observeOddLinksCandidat(id: Long): Flow<List<OddLink>>

    @Query("SELECT * FROM odd_links")
    fun observeTousOddLinks(): Flow<List<OddLink>>

    @Query("DELETE FROM odd_links WHERE id = :id")
    suspend fun deleteOddLink(id: Long)

    @Query("DELETE FROM odd_links WHERE candidatId = :id")
    suspend fun deleteOddLinksCandidat(id: Long)
}

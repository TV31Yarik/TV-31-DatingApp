package com.example.datingapp.features.matches.data

import com.example.datingapp.core.Collections
import com.example.datingapp.core.utils.snapshots
import com.example.datingapp.features.matches.domain.UserMatch
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MatchesRepository(private val db: FirebaseFirestore) {

    fun watchMatches(myUid: String): Flow<List<UserMatch>> =
        db.collection(Collections.MATCHES)
            .whereArrayContains("users", myUid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { doc -> doc.data?.let { UserMatch.fromMap(doc.id, it) } }
                    .sortedByDescending { it.lastMessageAt ?: it.createdAt ?: Timestamp.now() }
            }
}

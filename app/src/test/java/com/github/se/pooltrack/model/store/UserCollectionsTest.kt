package com.github.se.pooltrack.model.store

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertSame
import org.junit.Test

class UserCollectionsTest {

  @Test
  fun userCollection_isTheCollectionUnderTheUsersDocument() {
    val firestore = mockk<FirebaseFirestore>()
    val users = mockk<CollectionReference>()
    val user = mockk<DocumentReference>()
    val entries = mockk<CollectionReference>()
    every { firestore.collection(USERS_COLLECTION) } returns users
    every { users.document("uid-1") } returns user
    every { user.collection("entries") } returns entries

    assertSame(entries, firestore.userCollection("uid-1", "entries"))
  }
}

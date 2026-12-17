package com.github.se.pooltrack.model.store

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

/** The top-level collection holding one document tree per account, see `firestore.rules`. */
const val USERS_COLLECTION = "users"

/** The collection [collection] of the account [uid]: `users/{uid}/{collection}`. */
fun FirebaseFirestore.userCollection(uid: String, collection: String): CollectionReference =
    collection(USERS_COLLECTION).document(uid).collection(collection)

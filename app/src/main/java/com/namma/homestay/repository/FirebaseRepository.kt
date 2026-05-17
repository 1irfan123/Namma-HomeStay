package com.namma.homestay.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import com.namma.homestay.data.AppUser
import com.namma.homestay.data.HomeStayProfile
import com.namma.homestay.data.Inquiry
import com.namma.homestay.data.LocalGuide
import com.namma.homestay.data.Menu
import com.namma.homestay.utils.ResultCallback

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    val currentUserId: String?
        get() = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun loginWithEmail(email: String, password: String, callback: ResultCallback<Unit>) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun registerWithEmail(name: String, email: String, password: String, callback: ResultCallback<Unit>) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = AppUser(uid = it.user?.uid.orEmpty(), name = name, email = email)
                db.collection("users").document(user.uid).set(user)
                    .addOnSuccessListener { callback(true, Unit, null) }
                    .addOnFailureListener { error -> callback(false, null, error.message) }
            }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun loginWithPhoneCredential(credential: PhoneAuthCredential, callback: ResultCallback<Unit>) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val firebaseUser = result.user ?: return@addOnSuccessListener callback(false, null, "Phone login failed")
                val user = AppUser(uid = firebaseUser.uid, phone = firebaseUser.phoneNumber.orEmpty())
                db.collection("users").document(firebaseUser.uid).set(user)
                    .addOnSuccessListener { callback(true, Unit, null) }
                    .addOnFailureListener { callback(false, null, it.message) }
            }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun logout() = auth.signOut()

    fun uploadImage(folder: String, uri: Uri, callback: ResultCallback<String>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        val path = "$folder/$userId/${System.currentTimeMillis()}.jpg"
        val ref = storage.reference.child(path)
        ref.putFile(uri)
            .continueWithTask { task ->
                if (!task.isSuccessful) throw task.exception ?: Exception("Image upload failed")
                ref.downloadUrl
            }
            .addOnSuccessListener { callback(true, it.toString(), null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun saveHomeStayProfile(profile: HomeStayProfile, callback: ResultCallback<Unit>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        db.collection("homestays").document(userId).set(profile.copy(ownerId = userId))
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun listenHomeStayProfile(onChange: (HomeStayProfile?) -> Unit): ListenerRegistration? {
        val userId = currentUserId ?: return null
        return db.collection("homestays").document(userId)
            .addSnapshotListener { snap, _ -> onChange(snap?.toObject(HomeStayProfile::class.java)) }
    }

    fun saveMenu(menu: Menu, callback: ResultCallback<Unit>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        db.collection("menus").document(userId).set(menu.copy(ownerId = userId))
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun listenMenu(onChange: (Menu?) -> Unit): ListenerRegistration? {
        val userId = currentUserId ?: return null
        return db.collection("menus").document(userId)
            .addSnapshotListener { snap, _ -> onChange(snap?.toObject(Menu::class.java)) }
    }

    fun listenInquiries(onChange: (List<Inquiry>) -> Unit): ListenerRegistration? {
        val userId = currentUserId ?: return null
        return db.collection("inquiries")
            .whereEqualTo("ownerId", userId)
            .addSnapshotListener { snap, _ ->
                val items = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Inquiry::class.java)?.copy(id = doc.id)
                }.orEmpty().sortedByDescending { it.timestamp }
                onChange(items)
            }
    }

    fun addInquiry(inquiry: Inquiry, callback: ResultCallback<Unit>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        db.collection("inquiries").add(inquiry.copy(ownerId = userId))
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun listenGuides(onChange: (List<LocalGuide>) -> Unit): ListenerRegistration? {
        val userId = currentUserId ?: return null
        return db.collection("local_guides")
            .whereEqualTo("ownerId", userId)
            .addSnapshotListener { snap, _ ->
                val items = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(LocalGuide::class.java)?.copy(id = doc.id)
                }.orEmpty().sortedByDescending { it.createdAt }
                onChange(items)
            }
    }

    fun addGuide(guide: LocalGuide, callback: ResultCallback<Unit>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        db.collection("local_guides").add(guide.copy(ownerId = userId))
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    fun addDemoData(callback: ResultCallback<Unit>) {
        val userId = currentUserId ?: return callback(false, null, "Please login again")
        val now = System.currentTimeMillis()
        val resourceBase = "android.resource://com.namma.homestay/drawable/"

        val profile = HomeStayProfile(
            ownerId = userId,
            name = "Namma Coastal Mane",
            location = "Honnavara Village, Uttara Kannada",
            dailyRate = 1800.0,
            facilities = "2 family rooms, clean bathroom, safe drinking water, home cooked coastal meals, hot water, farm walk, parking, family seating area",
            roomPhotoUrl = "${resourceBase}demo_room",
            bathroomPhotoUrl = "${resourceBase}demo_bathroom",
            farmPhotoUrl = "${resourceBase}demo_farm",
            cleanRooms = true,
            hygienicFood = true,
            safeDrinkingWater = true,
            parkingAvailable = true,
            familyFriendly = true,
            updatedAt = now
        )

        val menu = Menu(
            ownerId = userId,
            breakfast = "Neer Dosa with coconut chutney",
            lunch = "Fish Curry, rice and vegetable palya",
            dinner = "Akki Rotti with Bamboo Shoot Curry",
            specialDish = "Coastal Fish Curry",
            price = 250.0,
            aiDescription = "Today we are serving fresh coastal meals made with local flavors and homely care.",
            updatedAt = now
        )

        val inquiries = buildDemoInquiries(userId, now)
        val guides = buildDemoGuides(userId, now, resourceBase)

        val batch = db.batch()
        batch.set(db.collection("homestays").document(userId), profile)
        batch.set(db.collection("menus").document(userId), menu)
        inquiries.forEach { batch.set(db.collection("inquiries").document(), it) }
        guides.forEachIndexed { index, guide ->
            batch.set(db.collection("local_guides").document("${userId}_demo_guide_$index"), guide)
        }
        batch.commit()
            .addOnSuccessListener { callback(true, Unit, null) }
            .addOnFailureListener { callback(false, null, it.message) }
    }

    private fun buildDemoInquiries(userId: String, now: Long): List<Inquiry> {
        val round = ((now / 1000) % 1000).toInt()
        return listOf(
            Inquiry(ownerId = userId, travelerName = "Ananya Rao $round", message = "Need one family room for Saturday night. Is breakfast included?", phone = "9876543210", timestamp = now - 60000),
            Inquiry(ownerId = userId, travelerName = "Rahul Shetty ${round + 1}", message = "We are 4 friends. Can you arrange dinner and parking?", phone = "9876501234", timestamp = now - 120000),
            Inquiry(ownerId = userId, travelerName = "Meera Naik ${round + 2}", message = "Is the homestay safe for parents and children?", phone = "9988776655", timestamp = now - 180000),
            Inquiry(ownerId = userId, travelerName = "Sanjay Kumar ${round + 3}", message = "Do you have hot water and clean attached bathroom?", phone = "9845012345", timestamp = now - 240000),
            Inquiry(ownerId = userId, travelerName = "Priya Hegde ${round + 4}", message = "Can we check in early morning after train arrival?", phone = "9900112233", timestamp = now - 300000),
            Inquiry(ownerId = userId, travelerName = "Naveen D'Souza ${round + 5}", message = "Please share room rate for two nights with food.", phone = "9741122334", timestamp = now - 360000),
            Inquiry(ownerId = userId, travelerName = "Kavya Bhat ${round + 6}", message = "Is there a nearby beach or waterfall to visit?", phone = "9448899001", timestamp = now - 420000),
            Inquiry(ownerId = userId, travelerName = "Arun Prakash ${round + 7}", message = "We need stay for 6 people. Do you have extra beds?", phone = "9632587410", timestamp = now - 480000)
        )
    }

    private fun buildDemoGuides(userId: String, now: Long, resourceBase: String): List<LocalGuide> {
        return listOf(
            LocalGuide(ownerId = userId, placeName = "Kasarkod Beach", category = "Beach", description = "Clean beach for sunset walks, family photos and evening tea.", imageUrl = "${resourceBase}demo_beach", distance = "6 km", createdAt = now - 1000),
            LocalGuide(ownerId = userId, placeName = "Apsarakonda Waterfalls", category = "Waterfall", description = "Small waterfall surrounded by greenery, best after rain.", imageUrl = "${resourceBase}demo_waterfall", distance = "12 km", createdAt = now - 2000),
            LocalGuide(ownerId = userId, placeName = "Village Viewpoint", category = "Viewpoint", description = "Peaceful hill view of farms, coconut trees and the coast.", imageUrl = "${resourceBase}demo_viewpoint", distance = "3 km", createdAt = now - 3000),
            LocalGuide(ownerId = userId, placeName = "Coconut Farm Walk", category = "Farm Visit", description = "Short guided walk through coconut and arecanut trees.", imageUrl = "${resourceBase}demo_farm", distance = "500 m", createdAt = now - 4000),
            LocalGuide(ownerId = userId, placeName = "Fishermen Morning Point", category = "Local Life", description = "Early morning spot to watch small fishing boats return.", imageUrl = "${resourceBase}demo_beach", distance = "4 km", createdAt = now - 5000),
            LocalGuide(ownerId = userId, placeName = "Hill Trek Trail", category = "Trekking", description = "Easy village trail with greenery and coastal breeze.", imageUrl = "${resourceBase}demo_viewpoint", distance = "5 km", createdAt = now - 6000)
        )
    }
}

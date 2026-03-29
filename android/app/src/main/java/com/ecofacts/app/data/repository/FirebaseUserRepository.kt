package com.ecofacts.app.data.repository

import android.util.Log
import com.ecofacts.app.data.local.UserDao
import com.ecofacts.app.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for user management, authentication, and data sync.
 * Orchestrates between Firebase (Remote) and Room (Local Cache).
 * @author Irtiza Aziz
 */
@Singleton
class FirebaseUserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val dao: UserDao // local cache
) {
    // using room as cache, firebase as source of truth
    // val debugMode = false

    // get today date
    private fun getDate(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
    }

    // signup new user
    suspend fun signUp(name: String, email: String, pwd: String): Result<User> {
        return try {
            Log.d("AUTH", "attempting signup for $email")
            val res = auth.createUserWithEmailAndPassword(email, pwd).await()
            val fbUser = res.user ?: throw Exception("User creation failed")
            
            val today = getDate()
            val welcomeTx = com.ecofacts.app.data.model.Transaction(
                id = java.util.UUID.randomUUID().toString(),
                icon = "redeem",
                color = "0xFF10B981", 
                title = "Welcome Bonus",
                subtitle = "New account reward",
                date = today,
                amount = "+5,000",
                isNegative = false
            )
            
            val newUser = User(
                id = fbUser.uid,
                name = name,
                email = email,
                level = 1,
                xp = 0,
                maxXp = 1000,
                streak = 1,
                points = 5000,
                lastLoginDate = today,
                createdAt = today,
                history = listOf(welcomeTx)
            )
            
            // save to firebase
            db.collection("users").document(newUser.id).set(newUser).await()
            
            // save locally too
            dao.deleteAllUsers() // clear old data
            dao.insertUser(newUser)
            
            println("user created successfully")
            Result.success(newUser)
        } catch (e: Exception) {
            Log.e("AUTH", "signup failed: ${e.message}")
            Result.failure(e)
        }
    }

    // login existing user  
    suspend fun signIn(email: String, pwd: String): Result<User> {
        return try {
            Log.d("AUTH", "attempting login for $email")
            val res = auth.signInWithEmailAndPassword(email, pwd).await()
            val fbUser = res.user ?: throw Exception("Authentication failed")
            
            // get user from firestore
            val doc = db.collection("users").document(fbUser.uid).get().await()
            
            val user = if (doc.exists()) {
                doc.toObject(User::class.java)
            } else {
                // edge case - user in auth but not firestore
                // this can happen if signup failed halfway
                val today = getDate()
                val recovered = User(
                    id = fbUser.uid,
                    name = fbUser.displayName ?: "User",
                    email = fbUser.email ?: email,
                    level = 1,
                    points = 5000,
                    lastLoginDate = today,
                    createdAt = today
                )
                db.collection("users").document(recovered.id).set(recovered).await()
                recovered
            } ?: throw Exception("Failed to retrieve or recover user data")
            
            // update local cache
            dao.deleteAllUsers()
            dao.insertUser(user)
            
            // Log.d("AUTH", "login success for ${user.name}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e("AUTH", "login failed: ${e.message}")
            Result.failure(e)
        }
    }

    // guest login - no firebase, just local
    suspend fun signInGuest(): Result<User> {
        return try {
            val today = getDate()
            val guest = User(
                id = "guest_" + java.util.UUID.randomUUID().toString(),
                name = "Guest User",
                level = 1,
                points = 1000,
                lastLoginDate = today,
                createdAt = today
            )
            
            dao.deleteAllUsers()
            dao.insertUser(guest)
            
            println("guest login done")
            Result.success(guest)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // get current user flow from room
    fun getCurrentUserFlow(): Flow<User?> {
        return dao.getCurrentUserFlow()
    }

    // update user in both places
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            // update room first (faster for UI)
            dao.updateUser(user)
            
            // sync to firebase if not guest
            if (!user.id.startsWith("guest_")) {
                db.collection("users").document(user.id).set(user, SetOptions.merge())
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // TODO: add offline queue for failed syncs
    // TODO: implement user deletion

    // add xp and points with level up logic
    suspend fun addXpAndPoints(userId: String, pts: Int, xp: Int): Result<Unit> {
        val user = dao.getUser(userId) ?: return Result.failure(Exception("No user found"))
        
        var currXp = user.xp + xp
        var currLvl = user.level
        var currMaxXp = user.maxXp
        var currPts = user.points + pts
        
        // handle level up
        while (currXp >= currMaxXp) {
            currXp -= currMaxXp
            currLvl++
            
            // difficulty curve
            val (newMax, reward) = when (currLvl) {
                2 -> 2000 to 1000
                3 -> 3000 to 2000
                4 -> 5000 to 3000
                else -> 5000 to 5000
            }
            
            currMaxXp = newMax
            currPts += reward
            Log.d("LEVEL", "Irtiza: user leveled up to $currLvl!")
        }
        
        val updated = user.copy(
            xp = currXp,
            level = currLvl,
            maxXp = currMaxXp,
            points = currPts
        )
        
        // figure out transaction type
        val txType = when {
            xp >= 100 -> "qr_code_scanner"
            xp == 0 && pts == 500 -> "psychology"
            xp == 0 && pts == 10 -> "recycling"
            else -> "emoji_events"
        }
        
        val title = when (txType) {
            "qr_code_scanner" -> "Waste Scan"
            "psychology" -> "Daily Quiz"
            else -> "Activity Reward"
        }
        
        val neg = pts < 0
        val sign = if (neg) "" else "+"
        val color = if (neg) "0xFFF97316" else "0xFF10B981" 
        
        val tx = com.ecofacts.app.data.model.Transaction(
            id = java.util.UUID.randomUUID().toString(),
            icon = txType,
            color = color,
            title = title,
            subtitle = "Earned ${if(xp>0) "$xp XP" else ""}",
            date = getDate(),
            amount = "$sign${java.text.NumberFormat.getNumberInstance().format(pts)}",
            isNegative = neg
        )
        
        val finalUser = updated.copy(history = listOf(tx) + updated.history)
        return updateUser(finalUser)
    }

    // legacy method - kept for compatibility
    suspend fun addPoints(userId: String, pts: Int, xp: Int = 0): Result<Unit> {
        return addXpAndPoints(userId, pts, xp)
    }

    // check and update streak
    suspend fun checkAndUpdateStreak(userId: String, date: String): Result<Boolean> {
        val user = dao.getUser(userId) ?: return Result.failure(Exception("No user found"))
        
        if (user.lastLoginDate == date) {
            return Result.success(false) // already checked
        }
        
        val yesterday = getYesterday(date)
        val updated = when {
            user.lastLoginDate == yesterday -> {
                // streak continues
                user.copy(
                    streak = user.streak + 1,
                    lastLoginDate = date
                )
            }
            user.lastLoginDate.isNotEmpty() && user.lastLoginDate < yesterday -> {
                // streak broken :(
                user.copy(
                    lostStreak = user.streak,
                    streak = 1,
                    lastLoginDate = date
                )
            }
            else -> {
                // first login
                user.copy(
                    streak = 1,
                    lastLoginDate = date
                )
            }
        }
        
        return updateUser(updated).map { true }
    }

    // rescue broken streak
    suspend fun rescueStreak(userId: String, cost: Int): Result<Unit> {
        val user = dao.getUser(userId) ?: return Result.failure(Exception("No user found"))
        
        if (user.lostStreak == 0) {
            return Result.failure(Exception("No lost streak to rescue"))
        }
        
        if (user.points < cost) {
            return Result.failure(Exception("Insufficient points"))
        }
        
        val tx = com.ecofacts.app.data.model.Transaction(
            id = java.util.UUID.randomUUID().toString(),
            icon = "redeem",
            color = "0xFFF97316",
            title = "Streak Rescued",
            subtitle = "Saved $cost points used",
            date = getDate(),
            amount = "-${java.text.NumberFormat.getNumberInstance().format(cost)}",
            isNegative = true
        )
        
        val updated = user.copy(
            streak = user.lostStreak + 1,
            lostStreak = 0,
            points = user.points - cost,
            history = listOf(tx) + user.history
        )
        
        println("streak rescued!")
        return updateUser(updated)
    }

    suspend fun updateStreak(userId: String, streak: Int): Result<Unit> {
        val user = dao.getUser(userId)
        if (user != null) {
            return updateUser(user.copy(streak = streak))
        }
        return Result.success(Unit)
    }

    suspend fun signOut() {
        auth.signOut()
        dao.deleteAllUsers()
        Log.d("AUTH", "signed out and cleared cache")
    }
    
    // update quiz date
    suspend fun updateLastQuizDate(userId: String, date: String): Result<Unit> {
        val user = dao.getUser(userId) ?: return Result.failure(Exception("No user found"))
        return updateUser(user.copy(lastQuizDate = date))
    }
    
    // simple yesterday calc
    // TODO: use proper date library later
    private fun getYesterday(date: String): String {
        return try {
            val parts = date.split("-")
            val y = parts[0].toInt()
            val m = parts[1].toInt()
            val d = parts[2].toInt()
            
            val yd = if (d > 1) d - 1 else 1
            "$y-${m.toString().padStart(2, '0')}-${yd.toString().padStart(2, '0')}"
        } catch (e: Exception) {
            date
        }
    }
}

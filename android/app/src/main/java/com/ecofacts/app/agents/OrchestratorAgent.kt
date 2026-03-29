package com.ecofacts.app.agents

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecofacts.app.data.model.EcoFact
import com.ecofacts.app.data.model.QuizQuestion
import com.ecofacts.app.data.model.QuizState
import com.ecofacts.app.data.model.RecyclingMistake
import com.ecofacts.app.data.model.User
import com.ecofacts.app.data.model.WasteAnalysisResult
import com.ecofacts.app.data.repository.FirebaseUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Central orchestrator ViewModel managing state and agent coordination.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
// this is basically the brain of the app
// handles all the agents and user state

@HiltViewModel
class OrchestratorAgent @Inject constructor(
    private val userRepo: FirebaseUserRepository,
    private val visionAgent: VisionAgent,
    private val curatorAgent: CuratorAgent,
    private val prefs: android.content.SharedPreferences
) : ViewModel() {

    // user state stuff
    private val _user = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _user.asStateFlow()

    // dark mode toggle
    private val _darkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    fun toggleTheme() {
        val newVal = !_darkMode.value
        _darkMode.value = newVal
        prefs.edit().putBoolean("is_dark_mode", newVal).apply()
        Log.d("THEME", "theme changed to dark=$newVal")
    }

    fun logout() {
        signOut()
        // TODO: clear cached images on logout maybe?
    }

    fun signOut() {
        viewModelScope.launch {
            userRepo.signOut()
            _user.value = null
            println("user signed out successfully")
        }
    }

    // daily fact from AI
    private val _dailyFact = MutableStateFlow<AgentResult<EcoFact>?>(null)
    val dailyFact: StateFlow<AgentResult<EcoFact>?> = _dailyFact.asStateFlow()

    // recycling mistakes list
    private val _mistakes = MutableStateFlow<AgentResult<List<RecyclingMistake>>?>(null)
    val mistakes: StateFlow<AgentResult<List<RecyclingMistake>>?> = _mistakes.asStateFlow()

    private val _quizQ = MutableStateFlow<AgentResult<QuizQuestion>?>(null)
    val quizQuestion: StateFlow<AgentResult<QuizQuestion>?> = _quizQ.asStateFlow()
    
    // quiz state management
    private val _quizState = MutableStateFlow<QuizState>(QuizState.Idle)
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()
    
    // check if user already did quiz today
    val isQuizAvailable: StateFlow<Boolean> = _user.map { u ->
        u?.let { it.lastQuizDate != getDate() } ?: false
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _scanRes = MutableStateFlow<AgentResult<WasteAnalysisResult>?>(null)
    val scanResult: StateFlow<AgentResult<WasteAnalysisResult>?> = _scanRes.asStateFlow()

    init {
        loadDashboardData()
        observeUser()
        // Log.d("INIT", "orchestrator initialized")
    }

    private fun observeUser() {
        viewModelScope.launch {
            userRepo.getCurrentUserFlow().collect { u ->
                _user.value = u
                // Log.d("USER", "user updated: ${u?.name}")
            }
        }
    }

    // load all the homepage cards
    fun loadDashboardData() {
        viewModelScope.launch {
            Log.d("DASH", "loading dashboard data...")
            _dailyFact.value = curatorAgent.getDailyFact()
            _mistakes.value = curatorAgent.getRecyclingMistakes()
            _quizQ.value = curatorAgent.getQuizQuestion()
        }
    }

    // camera scan function
    fun processScan(img: Bitmap) {
        viewModelScope.launch {
            _scanRes.value = null // reset
            val res = visionAgent.analyzeWaste(img)
            _scanRes.value = res

            if (res is AgentResult.Success) {
                val u = _user.value
                if (u != null) {
                    val data = res.data
                    var pts = 25
                    val xp = 100
                    
                    // bonus for recycling
                    if (data.category.equals("Recyclable", ignoreCase = true)) {
                        pts += 10
                    }
                    
                    userRepo.addXpAndPoints(u.id, pts, xp)
                    Log.d("SCAN", "Irtiza: gave user $pts points")
                }
            }
        }
    }

    // start quiz
    fun startQuiz() {
        viewModelScope.launch {
            _quizState.value = QuizState.Loading
            println("quiz loading...")
            
            val res = curatorAgent.getQuizQuestion()
            
            when (res) {
                is AgentResult.Success -> {
                    _quizState.value = QuizState.Active(res.data)
                }
                is AgentResult.Error -> {
                    _quizState.value = QuizState.Error(res.message)
                }
            }
        }
    }
    
    // submit answer
    fun submitQuizAnswer(idx: Int) {
        val state = _quizState.value
        if (state !is QuizState.Active) return
        
        val q = state.question
        val correct = idx == q.correctAnswerIndex
        
        viewModelScope.launch {
            val u = _user.value ?: return@launch
            val today = getDate()
            
            // lock quiz for today
            userRepo.updateLastQuizDate(u.id, today)
            
            if (correct) {
                val reward = 500
                userRepo.addXpAndPoints(u.id, reward, 0)
                _quizState.value = QuizState.Completed(
                    question = q,
                    selectedOptionIndex = idx,
                    success = true,
                    reward = reward
                )
                Log.d("QUIZ", "correct answer! +500 pts")
            } else {
                _quizState.value = QuizState.Completed(
                    question = q,
                    selectedOptionIndex = idx,
                    success = false,
                    reward = 0
                )
                // Log.d("QUIZ", "wrong answer :(")
            }
        }
    }
    
    // reset quiz dialog
    fun resetQuizState() {
        _quizState.value = QuizState.Idle
    }

    // revive cost calculation
    fun getReviveCost(lost: Int): Int {
        return when {
            lost <= 7 -> 5000
            lost <= 30 -> 10000
            else -> 20000
        }
    }

    fun canAffordRevive(u: User): Boolean {
        return u.lostStreak > 0 && u.points >= getReviveCost(u.lostStreak)
    }

    // rescue streak function
    suspend fun reviveStreak(): Boolean {
        val u = _user.value ?: return false
        
        if (u.lostStreak == 0) return false
        
        val cost = getReviveCost(u.lostStreak)
        
        if (u.points >= cost) {
            val res = userRepo.rescueStreak(u.id, cost)
            return res.isSuccess
        }
        return false
    }
    
    // check streak on app open
    fun checkDailyStreak() {
        viewModelScope.launch {
            val u = _user.value ?: return@launch
            val today = getDate()
            userRepo.checkAndUpdateStreak(u.id, today)
            // println("streak checked for ${u.name}")
        }
    }
    
    // profile pic update
    fun updateProfilePicture(uri: String) {
        viewModelScope.launch {
            val u = _user.value ?: return@launch
            val updated = u.copy(profilePictureUri = uri)
            userRepo.updateUser(updated)
        }
    }

    // TODO: add notification scheduling here
    // TODO: implement leaderboard feature

    // helper to get today date
    private fun getDate(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
    }
}

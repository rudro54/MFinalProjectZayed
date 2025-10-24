package com.example.finalprojectzayed.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectzayed.data.local.entity.SessionEntity
import com.example.finalprojectzayed.data.local.entity.UserEntity
import com.example.finalprojectzayed.data.repository.UserRepository
import com.example.finalprojectzayed.domain.usecase.GetCompletedCount
import com.example.finalprojectzayed.domain.usecase.GetRandomQuote
import com.example.finalprojectzayed.domain.usecase.GetSessions
import com.example.finalprojectzayed.util.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRandomQuote: GetRandomQuote,
    private val getCompletedCount: GetCompletedCount,
    private val getSessions: GetSessions,
    private val userRepo: UserRepository,
    private val prefs: PrefsManager
) : ViewModel() {

    private val _quote = MutableStateFlow<String?>(null)
    val quote: StateFlow<String?> = _quote

    private val _counts = MutableStateFlow<Pair<Int, Int>>(0 to 0)
    val counts: StateFlow<Pair<Int, Int>> = _counts

    private val _sessions = MutableStateFlow<List<SessionEntity>>(emptyList())
    val sessions: StateFlow<List<SessionEntity>> = _sessions

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user

    // Today's reflection (latest session reflection from today)
    private val _todayReflection = MutableStateFlow<String?>(null)
    val todayReflection: StateFlow<String?> = _todayReflection

    init {
        viewModelScope.launch {
            _quote.value = getRandomQuote()
        }

        viewModelScope.launch {
            prefs.getUserIdFlow().collectLatest { id ->
                val uid = id ?: return@collectLatest
                // fetch counts
                val morning = getCompletedCount("MORNING", uid)
                val evening = getCompletedCount("EVENING", uid)
                _counts.value = morning to evening
                // fetch sessions for user
                val loaded = getSessions(uid)
                _sessions.value = loaded
                // compute today's reflection
                _todayReflection.value = findTodaysReflection(loaded)
                // fetch user
                _user.value = userRepo.getById(uid)
            }
        }
    }

    fun refreshQuote() {
        viewModelScope.launch {
            _quote.value = getRandomQuote()
        }
    }

    private fun findTodaysReflection(sessions: List<SessionEntity>): String? {
        if (sessions.isEmpty()) return null
        val cal = Calendar.getInstance()
        val todayYear = cal.get(Calendar.YEAR)
        val todayDay = cal.get(Calendar.DAY_OF_YEAR)
        for (s in sessions) {
            val sc = Calendar.getInstance()
            sc.timeInMillis = s.dateMillis
            if (sc.get(Calendar.YEAR) == todayYear && sc.get(Calendar.DAY_OF_YEAR) == todayDay) {
                if (!s.reflection.isNullOrEmpty()) return s.reflection
            }
        }
        return null
    }
}

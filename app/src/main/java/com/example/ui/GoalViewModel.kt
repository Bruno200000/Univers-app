package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class SponsorAd(
    val id: String,
    val sponsorName: String,
    val title: String,
    val description: String,
    val ctaText: String,
    val rewardText: String,
    val landingUrl: String,
    val logoText: String
)

class GoalViewModel(application: Application, private val repository: GoalRepository) : AndroidViewModel(application) {

    // Sponsored Ads Data Model
    val sponsorAds = listOf(
        SponsorAd(
            id = "wave",
            sponsorName = "Wave Sénégal",
            title = "Épargnez futé sans frais",
            description = "Transférez de l'argent, payez vos factures et épargnez votre argent à 0% de frais. Rejoignez des millions d'utilisateurs.",
            ctaText = "Ouvrir Wave",
            rewardText = "Sponsorisé • 0 FCFA de frais",
            landingUrl = "https://www.wave.com",
            logoText = "🌊"
        ),
        SponsorAd(
            id = "orange",
            sponsorName = "Orange Money Côte d'Ivoire",
            title = "Compte Épargne Orange",
            description = "Gérez vos objectifs d'épargne avec un taux d'intérêt annuel garanti. Sécurisé et disponible à tout moment.",
            ctaText = "Découvrir Orange",
            rewardText = "Sponsorisé • Dès 500 FCFA",
            landingUrl = "https://www.orange.ci",
            logoText = "🍊"
        ),
        SponsorAd(
            id = "momo",
            sponsorName = "MTN MoMo Cameroun",
            title = "Prêt Express MoMo",
            description = "Un imprévu financier ? Obtenez jusqu'à 100 000 FCFA instantanément avec MTN MoMo pour vos objectifs urgents.",
            ctaText = "Emprunter MoMo",
            rewardText = "Sponsorisé • Emprunt express",
            landingUrl = "https://www.mtn.com",
            logoText = "🟡"
        ),
        SponsorAd(
            id = "super_gym",
            sponsorName = "SuperFit Dakar",
            title = "Votre santé est votre richesse",
            description = "Atteignez vos objectifs physiques ! Abonnement complet à 15 000 FCFA/mois. Séance d'essai gratuite aujourd'hui.",
            ctaText = "S'abonner Gym",
            rewardText = "Sponsorisé • Fit & Santé",
            landingUrl = "https://www.superfit.com",
            logoText = "🏋️"
        )
    )

    // Ad States
    private val _currentAdIndex = MutableStateFlow(0)
    val currentAdIndex: StateFlow<Int> = _currentAdIndex.asStateFlow()

    private val _adImpressions = MutableStateFlow(1420)
    val adImpressions: StateFlow<Int> = _adImpressions.asStateFlow()

    private val _adClicks = MutableStateFlow(54)
    val adClicks: StateFlow<Int> = _adClicks.asStateFlow()

    // 2.5 FCFA per impression, 75 FCFA per ad click
    private val _adEarnings = MutableStateFlow(1420 * 2.5 + 54 * 75.0)
    val adEarnings: StateFlow<Double> = _adEarnings.asStateFlow()

    fun rotateAd() {
        val nextIndex = (_currentAdIndex.value + 1) % sponsorAds.size
        _currentAdIndex.value = nextIndex
        _adImpressions.value += 1
        _adEarnings.value += 2.5 // Add view revenue
    }

    fun recordAdClick() {
        _adClicks.value += 1
        _adEarnings.value += 75.0 // Add click revenue
    }

    // Filter by LifeDomain (null means "All")
    private val _selectedDomain = MutableStateFlow<LifeDomain?>(null)
    val selectedDomain: StateFlow<LifeDomain?> = _selectedDomain.asStateFlow()

    // Screen tabs (0: Dashboard, 1: Stats, 2: Settings/Notification)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Search query for dashboard filtering
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Goals flow
    val allGoals: StateFlow<List<Goal>> = repository.allGoals
        .catch { e ->
            android.util.Log.e("GoalViewModel", "Error gathering goals from DB flow, emitting empty list: ${e.message}", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered goals for display on dashboard
    val filteredGoals: StateFlow<List<Goal>> = combine(allGoals, _selectedDomain, _searchQuery) { goals, domain, query ->
        goals.filter { goal ->
            val matchesDomain = domain == null || goal.domain == domain
            val matchesQuery = query.isEmpty() || goal.title.contains(query, ignoreCase = true) || goal.description.contains(query, ignoreCase = true)
            matchesDomain && matchesQuery
        }
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

    // All progress logs for the log feed and statistics calculation
    val allLogs: StateFlow<List<ProgressLog>> = repository.allLogs
        .catch { e ->
            android.util.Log.e("GoalViewModel", "Error gathering progress logs from DB flow, emitting empty list: ${e.message}", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Pre-populate with realistic samples if the database is initially empty
        viewModelScope.launch {
            try {
                repository.allGoals.firstOrNull()?.let { list ->
                    if (list.isEmpty()) {
                        populateSampleData()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error during repository flow read or pre-population: ${e.message}", e)
            }
        }
    }

    fun selectDomain(domain: LifeDomain?) {
        _selectedDomain.value = domain
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addGoal(title: String, description: String, domain: LifeDomain, targetValue: Float, unit: String, durationDays: Int) {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, durationDays)
                }
                val newGoal = Goal(
                    title = title,
                    description = description,
                    domain = domain,
                    targetValue = targetValue,
                    unit = unit,
                    targetDate = calendar.timeInMillis
                )
                repository.insertGoal(newGoal)
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error in addGoal: ${e.message}", e)
            }
        }
    }

    fun updateGoal(goal: Goal) {
        viewModelScope.launch {
            try {
                repository.updateGoal(goal)
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error in updateGoal: ${e.message}", e)
            }
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            try {
                repository.deleteGoal(goal)
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error in deleteGoal: ${e.message}", e)
            }
        }
    }

    fun addProgressLog(goalId: Int, value: Float, note: String) {
        viewModelScope.launch {
            try {
                repository.addProgressLog(goalId, value, note)
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error in addProgressLog: ${e.message}", e)
            }
        }
    }

    fun deleteProgressLog(log: ProgressLog) {
        viewModelScope.launch {
            try {
                repository.deleteProgressLog(log)
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "Error in deleteProgressLog: ${e.message}", e)
            }
        }
    }

    private suspend fun populateSampleData() {
        val now = System.currentTimeMillis()
        val oneWeekAgo = now - (7 * 24 * 60 * 60 * 1000L)
        val threeDaysAgo = now - (3 * 24 * 60 * 60 * 1000L)
        val oneDayAgo = now - (1 * 24 * 60 * 60 * 1000L)

        // Goal 1: Sport
        val sportGoalId = repository.insertGoal(
            Goal(
                title = "Séances d'activité physique",
                description = "Musculation, running ou yoga pour rester actif et énergique.",
                domain = LifeDomain.SANTE,
                startDate = oneWeekAgo,
                targetDate = now + (30 * 24 * 60 * 60 * 1000L),
                targetValue = 24f,
                currentValue = 0f,
                unit = "séances"
            )
        ).toInt()

        repository.addProgressLog(sportGoalId, 1f, "Foot de salle avec les amis")
        repository.addProgressLog(sportGoalId, 1f, "Séance de rameur intensive de 45min")
        repository.addProgressLog(sportGoalId, 1f, "Running matinal de 5km sous le soleil")

        // Goal 2: Reading
        val readGoalId = repository.insertGoal(
            Goal(
                title = "Bâtir des solides connaissances",
                description = "Lire des livres inspirants de tech, d'histoire ou de développement personnel.",
                domain = LifeDomain.PERSO,
                startDate = oneWeekAgo,
                targetDate = now + (45 * 24 * 60 * 60 * 1000L),
                targetValue = 6f,
                currentValue = 0f,
                unit = "livres"
            )
        ).toInt()

        repository.addProgressLog(readGoalId, 1f, "Achevé 'Sapiens' de Yuval Noah Harari")
        repository.addProgressLog(readGoalId, 1f, "Fini la lecture de 'Refactoring' par Martin Fowler")

        // Goal 3: Finance Saving
        val financeGoalId = repository.insertGoal(
            Goal(
                title = "Fonds d'investissement d'urgence",
                description = "Constituer une réserve financière liquide pour sécuriser les imprévus.",
                domain = LifeDomain.FINANCES,
                startDate = oneWeekAgo,
                targetDate = now + (90 * 24 * 60 * 60 * 1000L),
                targetValue = 500000f,
                currentValue = 0f,
                unit = "FCFA"
            )
        ).toInt()

        repository.addProgressLog(financeGoalId, 150000f, "Virement mensuel d'épargne automatique")
        repository.addProgressLog(financeGoalId, 100000f, "Prime d'activité épargnée immédiatement")
    }

    // Custom Factory for instantiation
    class Factory(private val application: Application, private val repository: GoalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GoalViewModel::class.java)) {
                return GoalViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

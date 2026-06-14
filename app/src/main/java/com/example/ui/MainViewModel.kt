package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ClassSchedule
import com.example.data.Event
import com.example.data.Repository
import com.example.data.Teacher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: Repository) : ViewModel() {

    // On pré-remplit au besoin
    init {
        viewModelScope.launch {
            repository.prepopulateDatabaseIfNeeded()
        }
    }

    // Flux de données de la DB
    val events: StateFlow<List<Event>> = repository.allEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val teachers: StateFlow<List<Teacher>> = repository.allTeachers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val schedules: StateFlow<List<ClassSchedule>> = repository.allSchedules
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // État du mode administration
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    // Filtre pour la classe active (EDT)
    private val _selectedClass = MutableStateFlow("L1")
    val selectedClass: StateFlow<String> = _selectedClass.asStateFlow()

    // Liste filtrée d'emplois du temps pour la classe sélectionnée
    val filteredSchedules: StateFlow<List<ClassSchedule>> = combine(schedules, _selectedClass) { all, selected ->
        all.filter { it.classLevel == selected }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSelectedClass(classLevel: String) {
        _selectedClass.value = classLevel
    }

    fun setAdminMode(active: Boolean) {
        _isAdminMode.value = active
    }

    // Saisie mot de passe simple (ex: "ESPA" ou "admin")
    fun verifyPassword(input: String): Boolean {
        return if (input.lowercase() == "espa" || input.lowercase() == "vontovorona" || input == "1234") {
            _isAdminMode.value = true
            true
        } else {
            false
        }
    }

    // --- Actions CRUD Événement ---
    fun addEvent(title: String, type: String, date: String, time: String, location: String, cost: String, description: String, speaker: String, imageUri: String) {
        viewModelScope.launch {
            repository.insertEvent(
                Event(
                    title = title,
                    type = type,
                    date = date,
                    time = time,
                    location = location,
                    cost = cost,
                    description = description,
                    speakerOrPartner = speaker,
                    imageUri = if (imageUri.isBlank()) type.lowercase() else imageUri
                )
            )
        }
    }

    fun updateEvent(event: Event) {
        viewModelScope.launch {
            repository.updateEvent(event)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }

    // --- Actions CRUD Enseignant ---
    fun addTeacher(name: String, email: String, phone: String, subjects: String, details: String, avatarColor: Int) {
        viewModelScope.launch {
            repository.insertTeacher(
                Teacher(
                    name = name,
                    email = email,
                    phone = phone,
                    subjects = subjects,
                    details = details,
                    avatarColor = avatarColor
                )
            )
        }
    }

    fun updateTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.updateTeacher(teacher)
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
        }
    }

    // --- Actions CRUD Emploi du Temps ---
    fun addSchedule(classLevel: String, dayOfWeek: String, timeSlot: String, subjectName: String, teacherName: String, classroom: String) {
        viewModelScope.launch {
            repository.insertSchedule(
                ClassSchedule(
                    classLevel = classLevel,
                    dayOfWeek = dayOfWeek,
                    timeSlot = timeSlot,
                    subjectName = subjectName,
                    teacherName = teacherName,
                    classroom = classroom
                )
            )
        }
    }

    fun updateSchedule(schedule: ClassSchedule) {
        viewModelScope.launch {
            repository.updateSchedule(schedule)
        }
    }

    fun deleteSchedule(schedule: ClassSchedule) {
        viewModelScope.launch {
            repository.deleteSchedule(schedule)
        }
    }
}

class MainViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Subject
import com.example.data.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GradeTrackerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SubjectRepository

    init {
        val subjectDao = AppDatabase.getDatabase(application).subjectDao()
        repository = SubjectRepository(subjectDao)
    }

    // List of all subjects from the repository, exposed as StateFlow
    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current screen selection (0: Add Subject, 1: Subject List, 2: Summary)
    private val _currentScreen = MutableStateFlow(1) // Start on Subject List (screen 1)
    val currentScreen: StateFlow<Int> = _currentScreen.asStateFlow()

    // App theme mode: false = Light, true = Dark
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Add Subject form states
    private val _formSubjectName = MutableStateFlow("")
    val formSubjectName = _formSubjectName.asStateFlow()

    private val _formSubjectMark = MutableStateFlow("")
    val formSubjectMark = _formSubjectMark.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError = _nameError.asStateFlow()

    private val _markError = MutableStateFlow<String?>(null)
    val markError = _markError.asStateFlow()

    fun setScreen(screenIndex: Int) {
        _currentScreen.value = screenIndex
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun updateFormSubjectName(name: String) {
        _formSubjectName.value = name
        if (name.isNotBlank()) {
            _nameError.value = null
        }
    }

    fun updateFormSubjectMark(mark: String) {
        _formSubjectMark.value = mark
        if (mark.isNotBlank()) {
            val markInt = mark.toIntOrNull()
            if (markInt != null && markInt in 0..100) {
                _markError.value = null
            }
        }
    }

    fun submitSubject(onSuccess: () -> Unit) {
        val name = _formSubjectName.value.trim()
        val markStr = _formSubjectMark.value.trim()

        var isValid = true

        if (name.isEmpty()) {
            _nameError.value = "Subject name cannot be empty"
            isValid = false
        } else {
            _nameError.value = null
        }

        val markInt = markStr.toIntOrNull()
        if (markStr.isEmpty()) {
            _markError.value = "Mark cannot be empty"
            isValid = false
        } else if (markInt == null || markInt !in 0..100) {
            _markError.value = "Mark must be a whole number between 0 and 100"
            isValid = false
        } else {
            _markError.value = null
        }

        if (isValid && markInt != null) {
            viewModelScope.launch {
                val subject = Subject(name = name, mark = markInt)
                repository.insert(subject)
                // Clear form
                _formSubjectName.value = ""
                _formSubjectMark.value = ""
                onSuccess()
            }
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.delete(subject)
        }
    }
}

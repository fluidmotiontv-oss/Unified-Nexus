package com.example.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NexusViewModel(private val repository: NexusRepository) : ViewModel() {

    val projects = repository.projects.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val securityLogs = repository.securityLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _currentProjectId = MutableStateFlow<Long?>(null)
    val currentProjectId = _currentProjectId.asStateFlow()

    val currentProject = _currentProjectId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else projects.map { list -> list.find { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentMetrics = _currentProjectId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else repository.getMetrics(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentAssets = _currentProjectId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getContentAssets(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProject(id: Long) {
        _currentProjectId.value = id
    }

    fun createProject(name: String, description: String) {
        viewModelScope.launch {
            val id = repository.createProject(name, description)
            _currentProjectId.value = id
            repository.logSecurityEvent("Project Created", "New nexus node initialized: $name", "Low")
            // Initialize metrics
            repository.saveMetrics(VentureMetrics(projectId = id, arr = 0.0, ltv = 0.0, cac = 0.0, grossMargin = 0.0))
        }
    }

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    fun generateAsset(projectId: Long, type: String, prompt: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val response = repository.generateContent(prompt)
            _aiResponse.value = response
            _isAiLoading.value = false
            
            if (response != null && !response.startsWith("Error:")) {
                repository.saveContentAsset(ContentAsset(
                    projectId = projectId,
                    title = "AI generated $type",
                    type = type,
                    content = response
                ))
                repository.logSecurityEvent("Asset Generated", "New $type asset deployed for project $projectId", "Medium")
            }
        }
    }

    class Factory(private val repository: NexusRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NexusViewModel(repository) as T
        }
    }
}

package com.skyleafdesign.locateobject.ui.detect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyleafdesign.locateobject.data.DetectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class DetectViewModel @Inject constructor(
  private val repository: DetectionRepository
) : ViewModel() {

  private var detectionJob: Job? = null

  private val _uiState = MutableStateFlow(DetectUiState())
  val uiState: StateFlow<DetectUiState> = _uiState.asStateFlow()

  fun startDetection() {
    detectionJob?.cancel()
    _uiState.update { it.copy(isDetecting = true, points = emptyList()) }

    detectionJob = repository.observeDetection()
      .onEach { point ->
        _uiState.update { state ->
          state.copy(
            points = (state.points + point).takeLast(GRAPH_BUFFER_SIZE),
            currentConfidence = point.confidence
          )
        }
      }
      .launchIn(viewModelScope)
  }

  fun stopDetection() {
    detectionJob?.cancel()
    detectionJob = null
    _uiState.update { it.copy(isDetecting = false) }

    // TODO: persist the just-finished session.
    //   1. Compute peakConfidence + averageConfidence from collected samples.
    //   2. Build thumbnail values (downsampled list of floats for the drawer row).
    //   3. Call repository.saveSession(session, samples).
    // Note: state.points is capped at GRAPH_BUFFER_SIZE for display, so the
    //   full sample buffer needs to live somewhere else once persistence is
    //   wired — likely accumulated in a private field here, or in the
    //   repository as a side-effect of observeDetection while a session is open.
  }

  override fun onCleared() {
    detectionJob?.cancel()
    super.onCleared()
  }

  companion object {
    private const val GRAPH_BUFFER_SIZE = 300
  }
}

package com.skyleafdesign.locateobject.ui.sessions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyleafdesign.locateobject.data.DetectionRepository
import com.skyleafdesign.locateobject.domain.DetectionSession
import com.skyleafdesign.locateobject.domain.GraphPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  repository: DetectionRepository
) : ViewModel() {

  // Nav arg key matches `<argument android:name="sessionId" />` from nav_graph.xml.
  private val sessionId: Long = checkNotNull(savedStateHandle["sessionId"]) {
    "SessionDetailFragment requires a sessionId nav argument"
  }

  val session: StateFlow<DetectionSession?> =
    repository.getSession(sessionId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val samples: StateFlow<List<GraphPoint>> =
    repository.getSamples(sessionId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  // TODO: derive peak/average from samples for the detail header once the UI exists.
}

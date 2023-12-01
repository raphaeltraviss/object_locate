package com.skyleafdesign.locateobject.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyleafdesign.locateobject.data.DetectionRepository
import com.skyleafdesign.locateobject.domain.DetectionSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SessionsViewModel @Inject constructor(
  repository: DetectionRepository
) : ViewModel() {

  val sessions: StateFlow<List<DetectionSession>> =
    repository.getSessions()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
      )

  // TODO: hook up a deleteSession(id) action once the drawer supports swipe-to-delete.
}

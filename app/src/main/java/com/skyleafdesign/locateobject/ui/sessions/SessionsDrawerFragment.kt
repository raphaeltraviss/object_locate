package com.skyleafdesign.locateobject.ui.sessions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.skyleafdesign.locateobject.databinding.FragmentSessionsDrawerBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SessionsDrawerFragment : Fragment() {

  private val viewModel: SessionsViewModel by viewModels()

  private var _binding: FragmentSessionsDrawerBinding? = null
  private val binding get() = _binding!!

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
    _binding = FragmentSessionsDrawerBinding.inflate(inflater, container, false)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    val adapter = SessionsAdapter()
    binding.sessionsList.apply {
      layoutManager = LinearLayoutManager(requireContext())
      this.adapter = adapter
    }

    viewLifecycleOwner.lifecycleScope.launch {
      viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.sessions.collect { sessions ->
          adapter.submitList(sessions)
          binding.emptyState.visibility = if (sessions.isEmpty()) View.VISIBLE else View.GONE
        }
      }
    }
  }

  override fun onDestroyView() {
    binding.sessionsList.adapter = null
    _binding = null
    super.onDestroyView()
  }
}

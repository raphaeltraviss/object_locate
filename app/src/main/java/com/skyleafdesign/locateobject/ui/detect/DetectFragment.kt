package com.skyleafdesign.locateobject.ui.detect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.skyleafdesign.locateobject.MainActivity
import com.skyleafdesign.locateobject.R
import com.skyleafdesign.locateobject.databinding.FragmentDetectBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetectFragment : Fragment() {

  private val viewModel: DetectViewModel by viewModels()

  private var _binding: FragmentDetectBinding? = null
  private val binding get() = _binding!!

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
    _binding = FragmentDetectBinding.inflate(inflater, container, false)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    binding.openDrawerButton.setOnClickListener {
      (requireActivity() as MainActivity).openDrawer()
    }

    binding.newDetectButton.setOnClickListener {
      val state = viewModel.uiState.value
      if (state.isDetecting) viewModel.stopDetection() else viewModel.startDetection()
    }

    viewLifecycleOwner.lifecycleScope.launch {
      viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect { state ->
          binding.liveGraph.submitPoints(state.points)
          binding.liveGraph.setCurrentReading(state.currentRawValue, state.currentConfidence, "µT")
          binding.newDetectButton.setText(
            if (state.isDetecting) R.string.stop_detect else R.string.new_detect
          )
        }
      }
    }
  }

  override fun onDestroyView() {
    _binding = null
    super.onDestroyView()
  }
}

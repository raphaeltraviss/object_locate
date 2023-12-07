package com.skyleafdesign.locateobject.ui.sessions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.skyleafdesign.locateobject.databinding.ItemSessionBinding
import com.skyleafdesign.locateobject.domain.DetectionSession
import java.text.DateFormat
import java.util.Date

class SessionsAdapter : ListAdapter<DetectionSession, SessionsAdapter.ViewHolder>(DIFF) {

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
    val binding = ItemSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    return ViewHolder(binding)
  }

  override fun onBindViewHolder(holder: ViewHolder, position: Int) {
    holder.bind(getItem(position))
  }

  class ViewHolder(
    private val binding: ItemSessionBinding
  ) : RecyclerView.ViewHolder(binding.root) {

    fun bind(session: DetectionSession) {
      binding.sessionTimestamp.text = DATE_FORMAT.format(Date(session.startTime))
      binding.graphThumbnail.submitValues(session.thumbnailValues)
    }

    companion object {
      private val DATE_FORMAT: DateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    }
  }

  companion object {
    private val DIFF = object : DiffUtil.ItemCallback<DetectionSession>() {
      override fun areItemsTheSame(old: DetectionSession, new: DetectionSession) = old.id == new.id
      override fun areContentsTheSame(old: DetectionSession, new: DetectionSession) = old == new
    }
  }
}

package com.skyleafdesign.locateobject

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.skyleafdesign.locateobject.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  private lateinit var binding: ActivityMainBinding

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivityMainBinding.inflate(layoutInflater)
    setContentView(binding.root)
  }

  fun openDrawer() {
    binding.drawerLayout.open()
  }
}

package com.example.spotifyclone.presentation.home

import androidx.lifecycle.ViewModel
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.HomeSection
import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.domain.usecase.GreetingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    greetingUseCase: GreetingUseCase
) : ViewModel() {
    val greeting: String = greetingUseCase(LocalTime.now().hour)
    val quickAccess: List<MediaRef> = MockDataSource.quickAccess()
    val sections: List<HomeSection> = MockDataSource.homeSections()
}

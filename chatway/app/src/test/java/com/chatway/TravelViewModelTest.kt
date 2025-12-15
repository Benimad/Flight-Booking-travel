package com.chatway

import com.chatway.data.model.TravelSettings
import com.chatway.data.repository.TravelRepository
import com.chatway.presentation.viewmodel.TravelViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

@ExperimentalCoroutinesApi
class TravelViewModelTest {

    @Mock
    private lateinit var travelRepository: TravelRepository

    private lateinit var viewModel: TravelViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        viewModel = TravelViewModel(travelRepository)
    }

    @Test
    fun `toggle travel mode should update settings`() = runTest {
        // Given
        val initialSettings = TravelSettings(isEnabled = false)
        whenever(travelRepository.getTravelSettings()).thenReturn(initialSettings)

        // When
        viewModel.toggleTravelMode(true)

        // Then
        assertEquals(true, viewModel.travelSettings.value.isEnabled)
    }
}
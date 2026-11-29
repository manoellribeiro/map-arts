package manoellribeiro.dev.martp.core.services

import android.graphics.Bitmap
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import manoellribeiro.dev.martp.infra.MainDispatcherExtension
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainDispatcherExtension::class)
class UnavailableMapArtPrinterServiceTest {

    private lateinit var mapArtPrinterService: UnavailableMapArtPrinterService

    @BeforeEach
    fun setup() {
        mapArtPrinterService = UnavailableMapArtPrinterService()
    }

    @Test
    fun `if the app has no printer should report it as not available, not connected and without a printable width`() {
        // Given
        // When
        val isAvailable = mapArtPrinterService.isAvailable
        val isConnected = mapArtPrinterService.isConnected()
        val printableWidthPixels = mapArtPrinterService.printableWidthPixels

        // Then
        assertFalse(isAvailable)
        assertFalse(isConnected)
        assertEquals(0, printableWidthPixels)
    }

    @Test
    fun `if connect is called should return false and stay not connected`() = runTest {
        // Given
        // When
        val isConnected = mapArtPrinterService.connect()

        // Then
        assertFalse(isConnected)
        assertFalse(mapArtPrinterService.isConnected())
    }

    @Test
    fun `if printBitmap is called should complete without throwing`() = runTest {
        // Given
        val fakeBitmap = mockk<Bitmap>()

        // When
        // Then
        assertDoesNotThrow {
            mapArtPrinterService.printBitmap(fakeBitmap)
        }
    }
}

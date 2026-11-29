package manoellribeiro.dev.martp.core.services

import android.graphics.Bitmap
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import manoellribeiro.dev.martp.infra.MainDispatcherExtension
import manoellribeiro.dev.martp.printerhardware.models.failures.SmartPosPrinterOutOfPaperFailure
import manoellribeiro.dev.martp.printerhardware.services.SmartPosPrinterService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainDispatcherExtension::class)
class SunmiMapArtPrinterServiceTest {

    private lateinit var mapArtPrinterService: SunmiMapArtPrinterService
    private lateinit var smartPosPrinterService: SmartPosPrinterService

    @BeforeEach
    fun setup() {
        smartPosPrinterService = mockk()
        mapArtPrinterService = SunmiMapArtPrinterService(smartPosPrinterService)
    }

    @Test
    fun `if the app has the smart pos printer should be available`() {
        // Given
        // When
        val isAvailable = mapArtPrinterService.isAvailable

        // Then
        assertTrue(isAvailable)
    }

    @Test
    fun `if the smart pos printer service has a paper width should return it as printableWidthPixels`() {
        // Given
        val fakePaperWidthPixels = 576
        every { smartPosPrinterService.paperWidthPixels } returns fakePaperWidthPixels

        // When
        val printableWidthPixels = mapArtPrinterService.printableWidthPixels

        // Then
        assertEquals(fakePaperWidthPixels, printableWidthPixels)
        verify(exactly = 1) { smartPosPrinterService.paperWidthPixels }
    }

    @Test
    fun `if the smart pos printer service is connected should return true on isConnected`() {
        // Given
        every { smartPosPrinterService.isConnected() } returns true

        // When
        val isConnected = mapArtPrinterService.isConnected()

        // Then
        assertTrue(isConnected)
        verify(exactly = 1) { smartPosPrinterService.isConnected() }
    }

    @Test
    fun `if the smart pos printer service is not connected should return false on isConnected`() {
        // Given
        every { smartPosPrinterService.isConnected() } returns false

        // When
        val isConnected = mapArtPrinterService.isConnected()

        // Then
        assertFalse(isConnected)
        verify(exactly = 1) { smartPosPrinterService.isConnected() }
    }

    @Test
    fun `if the smart pos printer service connects should return true on connect`() = runTest {
        // Given
        coEvery { smartPosPrinterService.connect() } returns true

        // When
        val isConnected = mapArtPrinterService.connect()

        // Then
        assertTrue(isConnected)
        coVerify(exactly = 1) { smartPosPrinterService.connect() }
    }

    @Test
    fun `if the smart pos printer service does not connect should return false on connect`() = runTest {
        // Given
        coEvery { smartPosPrinterService.connect() } returns false

        // When
        val isConnected = mapArtPrinterService.connect()

        // Then
        assertFalse(isConnected)
        coVerify(exactly = 1) { smartPosPrinterService.connect() }
    }

    @Test
    fun `if printBitmap is called should print the same bitmap with the smart pos printer service`() = runTest {
        // Given
        val fakeBitmap = mockk<Bitmap>()
        coEvery { smartPosPrinterService.printBitmap(fakeBitmap) } just runs

        // When
        mapArtPrinterService.printBitmap(fakeBitmap)

        // Then
        coVerify(exactly = 1) { smartPosPrinterService.printBitmap(fakeBitmap) }
    }

    @Test
    fun `if the smart pos printer service throws a failure should rethrow it unchanged on printBitmap`() = runTest {
        // Given
        val fakeBitmap = mockk<Bitmap>()
        val fakeFailure = SmartPosPrinterOutOfPaperFailure(originalExceptionMessage = "fake out of paper")
        coEvery { smartPosPrinterService.printBitmap(fakeBitmap) } throws fakeFailure

        // When
        val failure = assertThrows<SmartPosPrinterOutOfPaperFailure> {
            mapArtPrinterService.printBitmap(fakeBitmap)
        }

        // Then
        assertSame(fakeFailure, failure)
        coVerify(exactly = 1) { smartPosPrinterService.printBitmap(fakeBitmap) }
    }
}

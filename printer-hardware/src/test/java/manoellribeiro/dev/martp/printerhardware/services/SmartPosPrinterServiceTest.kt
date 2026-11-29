package manoellribeiro.dev.martp.printerhardware.services

import android.content.Context
import android.graphics.Bitmap
import android.os.IBinder
import android.os.RemoteException
import com.sunmi.peripheral.printer.InnerPrinterCallback
import com.sunmi.peripheral.printer.InnerPrinterException
import com.sunmi.peripheral.printer.InnerPrinterManager
import com.sunmi.peripheral.printer.InnerResultCallback
import com.sunmi.peripheral.printer.SunmiPrinterService
import io.mockk.CapturingSlot
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import manoellribeiro.dev.martp.core.logging.ErrorLogger
import manoellribeiro.dev.martp.printerhardware.R
import manoellribeiro.dev.martp.printerhardware.infra.MainDispatcherExtension
import manoellribeiro.dev.martp.printerhardware.models.failures.SmartPosPrinterNotConnectedFailure
import manoellribeiro.dev.martp.printerhardware.models.failures.SmartPosPrinterOutOfPaperFailure
import manoellribeiro.dev.martp.printerhardware.models.failures.SmartPosPrintingFailure
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainDispatcherExtension::class)
class SmartPosPrinterServiceTest {

    private lateinit var service: SmartPosPrinterService
    private lateinit var context: Context
    private lateinit var errorLogger: ErrorLogger
    private lateinit var printerManager: InnerPrinterManager
    private lateinit var fakeSunmiPrinterService: SunmiPrinterService
    private lateinit var fakeMapBitmap: Bitmap

    @BeforeEach
    fun setup() {
        context = mockk()
        errorLogger = mockk()
        printerManager = mockk()
        fakeSunmiPrinterService = mockk()
        fakeMapBitmap = mockk()

        service = SmartPosPrinterService(
            context = context,
            errorLogger = errorLogger,
            printerManager = printerManager,
            ioDispatcher = UnconfinedTestDispatcher()
        )
    }

    private fun givenServiceIsConnectedToPrinter() {
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true
        service.onPrinterConnected(fakeSunmiPrinterService)
    }

    // Records the print commands and answers the commit with the given callback call
    private fun givenPrinterReadyAndCommitAnswers(
        answer: (InnerResultCallback) -> Unit
    ): CapturingSlot<InnerResultCallback> {
        val callbackSlot = slot<InnerResultCallback>()
        every { fakeSunmiPrinterService.updatePrinterState() } returns 1
        every { fakeSunmiPrinterService.enterPrinterBuffer(true) } just runs
        every { fakeSunmiPrinterService.printBitmap(fakeMapBitmap, null) } just runs
        every { fakeSunmiPrinterService.lineWrap(3, null) } just runs
        every { fakeSunmiPrinterService.exitPrinterBufferWithCallback(true, capture(callbackSlot)) } answers {
            answer(callbackSlot.captured)
        }
        return callbackSlot
    }

    // region connect

    @Test
    fun `if connect was never called should report not connected`() {
        // Given
        // When
        val isConnected = service.isConnected()

        // Then
        assertFalse(isConnected)
    }

    @Test
    fun `if printer is already connected should return true without binding`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()

        // When
        val isConnected = service.connect()

        // Then
        assertTrue(isConnected)
        verify(exactly = 0) { printerManager.bindService(any(), any()) }
    }

    @Test
    fun `if bindService returns false should return false without waiting for the timeout`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns false

        // When
        val isConnected = service.connect()

        // Then
        assertFalse(isConnected)
        assertFalse(service.isConnected())
        assertEquals(0L, currentTime)
        verify(exactly = 1) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if bindService returned false should bind again on the next connect`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returnsMany listOf(false, true)
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true
        service.connect()

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(connection.await())
        verify(exactly = 2) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if bindService throws InnerPrinterException should log it and return false without waiting for the timeout`() = runTest {
        // Given
        val fakeException = InnerPrinterException("fake bind error")
        every { printerManager.bindService(context, any()) } throws fakeException
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val isConnected = service.connect()

        // Then
        assertFalse(isConnected)
        assertEquals(0L, currentTime)
        verify(exactly = 1) { errorLogger.logNonFatal(fakeException, "SmartPosPrinterService.connect") }
    }

    @Test
    fun `if bindService threw InnerPrinterException should bind again on the next connect`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } throws InnerPrinterException("fake first bind error") andThen true
        every { errorLogger.logNonFatal(any(), any()) } just runs
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true
        service.connect()

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(connection.await())
        verify(exactly = 2) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if connected service has a printer should return true`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(connection.await())
        assertTrue(service.isConnected())
    }

    @Test
    fun `if the bound service connects should return true and report not connected after it disconnects`() = runTest {
        // Given
        val fakeBinder = mockk<IBinder>()
        val connectionCallbackSlot = slot<InnerPrinterCallback>()
        every { fakeBinder.queryLocalInterface(any()) } returns fakeSunmiPrinterService
        every { printerManager.bindService(context, capture(connectionCallbackSlot)) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true

        // When
        val connection = async { service.connect() }
        runCurrent()
        connectionCallbackSlot.captured.onServiceConnected(null, fakeBinder)
        val isConnectedAfterConnection = service.isConnected()
        connectionCallbackSlot.captured.onServiceDisconnected(null)

        // Then
        assertTrue(connection.await())
        assertTrue(isConnectedAfterConnection)
        assertFalse(service.isConnected())
    }

    @Test
    fun `if connected service has no printer should return false without waiting for the timeout`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns false

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertFalse(connection.await())
        assertFalse(service.isConnected())
        assertEquals(0L, currentTime)
    }

    @Test
    fun `if connected service is null should return false without waiting for the timeout`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(null)

        // Then
        assertFalse(connection.await())
        assertFalse(service.isConnected())
        assertEquals(0L, currentTime)
        verify(exactly = 0) { printerManager.hasPrinter(any()) }
    }

    @Test
    fun `if checking for a printer throws InnerPrinterException should log it and return false without waiting for the timeout`() = runTest {
        // Given
        val fakeException = InnerPrinterException("fake hasPrinter error")
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } throws fakeException
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertFalse(connection.await())
        assertFalse(service.isConnected())
        assertEquals(0L, currentTime)
        verify(exactly = 1) { errorLogger.logNonFatal(fakeException, "SmartPosPrinterService.onPrinterConnected") }
    }

    @Test
    fun `if connect is called while another connection is pending should bind only once and both receive the result`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true

        // When
        val firstConnection = async { service.connect() }
        val secondConnection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(firstConnection.await())
        assertTrue(secondConnection.await())
        verify(exactly = 1) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if a pending connect is cancelled should keep the connection for the other pending connect`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true
        val cancelledConnection = async { service.connect() }
        val remainingConnection = async { service.connect() }
        runCurrent()

        // When
        cancelledConnection.cancel()
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(cancelledConnection.isCancelled)
        assertTrue(remainingConnection.await())
        verify(exactly = 1) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if the printer disconnects while connecting should return false without waiting for the timeout`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterDisconnected()

        // Then
        assertFalse(connection.await())
        assertEquals(0L, currentTime)
    }

    @Test
    fun `if the service never connects should return false after 5 seconds`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true

        // When
        val isConnected = service.connect()

        // Then
        assertFalse(isConnected)
        assertFalse(service.isConnected())
        assertEquals(5_000L, currentTime)
    }

    @Test
    fun `if the service connects right before the timeout should return true`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true

        // When
        val connection = async { service.connect() }
        advanceTimeBy(4_999L)
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(connection.await())
    }

    @Test
    fun `if the service connects after the timeout should report connected and not bind again`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns true
        val isConnectedBeforeTimeout = service.connect()

        // When
        service.onPrinterConnected(fakeSunmiPrinterService)
        val isConnectedAfterTimeout = service.connect()

        // Then
        assertFalse(isConnectedBeforeTimeout)
        assertTrue(isConnectedAfterTimeout)
        verify(exactly = 1) { printerManager.bindService(context, any()) }
    }

    @Test
    fun `if the service reconnects without a printer should report not connected`() {
        // Given
        givenServiceIsConnectedToPrinter()
        every { printerManager.hasPrinter(fakeSunmiPrinterService) } returns false

        // When
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertFalse(service.isConnected())
    }

    @Test
    fun `if printer disconnected should bind again on the next connect`() = runTest {
        // Given
        every { printerManager.bindService(context, any()) } returns true
        givenServiceIsConnectedToPrinter()
        service.onPrinterDisconnected()

        // When
        val connection = async { service.connect() }
        runCurrent()
        service.onPrinterConnected(fakeSunmiPrinterService)

        // Then
        assertTrue(connection.await())
        verify(exactly = 1) { printerManager.bindService(context, any()) }
    }

    // endregion

    // region printBitmap

    @Test
    fun `if printer is not connected should throw SmartPosPrinterNotConnectedFailure, not call the printer and not log`() = runTest {
        // Given
        // When
        val failure = assertThrows<SmartPosPrinterNotConnectedFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals(R.string.smart_pos_printer_not_connected_failure, failure.messageToBeDisplayedToUserId)
        verify(exactly = 0) { fakeSunmiPrinterService.updatePrinterState() }
        verify(exactly = 0) { fakeSunmiPrinterService.printBitmap(any(), any()) }
        verify(exactly = 0) { errorLogger.logNonFatal(any(), any()) }
    }

    @Test
    fun `if printer disconnected before printing should throw SmartPosPrinterNotConnectedFailure and not call the printer`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        service.onPrinterDisconnected()

        // When
        assertThrows<SmartPosPrinterNotConnectedFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        verify(exactly = 0) { fakeSunmiPrinterService.updatePrinterState() }
        verify(exactly = 0) { fakeSunmiPrinterService.printBitmap(any(), any()) }
    }

    @Test
    fun `if printer is ready and print result is success should enter buffer, print bitmap, wrap lines and commit in order`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { callback -> callback.onPrintResult(0, null) }

        // When
        service.printBitmap(fakeMapBitmap)

        // Then
        verifyOrder {
            fakeSunmiPrinterService.updatePrinterState()
            fakeSunmiPrinterService.enterPrinterBuffer(true)
            fakeSunmiPrinterService.printBitmap(fakeMapBitmap, null)
            fakeSunmiPrinterService.lineWrap(3, null)
            fakeSunmiPrinterService.exitPrinterBufferWithCallback(true, any())
        }
        verify(exactly = 1) { fakeSunmiPrinterService.printBitmap(fakeMapBitmap, null) }
        verify(exactly = 1) { fakeSunmiPrinterService.exitPrinterBufferWithCallback(true, any()) }
        verify(exactly = 0) { errorLogger.logNonFatal(any(), any()) }
    }

    @Test
    fun `if the print commands are accepted should keep waiting until the print result arrives`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        val callbackSlot = givenPrinterReadyAndCommitAnswers { callback ->
            callback.onRunResult(true)
            callback.onReturnString("fake return")
        }

        // When
        val printing = async { service.printBitmap(fakeMapBitmap) }
        advanceTimeBy(29_999L)
        val isPrintingBeforeResult = printing.isActive
        callbackSlot.captured.onPrintResult(0, null)
        printing.await()

        // Then
        assertTrue(isPrintingBeforeResult)
        verify(exactly = 1) { fakeSunmiPrinterService.printBitmap(fakeMapBitmap, null) }
        verify(exactly = 0) { errorLogger.logNonFatal(any(), any()) }
    }

    @Test
    fun `if printer is out of paper should throw SmartPosPrinterOutOfPaperFailure, not print and not log`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        every { fakeSunmiPrinterService.updatePrinterState() } returns 4

        // When
        val failure = assertThrows<SmartPosPrinterOutOfPaperFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals(R.string.smart_pos_printer_out_of_paper_failure, failure.messageToBeDisplayedToUserId)
        verify(exactly = 0) { fakeSunmiPrinterService.enterPrinterBuffer(any()) }
        verify(exactly = 0) { fakeSunmiPrinterService.printBitmap(any(), any()) }
        verify(exactly = 0) { errorLogger.logNonFatal(any(), any()) }
    }

    @Test
    fun `if printer state is not normal should log and throw SmartPosPrintingFailure with the state and not print`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        every { fakeSunmiPrinterService.updatePrinterState() } returns 6
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals("Printer state 6", failure.message)
        assertEquals(R.string.smart_pos_printing_failure, failure.messageToBeDisplayedToUserId)
        verify(exactly = 0) { fakeSunmiPrinterService.enterPrinterBuffer(any()) }
        verify(exactly = 0) { fakeSunmiPrinterService.printBitmap(any(), any()) }
        verify(exactly = 1) { errorLogger.logNonFatal(failure, "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if print result is not success should log and throw SmartPosPrintingFailure with its code and message`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { callback -> callback.onPrintResult(1, "fake print error") }
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals("onPrintResult code 1: fake print error", failure.message)
        verify(exactly = 1) { errorLogger.logNonFatal(failure, "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if printer raises an exception should log and throw SmartPosPrintingFailure with its code and message`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { callback -> callback.onRaiseException(-1, "fake raised error") }
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals("onRaiseException code -1: fake raised error", failure.message)
        verify(exactly = 1) { errorLogger.logNonFatal(failure, "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if printer call throws RemoteException should log it and throw SmartPosPrintingFailure`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        every { fakeSunmiPrinterService.updatePrinterState() } throws RemoteException()
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals(R.string.smart_pos_printing_failure, failure.messageToBeDisplayedToUserId)
        // Coroutines may recover the stack trace by copying the exception when it leaves withContext, so match by type
        verify(exactly = 1) { errorLogger.logNonFatal(ofType<RemoteException>(), "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if an unexpected exception is thrown after entering the buffer should log it and throw SmartPosPrintingFailure with its message`() = runTest {
        // Given
        val fakeErrorMessage = "fake print command error"
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { }
        every { fakeSunmiPrinterService.printBitmap(fakeMapBitmap, null) } throws IllegalStateException(fakeErrorMessage)
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals(fakeErrorMessage, failure.message)
        verify(exactly = 0) { fakeSunmiPrinterService.exitPrinterBufferWithCallback(any(), any()) }
        verify(exactly = 1) { errorLogger.logNonFatal(ofType<IllegalStateException>(), "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if printer never answers should log and throw SmartPosPrintingFailure after 30 seconds`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { }
        every { errorLogger.logNonFatal(any(), any()) } just runs

        // When
        val failure = assertThrows<SmartPosPrintingFailure> {
            service.printBitmap(fakeMapBitmap)
        }

        // Then
        assertEquals("The printer did not answer in 30000 ms", failure.message)
        assertEquals(30_000L, currentTime)
        verify(exactly = 1) { errorLogger.logNonFatal(failure, "SmartPosPrinterService.printBitmap") }
    }

    @Test
    fun `if the coroutine is cancelled while waiting for the print result should be cancelled and not log`() = runTest {
        // Given
        givenServiceIsConnectedToPrinter()
        givenPrinterReadyAndCommitAnswers { }
        val job = launch { service.printBitmap(fakeMapBitmap) }
        runCurrent()

        // When
        job.cancel()
        job.join()

        // Then
        assertTrue(job.isCancelled)
        verify(exactly = 1) { fakeSunmiPrinterService.exitPrinterBufferWithCallback(true, any()) }
        verify(exactly = 0) { errorLogger.logNonFatal(any(), any()) }
    }

    // endregion
}

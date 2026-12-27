package com.zegoggles.smssync.activity

import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.coroutineScope
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.service.state.FlowSyncStateRepository
import com.zegoggles.smssync.service.state.SyncEvent
import kotlinx.coroutines.Job
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * U-073 (REQ-MODERNIZATION-016 AC-10; design DES-MODERNIZATION-014, S4, increment L0): what
 * [MainActivityFlowHelper.startCollection] collects reaches the main screen while the screen is started, not
 * while it is stopped, and the collection ends with the screen.
 *
 * The activity is a mock whose lifecycle is a [LifecycleRegistry] that the test moves; the view model and the
 * repository are the real ones. Events are used, not states: a state flow repeats its last value for each new
 * collector, the events flow does not, so an event that was emitted while nothing collected stays away.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityFlowCollectionStopTest {

    private val repository = FlowSyncStateRepository()
    private lateinit var activity: MainActivity
    private lateinit var lifecycle: LifecycleRegistry

    @Before
    fun setUp() {
        activity = Mockito.mock(MainActivity::class.java)
        lifecycle = LifecycleRegistry(activity)
        `when`(activity.lifecycle).thenReturn(lifecycle)
        val viewModel = MainViewModel(RuntimeEnvironment.getApplication(), repository,
            Mockito.mock(BackupScheduler::class.java), Mockito.mock(SecretStore::class.java))

        moveTo(Lifecycle.State.CREATED)
        MainActivityFlowHelper.startCollection(activity, viewModel)
        idle()
    }

    @Test
    fun events_reachTheScreenOnlyWhileItIsStarted() {
        moveTo(Lifecycle.State.STARTED)
        emit(SyncEvent.ThemeChanged)
        assertWithMessage("(1) events that reached the started screen").that(received())
            .containsExactly(SyncEvent.ThemeChanged)

        moveTo(Lifecycle.State.CREATED)
        emit(SyncEvent.AccountAdded)
        assertWithMessage("(2) events that reached the screen until after it was stopped").that(received())
            .containsExactly(SyncEvent.ThemeChanged)

        moveTo(Lifecycle.State.STARTED)
        emit(SyncEvent.AccountRemoved)
        assertWithMessage("(3) events that reached the screen until after it was started again").that(received())
            .containsExactly(SyncEvent.ThemeChanged, SyncEvent.AccountRemoved).inOrder()
    }

    @Test
    fun theEndOfTheScreen_endsTheCollection() {
        moveTo(Lifecycle.State.STARTED)
        val scope = lifecycle.coroutineScope.coroutineContext[Job]!!
        assertWithMessage("coroutines of the screen that wait for its states or collect").that(scope.children.count { it.isActive })
            .isEqualTo(2)

        moveTo(Lifecycle.State.DESTROYED)
        emit(SyncEvent.AccountAdded)

        assertWithMessage("(4) the scope of the screen is cancelled").that(scope.isCancelled).isTrue()
        assertWithMessage("(4) coroutines of the screen left").that(scope.children.count()).isEqualTo(0)
        assertWithMessage("(4) events that reached the ended screen").that(received()).isEmpty()
    }

    private fun moveTo(state: Lifecycle.State) {
        lifecycle.currentState = state
        idle()
    }

    private fun emit(event: SyncEvent) {
        assertWithMessage("precondition: the event was taken").that(repository.tryEmitEvent(event)).isTrue()
        idle()
    }

    /** The arguments of all calls of [MainActivity.onSyncEvent] so far, in their order. */
    private fun received(): List<Any?> = Mockito.mockingDetails(activity).invocations
        .filter { it.method.name == "onSyncEvent" }.map { it.arguments.single() }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
}

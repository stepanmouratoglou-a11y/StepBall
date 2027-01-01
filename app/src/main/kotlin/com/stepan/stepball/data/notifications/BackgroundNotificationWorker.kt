package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate

/**
 * Periodic background worker that checks Firestore for pending notifications even when
 * QuizBall is closed or has not been opened yet (e.g. after device reboot):
 * - Incoming friend requests
 * - Pending online game invites
 * - Recent friend StepHub / Step d'Or trophy wins
 * - Step d'Or applause / congratulations
 * - Admin global broadcast announcements
 */
class BackgroundNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            return Result.success()
        }

        val notifier = FriendRequestNotifier(applicationContext)
        if (!notifier.hasNotificationPermission()) {
            return Result.success()
        }

        val friendsRepository = FriendsRepository()
        val onlineRepository = TikiTakaOnlineRepository()
        val stepDorGalaRepository = StepDorGalaRepository(applicationContext)
        val adminControlRepository = AdminControlRepository(applicationContext)

        return try {
            coroutineScope {
                val requestsJob = async {
                    runCatching {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                            friendsRepository.observeIncomingRequests(uid).first()
                        }
                    }.getOrNull().orEmpty()
                }

                val invitesJob = async {
                    runCatching {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                            onlineRepository.observeIncomingGameInvites(uid).first()
                        }
                    }.getOrNull().orEmpty()
                }

                val friendsJob = async {
                    runCatching {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                            friendsRepository.observeFriends(uid).first()
                        }
                    }.getOrNull().orEmpty()
                }

                val galaJob = async {
                    runCatching {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                            stepDorGalaRepository.observeGalaSnapshot(uid, LocalDate.now())
                                .first { it.isLoaded }
                        }
                    }.getOrNull()
                }

                val broadcastsJob = async {
                    runCatching {
                        withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                            adminControlRepository.fetchBroadcastsOnce()
                        }
                    }.getOrNull().orEmpty()
                }

                val requests = requestsJob.await()
                val invites = invitesJob.await()
                val friends = friendsJob.await()
                val gala = galaJob.await()
                val broadcasts = broadcastsJob.await()

                notifier.notifyForNewRequests(uid, requests)
                notifier.notifyForNewGameInvites(uid, invites, activeRoomCode = null)
                notifier.notifyForFriendTrophies(uid, friends)
                if (gala != null) {
                    val allCongrats = gala.congratulationsByYear.values.flatten()
                    notifier.notifyForStepDorCongratulations(uid, allCongrats)
                }
                notifier.notifyForAdminBroadcasts(uid, broadcasts)
            }
            Result.success()
        } catch (t: Throwable) {
            Log.w(TAG, "Background notification sync failed", t)
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val TAG = "BgNotificationWorker"
        private const val FETCH_TIMEOUT_MS = 12_000L
    }
}

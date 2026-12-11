package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState.asStateFlow()

    private var started = false
    private var requestInProgress = false

    fun start() {
        if (started || requestInProgress) return
        started = true
        loadInitial()
    }

    fun refresh() {
        val current = mutableState.value
        if (requestInProgress || current !is PassScreenState.Content || current.isRefreshing) return
        requestInProgress = true
        mutableState.value = current.copy(isRefreshing = true)
        scope.launch {
            val result = loadResult()
            val latest = mutableState.value
            if (latest is PassScreenState.Content) {
                mutableState.value = result.fold(
                    onSuccess = { PassScreenState.Content(it, isRefreshing = false, isOffline = false) },
                    onFailure = { latest.copy(isRefreshing = false, isOffline = true) },
                )
            }
            requestInProgress = false
        }
    }

    fun retry() {
        if (requestInProgress || mutableState.value !is PassScreenState.InitialError) return
        mutableState.value = PassScreenState.InitialLoading
        loadInitial()
    }

    private fun loadInitial() {
        if (requestInProgress) return
        requestInProgress = true
        scope.launch {
            val result = loadResult()
            mutableState.value = result.fold(
                onSuccess = { PassScreenState.Content(it, isRefreshing = false, isOffline = false) },
                onFailure = {
                    PassScreenState.InitialError(
                        it.message?.takeIf(String::isNotBlank) ?: "Не удалось загрузить пропуск"
                    )
                },
            )
            requestInProgress = false
        }
    }

    private suspend fun loadResult() = try {
        repository.load()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        Result.failure(error)
    }
}

package com.mushinlab.launcher

import com.mushinlab.launcher.core.model.AppKey
import com.mushinlab.launcher.core.model.LearnedGesture
import com.mushinlab.launcher.core.search.GestureLearning
import com.mushinlab.launcher.core.search.GestureSample
import kotlinx.coroutines.launch

class MemoryEditor(private val container: AppContainer) {
    fun forget(match: (LearnedGesture) -> Boolean) {
        container.scope.launch { container.gestureLearning.update { samples -> samples.filterNot(match) } }
    }

    fun add(key: AppKey, sample: GestureSample) {
        container.scope.launch { container.gestureLearning.update { GestureLearning.learn(it, listOf(sample), key) } }
    }

    fun clearUsage() {
        container.scope.launch { container.history.clearUsage() }
    }
}

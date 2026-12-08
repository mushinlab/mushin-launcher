package com.mushinlab.launcher

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mushinlab.launcher.core.data.widgets.WidgetRepository
import com.mushinlab.launcher.core.model.HostedWidget
import com.mushinlab.launcher.core.model.WidgetCell
import com.mushinlab.launcher.core.model.WidgetLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class WidgetPanelEditor(
    private val repository: WidgetRepository,
    private val scope: CoroutineScope,
    private val currentSpace: () -> Long?,
    private val host: MushinWidgetHost,
) {
    fun place(id: Int, cell: WidgetCell) {
        val space = currentSpace() ?: return
        scope.launch { change(space) { it.place(id, cell) ?: it } }
    }

    fun append(spaceId: Long, widget: HostedWidget, cell: WidgetCell?) {
        val span = widget.cell
        scope.launch { change(spaceId) { it.add(widget, cell, span.columnSpan, span.rowSpan) ?: it } }
    }

    var linkTarget by mutableStateOf<WidgetCell?>(null)
        private set

    fun startLink(cell: WidgetCell?) {
        linkTarget = cell
    }

    fun closeLink() {
        linkTarget = null
    }

    fun addLink(name: String, url: String) {
        val cell = linkTarget
        linkTarget = null
        val space = currentSpace() ?: return
        scope.launch {
            repository.update { state ->
                val layout = state.layouts[space] ?: WidgetLayout()
                val link = HostedWidget.link(state.layouts.values, name.trim(), url)
                val added = layout.add(link, cell, link.cell.columnSpan, link.cell.rowSpan) ?: layout
                state.copy(layouts = state.layouts + (space to added))
            }
        }
    }

    fun remove(id: Int) {
        val space = currentSpace() ?: return
        scope.launch {
            change(space) { layout -> layout.copy(widgets = layout.widgets.filterNot { it.id == id }) }
            if (id > HostedWidget.CLOCK_ID) host.deleteAppWidgetId(id)
        }
    }

    suspend fun removeClocks() {
        repository.update { state ->
            state.copy(
                layouts = state.layouts.mapValues { (_, layout) ->
                    layout.copy(widgets = layout.widgets.filterNot { it.isClock })
                },
            )
        }
    }

    private suspend fun change(spaceId: Long, transform: (WidgetLayout) -> WidgetLayout) {
        repository.update {
            it.copy(layouts = it.layouts + (spaceId to transform(it.layouts[spaceId] ?: WidgetLayout())))
        }
    }
}

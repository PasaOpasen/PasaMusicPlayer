package com.pasa.musicplayer.ui

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first

internal object SongListScroll {
    fun fullyVisible(
        itemOffset: Int,
        itemSize: Int,
        viewportStart: Int,
        viewportEnd: Int,
    ): Boolean = itemOffset >= viewportStart && itemOffset + itemSize <= viewportEnd

    fun deltaToReveal(
        itemOffset: Int,
        itemSize: Int,
        viewportStart: Int,
        viewportEnd: Int,
    ): Int {
        if (fullyVisible(itemOffset, itemSize, viewportStart, viewportEnd)) return 0
        if (itemOffset < viewportStart) return itemOffset - viewportStart
        return itemOffset + itemSize - viewportEnd
    }

    fun centerShift(viewportSize: Int, itemSize: Int): Int =
        ((viewportSize - itemSize) / 2).coerceAtLeast(0)
}

internal suspend fun LazyListState.revealItemFully(index: Int) {
    if (index < 0) return
    awaitLaidOut()
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index }
    if (item != null) {
        val delta = SongListScroll.deltaToReveal(
            itemOffset = item.offset,
            itemSize = item.size,
            viewportStart = info.viewportStartOffset,
            viewportEnd = info.viewportEndOffset,
        )
        if (delta != 0) animateScrollBy(delta.toFloat())
        return
    }
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) {
        scrollToItem(index)
        return
    }
    if (index < visible.first().index) {
        animateScrollToItem(index)
        return
    }
    animateScrollToItem(index)
    val placed = awaitVisibleItem(index) ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val downShift = (viewport - placed.size).coerceAtLeast(0)
    if (downShift > 0) animateScrollBy(-downShift.toFloat())
}

internal suspend fun LazyListState.animateScrollToItemCentered(index: Int) {
    if (index < 0) return
    awaitLaidOut()
    animateScrollToItem(index)
    val item = awaitVisibleItem(index) ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val shift = SongListScroll.centerShift(viewport, item.size)
    if (shift > 0) animateScrollBy(-shift.toFloat())
}

private suspend fun LazyListState.awaitLaidOut() {
    snapshotFlow { layoutInfo.totalItemsCount to layoutInfo.visibleItemsInfo.size }
        .first { (total, visible) -> total == 0 || visible > 0 }
}

private suspend fun LazyListState.awaitVisibleItem(index: Int) =
    snapshotFlow { layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } }
        .first { it != null }

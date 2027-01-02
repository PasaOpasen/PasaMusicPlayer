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
        jumpTowardItem(index)
        return
    }
    jumpTowardItem(index)
    val placed = awaitVisibleItem(index) ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val downShift = (viewport - placed.size).coerceAtLeast(0)
    if (downShift > 0) animateScrollBy(-downShift.toFloat())
}

internal suspend fun LazyListState.jumpToItem(index: Int) {
    if (index < 0) return
    awaitLaidOut()
    scrollToItem(index)
}

internal suspend fun LazyListState.jumpToEnd() {
    awaitLaidOut()
    val last = layoutInfo.totalItemsCount - 1
    if (last < 0) return
    scrollToItem(last)
    awaitLaidOut()
    val item = layoutInfo.visibleItemsInfo.lastOrNull { it.index == last } ?: return
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    val overflow = item.size - viewport
    if (overflow > 0) scrollToItem(last, overflow)
}

internal suspend fun LazyListState.jumpTowardItem(index: Int) {
    if (index < 0) return
    val visible = layoutInfo.visibleItemsInfo
    val nearby = visible.isNotEmpty() &&
        kotlin.math.abs(index - visible.first().index) <= (visible.size * 2).coerceAtLeast(8)
    if (nearby) animateScrollToItem(index) else scrollToItem(index)
}

private suspend fun LazyListState.awaitLaidOut() {
    snapshotFlow { layoutInfo.totalItemsCount to layoutInfo.visibleItemsInfo.size }
        .first { (total, visible) -> total == 0 || visible > 0 }
}

private suspend fun LazyListState.awaitVisibleItem(index: Int) =
    snapshotFlow { layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } }
        .first { it != null }

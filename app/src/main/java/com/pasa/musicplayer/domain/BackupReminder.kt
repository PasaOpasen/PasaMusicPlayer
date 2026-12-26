package com.pasa.musicplayer.domain

data class BackupReminderCounters(
    val enabled: Boolean = true,
    val tagsCreatedEnabled: Boolean = true,
    val tagsAssignedEnabled: Boolean = true,
    val tagsRemovedEnabled: Boolean = true,
    val queuesCreatedEnabled: Boolean = true,
    val queuesDeletedEnabled: Boolean = true,
    val pending: Boolean = false,
    val tagsCreated: Int = 0,
    val tagsAssigned: Int = 0,
    val tagsRemoved: Int = 0,
    val queuesCreated: Int = 0,
    val queuesDeleted: Int = 0,
    val checkpointTagsCreated: Int = 0,
    val checkpointTagsAssigned: Int = 0,
    val checkpointTagsRemoved: Int = 0,
    val checkpointQueuesCreated: Int = 0,
    val checkpointQueuesDeleted: Int = 0,
)

object BackupReminder {
    const val TAGS_CREATED_STEP = 5
    const val TAGS_ASSIGNED_STEP = 25
    const val TAGS_REMOVED_STEP = 25
    const val QUEUES_CREATED_STEP = 5
    const val QUEUES_DELETED_STEP = 5

    fun afterActions(state: BackupReminderCounters): BackupReminderCounters {
        if (!state.enabled || state.pending) return state
        return if (crossed(state)) state.copy(pending = true) else state
    }

    fun acknowledge(state: BackupReminderCounters): BackupReminderCounters = state.copy(
        pending = false,
        checkpointTagsCreated = state.tagsCreated,
        checkpointTagsAssigned = state.tagsAssigned,
        checkpointTagsRemoved = state.tagsRemoved,
        checkpointQueuesCreated = state.queuesCreated,
        checkpointQueuesDeleted = state.queuesDeleted,
    )

    fun shouldShow(
        pending: Boolean,
        enabled: Boolean,
        updateLaunch: Boolean,
        blockedByOtherMessage: Boolean,
    ): Boolean = pending && enabled && !updateLaunch && !blockedByOtherMessage

    private fun crossed(state: BackupReminderCounters): Boolean =
        reached(state.tagsCreatedEnabled, state.tagsCreated, state.checkpointTagsCreated, TAGS_CREATED_STEP) ||
            reached(state.tagsAssignedEnabled, state.tagsAssigned, state.checkpointTagsAssigned, TAGS_ASSIGNED_STEP) ||
            reached(state.tagsRemovedEnabled, state.tagsRemoved, state.checkpointTagsRemoved, TAGS_REMOVED_STEP) ||
            reached(state.queuesCreatedEnabled, state.queuesCreated, state.checkpointQueuesCreated, QUEUES_CREATED_STEP) ||
            reached(state.queuesDeletedEnabled, state.queuesDeleted, state.checkpointQueuesDeleted, QUEUES_DELETED_STEP)

    private fun reached(enabled: Boolean, current: Int, checkpoint: Int, step: Int): Boolean =
        enabled && current - checkpoint >= step
}

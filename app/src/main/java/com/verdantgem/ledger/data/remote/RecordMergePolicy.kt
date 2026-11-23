package com.verdantgem.ledger.data.remote

/** A deletion wins a timestamp tie; a newer edit may intentionally restore a record. */
internal fun shouldApplyRemoteRecord(
    localUpdatedAt: Long?,
    localDeleted: Boolean?,
    remoteUpdatedAt: Long,
    remoteDeleted: Boolean,
): Boolean = localUpdatedAt == null || remoteUpdatedAt > localUpdatedAt ||
    (remoteUpdatedAt == localUpdatedAt && remoteDeleted && localDeleted == false)

package com.verdantgem.ledger.data.remote

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordMergePolicyTest {
    @Test fun olderLiveRecordCannotUndoDeletion() {
        assertFalse(shouldApplyRemoteRecord(200, true, 100, false))
        assertFalse(shouldApplyRemoteRecord(200, true, 200, false))
    }

    @Test fun deletionWinsTieRegardlessOfArrivalOrder() {
        assertTrue(shouldApplyRemoteRecord(200, false, 200, true))
        assertFalse(shouldApplyRemoteRecord(200, true, 200, false))
    }

    @Test fun newerUpdatesAndNewRecordsApply() {
        assertTrue(shouldApplyRemoteRecord(200, true, 201, false))
        assertTrue(shouldApplyRemoteRecord(200, false, 201, true))
        assertTrue(shouldApplyRemoteRecord(null, null, 100, false))
        assertFalse(shouldApplyRemoteRecord(200, false, 100, true))
    }
}

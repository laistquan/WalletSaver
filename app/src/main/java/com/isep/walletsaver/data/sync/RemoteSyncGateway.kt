package com.isep.walletsaver.data.sync

import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity

fun interface RemoteSyncGateway {
    suspend fun send(action: PendingSyncActionEntity): Boolean
}

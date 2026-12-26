package com.lume.tracker.tracking

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lume.tracker.data.LumeDatabase
import com.lume.tracker.data.MerchantRuleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReviewActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val txId = intent.getLongExtra(EXTRA_TX_ID, -1L)
        val newSector = intent.getStringExtra(EXTRA_SECTOR) ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        if (txId <= 0L) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = LumeDatabase.get(context)
                val tx = db.dao().getTransactionById(txId)
                if (tx != null) {
                    db.dao().updateTransaction(tx.copy(sector = newSector))
                    PaymentParser.ruleToken(tx.merchant)?.let { token ->
                        db.dao().upsertRule(MerchantRuleEntity(token, newSector))
                    }
                }
                if (notifId > 0) {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.cancel(notifId)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_TX_ID = "tx_id"
        const val EXTRA_SECTOR = "sector"
        const val EXTRA_NOTIF_ID = "notif_id"
    }
}

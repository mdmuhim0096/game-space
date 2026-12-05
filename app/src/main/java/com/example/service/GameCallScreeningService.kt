package com.example.service

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.annotation.RequiresApi
import com.example.GameShieldApplication
import com.example.data.CallBlockMode

@RequiresApi(Build.VERSION_CODES.N)
class GameCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val controller = runCatching { GameShieldApplication.getController(this) }.getOrNull()
        val session = controller?.sessionState?.value
        val cfg = controller?.config?.value

        if (session?.isGameModeActive == true && cfg?.blockIncomingCalls == true) {
            val builder = CallResponse.Builder()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                when (cfg.callBlockMode) {
                    CallBlockMode.AUTO_REJECT -> {
                        builder.setDisallowCall(true)
                        builder.setRejectCall(true)
                        builder.setSkipNotification(true)
                        builder.setSkipCallLog(false)
                    }
                    CallBlockMode.SILENCE_AND_HIDE -> {
                        builder.setSilenceCall(true)
                        builder.setSkipNotification(true)
                    }
                }
            } else {
                builder.setDisallowCall(true)
                builder.setRejectCall(true)
                builder.setSkipNotification(true)
            }
            controller.incrementBlockedCall()
            respondToCall(callDetails, builder.build())
        } else {
            respondToCall(callDetails, CallResponse.Builder().build())
        }
    }
}

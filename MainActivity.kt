package com.mike.camscannerpro

import android.os.Bundle
import com.getcapacitor.BridgeActivity

class MainActivity : BridgeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(HybridBridgePlugin::class.java)
        super.onCreate(savedInstanceState)
    }
}

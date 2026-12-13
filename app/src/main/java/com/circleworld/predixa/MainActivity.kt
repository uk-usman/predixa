package com.circleworld.predixa
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.circleworld.predixa.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge()
        setContent { PredixaTheme {
            val vm: AppVm = viewModel()
            // After returning from Paystack (browser), verify the payment server-side.
            val owner = LocalLifecycleOwner.current
            DisposableEffect(owner) { val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) vm.verifyPending { } }; owner.lifecycle.addObserver(o); onDispose { owner.lifecycle.removeObserver(o) } }
            PredixaNav(vm)
        } }
    }
}

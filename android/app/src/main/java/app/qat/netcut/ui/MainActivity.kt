package app.qat.netcut.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect

class MainActivity : AppCompatActivity() {
    private val vm: MainVM by viewModels()

    private val vpnLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        vm.onVpnResult(it.resultCode == RESULT_OK)
    }
    private val notifLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent {
            QatTheme(vm.theme) {
                LaunchedEffect(vm.vpnIntent) { vm.vpnIntent?.let { vpnLauncher.launch(it) } }
                if (vm.onboarded) QatRoot(vm) else OnboardingScreen(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.onResume()
    }
}

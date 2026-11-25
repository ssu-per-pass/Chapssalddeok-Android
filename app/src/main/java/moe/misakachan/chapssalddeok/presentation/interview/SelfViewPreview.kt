package moe.misakachan.chapssalddeok.presentation.interview

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import moe.misakachan.chapssalddeok.ui.component.AppCameraPreview

/**
 * 내 화면 미리보기. 카메라 권한이 있으면 전면 카메라를 CameraX로 보여 주고(화면에만 쓰며 영상은 어디로도 보내지 않는다),
 * 없거나 미리보기 도구 안이면 [AppCameraPreview]의 기본 자리표시를 쓴다.
 */
@Composable
fun SelfViewPreview(
    modifier: Modifier = Modifier,
    label: String? = null,
    status: String? = null,
    guide: Boolean = false,
    message: String? = null,
) {
    val context = LocalContext.current
    val live = !LocalInspectionMode.current &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    AppCameraPreview(
        modifier, label, status, guide, message,
        content = if (live) ({ CameraXPreview(Modifier.fillMaxSize()) }) else null,
    )
}

@Composable
private fun CameraXPreview(modifier: Modifier = Modifier) {
    val owner = LocalLifecycleOwner.current
    val bound = remember { arrayOfNulls<Pair<ProcessCameraProvider, Preview>>(1) }
    DisposableEffect(Unit) {
        onDispose { bound[0]?.let { (provider, preview) -> runCatching { provider.unbind(preview) } } }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).also { view ->
                view.scaleType = PreviewView.ScaleType.FILL_CENTER
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    runCatching {
                        val provider = future.get()
                        val preview = Preview.Builder().build().also { it.surfaceProvider = view.surfaceProvider }
                        val selector = if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        provider.unbindAll()
                        provider.bindToLifecycle(owner, selector, preview)
                        bound[0] = provider to preview
                    }
                }, ContextCompat.getMainExecutor(ctx))
            }
        },
    )
}

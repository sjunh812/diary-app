package org.sjhstudio.diary.core.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
actual fun rememberShareImage(): suspend (ImageBitmap) -> Boolean {
    val context = LocalContext.current
    return remember(context) {
        { image ->
            val uri =
                withContext(Dispatchers.IO) {
                    try {
                        // 받는 앱이 다 읽었는지 알 수 없어 화면을 떠나도 두고 다음 공유 때 지움
                        val directory = shareDirectory(context).apply {
                            deleteRecursively()
                            mkdirs()
                        }
                        val file = File(directory, FILE_NAME)
                        file.outputStream().use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, FULL_QUALITY, it) }
                        FileProvider.getUriForFile(context, "${context.packageName}.support", file)
                    } catch (e: IOException) {
                        // 공간 부족 등. 화면이 실패를 알림
                        SafetyNet.report(e)
                        null
                    }
                }
            if (uri != null) {
                val send =
                    Intent(Intent.ACTION_SEND).apply {
                        type = PNG
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newRawUri(null, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                context.startActivity(Intent.createChooser(send, null))
            }
            uri != null
        }
    }
}

// 캐시의 share 폴더만 공유 창에 넘김(res/xml/support_paths.xml)
private fun shareDirectory(context: Context) = File(context.cacheDir, "share")

private const val FILE_NAME = "streak.png"
private const val PNG = "image/png"
private const val FULL_QUALITY = 100

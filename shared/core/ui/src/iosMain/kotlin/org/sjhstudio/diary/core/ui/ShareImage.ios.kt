package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage
import platform.UIKit.popoverPresentationController

// 파일을 만들지 않고 그림을 바로 넘겨 지울 것이 남지 않음
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun rememberShareImage(): suspend (ImageBitmap) -> Boolean {
    val controller = LocalUIViewController.current
    return remember(controller) {
        { image ->
            val bytes =
                withContext(Dispatchers.Default) {
                    Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes
                }
            val picture =
                bytes?.takeIf { it.isNotEmpty() }?.usePinned { pinned ->
                    UIImage.imageWithData(NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong()))
                }
            if (picture != null) {
                val sheet = UIActivityViewController(activityItems = listOf(picture), applicationActivities = null)
                // iPad는 띄울 자리가 있어야 함
                sheet.popoverPresentationController?.sourceView = controller.view
                sheet.popoverPresentationController?.sourceRect =
                    controller.view.bounds.useContents { CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0) }
                controller.presentViewController(sheet, animated = true, completion = null)
            }
            picture != null
        }
    }
}

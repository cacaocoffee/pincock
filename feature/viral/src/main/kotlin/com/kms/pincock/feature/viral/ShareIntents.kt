package com.kms.pincock.feature.viral

import android.content.Context
import android.content.Intent

/**
 * Fires a plain-text Android share sheet (ACTION_SEND). Used for the Kakao/IG
 * share screens — real provider SDKs are out of scope for the mock build.
 */
internal fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(send, "공유"))
}

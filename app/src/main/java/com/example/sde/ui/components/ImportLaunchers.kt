package com.example.sde.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.activity.result.PickVisualMediaRequest

/** أزرار الاستيراد الثلاثة. كلها تعمل عبر أدوات النظام، ولا تحتاج صلاحية تخزين عامة. */
class ImportLaunchers(
    val pickOne: () -> Unit,
    val pickMany: () -> Unit,
    val pickGallery: () -> Unit,
)

private val supportedMimes = arrayOf("application/pdf", "image/*")

@Composable
fun rememberImportLaunchers(onUris: (List<Uri>) -> Unit): ImportLaunchers {
    val currentOnUris by rememberUpdatedState(onUris)

    val one = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) currentOnUris(listOf(uri))
    }
    val many = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) currentOnUris(uris)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        if (uris.isNotEmpty()) currentOnUris(uris)
    }

    return remember {
        ImportLaunchers(
            pickOne = { one.launch(supportedMimes) },
            pickMany = { many.launch(supportedMimes) },
            pickGallery = {
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        )
    }
}

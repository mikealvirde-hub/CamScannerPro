package com.mike.camscannerpro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.util.Base64
import androidx.activity.result.ActivityResult
import androidx.core.content.FileProvider
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.ActivityCallback
import com.getcapacitor.annotation.CapacitorPlugin
import java.io.File

@CapacitorPlugin(name = "HybridBridgePlugin")
class HybridBridgePlugin : Plugin() {

    private var currentPhotoFile: File? = null
    private var pendingOAuthCall: PluginCall? = null

    @PluginMethod
    fun launchExternalCamera(call: PluginCall) {
        val targetPackage = call.getString("packageName") ?: "com.mike.camarapro"
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.setPackage(targetPackage)

        try {
            val photoFile = File(context.cacheDir, "scan_13mp_${System.currentTimeMillis()}.jpg")
            currentPhotoFile = photoFile
            val photoUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivityForResult(call, intent, "onCameraResult")
        } catch (e: Exception) {
            try {
                val genericIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                val photoFile = File(context.cacheDir, "scan_fallback_${System.currentTimeMillis()}.jpg")
                currentPhotoFile = photoFile
                val photoUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                genericIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                genericIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivityForResult(call, genericIntent, "onCameraResult")
            } catch (ex: Exception) {
                call.reject("No se pudo abrir la cámara externa: ${ex.message}")
            }
        }
    }

    @ActivityCallback
    private fun onCameraResult(call: PluginCall?, result: ActivityResult) {
        if (call == null) return
        if (result.resultCode == Activity.RESULT_OK) {
            val file = currentPhotoFile
            if (file != null && file.exists() && file.length() > 0) {
                val bytes = file.readBytes()
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val ret = JSObject()
                ret.put("dataUrl", "data:image/jpeg;base64,$base64")
                call.resolve(ret)
                return
            }
            val extras = result.data?.extras
            val bitmap = extras?.get("data") as? android.graphics.Bitmap
            if (bitmap != null) {
                val stream = java.io.ByteArrayOutputStream()
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, stream)
                val base64 = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                val ret = JSObject()
                ret.put("dataUrl", "data:image/jpeg;base64,$base64")
                call.resolve(ret)
                return
            }
        }
        call.reject("Captura cancelada")
    }

    @PluginMethod
    fun startGoogleOAuth(call: PluginCall) {
        val clientId = call.getString("clientId") ?: ""
        if (clientId.isEmpty()) {
            call.reject("Client ID vacío")
            return
        }
        pendingOAuthCall = call
        val redirectUri = Uri.encode("${context.packageName}:/oauth2redirect")
        val scope = Uri.encode("https://www.googleapis.com/auth/drive.file")
        val authUrl = "https://accounts.google.com/o/oauth2/v2/auth" +
            "?client_id=${Uri.encode(clientId)}" +
            "&redirect_uri=$redirectUri" +
            "&response_type=token" +
            "&scope=$scope"

        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
        activity.startActivity(browserIntent)
    }

    override fun handleOnNewIntent(intent: Intent?) {
        super.handleOnNewIntent(intent)
        val data: Uri? = intent?.data
        if (data != null && data.scheme == context.packageName) {
            val fragment = data.fragment ?: ""
            val query = data.query ?: ""
            val raw = if (fragment.isNotEmpty()) fragment else query
            val tokenParam = raw.split("&").firstOrNull { it.startsWith("access_token=") }
            val token = tokenParam?.substringAfter("access_token=")
            if (!token.isNullOrEmpty()) {
                val ret = JSObject()
                ret.put("accessToken", token)
                pendingOAuthCall?.resolve(ret)
                pendingOAuthCall = null
            } else {
                pendingOAuthCall?.reject("No se recibió token de Google")
                pendingOAuthCall = null
            }
        }
    }
}

package com.example.counter.platform

import android.os.Handler
import android.os.Looper
import android.widget.Toast

actual fun showToast(message: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(AppContext.app, message, Toast.LENGTH_LONG).show()
    }
}

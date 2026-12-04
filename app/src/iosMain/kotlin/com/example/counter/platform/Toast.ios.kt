package com.example.counter.platform

import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time
import platform.darwin.DISPATCH_TIME_NOW

actual fun showToast(message: String) {
    val root = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    val alert = UIAlertController.alertControllerWithTitle(null, message, UIAlertControllerStyleAlert)
    root.presentViewController(alert, animated = true, completion = null)
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 2_000_000_000L), dispatch_get_main_queue()) {
        alert.dismissViewControllerAnimated(true, completion = null)
    }
}

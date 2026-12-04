package com.example.counter.tasks

import com.example.counter.platform.AppContext

actual object Summary {
    actual fun update() = SummaryNotifier.update(AppContext.app)
}

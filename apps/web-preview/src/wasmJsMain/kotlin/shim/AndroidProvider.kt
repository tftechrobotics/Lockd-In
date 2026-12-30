package android.provider
object Settings { fun canDrawOverlays(c: android.content.Context) = preview.Demo.overlay; const val ACTION_ACCESSIBILITY_SETTINGS = "accessibility"; const val ACTION_APP_NOTIFICATION_SETTINGS = "notifications"; const val EXTRA_APP_PACKAGE = "p"; const val ACTION_APPLICATION_DETAILS_SETTINGS = "app info"; const val ACTION_REQUEST_SCHEDULE_EXACT_ALARM = "alarms and reminders"
  object Global { const val ANIMATOR_DURATION_SCALE = "a"; fun getFloat(r: android.content.ContentResolver, k: String, d: Float) = if (preview.Demo.still) 0f else d } }

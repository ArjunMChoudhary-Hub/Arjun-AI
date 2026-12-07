package com.example.phone

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import java.util.Calendar

enum class PhoneActionType(
    val label: String,
    val permissionNote: String
) {
    SET_ALARM(
        label = "Set Alarm",
        permissionNote = "Uses SET_ALARM permission and opens your Clock app to confirm."
    ),
    SHOW_ALARMS(
        label = "Show Alarms",
        permissionNote = "Opens your device Clock alarms screen."
    ),
    SET_TIMER(
        label = "Set Timer",
        permissionNote = "Uses SET_ALARM permission and opens Clock timer with confirmation."
    ),
    ADD_CALENDAR_REMINDER(
        label = "Calendar Event",
        permissionNote = "Opens your Calendar app so you can review and save the reminder."
    ),
    OPEN_DIALER(
        label = "Open Phone Dialer",
        permissionNote = "Opens the dialer safely without placing a call automatically."
    ),
    OPEN_MESSAGES(
        label = "Open Messages",
        permissionNote = "Opens your SMS app without sending any message automatically."
    ),
    OPEN_CAMERA(
        label = "Open Camera",
        permissionNote = "Opens your device Camera app."
    ),
    OPEN_BROWSER(
        label = "Open Browser",
        permissionNote = "Opens your web browser."
    ),
    OPEN_SETTINGS(
        label = "Device Settings",
        permissionNote = "Opens Android system Settings."
    )
}

data class PhoneShortcutInfo(
    val actionType: PhoneActionType,
    val title: String,
    val subtitle: String,
    val isAvailable: Boolean,
    val worksOffline: Boolean = true
)

data class SuggestedPhoneAction(
    val actionType: PhoneActionType,
    val title: String,
    val description: String,
    val hour: Int? = null,
    val minute: Int? = null,
    val label: String? = null,
    val timerSeconds: Int? = null
)

sealed interface ActionLaunchResult {
    data class Launched(val message: String) : ActionLaunchResult
    data class Unavailable(val message: String) : ActionLaunchResult
}

class PhoneAssistantManager(private val context: Context) {

    fun getAvailableShortcuts(): List<PhoneShortcutInfo> {
        return listOf(
            PhoneShortcutInfo(
                actionType = PhoneActionType.SET_ALARM,
                title = "Quick Alarm",
                subtitle = "Open Clock to set a new alarm",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.SET_ALARM)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.SHOW_ALARMS,
                title = "View Alarms",
                subtitle = "Check scheduled alarms",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.SHOW_ALARMS)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.SET_TIMER,
                title = "5-Min Study Timer",
                subtitle = "Start a quick timer in Clock",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.SET_TIMER)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.ADD_CALENDAR_REMINDER,
                title = "Calendar Reminder",
                subtitle = "Create a calendar event",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.ADD_CALENDAR_REMINDER)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.OPEN_DIALER,
                title = "Phone Dialer",
                subtitle = "Open dial pad safely",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.OPEN_DIALER)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.OPEN_MESSAGES,
                title = "Messages",
                subtitle = "Open SMS composer",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.OPEN_MESSAGES)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.OPEN_CAMERA,
                title = "Camera",
                subtitle = "Launch device camera",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.OPEN_CAMERA)),
                worksOffline = true
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.OPEN_BROWSER,
                title = "Web Browser",
                subtitle = "Open default browser",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.OPEN_BROWSER)),
                worksOffline = false
            ),
            PhoneShortcutInfo(
                actionType = PhoneActionType.OPEN_SETTINGS,
                title = "Device Settings",
                subtitle = "Manage system preferences",
                isAvailable = isIntentResolvable(buildIntent(PhoneActionType.OPEN_SETTINGS)),
                worksOffline = true
            )
        )
    }

    fun suggestActionForQuery(query: String): SuggestedPhoneAction? {
        val lower = query.lowercase()
        return when {
            lower.containsAny("alarm", "अलार्म", "वेक", "उठा", "सुबह") -> {
                val parsedTime = parseHourMinute(lower)
                val cal = Calendar.getInstance()
                val hour = parsedTime?.first ?: ((cal.get(Calendar.HOUR_OF_DAY) + 1) % 24)
                val minute = parsedTime?.second ?: 0
                val formatted = String.format("%02d:%02d", hour, minute)
                SuggestedPhoneAction(
                    actionType = PhoneActionType.SET_ALARM,
                    title = "Set Alarm for $formatted",
                    description = "Requires SET_ALARM permission and opens your Clock app for confirmation.",
                    hour = hour,
                    minute = minute,
                    label = "Arjun AI Alarm"
                )
            }
            lower.containsAny("timer", "टाइमर", "countdown") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.SET_TIMER,
                    title = "Start 5-Minute Timer",
                    description = "Uses SET_ALARM permission and opens Clock so you can confirm the timer.",
                    timerSeconds = 300,
                    label = "Arjun AI Timer"
                )
            }
            lower.containsAny("remind", "reminder", "याद", "रिमाइंडर", "आठवण") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.ADD_CALENDAR_REMINDER,
                    title = "Create Calendar Reminder",
                    description = "Opens your Calendar app with a pre-filled event for you to review and save.",
                    label = query.take(60)
                )
            }
            lower.containsAny("call", "dial", "फोन", "कॉल") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.OPEN_DIALER,
                    title = "Open Phone Dialer",
                    description = "Arjun AI opens the dialer safely—you decide who and when to call."
                )
            }
            lower.containsAny("message", "sms", "मैसेज", "संदेश") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.OPEN_MESSAGES,
                    title = "Open Messages App",
                    description = "Opens your messaging app for user-confirmed SMS composition."
                )
            }
            lower.containsAny("camera", "कैमरा", "photo") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.OPEN_CAMERA,
                    title = "Open Camera",
                    description = "Launches your device Camera app."
                )
            }
            lower.containsAny("settings", "सेटिंग", "wifi", "bluetooth") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.OPEN_SETTINGS,
                    title = "Open Device Settings",
                    description = "Opens Android System Settings safely."
                )
            }
            lower.containsAny("browser", "chrome", "google", "वेब") -> {
                SuggestedPhoneAction(
                    actionType = PhoneActionType.OPEN_BROWSER,
                    title = "Open Web Browser",
                    description = "Opens your default browser."
                )
            }
            else -> null
        }
    }

    fun launchAction(action: SuggestedPhoneAction): ActionLaunchResult {
        val intent = buildIntent(
            actionType = action.actionType,
            hour = action.hour,
            minute = action.minute,
            label = action.label,
            timerSeconds = action.timerSeconds
        )
        return tryLaunch(intent, action.actionType)
    }

    fun launchShortcut(actionType: PhoneActionType): ActionLaunchResult {
        val intent = buildIntent(actionType)
        return tryLaunch(intent, actionType)
    }

    private fun tryLaunch(intent: Intent, actionType: PhoneActionType): ActionLaunchResult {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (isIntentResolvable(intent)) {
                context.startActivity(intent)
                ActionLaunchResult.Launched("Opened ${actionType.label}.")
            } else {
                ActionLaunchResult.Unavailable(
                    "No compatible app found on this device for ${actionType.label}."
                )
            }
        } catch (e: SecurityException) {
            ActionLaunchResult.Unavailable(
                "Permission required by Android to perform ${actionType.label}: ${e.localizedMessage}"
            )
        } catch (e: Exception) {
            ActionLaunchResult.Unavailable(
                "Could not open ${actionType.label}: ${e.localizedMessage ?: "App not available"}"
            )
        }
    }

    private fun buildIntent(
        actionType: PhoneActionType,
        hour: Int? = null,
        minute: Int? = null,
        label: String? = null,
        timerSeconds: Int? = null
    ): Intent {
        return when (actionType) {
            PhoneActionType.SET_ALARM -> {
                val cal = Calendar.getInstance()
                Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, hour ?: ((cal.get(Calendar.HOUR_OF_DAY) + 1) % 24))
                    putExtra(AlarmClock.EXTRA_MINUTES, minute ?: 0)
                    putExtra(AlarmClock.EXTRA_MESSAGE, label ?: "Arjun AI Alarm")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                }
            }
            PhoneActionType.SHOW_ALARMS -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            PhoneActionType.SET_TIMER -> Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, timerSeconds ?: 300)
                putExtra(AlarmClock.EXTRA_MESSAGE, label ?: "Arjun AI Timer")
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            }
            PhoneActionType.ADD_CALENDAR_REMINDER -> Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, label ?: "Arjun AI Reminder")
            }
            PhoneActionType.OPEN_DIALER -> Intent(Intent.ACTION_DIAL)
            PhoneActionType.OPEN_MESSAGES -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
            PhoneActionType.OPEN_CAMERA -> Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            PhoneActionType.OPEN_BROWSER -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            PhoneActionType.OPEN_SETTINGS -> Intent(Settings.ACTION_SETTINGS)
        }
    }

    private fun isIntentResolvable(intent: Intent): Boolean {
        val pm = context.packageManager
        return pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
    }

    private fun parseHourMinute(text: String): Pair<Int, Int>? {
        val regex = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?")
        val match = regex.find(text) ?: return null
        val rawHour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0
        val amPm = match.groupValues[3].lowercase()
        val hour = when {
            amPm == "pm" && rawHour in 1..11 -> rawHour + 12
            amPm == "am" && rawHour == 12 -> 0
            rawHour in 0..23 -> rawHour
            else -> return null
        }
        return hour to minute
    }

    private fun String.containsAny(vararg tokens: String): Boolean {
        return tokens.any { this.contains(it) }
    }
}

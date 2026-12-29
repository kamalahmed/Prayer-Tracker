package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.app.Application
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.alarm.AdhanService
import com.kamalahmed.prayerapp.alarm.Sounds
import com.kamalahmed.prayerapp.alarm.SystemStatus
import com.kamalahmed.prayerapp.core.location.LocationRepository
import com.kamalahmed.prayerapp.core.location.LocationResult
import com.kamalahmed.prayerapp.core.model.SoundSource
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.kamalahmed.prayerapp.core.safety.reportErrors
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val app: Application,
    private val repo: SettingsRepository,
    private val location: LocationRepository,
) : AndroidViewModel(app) {

    val settings: StateFlow<AppSettings?> = repo.settings.reportErrors("SettingsViewModel", R.string.settings_could_not_read_settings).stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val status = MutableStateFlow(SystemStatus.read(app))
    val playing = AdhanService.playing
    val message = MutableStateFlow<String?>(null)

    fun refreshStatus() { status.value = SystemStatus.read(app) }

    fun update(fn: (AppSettings) -> AppSettings) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) { repo.update(fn) }

    fun setLanguage(choice: com.kamalahmed.prayerapp.core.i18n.AppLanguage) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) {
        repo.update { it.copy(language = choice.key) }
        com.kamalahmed.prayerapp.core.i18n.LanguageManager.choose(app, choice)
    }

    fun preview() {
        ContextCompat.startForegroundService(app, AdhanService.previewIntent(app))
    }

    fun previewIqamah() = com.kamalahmed.prayerapp.core.safety.guard("SettingsViewModel","iqamah preview") {
        ContextCompat.startForegroundService(app, AdhanService.iqamahPreviewIntent(app))
    }

    fun stopPreview() { app.startService(AdhanService.stopIntent(app)) }

    fun setRingtone(uri: Uri?, title: String) = update {
        if (uri == null) it else it.copy(soundSource = SoundSource.RINGTONE, soundUri = uri.toString(), soundName = title)
    }

    fun importCustom(uri: Uri) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) {
        // Keep a persistable grant (useful for re-import), but play from a private copy for reliability.
        runCatching { app.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        val result = withContext(Dispatchers.IO) { Sounds.importCustom(app, uri) }
        if (result == null) message.value = L.s(R.string.settings_could_not_read_that_audio)
        else repo.update { it.copy(soundSource = SoundSource.CUSTOM_FILE, soundUri = result.first, soundName = result.second) }
    }

    fun hasLocationPermission() = location.hasPermission()

    fun setCity(c: com.kamalahmed.prayerapp.core.location.City) = update {
        it.copy(autoLocation = false, latitude = c.lat, longitude = c.lng, cityName = c.label, timeZoneId = c.tz)
    }

    /** Manual coordinates; the time zone comes from the nearest bundled city unless one is given. */
    fun setManualLocation(lat: Double, lng: Double, tz: String?) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) {
        val near = runCatching {
            withContext(Dispatchers.Default) { com.kamalahmed.prayerapp.core.location.CityDatabase.get(app).nearest(lat, lng) }
        }.getOrNull()
        repo.update {
            it.copy(autoLocation = false, latitude = lat, longitude = lng,
                cityName = near?.let { c -> "Near ${c.label}" } ?: String.format(java.util.Locale.US, "%.4f, %.4f", lat, lng),
                timeZoneId = tz ?: near?.tz ?: it.timeZoneId)
        }
    }

    /** Back to defaults but keep onboarding finished. */
    fun resetAll() = update { AppSettings(onboardingDone = true, language = it.language) }

    fun finishOnboarding() = update { it.copy(onboardingDone = true) }

    /** Auto location on app open (respects the geofence). */
    fun autoRefreshIfEnabled() = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) {
        if (repo.current().autoLocation) location.refresh(force = false)
    }

    fun refreshLocation() = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("SettingsViewModel")) {
        message.value = when (val r = location.refresh(force = true)) {
            is LocationResult.Updated -> L.s(R.string.settings_location_set_to, L.arg(com.kamalahmed.prayerapp.core.i18n.cityLabel(r.city)))
            LocationResult.WithinGeofence -> L.s(R.string.settings_location_unchanged)
            LocationResult.NoPermission -> L.s(R.string.settings_location_permission_not_granted)
            LocationResult.Unavailable -> L.s(R.string.settings_location_unavailable_try_again_outdoors)
        }
    }
}

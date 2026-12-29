package com.kamalahmed.prayerapp.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.SectionHeader

fun AppLanguage.label(): String = L.s(when (this) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.ENGLISH -> R.string.language_english
    AppLanguage.BANGLA -> R.string.language_bangla
})

@Composable
fun LanguageSetting(current: AppLanguage, onChoose: (AppLanguage) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    SectionHeader(L.s(R.string.language_section))
    CardGroup {
        ListRow(L.s(R.string.language_title), subtitle = current.label(), onClick = { open = true })
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(L.s(R.string.language_title)) },
        text = {
            Column {
                AppLanguage.entries.forEach { lang ->
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.RadioButton) {
                            open = false
                            if (lang != current) onChoose(lang)
                        }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = lang == current, onClick = null, modifier = Modifier.padding(end = 12.dp, top = 8.dp, bottom = 8.dp))
                        Text(lang.label())
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text(L.s(R.string.backup_cancel)) } },
    )
}

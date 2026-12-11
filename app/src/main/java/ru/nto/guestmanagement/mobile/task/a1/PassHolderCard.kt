package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

private fun entryWord(count: Int): String {
    val lastTwo = count % 100
    val last = count % 10
    return when {
        lastTwo in 11..14 -> "проходов"
        last == 1 -> "проход"
        last in 2..4 -> "прохода"
        else -> "проходов"
    }
}

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val organization = pass.visitor.organization
    val validText = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        context.getString(
            R.string.pass_valid_same_day,
            pass.validFrom.format(dateFormatter),
            pass.validFrom.format(timeFormatter),
            pass.validTo.format(timeFormatter),
        )
    } else {
        context.getString(
            R.string.pass_valid_range,
            pass.validFrom.format(dateTimeFormatter),
            pass.validTo.format(dateTimeFormatter),
        )
    }
    val entriesText = if (pass.maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        "Лимит: ${pass.maxEntries} ${entryWord(pass.maxEntries)}"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            if (!organization.isNullOrBlank()) {
                Text(
                    text = organization,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }
            Text(
                text = validText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )
            Text(
                text = entriesText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

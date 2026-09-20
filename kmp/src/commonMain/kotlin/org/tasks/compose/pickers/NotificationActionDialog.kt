package org.tasks.compose.pickers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.tasks.compose.CustomDialog
import org.tasks.compose.DialogRow
import tasks.kmp.generated.resources.Res
import tasks.kmp.generated.resources.TAd_actionEditTask
import tasks.kmp.generated.resources.cancel
import tasks.kmp.generated.resources.rmd_NoA_done
import tasks.kmp.generated.resources.rmd_NoA_snooze

@Composable
fun NotificationActionDialog(
    visible: Boolean,
    title: String?,
    readOnly: Boolean = false,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
) {
    CustomDialog(visible = visible, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = title?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.rmd_NoA_snooze),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            if (!readOnly) {
                DialogRow(
                    text = Res.string.rmd_NoA_done,
                    onClick = onComplete,
                )
            }
            DialogRow(
                text = Res.string.rmd_NoA_snooze,
                onClick = onSnooze,
            )
            DialogRow(
                text = Res.string.TAd_actionEditTask,
                onClick = onEdit,
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(text = stringResource(Res.string.cancel))
            }
        }
    }
}

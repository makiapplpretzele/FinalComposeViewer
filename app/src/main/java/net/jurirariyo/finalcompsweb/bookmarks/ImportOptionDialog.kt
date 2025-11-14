package net.jurirariyo.finalcompsweb.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ImportOptionDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (ImportMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Import Bookmarks") },
        text = { Text("How would you like to import the bookmarks?") },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { onConfirm(ImportMode.MERGE) }) {
                    Text("Merge")
                }
                TextButton(onClick = { onConfirm(ImportMode.OVERRIDE) }) {
                    Text("Override")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
package net.jurirariyo.finalcompsweb.webview

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

@Composable
fun NoteImageDialog(
    bitmap: Bitmap,
    onDismissRequest: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit // ADDED: Callback for the save action
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Generated Note") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Generated Note Image"
                )
            }
        },
        confirmButton = {
            Row {
                // ADDED: Save Button
                Button(onClick = onSave, modifier = Modifier.padding(end = 8.dp)) {
                    Text("Save")
                }
                Button(onClick = onShare) {
                    Text("Share")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Close")
            }
        }
    )
}

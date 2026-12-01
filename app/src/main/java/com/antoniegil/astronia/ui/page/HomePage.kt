package com.antoniegil.astronia.ui.page


import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.antoniegil.astronia.R
import com.antoniegil.astronia.ui.common.HapticFeedback.slightHapticFeedback
import com.antoniegil.astronia.util.helper.ErrorHandler

private const val DEFAULT_LIVE_SOURCE = "https://iptv-org.github.io/iptv/index.m3u"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    onNavigateToSettings: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToChannelLibrary: () -> Unit = {},
    onPlayUrl: (String) -> Unit = {}
) {
    var url by remember { mutableStateOf(DEFAULT_LIVE_SOURCE) }
    var isLoading by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, flag)
            } catch (e: Exception) {
                ErrorHandler.logError("HomePage", "Failed to take persistable URI permission", e)
            }
            url = it.toString()
        }
    }

    val view = LocalView.current

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {},
                    modifier = Modifier.padding(horizontal = 8.dp),
                    navigationIcon = {
                        IconButton(onClick = {
                            view.slightHapticFeedback()
                            onNavigateToSettings()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.settings)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            view.slightHapticFeedback()
                            onNavigateToChannelLibrary()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = stringResource(R.string.channel_library)
                            )
                        }
                        IconButton(onClick = {
                            view.slightHapticFeedback()
                            onNavigateToHistory()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Subscriptions,
                                contentDescription = stringResource(R.string.history)
                            )
                        }
                    }
                )
            },
        ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
                Column(modifier = Modifier.padding(start = 12.dp, top = 24.dp)) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .padding(top = 12.dp, bottom = 3.dp)
                    ) {
                        Text(
                            text = "Astronia+",
                            style = MaterialTheme.typography.displaySmall
                        )
                        AnimatedVisibility(visible = isLoading) {
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .padding(top = 24.dp)
                ) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text(stringResource(R.string.link_hint)) },
                        modifier = Modifier
                            .padding(0.dp, 16.dp)
                            .fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        trailingIcon = {
                            Row {
                                IconButton(onClick = {
                                    val mimeTypes = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                        arrayOf("*/*")
                                    } else {
                                        arrayOf("audio/x-mpegurl", "application/vnd.apple.mpegurl", "audio/mpegurl")
                                    }
                                    filePickerLauncher.launch(mimeTypes)
                                }) {
                                    Icon(Icons.Outlined.FolderOpen, stringResource(R.string.local_import))
                                }
                                if (url.isNotEmpty()) {
                                    IconButton(onClick = { url = "" }) {
                                        Icon(Icons.Outlined.Cancel, stringResource(R.string.clear))
                                    }
                                }
                            }
                        },
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (url.isNotBlank()) {
                                    keyboardController?.hide()
                                    onPlayUrl(url)
                                }
                            }
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )

                    Spacer(modifier = Modifier.height(160.dp))
                }
            }
        }
    }
}

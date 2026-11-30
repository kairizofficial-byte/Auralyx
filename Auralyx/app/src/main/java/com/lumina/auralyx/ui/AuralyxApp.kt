package com.lumina.auralyx.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lumina.auralyx.R
import com.lumina.auralyx.player.PlaybackController
import com.lumina.auralyx.ui.viewmodel.PlayerViewModel

/**
 * App shell: keeps the Scaffold chrome, but the content is now a working
 * search + playback screen wired to the MediaSession-backed player service.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuralyxApp() {
    val context = LocalContext.current
    val viewModel = remember { PlayerViewModel() }
    val playback = remember { PlaybackController(context) }

    DisposableEffect(Unit) {
        playback.connect { controller -> viewModel.attachController(controller) }
        onDispose { playback.release() }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(id = R.string.app_name)) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = stringResource(id = R.string.nav_home)) },
                    label = { Text(stringResource(id = R.string.nav_home)) },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = stringResource(id = R.string.nav_search)) },
                    label = { Text(stringResource(id = R.string.nav_search)) },
                    selected = false,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = stringResource(id = R.string.nav_library)) },
                    label = { Text(stringResource(id = R.string.nav_library)) },
                    selected = false,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(id = R.string.nav_settings)) },
                    label = { Text(stringResource(id = R.string.nav_settings)) },
                    selected = false,
                    onClick = { }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            PlayerScreen(viewModel)
        }
    }
}

@Composable
private fun PlayerScreen(viewModel: PlayerViewModel) {
    val results by viewModel.results.collectAsState()
    val nowPlaying by viewModel.nowPlaying.collectAsState()
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search YouTube") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { viewModel.search(query) }) {
                Text("Search")
            }
            Spacer(Modifier.width(16.dp))
            if (isLoading) CircularProgressIndicator()
        }

        nowPlaying?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Now playing: $it",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(results, key = { it.videoId }) { video ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.play(video) }
                        .padding(vertical = 10.dp)
                ) {
                    Text(video.title, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${video.author} • ${formatDuration(video.durationSeconds)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                HorizontalDivider()
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    if (seconds <= 0) return "--:--"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

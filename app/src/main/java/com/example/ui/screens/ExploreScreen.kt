package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PlaygroundRepository
import com.example.data.WebsiteEntry
import com.example.viewmodel.PlaygroundViewModel

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ExploreScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val approvedSites by viewModel.approvedWebsites.collectAsStateWithLifecycle()
    val pendingUrl by viewModel.pendingBrowserUrl.collectAsStateWithLifecycle()

    val allowedDomains = remember(approvedSites) { approvedSites.map { it.domain } }

    var addressInput by remember { mutableStateOf("") }
    var activeUrl by remember { mutableStateOf<String?>(null) }
    var blockedAttemptUrl by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var showRequestDialog by remember { mutableStateOf(false) }

    fun navigateSafe(rawUrl: String) {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return
        val candidate = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        if (PlaygroundRepository.isUrlWhitelisted(candidate, allowedDomains)) {
            blockedAttemptUrl = null
            activeUrl = candidate
            addressInput = candidate
        } else {
            activeUrl = null
            blockedAttemptUrl = candidate
            addressInput = candidate
        }
    }

    LaunchedEffect(pendingUrl) {
        pendingUrl?.let {
            navigateSafe(it)
            viewModel.clearPendingBrowserUrl()
        }
    }

    if (activeUrl != null || blockedAttemptUrl != null) {
        BackHandler {
            val wv = webViewRef
            if (activeUrl != null && wv != null && wv.canGoBack()) {
                wv.goBack()
            } else {
                activeUrl = null
                blockedAttemptUrl = null
                addressInput = ""
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1000.dp),
        ) {
            // Browser Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(
                        onClick = {
                            activeUrl = null
                            blockedAttemptUrl = null
                            addressInput = ""
                        },
                        modifier = Modifier.testTag("explore_home_button"),
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = "Safe Home")
                    }
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        placeholder = { Text("Enter an approved site...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigateSafe(addressInput) }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_address_input"),
                    )
                    IconButton(onClick = {
                        if (addressInput.isNotBlank()) navigateSafe(addressInput)
                        else webViewRef?.reload()
                    }) {
                        Icon(
                            if (activeUrl != null) Icons.Filled.Refresh else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Go",
                        )
                    }
                    IconButton(onClick = onOpenAdultGate) {
                        Icon(Icons.Filled.Lock, contentDescription = "Adult Controls")
                    }
                }
            }

            when {
                blockedAttemptUrl != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp,
                            modifier = Modifier.widthIn(max = 460.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Filled.Block,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Text("Site Not on List Yet", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "\"${PlaygroundRepository.normalizeDomain(blockedAttemptUrl!!)}\" isn't approved in your safe whitelist yet. External links and redirects are blocked to keep you safe.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedButton(onClick = {
                                        blockedAttemptUrl = null
                                        addressInput = ""
                                    }) { Text("Back Home") }
                                    Button(
                                        onClick = { showRequestDialog = true },
                                        modifier = Modifier.testTag("request_website_button"),
                                    ) {
                                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ask Grown-Up")
                                    }
                                }
                            }
                        }
                    }
                }

                activeUrl != null -> {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.setSupportMultipleWindows(false)
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val target = request?.url?.toString() ?: return true
                                        return if (PlaygroundRepository.isUrlWhitelisted(target, allowedDomains)) {
                                            false // Allow navigation
                                        } else {
                                            blockedAttemptUrl = target
                                            activeUrl = null
                                            true // Strictly block unapproved redirects
                                        }
                                    }

                                    override fun onPageStarted(
                                        view: WebView?,
                                        url: String?,
                                        favicon: android.graphics.Bitmap?,
                                    ) {
                                        if (url != null && !PlaygroundRepository.isUrlWhitelisted(url, allowedDomains)) {
                                            view?.stopLoading()
                                            blockedAttemptUrl = url
                                            activeUrl = null
                                        } else if (url != null) {
                                            addressInput = url
                                        }
                                    }
                                }
                                webViewRef = this
                                loadUrl(activeUrl!!)
                            }
                        },
                        update = { wv ->
                            if (activeUrl != null && wv.url != activeUrl) {
                                wv.loadUrl(activeUrl!!)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 220.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Explore", style = MaterialTheme.typography.displaySmall)
                                Text(
                                    "Only adult-approved websites open here. External redirects are automatically blocked.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        items(approvedSites, key = { it.id }) { site ->
                            SafeSiteCard(
                                site = site,
                                onClick = { navigateSafe(site.startUrl) },
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Want to visit a new site?",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Text(
                                            "Send a quick request to Adult Controls.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Button(onClick = { showRequestDialog = true }) {
                                        Text("Request")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRequestDialog) {
        var reqUrl by remember { mutableStateOf(blockedAttemptUrl ?: addressInput) }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            title = { Text("Request a Website") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = reqUrl,
                        onValueChange = { reqUrl = it },
                        label = { Text("Website address") },
                        placeholder = { Text("example.org") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Why do you want to visit?") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitWebsiteRequest(reqUrl, reason)
                        showRequestDialog = false
                    },
                    enabled = reqUrl.isNotBlank(),
                ) { Text("Send Request") }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SafeSiteCard(
    site: WebsiteEntry,
    onClick: () -> Unit,
) {
    val accent = Color(site.accentHex)
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        site.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        site.domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                site.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

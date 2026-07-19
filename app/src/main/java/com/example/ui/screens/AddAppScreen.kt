package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.SelectedApp
import com.example.utils.AppInfo
import com.example.utils.getInstalledApps

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppScreen(
    selectedApps: List<SelectedApp>,
    onToggleApp: (String, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var isLoadingApps by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        installedApps = getInstalledApps(context)
        isLoadingApps = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Apps to Track", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (isLoadingApps) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(innerPadding)
            ) {
                items(installedApps, key = { it.packageName }) { appInfo ->
                    val isSelected = selectedApps.any { it.packageName == appInfo.packageName }
                    AppSelectionItem(
                        appInfo = appInfo,
                        isSelected = isSelected,
                        onToggle = { isChecked ->
                            onToggleApp(appInfo.packageName, appInfo.appName, isChecked)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppSelectionItem(
    appInfo: AppInfo,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onToggle(!isSelected) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        appInfo.icon?.let { icon ->
            val bitmap = remember(icon) { 
                try {
                    val width = if (icon.intrinsicWidth > 0) icon.intrinsicWidth else 100
                    val height = if (icon.intrinsicHeight > 0) icon.intrinsicHeight else 100
                    icon.toBitmap(width = width, height = height).asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = appInfo.appName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )
            }
        } ?: Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = appInfo.appName,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )

        Switch(
            checked = isSelected,
            onCheckedChange = { onToggle(it) }
        )
    }
}

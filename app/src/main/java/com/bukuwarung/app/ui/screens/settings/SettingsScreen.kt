package com.bukuwarung.app.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Store
import com.bukuwarung.app.util.hashPassword
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    val store by app.storeRepository.getStore().collectAsState(initial = null)

    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showEditStoreDialog by remember { mutableStateOf(false) }
    var snackMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Export launcher
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                app.backupManager.exportTo(uri)
                    .onSuccess { snackMessage = "Database berhasil diekspor" }
                    .onFailure { snackMessage = "Gagal ekspor: ${it.message}" }
            }
        }
    }

    // Import launcher
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    val importFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pendingImportUri = uri
            showImportDialog = true
        }
    }

    LaunchedEffect(snackMessage) {
        snackMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Store info section
            SectionHeader("Info Toko")
            store?.let { s ->
                ListItem(
                    headlineContent = { Text(s.name) },
                    supportingContent = { Text("${s.ownerName} • ${s.phone}") },
                    leadingContent = { Icon(Icons.Default.Store, null) },
                    trailingContent = {
                        TextButton(onClick = { showEditStoreDialog = true }) { Text("Edit") }
                    }
                )
                if (s.address.isNotBlank()) {
                    ListItem(
                        headlineContent = { Text("Alamat") },
                        supportingContent = { Text(s.address) }
                    )
                }
            }

            HorizontalDivider()

            // Backup section
            SectionHeader("Backup & Restore")
            ListItem(
                headlineContent = { Text("Ekspor Database") },
                supportingContent = { Text("Simpan data ke file .bwdb") },
                leadingContent = { Icon(Icons.Default.FileDownload, null) },
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    Button(onClick = {
                        val ts = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                        exportLauncher.launch("bukuwarung_backup_$ts.bwdb")
                    }) { Text("Ekspor") }
                }
            )
            ListItem(
                headlineContent = { Text("Impor Database") },
                supportingContent = { Text("Pulihkan data dari file .bwdb (perlu password)") },
                leadingContent = { Icon(Icons.Default.FileUpload, null) },
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    OutlinedButton(onClick = { importFileLauncher.launch("*/*") }) { Text("Impor") }
                }
            )

            HorizontalDivider()
            SectionHeader("Tentang")
            ListItem(
                headlineContent = { Text("Buku Warung Usaha Mikro") },
                supportingContent = { Text("v1.0.0 • Developer: Seriusman Waruwu\nseriusman0@gmail.com") }
            )
        }
    }

    // Import password dialog
    if (showImportDialog && pendingImportUri != null) {
        ImportPasswordDialog(
            onConfirm = { password ->
                showImportDialog = false
                val uri = pendingImportUri!!
                pendingImportUri = null
                scope.launch {
                    app.backupManager.importWithPasswordVerification(uri, password)
                        .onSuccess { snackMessage = "Database berhasil diimpor. Restart aplikasi." }
                        .onFailure { snackMessage = it.message ?: "Gagal impor" }
                }
            },
            onDismiss = {
                showImportDialog = false
                pendingImportUri = null
            }
        )
    }

    // Edit store dialog
    if (showEditStoreDialog) {
        store?.let { s ->
            EditStoreDialog(
                store = s,
                onSave = { updatedStore ->
                    showEditStoreDialog = false
                    scope.launch {
                        app.storeRepository.saveStore(updatedStore)
                        snackMessage = "Info toko disimpan"
                    }
                },
                onDismiss = { showEditStoreDialog = false }
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun ImportPasswordDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verifikasi Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan password admin dari database backup ini.")
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = error != null
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (password.isBlank()) { error = "Password wajib diisi"; return@Button }
                onConfirm(password)
            }) { Text("Lanjutkan Impor") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun EditStoreDialog(store: Store, onSave: (Store) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(store.name) }
    var ownerName by remember { mutableStateOf(store.ownerName) }
    var phone by remember { mutableStateOf(store.phone) }
    var address by remember { mutableStateOf(store.address) }
    var receiptFooter by remember { mutableStateOf(store.receiptFooter) }
    var newPassword by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Info Toko") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("Nama Toko") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it },
                    label = { Text("Nama Pemilik") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it },
                    label = { Text("Telepon") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it },
                    label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = receiptFooter, onValueChange = { receiptFooter = it },
                    label = { Text("Footer Struk") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Password Baru (kosongkan = tidak ubah)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val passwordHash = if (newPassword.isNotBlank()) hashPassword(newPassword)
                else store.adminPasswordHash
                onSave(store.copy(
                    name = name.trim(), ownerName = ownerName.trim(),
                    phone = phone.trim(), address = address.trim(),
                    receiptFooter = receiptFooter.trim(),
                    adminPasswordHash = passwordHash
                ))
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

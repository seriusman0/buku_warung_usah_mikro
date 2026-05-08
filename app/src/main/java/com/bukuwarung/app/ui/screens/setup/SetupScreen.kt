package com.bukuwarung.app.ui.screens.setup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Store
import com.bukuwarung.app.util.hashPassword
import kotlinx.coroutines.launch

private enum class SetupMode { CHOOSE, NEW_STORE, IMPORT }

@Composable
fun SetupScreen(onSetupComplete: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(SetupMode.CHOOSE) }

    when (mode) {
        SetupMode.CHOOSE -> ChooseScreen(
            onNewStore = { mode = SetupMode.NEW_STORE },
            onImport = { mode = SetupMode.IMPORT }
        )
        SetupMode.NEW_STORE -> NewStoreForm(
            onBack = { mode = SetupMode.CHOOSE },
            onSave = { store ->
                scope.launch {
                    app.storeRepository.saveStore(store)
                    onSetupComplete()
                }
            }
        )
        SetupMode.IMPORT -> ImportScreen(
            onBack = { mode = SetupMode.CHOOSE },
            onImported = { uri ->
                scope.launch {
                    app.backupManager.importFrom(uri).onSuccess { onSetupComplete() }
                }
            }
        )
    }
}

@Composable
private fun ChooseScreen(onNewStore: () -> Unit, onImport: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Buku Warung", style = MaterialTheme.typography.headlineLarge)
        Text("Usaha Mikro", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onNewStore,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("Setup Toko Baru", style = MaterialTheme.typography.labelLarge) }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onImport,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("Pulihkan Data (.bwdb)", style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun NewStoreForm(onBack: () -> Unit, onSave: (Store) -> Unit) {
    var storeName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Info Toko", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(value = storeName, onValueChange = { storeName = it },
            label = { Text("Nama Toko *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        OutlinedTextField(value = ownerName, onValueChange = { ownerName = it },
            label = { Text("Nama Pemilik *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        OutlinedTextField(value = phone, onValueChange = { phone = it },
            label = { Text("Nomor Telepon") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))

        OutlinedTextField(value = address, onValueChange = { address = it },
            label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3)

        Spacer(Modifier.height(4.dp))
        Text("Password Admin", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password *") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            }
        )

        OutlinedTextField(
            value = passwordConfirm, onValueChange = { passwordConfirm = it },
            label = { Text("Konfirmasi Password *") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        errorMsg?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(56.dp)) {
                Text("Kembali")
            }
            Button(
                onClick = {
                    when {
                        storeName.isBlank() || ownerName.isBlank() -> errorMsg = "Nama toko dan pemilik wajib diisi"
                        password.isBlank() -> errorMsg = "Password admin wajib diisi"
                        password.length < 4 -> errorMsg = "Password minimal 4 karakter"
                        password != passwordConfirm -> errorMsg = "Password tidak cocok"
                        else -> {
                            isLoading = true
                            onSave(Store(
                                name = storeName.trim(),
                                ownerName = ownerName.trim(),
                                phone = phone.trim(),
                                address = address.trim(),
                                adminPasswordHash = hashPassword(password)
                            ))
                        }
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                else Text("SIMPAN", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ImportScreen(onBack: () -> Unit, onImported: (Uri) -> Unit) {
    var isLoading by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) { isLoading = true; onImported(uri) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Pulihkan Data", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Pilih file backup (.bwdb) dari penyimpanan perangkat.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { launcher.launch("*/*") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
            else Text("Pilih File Backup")
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Kembali") }
    }
}

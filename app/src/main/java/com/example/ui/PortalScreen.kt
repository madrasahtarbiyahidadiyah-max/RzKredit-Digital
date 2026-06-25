package com.example.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.hitungAngsuran

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Debitur
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalScreen(viewModel: KreditViewModel) {
    val context = LocalContext.current
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    // Monitor and show custom toast notifications
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    if (!isLoggedIn) {
        LoginGate(viewModel = viewModel)
    } else {
        MainDashboard(viewModel = viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginGate(viewModel: KreditViewModel) {
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val loginError by viewModel.loginError.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060913),
                        Color(0xFF0D1322)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(24.dp)
                .shadow(24.dp, shape = RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1322)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Application Logo
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .border(2.dp, ColorHold, RoundedCornerShape(50.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_rzkredit),
                        contentDescription = "Logo RzKredit",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Login RzKredit",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = "Portal Administrator Terverifikasi",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Username Input
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Username", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("Ketik username Anda") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ColorHold,
                        unfocusedBorderColor = Color(0xFF1E293B),
                        focusedContainerColor = Color(0xFF060913),
                        unfocusedContainerColor = Color(0xFF060913)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password Input
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Kata Sandi", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("••••••••") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Tampilkan sandi",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ColorHold,
                        unfocusedBorderColor = Color(0xFF1E293B),
                        focusedContainerColor = Color(0xFF060913),
                        unfocusedContainerColor = Color(0xFF060913)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError ?: "",
                        color = ColorDanger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Button
                Button(
                    onClick = { viewModel.login(usernameInput, passwordInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPay),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = "MASUK DASHBOARD",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: KreditViewModel) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val listDebitur by viewModel.listDebitur.collectAsState()

    // Clock state
    var liveClockStr by remember { mutableStateOf("Memuat waktu...") }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            val days = listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
            val months = listOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )
            val cal = Calendar.getInstance()
            val dayName = days[cal.get(Calendar.DAY_OF_WEEK) - 1]
            val dateNum = cal.get(Calendar.DAY_OF_MONTH)
            val monthName = months[cal.get(Calendar.MONTH)]
            val yearNum = cal.get(Calendar.YEAR)
            val sdf = SimpleDateFormat("HH:mm:ss", Locale("id", "ID"))
            liveClockStr = "$dayName, $dateNum $monthName $yearNum • ${sdf.format(now)} WIB"
            delay(1000)
        }
    }

    // Auto-sync on launch if database is empty
    LaunchedEffect(Unit) {
        delay(1500)
        if (viewModel.listDebitur.value.isEmpty()) {
            viewModel.syncWithGoogleSheet()
        }
    }

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                // Top Header Bar
                Surface(
                    tonalElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Branding and Live Clock
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(1.5.dp, ColorHold, RoundedCornerShape(22.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_rzkredit),
                                    contentDescription = "RzKredit Logo Small",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "RzKredit ",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = "Mobile",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = ColorHold
                                        )
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ColorPay)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = liveClockStr,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        // Toolbar Action Buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Dark Theme Switcher
                            Button(
                                onClick = { viewModel.toggleTheme() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isDarkTheme) "🌙 DARK" else "☀️ LIGHT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Logout Button
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        MaterialTheme.colorScheme.errorContainer,
                                        RoundedCornerShape(18.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Keluar dari sistem",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val isWideScreen = maxWidth > 840.dp

                if (isWideScreen) {
                    // Desktop/Tablet side-by-side split
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Column (7/12 weight)
                        Column(
                            modifier = Modifier
                                .weight(7f)
                                .fillMaxHeight()
                        ) {
                            // Stat widgets Row
                            StatsBlock(viewModel = viewModel)
                            Spacer(modifier = Modifier.height(16.dp))

                            // Action Forms side-by-side
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    FormPendaftaran(viewModel = viewModel)
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    FormSetoran(viewModel = viewModel)
                                }
                            }
                        }

                        // Right Column (5/12 weight) - Database Nasabah
                        Box(
                            modifier = Modifier
                                .weight(5f)
                                .fillMaxHeight()
                        ) {
                            DatabaseLedger(viewModel = viewModel)
                        }
                    }
                } else {
                    // Mobile single-column scrollable container
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            StatsBlock(viewModel = viewModel)
                        }
                        item {
                            FormPendaftaran(viewModel = viewModel)
                        }
                        item {
                            FormSetoran(viewModel = viewModel)
                        }
                        item {
                            Box(modifier = Modifier.height(480.dp)) {
                                DatabaseLedger(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }

        // Deletion Authorization Overlay Dialog
        DeleteConfirmationOverlay(viewModel = viewModel)

        // Receipt/Struk Preview Overlay Dialog
        ReceiptPreviewOverlay(viewModel = viewModel)
    }
}

@Composable
fun StatsBlock(viewModel: KreditViewModel) {
    val totalNasabah by viewModel.totalNasabah.collectAsState()
    val totalUangDihutang by viewModel.totalUangDihutang.collectAsState()
    val totalUangMasuk by viewModel.totalUangMasuk.collectAsState()
    val totalPiutang by viewModel.totalPiutang.collectAsState()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            title = "DEBITUR",
            value = totalNasabah.toString(),
            colorAccent = ColorHold,
            emblem = "👥",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "PIUTANG",
            value = formatRupiahShort(totalUangDihutang),
            colorAccent = ColorWarn,
            emblem = "📊",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "MASUK",
            value = formatRupiahShort(totalUangMasuk),
            colorAccent = ColorPay,
            emblem = "💰",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "SALDO",
            value = formatRupiahShort(totalPiutang),
            colorAccent = ColorDanger,
            emblem = "📉",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    colorAccent: Color,
    emblem: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Blurred diagonal background circle gradient emulation
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = colorAccent.copy(alpha = 0.08f),
                    radius = 90f,
                    center = androidx.compose.ui.geometry.Offset(size.width - 20f, 20f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Widget Title and Emblem
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colorAccent.copy(alpha = 0.12f))
                            .border(1.dp, colorAccent.copy(alpha = 0.25f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emblem, fontSize = 11.sp)
                    }
                }

                // Numerical/Rupiah Value
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = colorAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPendaftaran(viewModel: KreditViewModel) {
    val newName by viewModel.newBorrowerName.collectAsState()
    val newNominal by viewModel.newBorrowerNominal.collectAsState()
    val newTenor by viewModel.newBorrowerTenor.collectAsState()

    var showNominalDropdown by remember { mutableStateOf(false) }
    var showTenorDropdown by remember { mutableStateOf(false) }

    val nominalOptions = listOf(
        1000000.0, 1500000.0, 2000000.0, 2500000.0,
        3000000.0, 3500000.0, 4000000.0, 4500000.0, 5000000.0
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape = RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1. Pendaftaran Peminjam Baru",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = ColorHold,
                        fontSize = 14.sp
                    )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "KONTRAK BARU",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nama Debitur
            Text(
                text = "NAMA LENGKAP",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = newName,
                onValueChange = { viewModel.updateNewBorrowerName(it) },
                placeholder = { Text("Contoh: Lutfia Karim") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Nominal Peminjaman
            Text(
                text = "NOMINAL PEMINJAMAN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formatRupiahLong(newNominal) + " (Angsuran: " + formatRupiahShort(hitungAngsuran(newNominal)) + ")",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showNominalDropdown = true }) {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNominalDropdown = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                DropdownMenu(
                    expanded = showNominalDropdown,
                    onDismissRequest = { showNominalDropdown = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    nominalOptions.forEach { opt ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${formatRupiahLong(opt)} (Angsuran: ${formatRupiahShort(hitungAngsuran(opt))})",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            onClick = {
                                viewModel.updateNewBorrowerNominal(opt)
                                showNominalDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Kontrak Tenor
            Text(
                text = "KONTRAK TENOR",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = "$newTenor Bulan (${newTenor / 12} Tahun)",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showTenorDropdown = true }) {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTenorDropdown = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                DropdownMenu(
                    expanded = showTenorDropdown,
                    onDismissRequest = { showTenorDropdown = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("12 Bulan (1 Tahun)", fontWeight = FontWeight.Bold) },
                        onClick = {
                            viewModel.updateNewBorrowerTenor(12)
                            showTenorDropdown = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("24 Bulan (2 Tahun)", fontWeight = FontWeight.Bold) },
                        onClick = {
                            viewModel.updateNewBorrowerTenor(24)
                            showTenorDropdown = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = { viewModel.simpanPeminjam() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorHold),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Simpan Kontrak Baru", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSetoran(viewModel: KreditViewModel) {
    val listDebitur by viewModel.listDebitur.collectAsState()
    val selectedDebitur by viewModel.selectedDebiturForPayment.collectAsState()
    val paymentAmount by viewModel.paymentAmount.collectAsState()

    var showDebiturDropdown by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape = RoundedCornerShape(18.dp))
            .border(BorderStroke(1.dp, ColorPay.copy(alpha = 0.5f)), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. Input Setoran Angsuran",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = ColorPay,
                        fontSize = 14.sp
                    )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ColorPay.copy(alpha = 0.15f))
                        .border(1.dp, ColorPay, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "SETORAN",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = ColorPay
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // styled display cashier monitor (like HTML screen readout)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF03050A))
                    .border(2.dp, ColorPay, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ANGSURAN PER BULAN (RP)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF34D399),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Left
                    )
                    val displayInstallment = selectedDebitur?.angsuranPerBulan ?: 0.0
                    Text(
                        text = formatRupiahRaw(displayInstallment),
                        fontSize = 30.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = ColorPay,
                        lineHeight = 34.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pilih Nama Peminjam
            Text(
                text = "PILIH NAMA PEMINJAM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDebitur?.nama ?: "-- Pilih Nasabah --",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDebiturDropdown = true }) {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDebiturDropdown = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                DropdownMenu(
                    expanded = showDebiturDropdown,
                    onDismissRequest = { showDebiturDropdown = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    DropdownMenuItem(
                        text = { Text("-- Pilih Nasabah --", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        onClick = {
                            viewModel.updateSelectedDebiturForPayment(null)
                            showDebiturDropdown = false
                        }
                    )
                    listDebitur.forEach { deb ->
                        DropdownMenuItem(
                            text = { Text(deb.nama, fontWeight = FontWeight.Bold) },
                            onClick = {
                                viewModel.updateSelectedDebiturForPayment(deb)
                                showDebiturDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Jumlah Setoran (Rp)
            Text(
                text = "JUMLAH SETORAN (RP)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = paymentAmount,
                onValueChange = { viewModel.updatePaymentAmount(it) },
                placeholder = { Text("Akan terisi otomatis") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Payment
            Button(
                onClick = { viewModel.simpanSetoran() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorPay),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Simpan Setoran Tunai", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun DatabaseLedger(viewModel: KreditViewModel) {
    val listDebitur by viewModel.listDebitur.collectAsState()
    val context = LocalContext.current
    var showSheetSettingsDialog by remember { mutableStateOf(false) }

    GoogleSheetConfigDialog(
        viewModel = viewModel,
        showDialog = showSheetSettingsDialog,
        onDismiss = { showSheetSettingsDialog = false }
    )

    Card(
        modifier = Modifier
            .fillMaxSize()
            .shadow(4.dp, shape = RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📜 DATABASE NASABAH AKTIF",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Terhubung secara Real-Time",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Control Sync & Excel Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val syncing by viewModel.syncing.collectAsState()

                    // Link/Sheet Settings Button
                    IconButton(
                        onClick = { showSheetSettingsDialog = true },
                        modifier = Modifier
                            .size(34.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = "Sheet Settings",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Sync Button
                    IconButton(
                        onClick = {
                            viewModel.syncWithGoogleSheet()
                        },
                        enabled = !syncing,
                        modifier = Modifier
                            .size(34.dp)
                            .background(ColorHold.copy(alpha = if (syncing) 0.05f else 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        if (syncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = ColorHold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Sync",
                                tint = ColorHold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Export CSV Button
                    IconButton(
                        onClick = {
                            if (listDebitur.isEmpty()) {
                                viewModel.showToast("⚠️ Tidak ada data untuk diekspor!")
                            } else {
                                val csv = StringBuilder("NAMA DEBITUR,PLAFON PINJAMAN,TENOR KONTRAK,SISA TENOR,SISA TAGIHAN\n")
                                listDebitur.forEach { r ->
                                    val cleanName = "\"" + r.nama.replace("\"", "\"\"") + "\""
                                    csv.append("$cleanName,${r.plafonPinjaman},${r.tenorKontrak},${r.sisaTenor},${r.sisaTagihan}\n")
                                }
                                try {
                                    val fileName = "Laporan_RzKredit_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.csv"
                                    val path = context.getExternalFilesDir(null)
                                    val file = java.io.File(path, fileName)
                                    file.writeText(csv.toString())
                                    viewModel.showToast("📊 Laporan CSV disimpan ke ${file.name}")
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    viewModel.showToast("❌ Gagal mengekspor laporan")
                                }
                            }
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .background(ColorPay.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export CSV",
                            tint = ColorPay,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Debit List
            if (listDebitur.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "👥", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada debitur aktif.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Daftarkan debitur baru menggunakan form sebelah kiri.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    // Header row
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Debitur",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.8f)
                                )
                                Text(
                                    text = "Plafon/Tenor",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.5f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Sisa Tagihan",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.5f),
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    text = "Aksi",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Content rows
                    items(listDebitur) { debitur ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Nama
                                Text(
                                    text = debitur.nama,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ColorHold,
                                    modifier = Modifier.weight(1.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Plafon and Tenor badge
                                Column(
                                    modifier = Modifier.weight(1.5f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = formatRupiahShort(debitur.plafonPinjaman),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${debitur.tenorKontrak}m",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(ColorPay.copy(alpha = 0.12f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${debitur.sisaTenor}m left",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ColorPay
                                            )
                                        }
                                    }
                                }

                                // Sisa Tagihan
                                Text(
                                    text = formatRupiahShort(debitur.sisaTagihan),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ColorDanger,
                                    modifier = Modifier.weight(1.5f),
                                    textAlign = TextAlign.End
                                )

                                // Actions
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.generateReceipt(debitur) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Print,
                                            contentDescription = "Print Receipt",
                                            tint = ColorHold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.confirmDelete(debitur) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Customer",
                                            tint = ColorDanger,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "*Sisa tenor otomatis berkurang saat menerima pembayaran angsuran per bulan",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DeleteConfirmationOverlay(viewModel: KreditViewModel) {
    val targetDebitur by viewModel.deletingDebitur.collectAsState()
    val sandiInput by viewModel.deleteSandi.collectAsState()
    val deleteError by viewModel.deleteError.collectAsState()

    if (targetDebitur != null) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Auth", tint = ColorHold)
                    Text(
                        text = "OTORISASI HAPUS DATA",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Masukkan sandi administrator untuk melenyapkan debitur atas nama:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = targetDebitur?.nama?.uppercase() ?: "",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorHold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = sandiInput,
                        onValueChange = { viewModel.updateDeleteSandi(it) },
                        placeholder = { Text("••••••••") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    if (deleteError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = deleteError ?: "",
                            color = ColorDanger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelDelete() }) {
                    Text(text = "BATAL", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.executeDelete() },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorDanger)
                ) {
                    Text(text = "LENYAPKAN", fontWeight = FontWeight.Black)
                }
            }
        )
    }
}

@Composable
fun ReceiptPreviewOverlay(viewModel: KreditViewModel) {
    val bitmap by viewModel.receiptBitmap.collectAsState()
    val debiturName by viewModel.receiptDebiturName.collectAsState()
    val context = LocalContext.current

    if (bitmap != null) {
        AlertDialog(
            onDismissRequest = { viewModel.closeReceipt() },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📄 PREVIEW BUKTI STRUK",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = ColorHold
                    )
                    IconButton(onClick = { viewModel.closeReceipt() }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(600f / 750f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    ) {
                        bitmap?.let { b ->
                            Image(
                                bitmap = b.asImageBitmap(),
                                contentDescription = "Receipt Preview Image",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tips HP: Tekan tombol bagikan di bawah untuk langsung mengirimkan struk ke WhatsApp debitur.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeReceipt() }) {
                    Text(text = "TUTUP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        bitmap?.let { b ->
                            val success = saveBitmapToGallery(context, b, "STRUK_${debiturName?.uppercase() ?: "KREDIT"}")
                            if (success) {
                                viewModel.showToast("📥 Struk berhasil disimpan ke Galeri!")
                            } else {
                                viewModel.showToast("❌ Gagal menyimpan struk.")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorHold)
                ) {
                    Text(text = "SIMPAN JPG", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// Custom simple transformations and helpers

private fun formatRupiahRaw(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    return format.format(amount).replace("Rp", "").replace(",00", "").trim()
}

private fun formatRupiahLong(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    return format.format(amount).replace("Rp", "Rp ").replace(",00", "")
}

private fun formatRupiahShort(amount: Double): String {
    return when {
        amount >= 1_000_000 -> {
            val millions = amount / 1_000_000
            val formatted = String.format(Locale.US, "%.1f", millions).replace(".0", "")
            "Rp ${formatted}jt"
        }
        amount >= 1_000 -> {
            val thousands = amount / 1_000
            val formatted = String.format(Locale.US, "%.0f", thousands)
            "Rp ${formatted}k"
        }
        else -> "Rp ${amount.toInt()}"
    }
}

fun saveBitmapToGallery(context: android.content.Context, bitmap: Bitmap, displayName: String): Boolean {
    val resolver = context.contentResolver
    val imageDetails = android.content.ContentValues().apply {
        put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, "$displayName.jpg")
        put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/RzKredit")
        }
    }
    val imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imageDetails) ?: return false
    return try {
        resolver.openOutputStream(imageUri)?.use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

@Composable
fun GoogleSheetConfigDialog(
    viewModel: KreditViewModel,
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        val sheetUrl by viewModel.googleSheetUrl.collectAsState()
        val lastSync by viewModel.lastSyncTime.collectAsState()
        val syncing by viewModel.syncing.collectAsState()
        var urlInput by remember { mutableStateOf(sheetUrl) }

        AlertDialog(
            onDismissRequest = { if (!syncing) onDismiss() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Google Sheets",
                        tint = ColorHold
                    )
                    Text(
                        text = "TAUTKAN GOOGLE SHEET",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Silakan masukkan URL Google Sheet Anda untuk menghubungkan data peminjam dan history setoran.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("URL Google Sheet", fontSize = 11.sp) },
                        placeholder = { Text("https://docs.google.com/spreadsheets/...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "💡 Pastikan spreadsheet diatur ke \"Anyone with the link can view\" (Siapa saja dengan link dapat melihat) agar aplikasi dapat membaca data.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 13.sp
                            )
                            if (lastSync != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "🔄 Terakhir Sinkron: $lastSync",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPay
                                )
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    enabled = !syncing
                ) {
                    Text("TUTUP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateGoogleSheetUrl(urlInput)
                        viewModel.syncWithGoogleSheet()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorHold),
                    enabled = !syncing
                ) {
                    if (syncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("SIMPAN & SINKRON", fontWeight = FontWeight.Black)
                    }
                }
            }
        )
    }
}

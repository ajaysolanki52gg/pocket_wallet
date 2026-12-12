package com.solanki.myapplication.ui.screen

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.solanki.myapplication.data.model.CategorySum
import com.solanki.myapplication.data.model.Transaction
import com.solanki.myapplication.domain.model.AccountWithBalance
import com.solanki.myapplication.ui.theme.AppThemedBackground
import com.solanki.myapplication.ui.theme.themedCardBorder
import com.solanki.myapplication.ui.theme.themedCardColors
import com.solanki.myapplication.ui.theme.topBarContainerColor
import com.solanki.myapplication.ui.theme.topBarContentColor
import com.solanki.myapplication.ui.viewmodel.HomeViewModel
import com.solanki.myapplication.util.DataUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.*
import kotlin.system.exitProcess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAccountDetail: (Set<Long>) -> Unit,
    onNavigateToAddAccount: () -> Unit,
    onNavigateToAccountList: () -> Unit,
    onNavigateToAddTransaction: (Long, Long) -> Unit,
    onNavigateToCategorySpending: (Set<Long>) -> Unit,
    onNavigateToAnalytics: (Set<Long>, Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val accounts by viewModel.accountsWithBalance.collectAsState()
    val transactions by viewModel.recentTransactions.collectAsState()
    val spendingByCategory by viewModel.spendingByCategory.collectAsState()
    val selectedAccountIds by viewModel.selectedAccountIds.collectAsState()
    val balanceTrend by viewModel.balanceTrend.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val themeStyle by viewModel.themeStyle.collectAsState()
    val isAutoThemeShuffle by viewModel.isAutoThemeShuffle.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var accountToDelete by remember { mutableStateOf<AccountWithBalance?>(null) }
    var showCategoryPickerForTransaction by remember { mutableStateOf<Transaction?>(null) }
    var isSelectionMode by remember { mutableStateOf(false) }

    val effectiveAccounts = remember(accounts, selectedAccountIds) {
        if (selectedAccountIds.isEmpty()) accounts
        else accounts.filter { it.account.id in selectedAccountIds }
    }
    val currencySymbol = remember(effectiveAccounts) {
        val distinct = effectiveAccounts.map { normalizeCurrencySymbol(it.account.currency) }.distinct()
        if (distinct.size == 1) distinct.first() else "₹"
    }

    val dbExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        uri?.let {
            scope.launch {
                viewModel.checkpointDatabase()
                exportDatabase(context, it)
            }
        }
    }

    val dbImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            scope.launch {
                val stagedFile = stageAndValidateDatabase(context, it)
                if (stagedFile != null) {
                    viewModel.closeDatabase()
                    val success = replaceDatabaseFromStaged(context, stagedFile)
                    if (success) {
                        restartApp(context)
                    }
                }
            }
        }
    }

    val csvExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let {
            scope.launch {
                val allSelectedTransactions = viewModel.getTransactionsForCsvExport()
                exportTransactionsToCsv(context, it, allSelectedTransactions, accounts.map { acc -> acc.account })
            }
        }
    }

    if (accountToDelete != null) {
        AlertDialog(
            onDismissRequest = { accountToDelete = null },
            title = { Text("Delete Account") },
            text = { Text("Are you sure you want to delete ${accountToDelete?.account?.name}? All its transactions will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    accountToDelete?.let { viewModel.deleteAccount(it.account) }
                    accountToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { accountToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (showCategoryPickerForTransaction != null) {
        CategoryPickerDialog(
            onCategorySelected = { newCategory, parentCategory ->
                viewModel.updateTransactionCategory(showCategoryPickerForTransaction!!, newCategory, parentCategory)
                showCategoryPickerForTransaction = null
            },
            onDismiss = { showCategoryPickerForTransaction = null }
        )
    }

    if (showThemePicker) {
        ThemePickerDialog(
            currentStyle = themeStyle,
            isDarkMode = isDarkMode,
            isAutoShuffle = isAutoThemeShuffle,
            onSelectStyle = { viewModel.setThemeStyle(it) },
            onToggleDarkMode = { viewModel.toggleTheme() },
            onToggleAutoShuffle = { viewModel.setAutoThemeShuffle(it) },
            onDismiss = { showThemePicker = false }
        )
    }

    AppThemedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Pocket Wallet", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { showThemePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Choose Theme"
                            )
                        }
                        IconButton(onClick = { viewModel.toggleTheme() }) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme"
                            )
                        }
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Export DB") },
                                onClick = {
                                    showMenu = false
                                    dbExportLauncher.launch("pocket_wallet_backup_" + System.currentTimeMillis() + ".db")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import DB") },
                                onClick = {
                                    showMenu = false
                                    dbImportLauncher.launch(arrayOf("*/*"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Export to CSV") },
                                onClick = {
                                    showMenu = false
                                    csvExportLauncher.launch("transactions_" + System.currentTimeMillis() + ".csv")
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarContainerColor(),
                        titleContentColor = topBarContentColor(),
                        actionIconContentColor = topBarContentColor()
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        val firstSelectedId = selectedAccountIds.firstOrNull() ?: -1L
                        onNavigateToAddTransaction(firstSelectedId, -1L)
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
            item {
                AccountGrid(
                    accounts = accounts,
                    selectedAccountIds = selectedAccountIds,
                    isSelectionMode = isSelectionMode,
                    onAccountClick = { id ->
                        if (isSelectionMode) {
                            viewModel.toggleAccountSelection(id)
                        } else {
                            viewModel.selectAllAccounts()
                            viewModel.toggleAccountSelection(id)
                        }
                    },
                    onAccountLongClick = {
                        isSelectionMode = true
                        viewModel.toggleAccountSelection(it.account.id)
                    },
                    onSelectAllClick = {
                        isSelectionMode = false
                        viewModel.selectAllAccounts()
                    },
                    onAddAccountClick = onNavigateToAddAccount,
                    onSettingsClick = onNavigateToAccountList,
                    onExportCsvClick = {
                        csvExportLauncher.launch("transactions_" + System.currentTimeMillis() + ".csv")
                    }
                )
            }

            item {
                RecentTransactions(
                    transactions = transactions,
                    allAccounts = accounts,
                    onTransactionClick = { onNavigateToAddTransaction(it.accountId, it.id) },
                    onCategoryClick = { showCategoryPickerForTransaction = it },
                    onViewAllClick = { onNavigateToAccountDetail(selectedAccountIds) }
                )
            }

            item {
                SpendingAnalysis(
                    data = spendingByCategory,
                    currencySymbol = currencySymbol,
                    onGoDeeperClick = { onNavigateToCategorySpending(selectedAccountIds) }
                )
            }

            item {
                val totalBalance = effectiveAccounts.sumOf { it.balance }
                BalanceTrendCard(
                    title = "Balance Trend",
                    todayBalance = totalBalance,
                    trendData = balanceTrend,
                    currencySymbol = currencySymbol,
                    onShowMoreClick = { onNavigateToAnalytics(selectedAccountIds, 2) }
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccountGrid(
    accounts: List<AccountWithBalance>,
    selectedAccountIds: Set<Long>,
    isSelectionMode: Boolean,
    onAccountClick: (Long) -> Unit,
    onAccountLongClick: (AccountWithBalance) -> Unit,
    onSelectAllClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportCsvClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        border = themedCardBorder(),
        colors = themedCardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("List of accounts", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onSettingsClick, modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)) {
                    Icon(Icons.Default.Settings, contentDescription = "Manage Accounts", modifier = Modifier.size(28.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            val chunkedAccounts = accounts.chunked(2)
            chunkedAccounts.forEach { rowAccounts ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowAccounts.forEach { account ->
                        SmallBankCard(
                            account = account,
                            isSelected = selectedAccountIds.isEmpty() || selectedAccountIds.contains(account.account.id),
                            onClick = { onAccountClick(account.account.id) },
                            onLongClick = { onAccountLongClick(account) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowAccounts.size == 1) {
                        AddAccountCard(onAddAccountClick, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (accounts.isEmpty() || accounts.size % 2 == 0) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    AddAccountCard(onAddAccountClick, modifier = Modifier.weight(if (accounts.isEmpty()) 1f else 0.5f))
                    if (accounts.isNotEmpty()) {
                        Spacer(modifier = Modifier.weight(0.5f))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSelectAllClick) {
                    Text(if (isSelectionMode) "Done" else "Select all", color = MaterialTheme.colorScheme.primary)
                }
                
                IconButton(onClick = onExportCsvClick) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Export CSV", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmallBankCard(
    account: AccountWithBalance,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = try {
        Color(android.graphics.Color.parseColor(account.account.color))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }
    
    Card(
        modifier = modifier
            .height(72.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .then(if (isSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp)) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = baseColor
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                account.account.name,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 13.sp
            )
            Text(
                formatMoney(account.balance, account.account.currency),
                color = Color.White,
                fontSize = 13.sp,
                maxLines = 2,
                lineHeight = 16.sp,
                overflow = TextOverflow.Visible
            )
        }
    }
}

@Composable
fun AddAccountCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Add account", fontSize = 13.sp)
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpendingAnalysis(
    data: List<CategorySum>,
    currencySymbol: String = "₹",
    onGoDeeperClick: () -> Unit
) {
    val totalSum = data.sumOf { it.total }
    var selectedCategoryValue by remember(data) { mutableStateOf<Pair<String, Double>?>(null) }
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface.toArgb()

    val centerText = remember(totalSum, selectedCategoryValue, currencySymbol) {
        if (selectedCategoryValue != null) {
            selectedCategoryValue!!.first + "\n" + formatMoney(selectedCategoryValue!!.second, currencySymbol)
        } else {
            "Total \n" + formatMoney(totalSum, currencySymbol)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        border = themedCardBorder(),
        colors = themedCardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Expenses structure", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onGoDeeperClick) {
                    Text("Go Deeper")
                }
            }

            if (data.isNotEmpty()) {
                AndroidView(
                    factory = { context ->
                        PieChart(context).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                600
                            )
                            description.isEnabled = false
                            isDrawHoleEnabled = true
                            holeRadius = 58f
                            setHoleColor(android.graphics.Color.TRANSPARENT)
                            legend.isEnabled = false
                            setDrawEntryLabels(false)
                            setCenterTextColor(onSurfaceColor)
                            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                                override fun onValueSelected(e: Entry?, h: Highlight?) {
                                    val entry = e as? PieEntry
                                    if (entry != null) {
                                        selectedCategoryValue = entry.label to entry.value.toDouble()
                                    }
                                }

                                override fun onNothingSelected() {
                                    selectedCategoryValue = null
                                }
                            })
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    update = { pieChart ->
                        val entries = data.map { PieEntry(it.total.toFloat(), it.category) }
                        val dataSet = PieDataSet(entries, "").apply {
                            colors = data.map { item ->
                                val color = CATEGORY_DATA.find { it.name == item.category }?.color ?: Color.Gray
                                color.toArgb()
                            }
                            valueTextColor = android.graphics.Color.WHITE
                            valueTextSize = 12f
                            setDrawValues(false)
                        }
                        pieChart.data = PieData(dataSet)
                        pieChart.centerText = centerText
                        pieChart.setCenterTextColor(onSurfaceColor)
                        pieChart.invalidate()
                    }
                )
            } else {
                Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                    Text("No spending data available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                data.forEach { item ->
                    val catColor = CATEGORY_DATA.find { it.name == item.category }?.color ?: Color.Gray
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(catColor))
                        Spacer(Modifier.width(4.dp))
                        Text(text = item.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RecentTransactions(
    transactions: List<Transaction>,
    allAccounts: List<AccountWithBalance>,
    onTransactionClick: (Transaction) -> Unit,
    onCategoryClick: (Transaction) -> Unit,
    onViewAllClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        border = themedCardBorder(),
        colors = themedCardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transactions", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAllClick) {
                    Text("See More")
                }
            }
            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (transactions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        Text("No transactions yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    repeat(5) { index ->
                        if (index < transactions.size) {
                            val transaction = transactions[index]
                            val account = allAccounts.find { it.account.id == transaction.accountId }
                            TransactionItem(
                                transaction = transaction,
                                accountName = account?.account?.name,
                                onClick = { onTransactionClick(transaction) },
                                onCategoryClick = { onCategoryClick(transaction) }
                            )
                        } else {
                            TransactionPlaceholder()
                        }
                        if (index < 4) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
    }
}

private suspend fun exportDatabase(context: Context, uri: Uri) {
    withContext(Dispatchers.IO) {
        val dbFile = context.getDatabasePath("pocket_ledger_db")
        try {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                FileInputStream(dbFile).use { input ->
                    input.copyTo(output)
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Database exported successfully", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Export failed: " + e.message, Toast.LENGTH_LONG).show()
            }
        }
    }
}

private suspend fun stageAndValidateDatabase(context: Context, uri: Uri): File? {
    return withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "import_stage_${System.currentTimeMillis()}.db")
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Unable to open selected file")
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (tempFile.length() < 100) {
                throw IllegalArgumentException("Selected file is not a valid Pocket Wallet backup")
            }

            val header = ByteArray(16)
            FileInputStream(tempFile).use { fis ->
                if (fis.read(header) < 16) {
                    throw IllegalArgumentException("Selected file is too small")
                }
            }
            val magic = String(header, Charsets.US_ASCII)
            if (!magic.startsWith("SQLite format 3")) {
                throw IllegalArgumentException("Selected file is not a SQLite database")
            }

            SQLiteDatabase.openDatabase(tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                val requiredTables = setOf("accounts", "transactions")
                val foundTables = mutableSetOf<String>()
                db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name IN ('accounts','transactions')",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        foundTables.add(cursor.getString(0))
                    }
                }
                if (!foundTables.containsAll(requiredTables)) {
                    throw IllegalArgumentException("Database is missing Pocket Wallet tables")
                }
            }

            tempFile
        } catch (e: Exception) {
            tempFile.delete()
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            null
        }
    }
}

private suspend fun replaceDatabaseFromStaged(context: Context, stagedFile: File): Boolean {
    return withContext(Dispatchers.IO) {
        val dbFile = context.getDatabasePath("pocket_ledger_db")
        val backupOldFile = File(context.cacheDir, "prev_db_backup_${System.currentTimeMillis()}.db")
        val shmFile = File(dbFile.path + "-shm")
        val walFile = File(dbFile.path + "-wal")
        val journalFile = File(dbFile.path + "-journal")

        try {
            if (dbFile.exists()) {
                dbFile.copyTo(backupOldFile, overwrite = true)
            }
            if (shmFile.exists()) shmFile.delete()
            if (walFile.exists()) walFile.delete()
            if (journalFile.exists()) journalFile.delete()

            FileInputStream(stagedFile).use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }

            context.getSharedPreferences("ledger_prefs", Context.MODE_PRIVATE)
                .edit()
                .remove("selected_account_ids")
                .apply()

            backupOldFile.delete()
            stagedFile.delete()
            true
        } catch (e: Exception) {
            if (backupOldFile.exists()) {
                backupOldFile.copyTo(dbFile, overwrite = true)
                backupOldFile.delete()
            }
            stagedFile.delete()
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            false
        }
    }
}

private fun restartApp(context: Context) {
    val packageManager = context.packageManager
    val intent = packageManager.getLaunchIntentForPackage(context.packageName)
    val componentName = intent?.component
    val mainIntent = Intent.makeRestartActivityTask(componentName)
    context.startActivity(mainIntent)
    exitProcess(0)
}

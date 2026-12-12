package com.solanki.myapplication.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.solanki.myapplication.domain.model.AccountWithBalance
import com.solanki.myapplication.ui.theme.AppThemedBackground
import com.solanki.myapplication.ui.theme.topBarContainerColor
import com.solanki.myapplication.ui.theme.topBarContentColor
import com.solanki.myapplication.ui.viewmodel.HomeViewModel
import java.util.*
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEditAccount: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val accountsWithBalance by viewModel.accountsWithBalance.collectAsState()
    var list by remember { mutableStateOf(accountsWithBalance) }
    var showDeleteConfirm by remember { mutableStateOf<AccountWithBalance?>(null) }
    
    LaunchedEffect(accountsWithBalance) {
        list = accountsWithBalance
    }

    val lazyListState = rememberLazyListState()
    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        list = list.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        viewModel.updateAccountOrder(list)
    }

    if (showDeleteConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Account") },
            text = { Text("Are you sure you want to delete " + showDeleteConfirm!!.account.name + "? All its transactions will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAccount(showDeleteConfirm!!.account)
                    showDeleteConfirm = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") }
            }
        )
    }

    AppThemedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
            TopAppBar(
                title = { Text("Manage Accounts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarContainerColor(),
                    titleContentColor = topBarContentColor(),
                    navigationIconContentColor = topBarContentColor()
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEditAccount(-1L) },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Account")
            }
        }
    ) { padding ->
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            itemsIndexed(list, key = { _, item -> item.account.id }) { index, accountWithBalance ->
                ReorderableItem(reorderableState, key = accountWithBalance.account.id) { isDragging ->
                    val elevation = if (isDragging) 8.dp else 0.dp
                    Surface(
                        shadowElevation = elevation,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        AccountListItem(
                            accountWithBalance = accountWithBalance,
                            onClick = { onNavigateToEditAccount(accountWithBalance.account.id) },
                            onDeleteClick = { showDeleteConfirm = accountWithBalance },
                            modifier = Modifier.draggableHandle()
                        )
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
    }
}

@Composable
fun AccountListItem(
    accountWithBalance: AccountWithBalance,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val account = accountWithBalance.account
    val color = try {
        Color(android.graphics.Color.parseColor(account.color))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    ListItem(
        modifier = Modifier.clickable { onClick() },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(account.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Text(
                text = formatMoney(accountWithBalance.balance, account.currency),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color, shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = account.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Reorder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = modifier
                )
            }
        }
    )
}

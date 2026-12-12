package com.solanki.myapplication.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.solanki.myapplication.data.model.Account
import com.solanki.myapplication.data.model.Transaction
import com.solanki.myapplication.data.model.TransactionType
import com.solanki.myapplication.data.model.Template
import com.solanki.myapplication.domain.repository.PocketLedgerRepository
import com.solanki.myapplication.util.DataUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject

sealed class CalculatorEvent {
    data class Number(val number: Int) : CalculatorEvent()
    object Decimal : CalculatorEvent()
    object Clear : CalculatorEvent()
    object Delete : CalculatorEvent()
}

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val repository: PocketLedgerRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val transactionId: Long = savedStateHandle.get<Long>("transactionId") ?: -1L
    private val initialAccountId: Long = savedStateHandle.get<Long>("accountId") ?: -1L

    private val _amountStr = mutableStateOf("0")
    val amountStr: State<String> = _amountStr

    private val _transactionType = mutableStateOf(TransactionType.EXPENSE)
    val transactionType: State<TransactionType> = _transactionType

    private val _selectedAccount = mutableStateOf<Account?>(null)
    val selectedAccount: State<Account?> = _selectedAccount

    private val _allAccounts = mutableStateOf<List<Account>>(emptyList())
    val allAccounts: State<List<Account>> = _allAccounts

    private val _category = mutableStateOf("Food")
    val category: State<String> = _category

    private val _parentCategory = mutableStateOf<String?>("Food")
    val parentCategory: State<String?> = _parentCategory

    private val _note = mutableStateOf(TextFieldValue(""))
    val note: State<TextFieldValue> = _note

    private val _date = mutableStateOf(System.currentTimeMillis())
    val date: State<Long> = _date

    private val _templates = mutableStateOf<List<Template>>(emptyList())
    val templates: State<List<Template>> = _templates

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    // For Transfer
    private val _targetAccount = mutableStateOf<Account?>(null)
    val targetAccount: State<Account?> = _targetAccount

    // Suggestions logic
    private val _suggestions = mutableStateOf<List<String>>(emptyList())
    val suggestions: State<List<String>> = _suggestions
    
    private var historicalNotes: List<String> = emptyList()
    private var hasInitialized = false
    private var editingTransaction: Transaction? = null
    private var editingTransferGroupId: String? = null

    private fun formatEditableAmount(amount: Double): String {
        val bd = BigDecimal.valueOf(amount).stripTrailingZeros()
        return bd.toPlainString()
    }

    init {
        viewModelScope.launch {
            repository.getAllAccounts().collect { accounts ->
                _allAccounts.value = accounts

                if (!hasInitialized) {
                    hasInitialized = true
                    if (transactionId != -1L) {
                        repository.getTransactionById(transactionId)?.let { trans ->
                            editingTransaction = trans
                            editingTransferGroupId = trans.transferGroupId
                            _amountStr.value = formatEditableAmount(trans.amount)
                            _note.value = TextFieldValue(trans.notes)
                            _date.value = trans.date
                            _category.value = trans.category
                            _parentCategory.value = trans.parentCategory ?: DataUtils.findMainCategory(trans.category)

                            val groupId = trans.transferGroupId
                            if (groupId != null) {
                                val pair = repository.getTransactionsByTransferGroup(groupId)
                                val outgoing = pair.find { it.type == TransactionType.EXPENSE } ?: trans
                                val incoming = pair.find { it.type == TransactionType.INCOME }
                                _transactionType.value = TransactionType.TRANSFER
                                _selectedAccount.value = accounts.find { it.id == outgoing.accountId }
                                _targetAccount.value = incoming?.let { inc -> accounts.find { it.id == inc.accountId } }
                            } else {
                                _transactionType.value = trans.type
                                _selectedAccount.value = accounts.find { it.id == trans.accountId }
                            }
                        }
                    } else {
                        _selectedAccount.value = accounts.find { it.id == initialAccountId } ?: accounts.firstOrNull()
                    }
                } else {
                    // Keep selected/target accounts aligned with updated account objects if edited
                    _selectedAccount.value?.let { current ->
                        _selectedAccount.value = accounts.find { it.id == current.id } ?: _selectedAccount.value
                    }
                    _targetAccount.value?.let { target ->
                        _targetAccount.value = accounts.find { it.id == target.id } ?: _targetAccount.value
                    }
                }
            }
        }

        // Collect historical notes reactively
        viewModelScope.launch {
            repository.getAllTransactionNotes().collect { notes ->
                historicalNotes = notes.filter { it.isNotBlank() }.distinct()
                updateSuggestions(_note.value.text)
            }
        }

        // Collect templates
        viewModelScope.launch {
            repository.getAllTemplates().collect { templates ->
                _templates.value = templates
            }
        }
    }

    fun applyTemplate(template: Template) {
        _transactionType.value = template.type
        template.amount?.let { _amountStr.value = formatEditableAmount(it) }
        template.category?.let {
            _category.value = it
            _parentCategory.value = template.parentCategory ?: DataUtils.findMainCategory(it)
        }
        template.note?.let { _note.value = TextFieldValue(it) }
        template.accountId?.let { id ->
            _allAccounts.value.find { it.id == id }?.let { _selectedAccount.value = it }
        }
    }

    fun saveAsTemplate(name: String) {
        viewModelScope.launch {
            val template = Template(
                name = name,
                type = _transactionType.value,
                amount = _amountStr.value.toDoubleOrNull(),
                category = _category.value,
                note = _note.value.text,
                accountId = _selectedAccount.value?.id,
                parentCategory = _parentCategory.value
            )
            repository.insertTemplate(template)
            _eventFlow.emit(UiEvent.ShowSnackbar("Template '$name' saved"))
        }
    }

    fun deleteTemplate(template: Template) {
        viewModelScope.launch {
            repository.deleteTemplate(template)
        }
    }

    fun onAmountChange(amount: String) {
        val filtered = amount.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            _amountStr.value = if (filtered.isEmpty()) "0" else filtered
        }
    }

    fun onTransactionTypeChange(type: TransactionType) {
        _transactionType.value = type
        if (type == TransactionType.TRANSFER && _targetAccount.value == null) {
            _targetAccount.value = _allAccounts.value.firstOrNull { it.id != _selectedAccount.value?.id }
        }
    }

    fun onAccountChange(account: Account) {
        _selectedAccount.value = account
        if (_transactionType.value == TransactionType.TRANSFER && _targetAccount.value?.id == account.id) {
            _targetAccount.value = _allAccounts.value.firstOrNull { it.id != account.id }
        }
    }
    
    fun onTargetAccountChange(account: Account) {
        if (account.id == _selectedAccount.value?.id) {
            viewModelScope.launch {
                _eventFlow.emit(UiEvent.ShowSnackbar("Source and target accounts cannot be the same"))
            }
            return
        }
        _targetAccount.value = account
    }

    fun onCategoryChange(category: String, mainCategory: String? = null) {
        _category.value = category
        _parentCategory.value = mainCategory ?: DataUtils.findMainCategory(category)
    }

    fun onNoteChange(note: TextFieldValue) {
        _note.value = note
        updateSuggestions(note.text)
    }

    private fun updateSuggestions(input: String) {
        val trimmedInput = input.trim()
        if (trimmedInput.length >= 3) {
            val lowerInput = trimmedInput.lowercase()
            _suggestions.value = historicalNotes.filter { note ->
                val lowerNote = note.lowercase()
                lowerNote.contains(lowerInput) && lowerNote != lowerInput
            }.sortedBy { 
                !it.lowercase().startsWith(lowerInput)
            }.take(5)
        } else {
            _suggestions.value = emptyList()
        }
    }

    fun onSuggestionClick(suggestion: String) {
        _note.value = TextFieldValue(
            text = suggestion,
            selection = TextRange(suggestion.length)
        )
        _suggestions.value = emptyList()
    }
    
    fun clearSuggestions() {
        _suggestions.value = emptyList()
    }

    fun onDateChange(timestamp: Long) {
        _date.value = timestamp
    }

    fun deleteTransaction() {
        viewModelScope.launch {
            if (transactionId != -1L) {
                repository.getTransactionById(transactionId)?.let {
                    repository.deleteTransaction(it)
                    _eventFlow.emit(UiEvent.SaveComplete)
                }
            }
        }
    }

    fun saveTransaction() {
        viewModelScope.launch {
            val amount = _amountStr.value.toDoubleOrNull()
            if (amount == null || amount <= 0.0) {
                _eventFlow.emit(UiEvent.ShowSnackbar("Amount must be greater than zero"))
                return@launch
            }

            val currentAcc = _selectedAccount.value
            if (currentAcc == null) {
                _eventFlow.emit(UiEvent.ShowSnackbar("Please create or select an account first"))
                return@launch
            }

            val now = System.currentTimeMillis()
            val createdAt = editingTransaction?.createdAt ?: now

            if (_transactionType.value == TransactionType.TRANSFER) {
                if (_allAccounts.value.size < 2) {
                    _eventFlow.emit(UiEvent.ShowSnackbar("You need at least 2 accounts for a transfer"))
                    return@launch
                }
                val targetAcc = _targetAccount.value
                if (targetAcc == null) {
                    _eventFlow.emit(UiEvent.ShowSnackbar("Please select a target account"))
                    return@launch
                }
                if (targetAcc.id == currentAcc.id) {
                    _eventFlow.emit(UiEvent.ShowSnackbar("Source and target accounts cannot be the same"))
                    return@launch
                }

                val groupId = editingTransferGroupId ?: UUID.randomUUID().toString()
                // If converting an existing non-transfer transaction into a transfer, remove the old single row first
                if (transactionId != -1L && editingTransferGroupId == null) {
                    editingTransaction?.let { repository.deleteTransaction(it) }
                }

                val outgoing = Transaction(
                    accountId = currentAcc.id,
                    type = TransactionType.EXPENSE,
                    amount = amount,
                    currency = currentAcc.currency,
                    category = "Transfer",
                    title = "Transfer to ${targetAcc.name}",
                    notes = _note.value.text,
                    date = _date.value,
                    time = _date.value,
                    createdAt = createdAt,
                    updatedAt = now,
                    transferGroupId = groupId
                )
                val incoming = Transaction(
                    accountId = targetAcc.id,
                    type = TransactionType.INCOME,
                    amount = amount,
                    currency = targetAcc.currency,
                    category = "Transfer",
                    title = "Transfer from ${currentAcc.name}",
                    notes = _note.value.text,
                    date = _date.value,
                    time = _date.value,
                    createdAt = createdAt,
                    updatedAt = now,
                    transferGroupId = groupId
                )
                repository.saveTransferGroup(editingTransferGroupId, listOf(outgoing, incoming))
            } else {
                // If switching an existing transfer back to INCOME/EXPENSE, remove the old transfer pair cleanly
                val oldGroupId = editingTransferGroupId
                if (oldGroupId != null) {
                    editingTransaction?.let { repository.deleteTransaction(it) }
                }

                val resolvedParent = _parentCategory.value ?: DataUtils.findMainCategory(_category.value)
                repository.insertTransaction(
                    Transaction(
                        id = if (transactionId != -1L && oldGroupId == null) transactionId else 0,
                        accountId = currentAcc.id,
                        type = _transactionType.value,
                        amount = amount,
                        currency = currentAcc.currency,
                        category = _category.value,
                        title = _category.value,
                        notes = _note.value.text,
                        date = _date.value,
                        time = _date.value,
                        createdAt = createdAt,
                        updatedAt = now,
                        parentCategory = resolvedParent
                    )
                )
            }
            _eventFlow.emit(UiEvent.SaveComplete)
        }
    }

    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
        object SaveComplete : UiEvent()
    }
}

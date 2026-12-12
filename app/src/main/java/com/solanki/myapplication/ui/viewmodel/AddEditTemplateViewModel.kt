package com.solanki.myapplication.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.solanki.myapplication.data.model.Account
import com.solanki.myapplication.data.model.Template
import com.solanki.myapplication.data.model.TransactionType
import com.solanki.myapplication.domain.repository.PocketLedgerRepository
import com.solanki.myapplication.util.DataUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class AddEditTemplateViewModel @Inject constructor(
    private val repository: PocketLedgerRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val templateId: Long = savedStateHandle.get<Long>("templateId") ?: -1L

    private val _name = mutableStateOf("")
    val name: State<String> = _name

    private val _amount = mutableStateOf("")
    val amount: State<String> = _amount

    private val _type = mutableStateOf(TransactionType.EXPENSE)
    val type: State<TransactionType> = _type

    private val _category = mutableStateOf("Food")
    val category: State<String> = _category

    private val _parentCategory = mutableStateOf<String?>("Food")
    val parentCategory: State<String?> = _parentCategory

    private val _note = mutableStateOf("")
    val note: State<String> = _note

    private val _selectedAccount = mutableStateOf<Account?>(null)
    val selectedAccount: State<Account?> = _selectedAccount

    private val _allAccounts = mutableStateOf<List<Account>>(emptyList())
    val allAccounts: State<List<Account>> = _allAccounts

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var loadedTemplate: Template? = null
    private var hasInitialized = false

    init {
        viewModelScope.launch {
            repository.getAllAccounts().collect { accounts ->
                _allAccounts.value = accounts

                if (!hasInitialized) {
                    hasInitialized = true
                    if (templateId != -1L) {
                        repository.getTemplateById(templateId)?.let { tmpl ->
                            loadedTemplate = tmpl
                            _name.value = tmpl.name
                            _type.value = if (tmpl.type == TransactionType.TRANSFER) TransactionType.EXPENSE else tmpl.type
                            _amount.value = tmpl.amount?.let { BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() } ?: ""
                            _category.value = tmpl.category ?: "Food"
                            _parentCategory.value = tmpl.parentCategory ?: tmpl.category?.let { DataUtils.findMainCategory(it) }
                            _note.value = tmpl.note ?: ""
                            _selectedAccount.value = tmpl.accountId?.let { id -> accounts.find { it.id == id } }
                        }
                    }
                }
            }
        }
    }

    fun onNameChange(name: String) { _name.value = name }
    fun onAmountChange(amount: String) {
        val filtered = amount.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            _amount.value = filtered
        }
    }
    fun onTypeChange(type: TransactionType) { _type.value = type }
    fun onCategoryChange(category: String, mainCategory: String? = null) {
        _category.value = category
        _parentCategory.value = mainCategory ?: DataUtils.findMainCategory(category)
    }
    fun onNoteChange(note: String) { _note.value = note }
    fun onAccountChange(account: Account) { _selectedAccount.value = account }

    fun saveTemplate() {
        if (_name.value.isBlank()) {
            viewModelScope.launch { _eventFlow.emit(UiEvent.ShowSnackbar("Template name is required")) }
            return
        }

        val amountValue = if (_amount.value.isBlank()) null else {
            _amount.value.toDoubleOrNull() ?: run {
                viewModelScope.launch { _eventFlow.emit(UiEvent.ShowSnackbar("Invalid amount")) }
                return
            }
        }

        viewModelScope.launch {
            val existing = loadedTemplate
            val template = Template(
                id = existing?.id ?: 0,
                name = _name.value.trim(),
                type = _type.value,
                amount = amountValue,
                category = _category.value,
                note = _note.value,
                accountId = _selectedAccount.value?.id,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                parentCategory = _parentCategory.value ?: DataUtils.findMainCategory(_category.value)
            )
            if (existing != null) {
                repository.updateTemplate(template)
            } else {
                repository.insertTemplate(template)
            }
            _eventFlow.emit(UiEvent.SaveComplete)
        }
    }

    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
        object SaveComplete : UiEvent()
    }
}

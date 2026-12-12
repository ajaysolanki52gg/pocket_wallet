package com.solanki.myapplication

import com.solanki.myapplication.data.model.Account
import com.solanki.myapplication.data.model.CategorySum
import com.solanki.myapplication.data.model.Transaction
import com.solanki.myapplication.data.model.TransactionType
import com.solanki.myapplication.domain.model.AccountWithBalance
import com.solanki.myapplication.util.DataUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class DataUtilsTest {

    @Test
    fun groupSubcategoriesToMain_respectsExplicitParentCategory() {
        val sums = listOf(
            CategorySum(category = "Maintenance", total = 500.0, parentCategory = "Vehicle"),
            CategorySum(category = "Maintenance", total = 300.0, parentCategory = "Housing"),
            CategorySum(category = "Insurance", total = 1200.0, parentCategory = "Health"),
            CategorySum(category = "Restaurant", total = 200.0, parentCategory = null)
        )

        val grouped = DataUtils.groupSubcategoriesToMain(sums).associateBy { it.category }

        assertEquals(500.0, grouped["Vehicle"]?.total ?: 0.0, 0.001)
        assertEquals(300.0, grouped["Housing"]?.total ?: 0.0, 0.001)
        assertEquals(1200.0, grouped["Health"]?.total ?: 0.0, 0.001)
        assertEquals(200.0, grouped["Food"]?.total ?: 0.0, 0.001)
    }

    @Test
    fun calculateBalanceTrend_keepsLatestBalanceForSameTimestamp() {
        val account = Account(
            id = 1L,
            name = "Main",
            color = "#FF1D4ED8",
            currency = "₹",
            initialBalance = 1000.0
        )
        val accounts = listOf(AccountWithBalance(account, 1300.0))
        val ts = 1_700_000_000_000L
        val transactions = listOf(
            Transaction(
                id = 1L,
                accountId = 1L,
                type = TransactionType.EXPENSE,
                amount = 200.0,
                currency = "₹",
                category = "Food",
                title = "Food",
                notes = "",
                date = ts,
                time = ts
            ),
            Transaction(
                id = 2L,
                accountId = 1L,
                type = TransactionType.INCOME,
                amount = 500.0,
                currency = "₹",
                category = "Salary",
                title = "Salary",
                notes = "",
                date = ts,
                time = ts + 1
            )
        )

        val trend = DataUtils.calculateBalanceTrend(
            selectedAccounts = accounts,
            allTransactions = transactions,
            since = ts - 86_400_000L,
            until = ts + 86_400_000L
        )

        val pointAtTs = trend.first { it.first == ts }
        assertEquals(1300.0, pointAtTs.second, 0.001)
    }
}

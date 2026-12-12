package com.solanki.myapplication.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Analytics : Screen("analytics/{accountIds}/{initialPage}") {
        fun createRoute(accountIds: Set<Long> = emptySet(), initialPage: Int = 0): String {
            val idsArg = if (accountIds.isEmpty()) "all" else accountIds.joinToString(",")
            return "analytics/$idsArg/$initialPage"
        }

        fun createRoute(accountId: Long, initialPage: Int = 0): String {
            val idsArg = if (accountId == -1L) "all" else accountId.toString()
            return "analytics/$idsArg/$initialPage"
        }
    }
    object AddEditAccount : Screen("add_edit_account?accountId={accountId}") {
        fun createRoute(accountId: Long = -1L) = "add_edit_account?accountId=$accountId"
    }
    object AddEditTransaction : Screen("add_edit_transaction/{accountId}?transactionId={transactionId}") {
        fun createRoute(accountId: Long, transactionId: Long = -1L) = 
            "add_edit_transaction/$accountId?transactionId=$transactionId"
    }
    object AccountList : Screen("account_list")
    object AddEditTemplate : Screen("add_edit_template?templateId={templateId}") {
        fun createRoute(templateId: Long = -1L) = "add_edit_template?templateId=$templateId"
    }
}

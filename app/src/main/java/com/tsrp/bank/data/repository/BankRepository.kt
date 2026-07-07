package com.tsrp.bank.data.repository

import com.tsrp.bank.data.local.dao.AccountDao
import com.tsrp.bank.data.local.dao.BeneficiaryDao
import com.tsrp.bank.data.local.dao.CardDao
import com.tsrp.bank.data.local.dao.NotificationDao
import com.tsrp.bank.data.local.dao.TransactionDao
import com.tsrp.bank.data.local.entity.AccountEntity
import com.tsrp.bank.data.local.entity.AccountType
import com.tsrp.bank.data.local.entity.BeneficiaryEntity
import com.tsrp.bank.data.local.entity.CardEntity
import com.tsrp.bank.data.local.entity.NotificationEntity
import com.tsrp.bank.data.local.entity.NotificationType
import com.tsrp.bank.data.local.entity.TransactionCategory
import com.tsrp.bank.data.local.entity.TransactionEntity
import com.tsrp.bank.data.local.entity.TransactionType
import com.tsrp.bank.data.local.SettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BankRepository @Inject constructor(
    private val accountDao: AccountDao,
    private val cardDao: CardDao,
    private val txDao: TransactionDao,
    private val beneficiaryDao: BeneficiaryDao,
    private val notificationDao: NotificationDao,
    private val settings: SettingsStore,
) {

    private suspend fun me(): String =
        settings.loggedInUser.first() ?: error("No logged-in user")

    suspend fun seedIfNeeded() {
        val u = me()
        if (accountDao.listForUser(u).isEmpty()) {
            val current = AccountEntity(
                accountNumber = "TS-1000-0001",
                ownerUsername = u, type = AccountType.CURRENT, label = "Current Account",
                balance = 18_450.75, iban = "SA0380000000608010167519"
            )
            val savings = AccountEntity(
                accountNumber = "TS-1000-0002",
                ownerUsername = u, type = AccountType.SAVINGS, label = "Savings Account",
                balance = 42_300.00, iban = "SA0380000000608010167520"
            )
            accountDao.upsertAll(listOf(current, savings))

            cardDao.upsertAll(
                listOf(
                    CardEntity(
                        cardId = "CARD-V-1", ownerUsername = u,
                        holderName = "Ahmed Al-Faisal",
                        brand = "VISA", maskedNumber = "**** **** **** 4521",
                        expiry = "08/29", cvv = "***", isVirtual = true,
                        colorHex = 0xFF19376D
                    ),
                    CardEntity(
                        cardId = "CARD-P-1", ownerUsername = u,
                        holderName = "Ahmed Al-Faisal",
                        brand = "MASTERCARD", maskedNumber = "**** **** **** 9917",
                        expiry = "11/27", cvv = "***", isVirtual = false,
                        colorHex = 0xFF0B2447
                    )
                )
            )

            val now = System.currentTimeMillis()
            txDao.insertAll(
                listOf(
                    TransactionEntity(
                        ownerUsername = u, accountNumber = current.accountNumber,
                        title = "Salary", category = TransactionCategory.SALARY,
                        type = TransactionType.CREDIT, amount = 12_500.0, timestamp = now - 1L * 24 * 3600 * 1000
                    ),
                    TransactionEntity(
                        ownerUsername = u, accountNumber = current.accountNumber,
                        title = "Grocery", category = TransactionCategory.GROCERY,
                        type = TransactionType.DEBIT, amount = 215.40, timestamp = now - 2L * 24 * 3600 * 1000
                    ),
                    TransactionEntity(
                        ownerUsername = u, accountNumber = savings.accountNumber,
                        title = "Transfer In", category = TransactionCategory.TRANSFER_IN,
                        type = TransactionType.CREDIT, amount = 800.0, timestamp = now - 3L * 24 * 3600 * 1000
                    ),
                    TransactionEntity(
                        ownerUsername = u, accountNumber = current.accountNumber,
                        title = "Bill Payment", category = TransactionCategory.BILL_PAYMENT,
                        type = TransactionType.DEBIT, amount = 320.0, timestamp = now - 4L * 24 * 3600 * 1000
                    ),
                    TransactionEntity(
                        ownerUsername = u, accountNumber = current.accountNumber,
                        title = "Transfer Out", category = TransactionCategory.TRANSFER_OUT,
                        type = TransactionType.DEBIT, amount = 150.0, timestamp = now - 5L * 24 * 3600 * 1000
                    ),
                )
            )

            notificationDao.insertAll(
                listOf(
                    NotificationEntity(
                        ownerUsername = u, title = "Transfer Successful",
                        body = "You sent 150.00 USD to Mahmoud S.",
                        type = NotificationType.TRANSFER, timestamp = now - 3600_000
                    ),
                    NotificationEntity(
                        ownerUsername = u, title = "Salary Received",
                        body = "Your monthly salary of 12,500.00 USD has been credited.",
                        type = NotificationType.SYSTEM, timestamp = now - 86_400_000
                    ),
                    NotificationEntity(
                        ownerUsername = u, title = "Login from new device",
                        body = "A sign-in was detected from Riyadh, KSA.",
                        type = NotificationType.SECURITY, timestamp = now - 172_800_000
                    ),
                )
            )
        }
    }

    fun observeAccounts(): Flow<List<AccountEntity>> =
        kotlinx.coroutines.flow.flow { emit(accountDao.listForUser(me())) }

    fun observeAccountsFor(username: String): Flow<List<AccountEntity>> =
        accountDao.observeForUser(username)

    fun observeCardsFor(username: String): Flow<List<CardEntity>> =
        cardDao.observeForUser(username)

    fun observeTransactionsFor(username: String): Flow<List<TransactionEntity>> =
        txDao.observeForUser(username)

    fun observeTransactionsForAccount(username: String, account: String): Flow<List<TransactionEntity>> =
        txDao.observeForAccount(username, account)

    fun observeBeneficiariesFor(username: String): Flow<List<BeneficiaryEntity>> =
        beneficiaryDao.observeForUser(username)

    fun observeNotificationsFor(username: String): Flow<List<NotificationEntity>> =
        notificationDao.observeForUser(username)

    suspend fun totalBalance(username: String): Double {
        val list = accountDao.listForUser(username)
        return list.sumOf { it.balance }
    }

    suspend fun setCardFrozen(cardId: String, frozen: Boolean) =
        cardDao.setFrozen(cardId, frozen)

    suspend fun saveBeneficiary(name: String, accountNumber: String, bankName: String, nickname: String?) {
        val u = me()
        beneficiaryDao.upsert(
            BeneficiaryEntity(
                ownerUsername = u, name = name, accountNumber = accountNumber,
                bankName = bankName, nickname = nickname
            )
        )
    }

    suspend fun deleteBeneficiary(b: BeneficiaryEntity) = beneficiaryDao.delete(b)

    /**
     * Performs a local transfer between two accounts. Updates balances,
     * inserts two transaction records, and emits a notification.
     */
    suspend fun transfer(
        fromAccount: String,
        toAccount: String,
        amount: Double,
        note: String?,
        saveBeneficiary: Boolean,
        beneficiaryName: String?,
    ): Boolean {
        val u = me()
        val from = accountDao.findByNumber(fromAccount) ?: return false
        if (from.balance < amount) return false
        val to = accountDao.findByNumber(toAccount) ?: return false

        accountDao.updateBalance(from.accountNumber, from.balance - amount)
        accountDao.updateBalance(to.accountNumber, to.balance + amount)

        val now = System.currentTimeMillis()
        txDao.insert(
            TransactionEntity(
                ownerUsername = u, accountNumber = from.accountNumber,
                title = "Transfer Out", category = TransactionCategory.TRANSFER_OUT,
                type = TransactionType.DEBIT, amount = amount, timestamp = now,
                counterparty = beneficiaryName ?: to.label, note = note
            )
        )
        txDao.insert(
            TransactionEntity(
                ownerUsername = u, accountNumber = to.accountNumber,
                title = "Transfer In", category = TransactionCategory.TRANSFER_IN,
                type = TransactionType.CREDIT, amount = amount, timestamp = now,
                counterparty = from.label, note = note
            )
        )
        notificationDao.insertAll(
            listOf(
                NotificationEntity(
                    ownerUsername = u, title = "Transfer Successful",
                    body = "You sent ${amount} ${from.currency} to ${beneficiaryName ?: to.label}.",
                    type = NotificationType.TRANSFER, timestamp = now
                )
            )
        )

        if (saveBeneficiary && beneficiaryName != null) {
            saveBeneficiary(
                name = beneficiaryName,
                accountNumber = to.accountNumber,
                bankName = "TS-RP Bank",
                nickname = null
            )
        }
        return true
    }

    suspend fun markAllNotificationsRead(username: String) =
        notificationDao.markAllRead(username)
}
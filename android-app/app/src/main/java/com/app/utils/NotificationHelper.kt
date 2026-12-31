package com.app.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.app.MainActivity
import com.app.R
import com.app.data.local.dao.NotificationDao
import com.app.data.local.entity.NotificationEntity
import com.app.data.sms.MerchantNormalizer
import com.app.data.sms.NotificationActionReceiver
import com.app.data.sms.TransactionCategoryClassifier
import com.app.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper for creating, deduplicating, grouping, and displaying local notifications.
 * Uses a monochrome vector small icon, clean emoji-free copy, notification groups,
 * and cooldown-based deduplication to keep the shade calm and high-signal.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val notificationDao: NotificationDao,
    private val classifier: TransactionCategoryClassifier,
    @param:ApplicationScope private val scope: CoroutineScope
) {
    private val notificationManager = NotificationManagerCompat.from(context)
    private val dedupPrefs = context.getSharedPreferences(PREFS_DEDUP, Context.MODE_PRIVATE)

    init {
        createChannels()
    }

    /**
     * Create all notification channels (required for Android 8.0+).
     */
    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_BUDGET_ALERTS,
                    "Budget & Security Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "High-priority alerts for budget overruns, unusual charges, mandates, and scam protection"
                },
                NotificationChannel(
                    CHANNEL_GOALS,
                    "Savings Goals",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Goal milestones and progress updates"
                },
                NotificationChannel(
                    CHANNEL_AI_INSIGHTS,
                    "Financial Insights",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Smart summaries, payday blueprints, and split reconciliations"
                },
                NotificationChannel(
                    CHANNEL_GENERAL,
                    "Sync & General",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Background ledger sync status and quiet updates"
                },
                NotificationChannel(
                    CHANNEL_TRANSACTIONS,
                    "Transactions",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Detected expenses, income credits, and refund reconciliations"
                }
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            channels.forEach { manager?.createNotificationChannel(it) }
        }
    }

    /**
     * Persistent cooldown guard to prevent duplicate/spammy notifications.
     */
    private fun shouldPost(dedupKey: String, cooldownMs: Long): Boolean {
        val now = System.currentTimeMillis()
        val lastPosted = dedupPrefs.getLong(dedupKey, 0L)
        if (lastPosted > 0L && (now - lastPosted) < cooldownMs) {
            return false
        }
        val editor = dedupPrefs.edit()
        val all = dedupPrefs.all
        if (all.size > MAX_DEDUP_ENTRIES) {
            val cutoff = now - (7 * 24 * 60 * 60 * 1000L)
            all.forEach { (k, v) ->
                if ((v as? Long ?: 0L) < cutoff) editor.remove(k)
            }
        }
        editor.putLong(dedupKey, now).apply()
        return true
    }

    private fun safeIdOffset(value: String): Int = value.hashCode() and 0x7FFF

    private fun postGroupSummary(channelId: String, groupKey: String, summaryId: Int, label: String) {
        try {
            val summary = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_stat_budgi)
                .setColor(BRAND_COLOR_PRIMARY)
                .setContentTitle("BudGi")
                .setContentText(label)
                .setGroup(groupKey)
                .setGroupSummary(true)
                .setSilent(true)
                .setAutoCancel(true)
                .setContentIntent(getLaunchPendingIntent("dashboard"))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
            notificationManager.notify(summaryId, summary)
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Helper to create a PendingIntent opening MainActivity and optionally routing to a specific destination.
     */
    private fun getLaunchPendingIntent(destinationRoute: String? = null): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (destinationRoute != null) {
                data = Uri.parse("budgi://$destinationRoute")
            }
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(
            context,
            destinationRoute?.hashCode() ?: 0,
            intent,
            flags
        )
    }

    /**
     * Check if notification permission is granted (for Android 13+).
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    /**
     * Show a budget exceeded notification.
     */
    fun showBudgetExceeded(category: String, spent: Double, limit: Double) {
        if (!hasNotificationPermission()) return
        if (category.isBlank() || limit <= 0.0 || spent <= limit) return
        if (!shouldPost("budget_exceeded_${category.lowercase()}_${spent.toInt() / 100}", COOLDOWN_BUDGET_MS)) return

        val percentUsed = ((spent / limit) * 100).toInt()
        val overage = spent - limit
        val title = "Budget exceeded: $category"
        val shortContent = "₹${"%,.0f".format(spent)} of ₹${"%,.0f".format(limit)} ($percentUsed%)"
        val detailBody = "You are ₹${"%,.0f".format(overage)} over your monthly $category budget.\nSpent: ₹${"%,.0f".format(spent)} / ₹${"%,.0f".format(limit)} ($percentUsed% used)."

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_ALERT)
            .setContentTitle(title)
            .setSubText("Budget Alert")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setGroup(GROUP_KEY_BUDGI_ALERTS)
            .setContentIntent(getLaunchPendingIntent("budget"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(NOTIFY_ID_BUDGET + safeIdOffset(category), notification)
            postGroupSummary(CHANNEL_BUDGET_ALERTS, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "budget",
                        title = title,
                        body = detailBody,
                        type = "budget_exceeded",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Show a general alert notification.
     */
    fun showAlert(type: String, message: String) {
        if (!hasNotificationPermission() || message.isBlank()) return
        if (!shouldPost("alert_${type}_${message.hashCode()}", COOLDOWN_ALERT_MS)) return

        val (title, subText, channel, route, iconStr, colorInt) = when (type) {
            "budget_warning" -> Tuple6("Budget threshold reached", "Budget Monitor", CHANNEL_BUDGET_ALERTS, "budget", "budget", BRAND_COLOR_WARNING)
            "budget_exceeded" -> Tuple6("Monthly budget exceeded", "Budget Alert", CHANNEL_BUDGET_ALERTS, "budget", "budget", BRAND_COLOR_ALERT)
            "goal_completed" -> Tuple6("Goal reached", "Savings Goal", CHANNEL_GOALS, "goals", "goal", BRAND_COLOR_SUCCESS)
            "goal_reminder" -> Tuple6("Goal check-in", "Savings Goal", CHANNEL_GOALS, "goals", "goal", BRAND_COLOR_PRIMARY)
            "ai_insight" -> Tuple6("Spending insight", "BudGi Insights", CHANNEL_AI_INSIGHTS, "insights", "insight", BRAND_COLOR_PRIMARY)
            "weekly_summary" -> Tuple6("Weekly financial summary", "BudGi Insights", CHANNEL_AI_INSIGHTS, "insights", "insight", BRAND_COLOR_PRIMARY)
            "smishing_alert" -> Tuple6("Suspicious SMS detected", "Security Shield", CHANNEL_BUDGET_ALERTS, "profile_security", "security", BRAND_COLOR_ALERT)
            else -> Tuple6("BudGi update", "BudGi", CHANNEL_GENERAL, "dashboard", "general", BRAND_COLOR_PRIMARY)
        }

        val notifId = NOTIFY_ID_ALERT + safeIdOffset("${type}_${message}")
        val isAlertGroup = channel == CHANNEL_BUDGET_ALERTS

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(colorInt)
            .setContentTitle(title)
            .setSubText(subText)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setGroup(if (isAlertGroup) GROUP_KEY_BUDGI_ALERTS else GROUP_KEY_BUDGI_INSIGHTS)
            .setContentIntent(getLaunchPendingIntent(route))
            .setPriority(if (isAlertGroup) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(notifId, notification)
            if (isAlertGroup) {
                postGroupSummary(channel, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            }
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = iconStr,
                        title = title,
                        body = message,
                        type = type,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Show a transaction notification with 1-tap categorization for unlearned expenses.
     * Learned merchants and credits post quietly so the shade stays calm.
     */
    fun showTransactionAdded(
        merchant: String,
        amount: Double,
        type: String,
        transactionId: Long = 0L,
        upiId: String? = null,
        category: String = "Others",
        categorySource: String = "Rule",
        normalizedMerchant: String? = null
    ) {
        if (!hasNotificationPermission() || amount <= 0.0) return

        val isExpense = type.equals("expense", ignoreCase = true) || type.equals("debit", ignoreCase = true)
        val formattedAmount = "₹${"%,.2f".format(amount)}"
        val cleanMerchant = MerchantNormalizer.extractFriendlyName(merchant, upiId)
        val dedupKey = if (transactionId > 0L) {
            "tx_id_$transactionId"
        } else {
            "tx_${normalizedMerchant ?: cleanMerchant.lowercase()}_${type}_${amount.toInt()}"
        }
        if (!shouldPost(dedupKey, COOLDOWN_TX_MS)) return

        val notifId = NOTIFY_ID_TRANSACTION + safeIdOffset("${cleanMerchant}_${amount.toInt()}_$transactionId")
        val channelLabel = if (!upiId.isNullOrBlank()) "UPI" else "Account"

        val builder = NotificationCompat.Builder(context, CHANNEL_TRANSACTIONS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(if (isExpense) BRAND_COLOR_PRIMARY else BRAND_COLOR_SUCCESS)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setGroup(GROUP_KEY_BUDGI_TX)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .setContentIntent(getLaunchPendingIntent("transactions"))

        val historyTitle: String
        val historyBody: String

        if (isExpense) {
            val isLearned = categorySource.equals("UserLearned", ignoreCase = true)
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            historyTitle = "Spent $formattedAmount"
            historyBody = "$formattedAmount paid to $cleanMerchant • $category"

            if (isLearned) {
                // Known vendor: quiet passive confirmation with lightweight Change shortcut
                val title = "$formattedAmount to $cleanMerchant"
                val body = "Auto-categorized as $category based on your history."

                builder.setContentTitle(title)
                    .setSubText("Auto-tagged • $category")
                    .setContentText(category)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setSilent(true)
                    .setPriority(NotificationCompat.PRIORITY_LOW)

                val editIntent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse("budgi://transactions")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val editPending = PendingIntent.getActivity(
                    context,
                    notifId + 2,
                    editIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(R.drawable.ic_notif_edit, "Change", editPending)
            } else {
                // Unlearned vendor: offer 1-tap category actions without noisy symbols
                val suggestions = classifier.getTopCategorySuggestions(
                    message = cleanMerchant,
                    upiId = upiId,
                    merchant = cleanMerchant,
                    amount = amount,
                    hourOfDay = hour,
                    limit = 2
                )
                val primarySuggestion = suggestions.firstOrNull()
                    ?: category.takeIf { it != "Others" && it != "Other" }
                    ?: "Food & Dining"
                val alternateSuggestion = suggestions.getOrNull(1)

                val title = "$formattedAmount to $cleanMerchant"
                val shortBody = "Tap to categorize as $primarySuggestion"
                val detailBody = "Paid $formattedAmount to $cleanMerchant via $channelLabel.\nChoose a category below to remember this merchant."

                builder.setContentTitle(title)
                    .setSubText("New • $channelLabel")
                    .setContentText(shortBody)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
                    .setPriority(if (amount >= 10.0) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_LOW)

                fun getActionIcon(cat: String): Int {
                    val lower = cat.lowercase()
                    return when {
                        lower.contains("food") || lower.contains("dining") -> R.drawable.ic_notif_food
                        lower.contains("travel") || lower.contains("transport") -> R.drawable.ic_notif_transit
                        lower.contains("shopping") -> R.drawable.ic_notif_shopping
                        else -> R.drawable.ic_notif_grocery
                    }
                }

                val action1Intent = Intent(context, NotificationActionReceiver::class.java).apply {
                    action = NotificationActionReceiver.ACTION_QUICK_CATEGORIZE
                    putExtra(NotificationActionReceiver.EXTRA_TX_ID, transactionId)
                    putExtra(NotificationActionReceiver.EXTRA_CATEGORY, primarySuggestion)
                    putExtra(NotificationActionReceiver.EXTRA_MERCHANT, cleanMerchant)
                    putExtra(NotificationActionReceiver.EXTRA_UPI_ID, upiId)
                    putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
                    putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                }
                val pending1 = PendingIntent.getBroadcast(
                    context,
                    notifId + 10,
                    action1Intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(getActionIcon(primarySuggestion), primarySuggestion, pending1)

                if (alternateSuggestion != null && alternateSuggestion != primarySuggestion) {
                    val action2Intent = Intent(context, NotificationActionReceiver::class.java).apply {
                        action = NotificationActionReceiver.ACTION_QUICK_CATEGORIZE
                        putExtra(NotificationActionReceiver.EXTRA_TX_ID, transactionId)
                        putExtra(NotificationActionReceiver.EXTRA_CATEGORY, alternateSuggestion)
                        putExtra(NotificationActionReceiver.EXTRA_MERCHANT, cleanMerchant)
                        putExtra(NotificationActionReceiver.EXTRA_UPI_ID, upiId)
                        putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
                        putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                    }
                    val pending2 = PendingIntent.getBroadcast(
                        context,
                        notifId + 20,
                        action2Intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(getActionIcon(alternateSuggestion), alternateSuggestion, pending2)
                }

                val moreIntent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse("budgi://transactions")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingMore = PendingIntent.getActivity(
                    context,
                    notifId + 30,
                    moreIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(R.drawable.ic_notif_edit, "More", pendingMore)
            }
        } else {
            // Income / Credit (fixed: previously logged "Spent" in history!)
            val title = "$formattedAmount received"
            val shortContent = "From $cleanMerchant"
            val detailBody = "Received $formattedAmount from $cleanMerchant via $channelLabel and logged to your ledger."
            historyTitle = "Received $formattedAmount"
            historyBody = "$formattedAmount received from $cleanMerchant"

            builder.setContentTitle(title)
                .setSubText("Income • $channelLabel")
                .setContentText(shortContent)
                .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
        }

        try {
            notificationManager.notify(notifId, builder.build())
            postGroupSummary(CHANNEL_TRANSACTIONS, GROUP_KEY_BUDGI_TX, SUMMARY_ID_TX, "Recent Transactions")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "transaction",
                        title = historyTitle,
                        body = historyBody,
                        type = "transaction",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Quiet sync summary — only alerts when a meaningful batch (>= 3) was synced.
     */
    fun showSyncComplete(transactionCount: Int) {
        if (!hasNotificationPermission() || transactionCount < 3) return
        if (!shouldPost("sync_complete_$transactionCount", COOLDOWN_SYNC_MS)) return

        val title = "Ledger synced"
        val message = "$transactionCount new transactions organized"
        val detailBody = "Synced $transactionCount new transactions. Your balances, budgets, and categories are up to date."

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_PRIMARY)
            .setContentTitle(title)
            .setSubText("Cloud Sync")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setContentIntent(getLaunchPendingIntent("transactions"))
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(NOTIFY_ID_SYNC, notification)
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "sync",
                        title = title,
                        body = detailBody,
                        type = "sync",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Show a Smishing / Scam alert notification.
     */
    fun showSmishingAlert(sender: String, reason: String) {
        if (!hasNotificationPermission()) return
        if (!shouldPost("smishing_${sender.lowercase()}_${reason.hashCode()}", COOLDOWN_ALERT_MS)) return

        val title = "Suspicious SMS blocked"
        val shortContent = "Flagged message from $sender"
        val detailBody = "Sender: $sender\nReason: $reason\nBudGi skipped this message so it will not affect your ledger."

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_ALERT)
            .setContentTitle(title)
            .setSubText("Security Shield")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setGroup(GROUP_KEY_BUDGI_ALERTS)
            .setContentIntent(getLaunchPendingIntent("profile_security"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(NOTIFY_ID_ALERT + safeIdOffset("smish_$sender"), notification)
            postGroupSummary(CHANNEL_BUDGET_ALERTS, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "security",
                        title = title,
                        body = detailBody,
                        type = "smishing_alert",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Show an Anomaly / Unusual Spending alert notification.
     */
    fun showAnomalyAlert(merchant: String, amount: Double, category: String) {
        if (!hasNotificationPermission()) return
        val cleanMerchant = MerchantNormalizer.extractFriendlyName(merchant, null)
        if (!shouldPost("anomaly_${cleanMerchant.lowercase()}_${amount.toInt()}", COOLDOWN_ALERT_MS)) return

        val formattedAmount = "₹${"%,.0f".format(amount)}"
        val title = "Unusual spend in $category"
        val shortContent = "$formattedAmount at $cleanMerchant is above your typical range"
        val detailBody = "A charge of $formattedAmount at $cleanMerchant ($category) is significantly above your recent average for this category."

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_WARNING)
            .setContentTitle(title)
            .setSubText("Spending Guard")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_ALERTS)
            .setContentIntent(getLaunchPendingIntent("insights"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(NOTIFY_ID_ALERT + safeIdOffset("anom_${cleanMerchant}_${amount.toInt()}"), notification)
            postGroupSummary(CHANNEL_BUDGET_ALERTS, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "budget",
                        title = title,
                        body = detailBody,
                        type = "budget_warning",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) { /* Permission revoked */ }
    }

    /**
     * Show a refund / reversal auto-reconciled notification.
     */
    fun showRefundReconciledAlert(merchant: String, amount: Double) {
        if (!hasNotificationPermission()) return
        val cleanMerchant = MerchantNormalizer.extractFriendlyName(merchant, null)
        if (!shouldPost("refund_${cleanMerchant.lowercase()}_${amount.toInt()}", COOLDOWN_ALERT_MS)) return

        val formattedAmount = "₹${"%,.2f".format(amount)}"
        val title = "Refund reconciled: $formattedAmount"
        val shortContent = "Matched reversal from $cleanMerchant"
        val detailBody = "$formattedAmount from $cleanMerchant was matched with your earlier debit and excluded from spending totals."

        val notification = NotificationCompat.Builder(context, CHANNEL_TRANSACTIONS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_SUCCESS)
            .setContentTitle(title)
            .setSubText("Reconciliation")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_TX)
            .setContentIntent(getLaunchPendingIntent("transactions"))
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            val notifId = NOTIFY_ID_TRANSACTION + safeIdOffset("refund_$cleanMerchant")
            notificationManager.notify(notifId, notification)
            postGroupSummary(CHANNEL_TRANSACTIONS, GROUP_KEY_BUDGI_TX, SUMMARY_ID_TX, "Recent Transactions")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "refund",
                        title = title,
                        body = detailBody,
                        type = "refund_reconciled",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    /**
     * Show an upcoming auto-debit / mandate alert.
     */
    fun showUpcomingMandateAlert(merchant: String, amount: Double, accountLast4: String?) {
        if (!hasNotificationPermission()) return
        val cleanMerchant = MerchantNormalizer.extractFriendlyName(merchant, null)
        if (!shouldPost("mandate_${cleanMerchant.lowercase()}_${amount.toInt()}", COOLDOWN_MANDATE_MS)) return

        val formattedAmount = "₹${"%,.2f".format(amount)}"
        val acctText = if (!accountLast4.isNullOrBlank()) " on A/c ••$accountLast4" else ""
        val title = "Upcoming autopay: $formattedAmount"
        val shortContent = "$cleanMerchant scheduled$acctText"
        val detailBody = "A recurring debit of $formattedAmount for $cleanMerchant is scheduled$acctText. Keep funds ready or cancel with your bank if unwanted."

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_WARNING)
            .setContentTitle(title)
            .setSubText("Mandate Notice")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_ALERTS)
            .setContentIntent(getLaunchPendingIntent("transactions"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            val notifId = NOTIFY_ID_ALERT + safeIdOffset("mandate_$cleanMerchant")
            notificationManager.notify(notifId, notification)
            postGroupSummary(CHANNEL_BUDGET_ALERTS, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "mandate",
                        title = title,
                        body = detailBody,
                        type = "mandate_alert",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    /**
     * Show autonomous Payday Blueprint notification with 1-tap apply action.
     */
    fun showPaydayBlueprintNotification(
        salaryAmount: Double,
        billsAmount: Double,
        livingAmount: Double,
        goalsAmount: Double,
        notificationId: Int = 8801
    ) {
        if (!hasNotificationPermission()) return

        val fmtSalary = "₹${"%,.0f".format(salaryAmount)}"
        val fmtBills = "₹${"%,.0f".format(billsAmount)}"
        val fmtLiving = "₹${"%,.0f".format(livingAmount)}"
        val fmtGoals = "₹${"%,.0f".format(goalsAmount)}"

        val title = "Salary received: $fmtSalary"
        val shortContent = "Plan ready: $fmtBills Bills • $fmtLiving Living • $fmtGoals Goals"
        val detailBody = "Detected salary credit of $fmtSalary.\nSuggested monthly plan:\n• Fixed bills: $fmtBills\n• Living budgets: $fmtLiving\n• Savings goals: $fmtGoals\nTap Apply to update budgets automatically."

        val applyIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_APPLY_PAYDAY_BLUEPRINT
            putExtra("EXTRA_SALARY_AMOUNT", salaryAmount)
            putExtra("EXTRA_BILLS_AMOUNT", billsAmount)
            putExtra("EXTRA_LIVING_AMOUNT", livingAmount)
            putExtra("EXTRA_GOALS_AMOUNT", goalsAmount)
            putExtra("EXTRA_NOTIFICATION_ID", notificationId)
        }
        val applyPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            applyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AI_INSIGHTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_PRIMARY)
            .setContentTitle(title)
            .setSubText("Payday Plan")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_INSIGHTS)
            .setContentIntent(getLaunchPendingIntent("ai_chat"))
            .addAction(R.drawable.ic_agent_lightning, "Apply Plan", applyPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(notificationId, notification)
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "payday",
                        title = title,
                        body = detailBody,
                        type = "payday_blueprint",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    /**
     * Show Subscription Price Hike / Creep warning notification.
     */
    fun showSubscriptionHikeNotification(
        merchant: String,
        oldAmount: Double,
        newAmount: Double,
        notificationId: Int
    ) {
        if (!hasNotificationPermission()) return

        val diff = newAmount - oldAmount
        val fmtOld = "₹${"%,.0f".format(oldAmount)}"
        val fmtNew = "₹${"%,.0f".format(newAmount)}"
        val fmtDiff = "₹${"%,.0f".format(diff)}"

        val title = "Recurring charge rose: $merchant"
        val shortContent = "Billed $fmtNew (+$fmtDiff vs $fmtOld)"
        val detailBody = "$merchant charged $fmtNew, which is $fmtDiff more than your previous cycle ($fmtOld). Review your subscription if unexpected."

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_WARNING)
            .setContentTitle(title)
            .setSubText("Subscription Monitor")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_ALERTS)
            .setContentIntent(getLaunchPendingIntent("budget"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(notificationId, notification)
            postGroupSummary(CHANNEL_BUDGET_ALERTS, GROUP_KEY_BUDGI_ALERTS, SUMMARY_ID_ALERTS, "BudGi Alerts")
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "budget",
                        title = title,
                        body = detailBody,
                        type = "price_hike",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    /**
     * Show Friday Weekend Safe-to-Spend Radar notification.
     */
    fun showWeekendSafeToSpendNotification(
        safeWeekendSpend: Double,
        dailyPace: Double,
        notificationId: Int = 8803
    ) {
        if (!hasNotificationPermission() || safeWeekendSpend <= 0.0) return

        val fmtTotal = "₹${"%,.0f".format(safeWeekendSpend)}"
        val fmtDaily = "₹${"%,.0f".format(dailyPace)}"

        val title = "Weekend allowance: $fmtTotal"
        val shortContent = "About $fmtDaily/day stays inside your plan"
        val detailBody = "Based on your remaining budget headroom, $fmtTotal is available for the next 3 days ($fmtDaily/day) without straining monthly goals."

        val notification = NotificationCompat.Builder(context, CHANNEL_AI_INSIGHTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_SUCCESS)
            .setContentTitle(title)
            .setSubText("Weekend Radar")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_INSIGHTS)
            .setContentIntent(getLaunchPendingIntent("budget"))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(notificationId, notification)
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "insight",
                        title = title,
                        body = detailBody,
                        type = "weekend_radar",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    /**
     * Show Shared Space Split Debt Auto-Reconciliation notification with 1-tap settle action.
     */
    fun showDebtReconciliationNotification(
        spaceId: String,
        spaceName: String,
        memberId: String,
        memberName: String,
        amount: Double,
        txId: Long,
        notificationId: Int = 8804 + safeIdOffset(spaceId) % 200
    ) {
        if (!hasNotificationPermission()) return

        val fmtAmount = "₹${"%,.0f".format(amount)}"
        val title = "Split match in $spaceName"
        val shortContent = "$fmtAmount from $memberName matches pending balance"
        val detailBody = "Received $fmtAmount from $memberName, matching their pending share in $spaceName. Tap Settle to record it automatically."

        val settleIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SETTLE_SPLIT_DEBT
            putExtra(NotificationActionReceiver.EXTRA_SPACE_ID, spaceId)
            putExtra(NotificationActionReceiver.EXTRA_SPACE_NAME, spaceName)
            putExtra(NotificationActionReceiver.EXTRA_MEMBER_ID, memberId)
            putExtra(NotificationActionReceiver.EXTRA_MEMBER_NAME, memberName)
            putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
            putExtra(NotificationActionReceiver.EXTRA_TX_ID, txId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val settlePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            settleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AI_INSIGHTS)
            .setSmallIcon(R.drawable.ic_stat_budgi)
            .setColor(BRAND_COLOR_PRIMARY)
            .setContentTitle(title)
            .setSubText("Shared Spaces")
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailBody))
            .setGroup(GROUP_KEY_BUDGI_INSIGHTS)
            .setContentIntent(getLaunchPendingIntent("spaces"))
            .addAction(R.drawable.ic_notif_check, "Settle $fmtAmount", settlePendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()

        try {
            notificationManager.notify(notificationId, notification)
            scope.launch {
                notificationDao.insert(
                    NotificationEntity(
                        icon = "split",
                        title = title,
                        body = detailBody,
                        type = "split_reconciliation",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: SecurityException) {}
    }

    private data class Tuple6<A, B, C, D, E, F>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E,
        val sixth: F
    )

    companion object {
        const val CHANNEL_BUDGET_ALERTS = "budgi_budget_alerts"
        const val CHANNEL_GOALS = "budgi_goals"
        const val CHANNEL_AI_INSIGHTS = "budgi_insights"
        const val CHANNEL_GENERAL = "budgi_general"
        const val CHANNEL_TRANSACTIONS = "budgi_transactions"

        private const val PREFS_DEDUP = "budgi_notif_dedup"
        private const val MAX_DEDUP_ENTRIES = 120

        private const val COOLDOWN_TX_MS = 10 * 60 * 1000L
        private const val COOLDOWN_SYNC_MS = 30 * 60 * 1000L
        private const val COOLDOWN_BUDGET_MS = 6 * 60 * 60 * 1000L
        private const val COOLDOWN_ALERT_MS = 6 * 60 * 60 * 1000L
        private const val COOLDOWN_MANDATE_MS = 24 * 60 * 60 * 1000L

        private const val GROUP_KEY_BUDGI_TX = "com.app.BUDGI_TRANSACTIONS"
        private const val GROUP_KEY_BUDGI_ALERTS = "com.app.BUDGI_ALERTS"
        private const val GROUP_KEY_BUDGI_INSIGHTS = "com.app.BUDGI_INSIGHTS"

        private const val SUMMARY_ID_TX = 3999
        private const val SUMMARY_ID_ALERTS = 2999

        private const val NOTIFY_ID_BUDGET = 1000
        private const val NOTIFY_ID_ALERT = 2000
        private const val NOTIFY_ID_TRANSACTION = 3000
        private const val NOTIFY_ID_SYNC = 4000

        // Branded notification tint colors
        private const val BRAND_COLOR_PRIMARY = 0xFF0284C7.toInt()
        private const val BRAND_COLOR_SUCCESS = 0xFF1DBF81.toInt()
        private const val BRAND_COLOR_WARNING = 0xFFD97706.toInt()
        private const val BRAND_COLOR_ALERT = 0xFFDC2626.toInt()
    }
}

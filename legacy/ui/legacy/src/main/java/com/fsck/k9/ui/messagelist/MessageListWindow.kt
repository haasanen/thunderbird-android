package com.fsck.k9.ui.messagelist

import net.thunderbird.core.android.account.LegacyAccount

// Window sizes for the windowed message list loading (OOM guard introduced with the
// fix/messagelist-oom work). The unified view must never load an unbounded number of rows.
internal const val MESSAGE_LIST_MIN_WINDOW = 50
internal const val MESSAGE_LIST_DEFAULT_WINDOW = 100
internal const val MESSAGE_LIST_PAGE_STEP = 100

internal fun effectiveMessageListWindowFor(account: LegacyAccount): Int {
    val displayCount = account.displayCount
    return if (displayCount > 0) maxOf(displayCount, MESSAGE_LIST_MIN_WINDOW) else MESSAGE_LIST_DEFAULT_WINDOW
}

/**
 * Base window for the unified (all accounts / all inboxes) message list.
 *
 * This is the LARGEST effective window across all accounts, not the smallest: the merged,
 * date-sorted list is truncated at this size globally. With a minimum-based window a single
 * account using a small "messages to display" setting starved every other account's messages
 * out of the unified view (unread mail stayed invisible while its windowless badge count kept
 * showing it). Staying bounded per account keeps the memory guard intact.
 */
internal fun unifiedMessageListWindowBase(accounts: List<LegacyAccount>): Int {
    return accounts.maxOfOrNull(::effectiveMessageListWindowFor) ?: MESSAGE_LIST_DEFAULT_WINDOW
}

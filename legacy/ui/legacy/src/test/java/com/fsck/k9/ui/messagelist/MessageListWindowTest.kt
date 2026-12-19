package com.fsck.k9.ui.messagelist

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.fsck.k9.mail.AuthType
import com.fsck.k9.mail.ConnectionSecurity
import com.fsck.k9.mail.ServerSettings
import net.thunderbird.core.android.account.Identity
import net.thunderbird.core.android.account.LegacyAccount
import net.thunderbird.core.android.testing.RobolectricTest
import net.thunderbird.feature.account.AccountIdFactory
import net.thunderbird.feature.account.storage.profile.AvatarDto
import net.thunderbird.feature.account.storage.profile.AvatarTypeDto
import net.thunderbird.feature.account.storage.profile.ProfileDto
import org.junit.Test

class MessageListWindowTest : RobolectricTest() {

    @Test
    fun `effective window clamps small display counts to the minimum`() {
        assertThat(effectiveMessageListWindowFor(account(displayCount = 25))).isEqualTo(50)
        assertThat(effectiveMessageListWindowFor(account(displayCount = 50))).isEqualTo(50)
        assertThat(effectiveMessageListWindowFor(account(displayCount = 500))).isEqualTo(500)
    }

    @Test
    fun `effective window uses the default window for unlimited display counts`() {
        assertThat(effectiveMessageListWindowFor(account(displayCount = -1))).isEqualTo(100)
        assertThat(effectiveMessageListWindowFor(account(displayCount = 0))).isEqualTo(100)
    }

    @Test
    fun `unified window falls back to the default when no accounts exist`() {
        assertThat(unifiedMessageListWindowBase(emptyList())).isEqualTo(100)
    }

    @Test
    fun `unified window must not shrink to the smallest account window`() {
        // Regression: unified inbox hid other accounts' messages (and their unread mail)
        // because the merged list was truncated at the smallest account's window.
        val accounts = listOf(
            account(displayCount = 50),
            account(displayCount = -1),
            account(displayCount = 250),
        )

        assertThat(unifiedMessageListWindowBase(accounts)).isEqualTo(250)
    }

    private fun account(displayCount: Int): LegacyAccount {
        return LegacyAccount(
            id = AccountIdFactory.of("6b84207b-25de-4dab-97c3-953bbf03fec6"),
            name = "irrelevant",
            email = "irrelevant@example.com",
            profile = ProfileDto(
                id = AccountIdFactory.of("6b84207b-25de-4dab-97c3-953bbf03fec6"),
                name = "irrelevant",
                color = 0xFF00FF,
                avatar = AvatarDto(
                    accountId = AccountIdFactory.of("6b84207b-25de-4dab-97c3-953bbf03fec6"),
                    avatarType = AvatarTypeDto.MONOGRAM,
                    avatarMonogram = "ab",
                    avatarImageUri = null,
                    avatarIconName = null,
                ),
            ),
            incomingServerSettings = serverSettings(),
            outgoingServerSettings = serverSettings(),
            identities = listOf(
                Identity(
                    description = null,
                    name = "irrelevant",
                    email = "irrelevant@example.com",
                ),
            ),
            displayCount = displayCount,
        )
    }

    private fun serverSettings(): ServerSettings {
        return ServerSettings(
            type = "imap",
            host = "irrelevant",
            port = 993,
            connectionSecurity = ConnectionSecurity.SSL_TLS_REQUIRED,
            authenticationType = AuthType.PLAIN,
            username = "irrelevant",
            password = "irrelevant",
            clientCertificateAlias = null,
        )
    }
}

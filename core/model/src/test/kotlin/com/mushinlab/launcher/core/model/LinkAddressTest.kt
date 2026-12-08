package com.mushinlab.launcher.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LinkAddressTest {
    @Test
    fun AC_87_4_anAddressWithoutSchemeOpensOverHttps() {
        assertThat(LinkAddress.normalize("  github.com/mushinlab ")).isEqualTo("https://github.com/mushinlab")
    }

    @Test
    fun AC_87_4_httpAndHttpsAddressesStayAsTyped() {
        assertThat(LinkAddress.normalize("http://example.org")).isEqualTo("http://example.org")
        assertThat(LinkAddress.normalize("HTTPS://Example.org/a?b=1")).isEqualTo("HTTPS://Example.org/a?b=1")
    }

    @Test
    fun AC_87_4_otherSchemesEmptyHostsAndSpacesAreRejected() {
        listOf("", "   ", "intent://x#Intent;end", "file:///sdcard/a", "content://x", "https://", "a b.com")
            .forEach { assertThat(LinkAddress.normalize(it)).isNull() }
    }
}

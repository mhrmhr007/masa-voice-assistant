package com.masido.masaassistant

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test fun initialVersionIsStable() {
        assertEquals("0.1.0", BuildIdentity.versionName)
    }
}
internal object BuildIdentity { const val versionName = "0.1.0" }

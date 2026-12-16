package com.enterprise.news.core.common.result

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SuspendRunCatchingTest {
    @Test
    fun `returns success with the block value`() = runTest {
        val result = suspendRunCatching { 21 * 2 }

        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `captures regular exceptions as failure`() = runTest {
        val result = suspendRunCatching<Int> { throw IllegalStateException("boom") }

        assertTrue(result.isFailure)
        assertEquals("boom", result.exceptionOrNull()?.message)
    }

    @Test
    fun `rethrows cancellation so coroutines can stop`() = runTest {
        try {
            suspendRunCatching<Int> { throw CancellationException("cancelled") }
            fail("CancellationException should have been rethrown")
        } catch (expected: CancellationException) {
            assertEquals("cancelled", expected.message)
        }
    }
}

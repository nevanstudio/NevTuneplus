package com.nevanstudio.nevtuneplus

import com.nevanstudio.nevtuneplus.data.sources.SourceConfig
import com.nevanstudio.nevtuneplus.data.sources.SourceKind
import com.nevanstudio.nevtuneplus.data.sources.SourceRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class SourceRegistrySnapshotTest {
    @Test
    fun `publishing keeps matching instances and replaces edited sources`() {
        val before = SourceRegistry.state.value.configs
        try {
            val youtube = SourceConfig(id = "youtube-test", kind = SourceKind.YOUTUBE)
            SourceRegistry.publish(listOf(youtube), persist = false)
            val first = SourceRegistry.state.value.instances.getValue(youtube.id)

            val policy = youtube.copy(allowDownloads = false)
            SourceRegistry.publish(listOf(policy), persist = false)
            val same = SourceRegistry.state.value
            assertEquals(listOf(policy), same.configs)
            assertSame(first, same.instances[policy.id])

            val edited = policy.copy(label = "Edited")
            SourceRegistry.publish(listOf(edited), persist = false)
            val latest = SourceRegistry.state.value
            assertEquals(listOf(edited), latest.configs)
            assertNotSame(first, latest.instances.getValue(edited.id))
            assertEquals(listOf(latest.instances.getValue(edited.id)), SourceRegistry.active())
        } finally {
            SourceRegistry.publish(before, persist = false)
        }
    }
}

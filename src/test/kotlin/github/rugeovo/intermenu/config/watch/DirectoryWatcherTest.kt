package github.rugeovo.intermenu.config.watch

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.ClosedWatchServiceException
import java.nio.file.FileSystems

class DirectoryWatcherTest {
    @TempDir lateinit var root: File

    @Test
    fun `real watcher observes create replace delete and releases the service`() {
        val watcher = DirectoryWatcher(FileSystems.getDefault().newWatchService())
        val file = root.resolve("test.yml")
        fun awaitChange() {
            val deadline = System.nanoTime() + 3_000_000_000L
            while (System.nanoTime() < deadline) {
                if (file in watcher.poll()) return
                Thread.sleep(10)
            }
            fail<Unit>("No change received for $file")
        }
        watcher.use {
            it.watch(root)
            file.writeText("1")
            awaitChange()
            file.delete()
            file.writeText("2")
            awaitChange()
            file.delete()
            awaitChange()
        }
        assertThrows(ClosedWatchServiceException::class.java) { watcher.poll() }
    }
}

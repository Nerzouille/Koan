package dev.nerzouille.koan.favicon

import android.graphics.Bitmap
import android.graphics.Color
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.sun.net.httpserver.HttpServer
import dev.nerzouille.koan.sync.ZenRoomMapper
import dev.nerzouille.koan.ui.browser.visitedUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import mozilla.components.browser.state.state.ContentState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** A synced tab's small icon: its site is asked for a larger one while the page is visited, and only then. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VisitedIconTest {
    private val asked = CopyOnWriteArrayList<String>()
    private val arrived = CountDownLatch(1)
    private val answer = CountDownLatch(1)
    private val threads = Executors.newCachedThreadPool()
    // 127.0.0.2: this machine too, but not one of the addresses Koan leaves out.
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.2"), 0), 0)
    private val url get() = "http://127.0.0.2:${server.address.port}/reset/secret?token=1"

    @Before
    fun setUp() {
        // Robolectric's native code looks up the nio classes on first use; on a worker's thread that can abort the JVM.
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).copyPixelsToBuffer(ByteBuffer.allocate(4))
        val large = png(180)
        server.executor = threads
        server.createContext("/") { exchange ->
            asked += exchange.requestURI.toString()
            val body = when (exchange.requestURI.path) {
                "/" -> {
                    arrived.countDown()
                    answer.await(5, TimeUnit.SECONDS)
                    """<head><link rel="apple-touch-icon" href="/touch.png" sizes="180x180"></head>""".toByteArray()
                }
                "/touch.png" -> large
                else -> ByteArray(0)
            }
            exchange.responseHeaders.add("Content-Type", if (exchange.requestURI.path == "/") "text/html" else "image/png")
            exchange.sendResponseHeaders(if (body.isEmpty()) 404 else 200, if (body.isEmpty()) -1 else body.size.toLong())
            exchange.responseBody.use { if (body.isNotEmpty()) it.write(body) }
        }
        server.start()
        IconStore.isPrivatePage = { false }
        IconStore.initialize(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        answer.countDown()
        server.stop(0)
        threads.shutdownNow()
        IconStore.isPrivatePage = { false }
    }

    private fun png(px: Int) = ByteArrayOutputStream().also { out ->
        Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }.compress(Bitmap.CompressFormat.PNG, 100, out)
    }.toByteArray()

    private suspend fun synced(id: String): String {
        val key = ZenRoomMapper.INLINE_ICON_PREFIX + id
        IconStore.storeInline(mapOf(key to "data:image/png;base64," + Base64.encodeToString(png(32), Base64.NO_WRAP)), setOf(key))
        return key
    }

    @Test
    fun `shown, nothing is asked, visited, the front page and its icon are, once`() = runBlocking {
        answer.countDown()
        val key = synced("visit1")
        assertEquals(32, IconStore.load(url, key)?.px)
        assertEquals("only shown", emptyList<String>(), asked.toList())
        IconStore.visited(url, key)
        assertEquals("never the page's own address", listOf("/", "/touch.png"), asked.toList())
        assertEquals(180, IconStore.cached(key)?.px)
        IconStore.visited(url, key)
        assertEquals("not again", 2, asked.size)
    }

    @Test
    fun `leaving stops the search, and nothing is asked later`() = runBlocking {
        val key = synced("visit2")
        val visit = launch(Dispatchers.Default) { IconStore.visited(url, key) }
        assertTrue(arrived.await(5, TimeUnit.SECONDS))
        visit.cancel()
        answer.countDown()
        visit.cancelAndJoin()
        Thread.sleep(300)
        assertEquals(listOf("/"), asked.toList())
        assertEquals(32, IconStore.load(url, key)?.px)
    }

    @Test
    fun `a page open in private asks nothing`() = runBlocking {
        answer.countDown()
        val key = synced("visit3")
        IconStore.isPrivatePage = { it == url }
        IconStore.visited(url, key)
        IconStore.visited(url, null)
        assertEquals(emptyList<String>(), asked.toList())
    }

    @Test
    fun `a visit is a normal tab, loaded and painted`() {
        val page = ContentState(url, firstContentfulPaint = true)
        assertEquals(url, visitedUrl(page))
        assertNull(visitedUrl(page.copy(private = true)))
        assertNull(visitedUrl(page.copy(loading = true)))
        assertNull(visitedUrl(page.copy(firstContentfulPaint = false)))
    }
}

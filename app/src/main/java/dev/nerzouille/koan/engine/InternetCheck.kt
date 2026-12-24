package dev.nerzouille.koan.engine

import android.net.DnsResolver
import android.os.CancellationSignal
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetAddress
import java.util.concurrent.Executor
import kotlin.coroutines.resume

/** Whether a site's name can be looked up right now. */
fun interface NameLookup {
    suspend fun resolves(host: String): Boolean
}

/**
 * A site's name wasn't found while there is a network: is it the name, or a network whose lookups
 * don't work? Android's own "validated" isn't asked: it goes through Google, so it fails in China
 * on networks that work. Koan looks up one other name it already talks to ([CHECK_HOSTS],
 * docs/PRIVACY.md). Only the lookup: nothing connects to that server, and the site that failed is
 * never part of it.
 */
class InternetCheck(private val lookup: NameLookup) {
    /** False = the other name fails too, or nothing answers within [CHECK_MS]. */
    suspend fun answers(failedHost: String): Boolean =
        withTimeoutOrNull(CHECK_MS) { lookup.resolves(checkHost(failedHost)) } ?: false

    companion object {
        /**
         * A dead network can take over 10 s to say so. Nothing waits for this (the page already
         * shows), so a slow network that works gets the time to answer.
         */
        const val CHECK_MS = 3_000L

        private val CHECK_HOSTS = listOf("accounts.firefox.com", "github.com")

        /** Never the site that failed, nor one of the same domain. */
        fun checkHost(failedHost: String): String =
            CHECK_HOSTS.first { h -> h.substringAfter("accounts.").let { failedHost != it && !failedHost.endsWith(".$it") } }
    }
}

/** The phone's own resolver, its cache left out: a name looked up a minute ago proves nothing. */
class SystemNameLookup : NameLookup {
    override suspend fun resolves(host: String): Boolean = suspendCancellableCoroutine { c ->
        val cancel = CancellationSignal()
        c.invokeOnCancellation { cancel.cancel() }
        val done = object : DnsResolver.Callback<List<InetAddress>> {
            override fun onAnswer(answer: List<InetAddress>, rcode: Int) = finish(rcode == 0 && answer.isNotEmpty())

            override fun onError(error: DnsResolver.DnsException) = finish(false)

            private fun finish(found: Boolean) {
                if (c.isActive) c.resume(found)
            }
        }
        DnsResolver.getInstance().query(null, host, DnsResolver.FLAG_NO_CACHE_LOOKUP, Executor { it.run() }, cancel, done)
    }
}

package com.neoapps.skijahorina.common

import com.neoapps.skijahorina.BuildConfig
import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

/**
 * Shared OkHttp setup for resort + weather APIs.
 * Prefers IPv4 because some mobile carriers expose broken IPv6 routes.
 */
object HttpClients {

    private const val CONNECT_TIMEOUT_SEC = 20L
    private const val READ_TIMEOUT_SEC = 20L
    private const val CALL_TIMEOUT_SEC = 25L

    val ipv4PreferringDns: Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val all = Dns.SYSTEM.lookup(hostname)
            val ipv4 = all.filter { it is Inet4Address }
            return if (ipv4.isNotEmpty()) ipv4 else all
        }
    }

    fun apiClient(builder: OkHttpClient.Builder.() -> Unit = {}): OkHttpClient {
        return OkHttpClient.Builder()
            .dns(ipv4PreferringDns)
            .retryOnConnectionFailure(true)
            .connectTimeout(CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SEC, TimeUnit.SECONDS)
            .callTimeout(CALL_TIMEOUT_SEC, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "SkiJahorina/${BuildConfig.VERSION_NAME} (Android; ${BuildConfig.APPLICATION_ID})"
                    )
                    .build()
                chain.proceed(request)
            }
            .apply(builder)
            .build()
    }
}

package com.sonora.player.playback

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lightweight LAN-only HTTP server so local audio tracks (content:// URIs) can be streamed
 * directly to Chromecast / Google TV devices on the same Wi-Fi network.
 */
@Singleton
class LocalCastHttpServer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var serverSocket: ServerSocket? = null
    private val executor = Executors.newCachedThreadPool()
    private val trackRegistry = ConcurrentHashMap<String, Pair<String, String>>() // id -> (contentUri, mimeType)

    @Volatile
    private var running = false

    fun registerTrack(songId: Long, contentUri: String, mimeType: String): String? {
        ensureStarted()
        val port = serverSocket?.localPort ?: return null
        val ip = getLocalWifiIpAddress() ?: return null
        val key = songId.toString()
        trackRegistry[key] = contentUri to mimeType.ifBlank { "audio/mpeg" }
        return "http://$ip:$port/track/$key"
    }

    @Synchronized
    private fun ensureStarted() {
        if (running && serverSocket?.isClosed == false) return
        runCatching {
            val ss = ServerSocket(0)
            serverSocket = ss
            running = true
            executor.execute {
                while (running && !ss.isClosed) {
                    val client = runCatching { ss.accept() }.getOrNull() ?: break
                    executor.execute { handleClient(client) }
                }
            }
        }
    }

    private fun handleClient(socket: Socket) {
        socket.use { sock ->
            runCatching {
                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                val requestLine = reader.readLine() ?: return
                val path = requestLine.split(" ").getOrNull(1) ?: return
                val key = path.substringAfter("/track/", "").substringBefore("?")
                val entry = trackRegistry[key]
                val out = sock.getOutputStream()

                if (entry == null) {
                    out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n".toByteArray())
                    out.flush()
                    return
                }

                val (uriStr, mime) = entry
                val uri = Uri.parse(uriStr)
                val pfd = context.contentResolver.openAssetFileDescriptor(uri, "r")
                val length = pfd?.length ?: -1L
                pfd?.close()

                val headers = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: $mime\r\n")
                    append("Accept-Ranges: none\r\n")
                    append("Access-Control-Allow-Origin: *\r\n")
                    if (length > 0) append("Content-Length: $length\r\n")
                    append("Connection: close\r\n\r\n")
                }
                out.write(headers.toByteArray())
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val buf = ByteArray(16384)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                    }
                }
                out.flush()
            }
        }
    }

    private fun getLocalWifiIpAddress(): String? = runCatching {
        NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { !it.isLoopback && it.isUp }
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { it is Inet4Address && !it.isLoopbackAddress && it.isSiteLocalAddress }
            ?.hostAddress
    }.getOrNull()

    fun stop() {
        running = false
        runCatching { serverSocket?.close() }
        serverSocket = null
    }
}

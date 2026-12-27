package com.example.data.engine

import com.example.data.model.LogEntry
import com.example.data.model.LogLevel
import com.example.data.model.WebTestConfig
import com.example.data.model.WebTestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URL
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

class WebTestEngine {

  suspend fun executeWebTest(
    config: WebTestConfig,
    onLog: suspend (LogEntry) -> Unit
  ): WebTestResult = withContext(Dispatchers.IO) {
    val displayWebName = config.webName.ifBlank { "Web Application" }
    val displayWebVersion = config.webVersion.ifBlank { "1.0.0" }

    onLog(LogEntry(level = LogLevel.INFO, message = "Initializing TestPilot Web Engine for $displayWebName ($displayWebVersion)..."))

    // 1. URL Validation
    val targetUrl = config.url.trim()
    onLog(LogEntry(level = LogLevel.INFO, message = "Validating target URL syntax: $targetUrl"))

    val parsedUrl: URL
    try {
      if (!targetUrl.startsWith("http://") && !targetUrl.startsWith("https://")) {
        throw IllegalArgumentException("URL must specify protocol (http:// or https://)")
      }
      parsedUrl = URL(targetUrl)
      if (parsedUrl.host.isNullOrBlank()) {
        throw IllegalArgumentException("Hostname cannot be blank")
      }
      onLog(LogEntry(level = LogLevel.SUCCESS, message = "URL syntax valid: host=${parsedUrl.host}, protocol=${parsedUrl.protocol}, port=${if (parsedUrl.port != -1) parsedUrl.port else parsedUrl.defaultPort}"))
    } catch (e: Exception) {
      val err = "URL Validation failed: ${e.message}"
      onLog(LogEntry(level = LogLevel.ERROR, message = err))
      return@withContext WebTestResult(
        success = false,
        webName = displayWebName,
        webVersion = displayWebVersion,
        errorMessage = err
      )
    }

    // 2. Setup OkHttpClient with configured timeout
    onLog(LogEntry(level = LogLevel.INFO, message = "Configuring HTTP client (timeout=${config.timeoutSeconds}s, env=${config.environment})..."))
    val client = OkHttpClient.Builder()
      .connectTimeout(config.timeoutSeconds.toLong(), TimeUnit.SECONDS)
      .readTimeout(config.timeoutSeconds.toLong(), TimeUnit.SECONDS)
      .followRedirects(true)
      .build()

    val userAgent = config.customUserAgent ?: when (config.environment) {
      "Mobile Android Chrome" -> "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36 TestPilotQA/1.0"
      "Tablet iPad Safari" -> "Mozilla/5.0 (iPad; CPU OS 17_4 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.4 Mobile/15E148 Safari/604.1 TestPilotQA/1.0"
      else -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 TestPilotQA/1.0"
    }

    val request = Request.Builder()
      .url(targetUrl)
      .header("User-Agent", userAgent)
      .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
      .header("Accept-Language", "en-US,en;q=0.9")
      .build()

    onLog(LogEntry(level = LogLevel.INFO, message = "Dispatching GET request to ${parsedUrl.host}..."))
    val startTime = System.currentTimeMillis()

    try {
      client.newCall(request).execute().use { response ->
        val latency = System.currentTimeMillis() - startTime
        val statusCode = response.code
        val statusMessage = response.message
        val isHttpSuccess = response.isSuccessful

        if (isHttpSuccess) {
          onLog(LogEntry(level = LogLevel.SUCCESS, message = "HTTP Response: $statusCode $statusMessage in ${latency}ms"))
        } else {
          onLog(LogEntry(level = LogLevel.WARN, message = "HTTP Response: $statusCode $statusMessage in ${latency}ms"))
        }

        // SSL details
        var tlsVersion: String? = null
        var cipherSuite: String? = null
        val handshake = response.handshake
        if (handshake != null) {
          tlsVersion = handshake.tlsVersion.javaName
          cipherSuite = handshake.cipherSuite.javaName
          onLog(LogEntry(level = LogLevel.SUCCESS, message = "TLS Security: Handshake verified ($tlsVersion, $cipherSuite)"))
        } else if (parsedUrl.protocol == "https") {
          onLog(LogEntry(level = LogLevel.WARN, message = "HTTPS connection established but handshake info unavailable"))
        }

        // Headers
        val headerMap = mutableMapOf<String, String>()
        for (i in 0 until response.headers.size) {
          headerMap[response.headers.name(i)] = response.headers.value(i)
        }
        onLog(LogEntry(level = LogLevel.INFO, message = "Extracted ${headerMap.size} HTTP response headers"))

        // Security headers audit
        var securityPassed = 0
        val devNotes = mutableListOf<String>()

        if (headerMap.containsKey("Strict-Transport-Security") || headerMap.containsKey("strict-transport-security")) {
          securityPassed++
          devNotes.add("Strict-Transport-Security (HSTS) header verified.")
          onLog(LogEntry(level = LogLevel.SUCCESS, message = "Security Header verified: Strict-Transport-Security present"))
        } else {
          devNotes.add("Strict-Transport-Security (HSTS) missing: recommend max-age=31536000.")
          onLog(LogEntry(level = LogLevel.WARN, message = "Security Header missing: Strict-Transport-Security (HSTS)"))
        }

        if (headerMap.containsKey("Content-Security-Policy") || headerMap.containsKey("content-security-policy")) {
          securityPassed++
          devNotes.add("Content-Security-Policy (CSP) directive verified.")
          onLog(LogEntry(level = LogLevel.SUCCESS, message = "Security Header verified: Content-Security-Policy present"))
        } else {
          devNotes.add("Content-Security-Policy header absent.")
          onLog(LogEntry(level = LogLevel.WARN, message = "Security Header missing: Content-Security-Policy (CSP)"))
        }

        if (headerMap.containsKey("X-Content-Type-Options") || headerMap.containsKey("x-content-type-options")) {
          securityPassed++
          devNotes.add("X-Content-Type-Options: nosniff verified.")
        }

        if (headerMap.containsKey("X-Frame-Options") || headerMap.containsKey("x-frame-options")) {
          securityPassed++
          devNotes.add("X-Frame-Options clickjacking protection verified.")
        }

        if (headerMap.containsKey("Referrer-Policy") || headerMap.containsKey("referrer-policy")) {
          securityPassed++
        }

        // Body parsing
        val body = response.body
        val contentType = body?.contentType()?.toString() ?: headerMap["Content-Type"] ?: "unknown"
        val contentLength = body?.contentLength() ?: 0L

        var title: String? = null
        var metaViewport: String? = null

        if (body != null && (contentType.contains("text/html") || contentType.contains("application/xhtml"))) {
          val previewText = body.string()
          val actualLength = previewText.toByteArray().size.toLong()

          val titlePattern = Pattern.compile("<title>(.*?)</title>", Pattern.CASE_INSENSITIVE or Pattern.DOTALL)
          val matcher = titlePattern.matcher(previewText)
          if (matcher.find()) {
            title = matcher.group(1)?.trim()
            onLog(LogEntry(level = LogLevel.SUCCESS, message = "Parsed DOM <title>: \"$title\""))
          }

          val viewportPattern = Pattern.compile("<meta\\s+name=[\"']viewport[\"']\\s+content=[\"'](.*?)[\"']", Pattern.CASE_INSENSITIVE)
          val vpMatcher = viewportPattern.matcher(previewText)
          if (vpMatcher.find()) {
            metaViewport = vpMatcher.group(1)?.trim()
            onLog(LogEntry(level = LogLevel.SUCCESS, message = "Parsed Mobile Viewport: \"$metaViewport\""))
          }

          onLog(LogEntry(level = LogLevel.INFO, message = "Payload: ${actualLength / 1024} KB received, type: $contentType"))

          val userSummary = if (isHttpSuccess) {
            "$displayWebName ($displayWebVersion) is healthy and reachable. Returned HTTP $statusCode in ${latency}ms with $securityPassed/5 security headers verified."
          } else {
            "$displayWebName ($displayWebVersion) returned HTTP $statusCode: $statusMessage"
          }

          return@withContext WebTestResult(
            success = isHttpSuccess,
            webName = displayWebName,
            webVersion = displayWebVersion,
            statusCode = statusCode,
            statusMessage = statusMessage,
            latencyMs = latency,
            contentLength = if (contentLength > 0) contentLength else actualLength,
            contentType = contentType,
            tlsVersion = tlsVersion,
            cipherSuite = cipherSuite,
            headers = headerMap,
            pageTitle = title,
            metaViewport = metaViewport,
            securityHeadersPassed = securityPassed,
            totalSecurityHeaders = 5,
            userSummary = userSummary,
            developerNotes = devNotes
          )
        } else {
          val userSummary = "$displayWebName ($displayWebVersion) responded with HTTP $statusCode in ${latency}ms."
          return@withContext WebTestResult(
            success = isHttpSuccess,
            webName = displayWebName,
            webVersion = displayWebVersion,
            statusCode = statusCode,
            statusMessage = statusMessage,
            latencyMs = latency,
            contentLength = contentLength,
            contentType = contentType,
            tlsVersion = tlsVersion,
            cipherSuite = cipherSuite,
            headers = headerMap,
            securityHeadersPassed = securityPassed,
            totalSecurityHeaders = 5,
            userSummary = userSummary,
            developerNotes = devNotes
          )
        }
      }
    } catch (e: Exception) {
      val latency = System.currentTimeMillis() - startTime
      val errMsg = "HTTP Request failed: ${e.javaClass.simpleName} - ${e.message}"
      onLog(LogEntry(level = LogLevel.ERROR, message = errMsg))
      return@withContext WebTestResult(
        success = false,
        webName = displayWebName,
        webVersion = displayWebVersion,
        latencyMs = latency,
        errorMessage = errMsg,
        userSummary = "$displayWebName ($displayWebVersion) connection failed: ${e.message}"
      )
    }
  }
}

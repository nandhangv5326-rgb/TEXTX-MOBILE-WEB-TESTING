package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.LogEntry
import com.example.data.model.LogLevel
import com.example.data.model.TestRunEntity
import com.example.ui.components.LogViewer
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightCardSurface
import com.example.ui.theme.LightSurfaceSubtle
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RunDetailsDialog(
  run: TestRunEntity,
  onDismiss: () -> Unit,
  onDelete: () -> Unit
) {
  val context = LocalContext.current
  val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

  // Parse logs from JSON
  val logs = try {
    val arr = JSONArray(run.logsJson)
    val list = mutableListOf<LogEntry>()
    for (i in 0 until arr.length()) {
      val obj = arr.getJSONObject(i)
      val time = obj.optLong("time", System.currentTimeMillis())
      val levelStr = obj.optString("level", "INFO")
      val msg = obj.optString("msg", "")
      val level = try { LogLevel.valueOf(levelStr) } catch (_: Exception) { LogLevel.INFO }
      list.add(LogEntry(timestamp = time, level = level, message = msg))
    }
    list
  } catch (_: Exception) {
    emptyList<LogEntry>()
  }

  // Parse details
  val detailsObj = try {
    JSONObject(run.detailsJson)
  } catch (_: Exception) {
    JSONObject()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 680.dp),
      shape = RoundedCornerShape(16.dp),
      color = LightCardSurface,
      tonalElevation = 6.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Top header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "EXECUTION DETAILS",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = com.example.ui.theme.AppTheme.colors.textSecondary,
              letterSpacing = 0.5.sp
            )
            Text(
              text = run.displayTitle(),
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = com.example.ui.theme.AppTheme.colors.textPrimary,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
              text = "Target: ${run.target}",
              fontSize = 11.sp,
              color = com.example.ui.theme.BrandCyan,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = com.example.ui.theme.AppTheme.colors.textSecondary)
          }
        }

        HorizontalDivider(color = com.example.ui.theme.BrandCardBorder)

        // Meta info row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(text = "Status", fontSize = 11.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            StatusBadge(status = run.status)
          }

          Column {
            Text(text = "Duration", fontSize = 11.sp, color = TextMuted)
            Text(
              text = "${run.durationMs}ms",
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = TextDark
            )
          }

          Column {
            Text(text = "Environment", fontSize = 11.sp, color = TextMuted)
            Text(
              text = run.environment,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = TextDark
            )
          }
        }

        // Summary Card
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LightBorder, RoundedCornerShape(8.dp)),
          colors = CardDefaults.cardColors(containerColor = LightSurfaceSubtle),
          shape = RoundedCornerShape(8.dp)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "Summary",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = run.summary,
              fontSize = 13.sp,
              color = TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Started: ${dateFormat.format(Date(run.startTime))}",
              fontSize = 11.sp,
              color = TextLight
            )
          }
        }

        // Technical Payload / Metadata Inspection
        if (detailsObj.length() > 0) {
          Text(
            text = "VERIFIED AUDIT DATA",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
          )

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, LightBorder, RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = LightCardSurface),
            shape = RoundedCornerShape(8.dp)
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              if (detailsObj.has("statusCode")) {
                AuditRow("HTTP Status", "${detailsObj.optInt("statusCode")} ${detailsObj.optString("statusMessage")}")
                AuditRow("Latency", "${detailsObj.optLong("latencyMs")}ms")
                AuditRow("TLS Version", detailsObj.optString("tlsVersion", "None"))
                AuditRow("Cipher Suite", detailsObj.optString("cipherSuite", "None"))
                AuditRow("Page Title", detailsObj.optString("pageTitle", "N/A"))
                AuditRow("Mobile Viewport", detailsObj.optString("metaViewport", "N/A"))
              }

              if (detailsObj.has("sha256")) {
                AuditRow("SHA-256", detailsObj.optString("sha256", "N/A"))
                AuditRow("Package Name", detailsObj.optString("packageName", "N/A"))
                AuditRow("Version", "${detailsObj.optString("versionName")} (${detailsObj.optLong("versionCode")})")
                AuditRow("Target SDK", detailsObj.optString("targetSdk", "N/A"))
                AuditRow("Min SDK", detailsObj.optString("minSdk", "N/A"))
                AuditRow("Permissions", "${detailsObj.optInt("permissionsCount", 0)} declared")
                AuditRow("QA Engine", "Autonomous Runner")
              }
            }
          }
        }

        // Execution Logs Terminal
        LogViewer(logs = logs, title = "VERIFIED EXECUTION LOGS")

        // Bottom Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedButton(
            onClick = onDelete,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Delete", fontSize = 12.sp)
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                val shareText = "TestPilot QA Run: ${run.title}\nStatus: ${run.status}\nDuration: ${run.durationMs}ms\nSummary: ${run.summary}\nDate: ${dateFormat.format(Date(run.startTime))}"
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("TestPilot Run", shareText))
                Toast.makeText(context, "Summary copied", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Copy", fontSize = 12.sp)
            }

            Button(
              onClick = {
                com.example.util.ReportExporter.downloadAndShareReport(context, run)
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = com.example.ui.theme.BrandCyan,
                contentColor = com.example.ui.theme.BrandNavy
              ),
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Download PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AuditRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      color = TextMuted
    )
    Text(
      text = value,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.Monospace,
      color = TextDark,
      maxLines = 1
    )
  }
}

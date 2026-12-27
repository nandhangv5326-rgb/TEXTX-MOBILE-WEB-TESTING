package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LogEntry
import com.example.data.model.LogLevel
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogViewer(
  logs: List<LogEntry>,
  modifier: Modifier = Modifier,
  title: String = "LIVE EXECUTION LOGS"
) {
  val context = LocalContext.current
  val listState = rememberLazyListState()
  val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

  LaunchedEffect(logs.size) {
    if (logs.isNotEmpty()) {
      listState.animateScrollToItem(logs.size - 1)
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(NavyDark)
      .border(1.dp, NavyBorder, RoundedCornerShape(10.dp))
  ) {
    // Header Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(NavySurface)
        .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Terminal,
          contentDescription = null,
          tint = TextLight,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = TextLight,
          letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(NavyBorder)
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = "${logs.size} entries",
            fontSize = 10.sp,
            color = TextLight
          )
        }
      }

      IconButton(
        onClick = {
          val fullText = logs.joinToString("\n") { "[${timeFormat.format(Date(it.timestamp))}] [${it.level}] ${it.message}" }
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          clipboard.setPrimaryClip(ClipData.newPlainText("TestPilot Logs", fullText))
          Toast.makeText(context, "Logs copied to clipboard", Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier.size(28.dp)
      ) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy logs",
          tint = TextLight,
          modifier = Modifier.size(16.dp)
        )
      }
    }

    // Terminal Body
    if (logs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "No execution logs yet. Launch a test to view live engine events.",
          fontSize = 12.sp,
          fontFamily = FontFamily.Monospace,
          color = TextMuted
        )
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
          .padding(8.dp)
      ) {
        items(logs) { entry ->
          val timeStr = timeFormat.format(Date(entry.timestamp))
          val levelColor = when (entry.level) {
            LogLevel.SUCCESS -> StatusSuccess
            LogLevel.WARN -> StatusWarning
            LogLevel.ERROR -> StatusError
            LogLevel.INFO -> Color(0xFF60A5FA)
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top
          ) {
            Text(
              text = "[$timeStr] ",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = TextMuted
            )
            Text(
              text = "[${entry.level.name.padEnd(5)}] ",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = levelColor
            )
            Text(
              text = entry.message,
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = Color(0xFFE2E8F0)
            )
          }
        }
      }
    }
  }
}

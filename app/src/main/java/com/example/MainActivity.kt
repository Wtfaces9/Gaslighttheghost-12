package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.CRTGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.StreamCardPanel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WhiteAlpha05
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

// --- View Model & State ---

data class RevenueStream(
  val id: String,
  val name: String,
  val icon: ImageVector,
  val active: Boolean,
  val earnings: Double,
  val tasksCompleted: Int,
  val status: String,
  val color: Color
)

data class DashboardState(
  val totalEarnings: Double = 0.0,
  val logs: List<String> = emptyList(),
  val activeEngines: Int = 0,
  val streams: List<RevenueStream> = listOf(
    RevenueStream("api", "API Arbitrage", Icons.Default.Code, true, 0.0, 0, "SEARCHING", NeonCyan),
    RevenueStream("content", "Content Engine", Icons.Default.Edit, false, 0.0, 0, "IDLE", NeonMagenta),
    RevenueStream("crypto", "Crypto Monitor", Icons.Default.CurrencyBitcoin, true, 0.0, 0, "ANALYZING", NeonGreen),
    RevenueStream("data", "Data Services", Icons.Default.DataUsage, false, 0.0, 0, "IDLE", Color(0xFFFFFF00)) // Yellow
  )
)

class EngineViewModel : ViewModel() {
  private val _state = MutableStateFlow(DashboardState())
  val state: StateFlow<DashboardState> = _state.asStateFlow()

  init {
    startEngine()
  }

  private fun startEngine() {
    viewModelScope.launch {
      addLog("SYSTEM_INIT: Booting Autonomous AI Core...")
      delay(800)
      addLog("ESTABLISHING_LINK: Node.js Orchestrator <-> Matrix")
      delay(400)
      addLog("CLAUDE_API_SYNC: Connected. Awaiting intelligence loops.")
      delay(1200)

      while (true) {
        val streamIndex = Random.nextInt(4)
        val stream = _state.value.streams[streamIndex]

        val newStreamStatus = when (streamIndex) {
          0 -> listOf("SEARCH", "ARBITRAGE", "PROFIT_SYNC").random()
          1 -> listOf("GEN_COPY", "DEPLOY_TWEET", "IDLE").random()
          2 -> listOf("MEMPOOL_SCAN", "LIQUIDITY_SNIPE", "HOLD").random()
          else -> listOf("SCRAPING", "SELL_PAYLOAD", "WAITING").random()
        }

        val earnsMoney = newStreamStatus in listOf("PROFIT_SYNC", "DEPLOY_TWEET", "LIQUIDITY_SNIPE", "SELL_PAYLOAD")
        val earnAmount = if (earnsMoney) Random.nextDouble(0.40, 18.50) else 0.0

        val activeState = newStreamStatus != "IDLE" && newStreamStatus != "WAITING" && newStreamStatus != "HOLD"

        _state.update { curr ->
          val fmt = String.format(Locale.US, "%.2f", earnAmount)
          val newLogs = curr.logs.toMutableList()

          if (earnsMoney) {
            newLogs.add("[+$$fmt] ${stream.name}: $newStreamStatus")
          } else {
            if (Random.nextFloat() > 0.6f) newLogs.add("[SYS] ${stream.id}-> $newStreamStatus")
          }
          if (newLogs.size > 50) newLogs.removeAt(0)

          val updatedStreams = curr.streams.mapIndexed { index, st ->
            if (index == streamIndex) {
              st.copy(
                active = activeState,
                status = newStreamStatus,
                earnings = st.earnings + earnAmount,
                tasksCompleted = st.tasksCompleted + if (earnsMoney) 1 else 0
              )
            } else st
          }

          curr.copy(
            totalEarnings = curr.totalEarnings + earnAmount,
            logs = newLogs,
            activeEngines = updatedStreams.count { it.active },
            streams = updatedStreams
          )
        }
        delay(Random.nextLong(300, 1200))
      }
    }
  }

  private fun addLog(msg: String) {
    _state.update { curr ->
      val newLogs = curr.logs.toMutableList()
      newLogs.add(msg)
      curr.copy(logs = newLogs)
    }
  }
}

// --- Activity & UI ---

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
          DashboardScreen(modifier = Modifier.padding(innerPadding))
        }
      }
    }
  }
}

@Composable
fun DashboardScreen(modifier: Modifier = Modifier, viewModel: EngineViewModel = viewModel()) {
  val state by viewModel.state.collectAsState()

  // Apply a subtle CRT scanline effect via Modifier.drawBehind
  Column(
    modifier = modifier
      .fillMaxSize()
      .drawBehind {
        val yCount = (size.height / 4f).toInt()
        for (i in 0..yCount) {
          drawLine(
            color = Color.Black.copy(alpha = 0.2f),
            start = Offset(0f, i * 4f),
            end = Offset(size.width, i * 4f),
            strokeWidth = 1f
          )
        }
      }
      .padding(16.dp)
  ) {
    HeaderSection(state.activeEngines)
    Spacer(modifier = Modifier.height(24.dp))
    RevenueDisplay(state.totalEarnings)
    Spacer(modifier = Modifier.height(32.dp))
    Text(
      text = "ORCHESTRATOR NODES",
      color = NeonCyan,
      style = MaterialTheme.typography.labelSmall,
      letterSpacing = 2.sp,
      modifier = Modifier.padding(bottom = 8.dp)
    )
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f)
    ) {
      items(state.streams) { stream ->
        StreamCard(stream)
      }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    TerminalConsole(state.logs)
  }
}

@Composable
fun HeaderSection(activeEngines: Int) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(modifier = Modifier.size(12.dp).background(NeonCyan, RoundedCornerShape(50)))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "SYSTEM: OPERATIONAL",
        color = NeonCyan,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        letterSpacing = 2.sp
      )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = "AGENT_X_09",
        color = TextPrimary.copy(alpha = 0.5f),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
      )
      Icon(
        imageVector = Icons.Default.Memory, // Using Memory instead of settings to match constraints
        contentDescription = "Settings",
        tint = TextPrimary.copy(alpha = 0.5f),
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

@Composable
fun RevenueDisplay(totalEarnings: Double) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
      .padding(24.dp) // Nested box so we handle border properly if needed
  ) {
    // Top right glow
    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .offset(x = 16.dp, y = (-16).dp)
        .size(96.dp)
        .background(
          brush = Brush.radialGradient(
             colors = listOf(NeonCyan.copy(alpha = 0.15f), Color.Transparent)
          )
        )
    )

    Column {
      Text(
        text = "TOTAL REVENUE YIELD",
        color = NeonCyan,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        letterSpacing = 1.sp
      )
      val formatter = NumberFormat.getCurrencyInstance(Locale.US)
      val formattedParts = formatter.format(totalEarnings).split(".")
      
      Row(verticalAlignment = Alignment.Bottom) {
        AnimatedContent(
          targetState = formattedParts[0],
          transitionSpec = {
            fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
          },
          label = "RevenueDollars"
        ) { dollars ->
          Text(
            text = dollars,
            color = NeonCyan,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 36.sp),
            fontWeight = FontWeight.Bold
          )
        }
        
        AnimatedContent(
          targetState = formattedParts.getOrElse(1) { "00" },
          transitionSpec = {
            fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
          },
          label = "RevenueCents"
        ) { cents ->
          Text(
            text = ".$cents",
            color = NeonCyan.copy(alpha = 0.7f),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
            modifier = Modifier.padding(bottom = 6.dp)
          )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "+12.4%",
          color = NeonGreen,
          style = MaterialTheme.typography.labelSmall
        )
      }
      
      Spacer(modifier = Modifier.height(16.dp))
      
      // Progress Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .background(Color(0xFF1A1A1A), RoundedCornerShape(50)),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.7f)
            .background(NeonCyan, RoundedCornerShape(50))
        )
      }
      
      Spacer(modifier = Modifier.height(8.dp))
      
      Row {
        Text(
          text = "P: 70% | R: 30%",
          color = Color.Gray,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          letterSpacing = 1.sp
        )
      }
    }
  }
}

@Composable
fun StreamCard(stream: RevenueStream) {
  val statusColor = if (stream.active) stream.color else WhiteAlpha05
  
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = StreamCardPanel),
    border = BorderStroke(1.dp, WhiteAlpha05),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Icon(
          imageVector = stream.icon,
          contentDescription = stream.name,
          tint = stream.color,
          modifier = Modifier.size(24.dp).alpha(if (stream.active) 1f else 0.5f)
        )
        // Blinking indicator
        Box(
          modifier = Modifier
            .size(6.dp)
            .background(
              color = if (stream.active) stream.color else Color.Transparent,
              shape = RoundedCornerShape(50)
            )
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stream.name.uppercase(),
        color = WhiteAlpha05.copy(alpha = 0.4f),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        letterSpacing = 1.sp
      )
      Text(
        text = "$${String.format(Locale.US, "%.2f", stream.earnings)}",
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
      )
      Text(
        text = stream.status,
        color = statusColor,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
      )
    }
  }
}

@Composable
fun TerminalConsole(logs: List<String>) {
  val listState = rememberLazyListState()
  
  LaunchedEffect(logs.size) {
    if (logs.isNotEmpty()) {
      listState.animateScrollToItem(logs.size - 1)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .height(180.dp)
      .background(Color.Black, RoundedCornerShape(16.dp))
      .border(1.dp, WhiteAlpha05, RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "AGENT LOGS v2.04",
        color = NeonCyan,
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 1.sp
      )
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(6.dp).background(Color.Red, RoundedCornerShape(50)))
        Box(modifier = Modifier.size(6.dp).background(Color.Yellow, RoundedCornerShape(50)))
        Box(modifier = Modifier.size(6.dp).background(Color.Green, RoundedCornerShape(50)))
      }
    }
    HorizontalDivider(color = WhiteAlpha05, modifier = Modifier.padding(vertical = 8.dp))
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize()
    ) {
      items(logs) { log ->
        val logColor = when {
          log.contains("[+$") -> NeonGreen
          log.contains("SYSTEM_INIT") || log.contains("ESTABLISHING_LINK") -> NeonCyan
          else -> TextPrimary.copy(alpha = 0.8f)
        }
        Text(
          text = log,
          color = logColor,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          modifier = Modifier.padding(vertical = 2.dp)
        )
      }
    }
  }
}

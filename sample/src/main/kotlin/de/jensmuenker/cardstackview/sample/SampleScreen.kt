package de.jensmuenker.cardstackview.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jensmuenker.cardstackview.CardStack
import de.jensmuenker.cardstackview.CardStackConfig
import de.jensmuenker.cardstackview.Direction
import de.jensmuenker.cardstackview.StackFrom
import de.jensmuenker.cardstackview.rememberCardStackState
import kotlinx.coroutines.launch

@Composable
fun SampleScreen() {
    val spots = remember { sampleSpots() }
    val state = rememberCardStackState()
    val scope = rememberCoroutineScope()
    val config =
        remember {
            CardStackConfig(stackFrom = StackFrom.Top, directions = Direction.Freedom)
        }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        CardStack(
            items = spots,
            state = state,
            config = config,
            key = { _, spot -> spot.id },
            modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 24.dp),
            overlay = { direction, ratio ->
                if (direction != null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(direction.name.uppercase(), color = Color.White.copy(alpha = ratio), fontSize = 32.sp)
                    }
                }
            },
        ) { spot, _ -> SpotCard(spot) }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Button(onClick = { scope.launch { state.swipe(Direction.Left) } }) { Text("Skip") }
            Button(onClick = { scope.launch { state.rewind() } }) { Text("Rewind") }
            Button(onClick = { scope.launch { state.swipe(Direction.Right) } }) { Text("Like") }
        }
    }
}

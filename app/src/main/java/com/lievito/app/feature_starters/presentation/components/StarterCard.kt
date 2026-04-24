package com.lievito.app.feature_starters.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.room.util.TableInfo
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.model.feedProgress
import com.lievito.app.feature_starters.domain.model.formatRemainingTime

@Composable
fun StarterCard(starter: Starter,
                currentTime: Long,
                onClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        //border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ){
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                AsyncImage(
                    model = starter.imageUrl,
                    contentDescription = starter.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator({starter.feedProgress(currentTime)},
                drawStopIndicator = {})

            Spacer(modifier = Modifier.height(8.dp))

            Text(starter.name, style = MaterialTheme.typography.titleSmall)
            Text(starter.formatRemainingTime(currentTime), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun NewStarterCard(onClick: () -> Unit){
    Column(horizontalAlignment = Alignment.CenterHorizontally)
    {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f),
            onClick = onClick,
            //border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ){
            Box(
             modifier = Modifier.fillMaxSize(),
             contentAlignment = Alignment.Center
            ){
                Icon(
                    painter = painterResource(id = R.drawable.ic_plus),
                    contentDescription = null) 
            }
        }
        Text("New starter", style= MaterialTheme.typography.titleSmall)
    }
}
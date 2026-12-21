package dev.foyer.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.foyer.domain.*
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource

val FoyerColors = darkColorScheme(
    primary = Color(0xffd5ff64), onPrimary = Color(0xff17200a),
    background = Color(0xff10121b), surface = Color(0xff10121b),
    surfaceVariant = Color(0xff222633), onSurface = Color(0xfff6f7fa),
    onSurfaceVariant = Color(0xffb6bdcc), secondaryContainer = Color(0xffd5ff64),
    onSecondaryContainer = Color(0xff17200a), outlineVariant = Color(0xff303441)
)

@Composable
fun FavoriteButton(film: Film, onToggle: (Int) -> Unit, expanded: Boolean = false) {
    val label = stringResource(if (film.favorite) Res.string.remove else Res.string.add)
    val symbol = if (film.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder
    val modifier = Modifier.testTag("favorite-${film.id}")
    if (expanded) {
        Button({ onToggle(film.id) }, modifier.fillMaxWidth().heightIn(min = 50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (film.favorite) FoyerColors.surfaceVariant else FoyerColors.primary,
                contentColor = if (film.favorite) FoyerColors.primary else FoyerColors.onPrimary
            )) {
            Icon(symbol, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, fontWeight = FontWeight.Bold)
        }
    } else {
        IconButton({ onToggle(film.id) }, modifier,
            colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xb510121b))) {
            Icon(symbol, label, tint = if (film.favorite) FoyerColors.primary else Color.White)
        }
    }
}

@Composable
fun Rating(value: Double) {
    Row(Modifier.clip(CircleShape).background(FoyerColors.primary).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Star, stringResource(Res.string.rating), Modifier.size(14.dp), FoyerColors.onPrimary)
        Spacer(Modifier.width(3.dp))
        Text(value.toString(), color = FoyerColors.onPrimary, fontSize = 13.sp, lineHeight = 16.sp,
            fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FilmCard(film: Film, open: (Int) -> Unit, favorite: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().testTag("film-${film.id}").clip(RoundedCornerShape(15.dp))
        .clickable { open(film.id) }) {
        Box(Modifier.fillMaxWidth().aspectRatio(.76f).clip(RoundedCornerShape(15.dp))) {
            Poster(film, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.TopEnd).padding(5.dp)) { FavoriteButton(film, favorite) }
            film.rating?.let { rating ->
                Box(Modifier.align(Alignment.BottomStart).padding(10.dp)) { Rating(rating) }
            }
        }
        Text(film.title ?: stringResource(Res.string.untitled), Modifier.padding(top = 10.dp),
            maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 16.sp, lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold)
        Text(listOfNotNull(film.year?.toString(), film.genres?.substringBefore(',')).joinToString("  ·  "),
            color = FoyerColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun Warning(problem: Problem, cached: Boolean, retry: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(12.dp))
        .background(FoyerColors.surfaceVariant).padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        val status = if (cached) " · " + stringResource(Res.string.cache) else ""
        Text(problem.message() + status, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        TextButton(retry) { Text(stringResource(Res.string.retry)) }
    }
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.cloud.CloudNewsComment
import com.example.data.cloud.CloudNewsReaction
import com.example.data.local.NewsEntity
import com.example.ui.components.CategoryHeaderChip
import com.example.ui.components.EmbeddedNewsVideoPlayer
import com.example.ui.components.NewsCommentsSection
import com.example.ui.components.PlacePhotoImage
import com.example.ui.components.StatusPill
import com.example.ui.components.drawableForKey
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.ChickYellowSoft
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import com.example.util.DeviceActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    newsItems: List<NewsEntity>,
    newsReactions: List<CloudNewsReaction>,
    newsComments: List<CloudNewsComment>,
    isSignedIn: Boolean,
    currentUserId: String?,
    isRefreshing: Boolean,
    onRefreshNews: (String) -> Unit,
    onToggleLike: (NewsEntity) -> Unit,
    onSubmitComment: (String, String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onOpenAlertsSettings: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var selectedCategory by remember { mutableStateOf("TODAS") }
    var searchQuery by remember { mutableStateOf("") }
    var activeArticleId by remember { mutableStateOf<String?>(null) }

    val urgentBanner = remember(newsItems) { newsItems.firstOrNull { it.urgent } }
    val filtered = remember(newsItems, selectedCategory) {
        newsItems.filter {
            when (selectedCategory) {
                "TODAS" -> true
                "VIDEOS" -> it.videoUrl.isNotBlank()
                else -> it.category == selectedCategory
            }
        }
    }

    val likeStatsFor: (NewsEntity) -> Pair<Int, Boolean> = { item ->
        if (isSignedIn && currentUserId != null) {
            val matching = newsReactions.filter { it.newsId == item.id }
            val count = matching.size + item.likesCount
            val liked = matching.any { it.authorId == currentUserId }
            count to liked
        } else {
            item.likesCount to item.liked
        }
    }

    val commentCountFor: (NewsEntity) -> Int = { item ->
        val cloudCount = newsComments.count { it.newsId == item.id }
        maxOf(cloudCount, item.commentsCount)
    }

    val runWebSearch = {
        keyboardController?.hide()
        onRefreshNews(searchQuery.trim())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Noticias", style = MaterialTheme.typography.headlineSmall, color = NavyDeep)
                }
                IconButton(
                    onClick = { onRefreshNews(searchQuery.trim()) },
                    modifier = Modifier.testTag("news_refresh_button")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = NavyDeep)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Buscar noticias recientes",
                            tint = NavyDeep
                        )
                    }
                }
                IconButton(onClick = onOpenAlertsSettings) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Configurar alertas urgentes",
                        tint = CoralSunset
                    )
                }
            }
        }

        // Live Internet News Search Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar noticia...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = NavyDeep) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                onRefreshNews("")
                            }) {
                                Icon(Icons.Rounded.Clear, stringResource(R.string.cd_clear_search), tint = SlateMuted)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runWebSearch() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = NavyDeep,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.weight(1f).testTag("news_search_input")
                )
                Button(
                    onClick = { runWebSearch() },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = ChickYellow),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp).testTag("news_search_button")
                ) {
                    Text("Buscar")
                }
            }
        }

        // Urgent Alert Banner (Coral accent)
        if (urgentBanner != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoralSunset)
                        .clickable { activeArticleId = urgentBanner.id }
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, null, tint = ChickYellow, modifier = Modifier.size(18.dp))
                        Text("ALERTA URGENTE · ${urgentBanner.source}", style = MaterialTheme.typography.labelLarge, color = ChickYellow)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(urgentBanner.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(urgentBanner.summary, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFEFEA))
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "TODAS" to "Todas",
                    "VIDEOS" to "Con video",
                    "SERVICIOS" to "Servicios",
                    "TRAFICO" to "Tráfico",
                    "CULTURA" to "Cultura",
                    "DEPORTES" to "Deportes",
                    "COMUNIDAD" to "Comunidad"
                ).forEach { (code, label) ->
                    CategoryHeaderChip(
                        label = label,
                        selected = selectedCategory == code,
                        onClick = { selectedCategory = code },
                        accentSelected = if (code == "VIDEOS") CoralSunset else NavyDeep
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val (likeCount, isLiked) = likeStatsFor(item)
            val commentCount = commentCountFor(item)
            val pillColors = when (item.category) {
                "SERVICIOS" -> CoralSoft to CoralDeep
                "TRAFICO" -> ChickYellowSoft to NavyDeep
                "CULTURA" -> NavySoft to NavyDeep
                else -> Color(0xFFE3F7F0) to Color(0xFF138A63)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PureWhite)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    .clickable { activeArticleId = item.id }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (item.imageUrl.isNotBlank() || drawableForKey(item.imageKey) != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PlacePhotoImage(
                            photoUrl = item.imageUrl,
                            fallbackKey = item.imageKey,
                            contentDescription = item.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        if (item.videoUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(CoralSunset.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, "Ver video", tint = PureWhite, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(item.category, pillColors.first, pillColors.second)
                        if (item.videoUrl.isNotBlank()) {
                            StatusPill("Video", CoralSunset, PureWhite, Icons.Rounded.PlayArrow)
                        }
                    }
                    Text(item.timeLabel, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                }
                Text(item.title, style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                Text(item.summary, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleLike(item) },
                            modifier = Modifier.testTag("news_like_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isLiked) "Quitar like" else "Dar like",
                                tint = if (isLiked) CoralSunset else NavyDeep
                            )
                        }
                        Text(
                            text = "$likeCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLiked) CoralSunset else NavyDeep
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = { activeArticleId = item.id }) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Comentarios",
                                tint = NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text("$commentCount", style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.source, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        IconButton(onClick = {
                            val shareExtra = if (item.linkUrl.isNotBlank()) "\n${item.linkUrl}" else ""
                            DeviceActions.shareText(context, item.title, "${item.title}\n\n${item.summary}$shareExtra\n— Vía Primogénita Cumaná")
                        }) {
                            Icon(Icons.Rounded.Share, stringResource(R.string.cd_share), tint = NavyDeep)
                        }
                    }
                }
            }
        }
    }

    val article = newsItems.firstOrNull { it.id == activeArticleId }
    if (article != null) {
        val (likeCount, isLiked) = likeStatsFor(article)
        val articleComments = newsComments.filter { it.newsId == article.id }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeArticleId = null },
            sheetState = sheetState,
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(article.category, ChickYellow, NavyDeep)
                        if (article.videoUrl.isNotBlank()) {
                            StatusPill("Video", CoralSunset, PureWhite, Icons.Rounded.PlayArrow)
                        }
                    }
                    IconButton(onClick = { activeArticleId = null }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = SlateMuted)
                    }
                }
                Text(article.title, style = MaterialTheme.typography.headlineSmall, color = NavyDeep)
                Text("${article.source} · ${article.timeLabel}", style = MaterialTheme.typography.labelMedium, color = SlateMuted)

                // Embedded video player when article contains a video, otherwise real photo
                if (article.videoUrl.isNotBlank()) {
                    EmbeddedNewsVideoPlayer(
                        videoUrl = article.videoUrl,
                        thumbnailUrl = article.imageUrl,
                        fallbackKey = article.imageKey
                    )
                } else if (article.imageUrl.isNotBlank() || drawableForKey(article.imageKey) != null) {
                    PlacePhotoImage(
                        photoUrl = article.imageUrl,
                        fallbackKey = article.imageKey,
                        contentDescription = article.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Text(article.body, style = MaterialTheme.typography.bodyLarge, color = NavyDeep)

                // Like + Share Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onToggleLike(article) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiked) CoralSunset else NavySoft,
                            contentColor = if (isLiked) PureWhite else NavyDeep
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("news_detail_like_button")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isLiked) "Me gusta ($likeCount)" else "Like ($likeCount)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val shareExtra = if (article.linkUrl.isNotBlank()) "\n${article.linkUrl}" else ""
                            DeviceActions.shareText(context, article.title, "${article.title}\n\n${article.body}$shareExtra\n— Vía Primogénita Cumaná")
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Compartir", color = NavyDeep)
                    }
                }

                if (article.linkUrl.startsWith("http")) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.linkUrl)))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = ChickYellow),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ver fuente")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NewsCommentsSection(
                    comments = articleComments,
                    isSignedIn = isSignedIn,
                    currentUserId = currentUserId,
                    onSubmitComment = { text -> onSubmitComment(article.id, text) },
                    onDeleteComment = onDeleteComment,
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = onAuthError
                )
            }
        }
    }
}

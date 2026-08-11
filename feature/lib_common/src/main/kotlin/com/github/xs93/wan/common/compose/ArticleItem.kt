package com.github.xs93.wan.common.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.github.xs93.wan.common.R
import com.github.xs93.wan.model.entity.Article

/**
 * 文章列表 item Compose 版, 对应原 common_item_article.xml + CommonArticleListAdapter。
 *
 * @author XuShuai
 */

// 与 XML 颜色资源保持一致
private val TagRed = Color(0xFFFF3A3A)      // common_article_tag_red
private val TagGreen = Color(0xFF4CAF50)    // common_article_tag_green
private val CollectChecked = Color(0xFFB22C01)
private val CollectNormal = Color(0xFF757575)

@Composable
fun ArticleItem(
    article: Article,
    onClick: (Article) -> Unit,
    onCollectClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = remember(article.title) {
        HtmlCompat.fromHtml(article.title, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
    }
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick(article) },
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = article.showAuthorName,
                    fontSize = 13.sp,
                    color = onSurfaceVariant,
                )
                if (article.isTop) {
                    Text(
                        text = stringResource(R.string.common_article_tag_top),
                        fontSize = 11.sp,
                        color = TagRed,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                if (article.fresh) {
                    Text(
                        text = stringResource(R.string.common_article_tag_new),
                        fontSize = 11.sp,
                        color = TagRed,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                article.tags.take(2).forEach { tag ->
                    Text(
                        text = tag.name,
                        fontSize = 11.sp,
                        color = TagGreen,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = article.niceDate,
                    fontSize = 12.sp,
                    color = onSurfaceVariant,
                )
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 10.dp),
            )

            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.common_article_chapter_name,
                        article.superChapterName,
                        article.chapterName,
                    ),
                    fontSize = 12.sp,
                    color = onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.common_ic_collect_checked),
                    contentDescription = null,
                    tint = if (article.collect) CollectChecked else CollectNormal,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 16.dp),
                        ) { onCollectClick(article) },
                )
            }
        }
    }
}

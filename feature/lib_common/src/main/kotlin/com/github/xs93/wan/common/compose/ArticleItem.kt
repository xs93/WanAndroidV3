package com.github.xs93.wan.common.compose

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.common.R
import com.github.xs93.wan.model.entity.Article
import com.github.xs93.wan.model.entity.Tag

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

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp,
        onClick = { onClick(article) },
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
                        modifier = Modifier
                            .height(14.dp)
                            .padding(start = 4.dp)
                            .border(1.dp, color = TagRed, shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                        fontSize = 9.sp,
                        color = TagRed,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            baselineShift = BaselineShift(0.1f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                if (article.fresh) {
                    Text(
                        text = stringResource(R.string.common_article_tag_new),
                        modifier = Modifier
                            .height(14.dp)
                            .padding(start = 4.dp)
                            .border(1.dp, color = TagRed, shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                        fontSize = 9.sp,
                        color = TagRed,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            baselineShift = BaselineShift(0.1f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                article.tags.take(2).forEach { tag ->
                    Text(
                        text = tag.name,
                        modifier = Modifier
                            .height(14.dp)
                            .padding(start = 4.dp)
                            .border(1.dp, color = TagGreen, shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                        fontSize = 9.sp,
                        color = TagGreen,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            baselineShift = BaselineShift(0.1f)
                        ),
                        textAlign = TextAlign.Center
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

@Preview
@Composable
private fun ArticleItemPreview() {
    AppTheme {
        ArticleItem(
            article = Article(
                adminAdd = false,
                apkLink = "",
                audit = 1,
                author = "xs93",
                canEdit = false,
                chapterId = 408,
                chapterName = "自定义 View",
                collect = true,
                courseId = 13,
                desc = "",
                descMd = "",
                envelopePic = "",
                fresh = true,
                host = "",
                id = 12345,
                isAdminAdd = false,
                link = "https://www.wanandroid.com/blog/show/12345",
                niceDate = "2026-09-14 10:30",
                niceShareDate = "",
                origin = "",
                prefix = "",
                projectLink = "",
                publishTime = 0L,
                realSuperChapterId = 408,
                selfVisible = 0,
                shareDate = null,
                shareUser = "",
                superChapterId = 408,
                superChapterName = "体系",
                tags = listOf(Tag("Compose", ""), Tag("项目", "")),
                title = "Jetpack Compose 自定义列表项完全指南",
                type = 1,
                userId = 1,
                visible = 1,
                zan = 0,
            ),
            onClick = {},
            onCollectClick = {},
        )
    }
}
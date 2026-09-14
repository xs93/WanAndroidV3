package com.github.xs93.ui.compose.widget

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.xs93.ui.compose.widget.WrapContentTabRowDefaults.Tab
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * 内容宽度包裹并整体居中的 TabRow 控件。
 *
 * Material3 的 TabRow/Tab 内部均硬编码了 fillMaxWidth, 无法实现内容包裹居中,
 * 本控件用 Row + 自绘 Tab 实现, 支持两种使用方式:
 * - 传入 [PagerState]: 指示器与 HorizontalPager 滑动实时联动(手指拖动与点击翻页动画都跟随)
 * - 传入 selectedTabIndex: 脱离 Pager 独立使用, 指示器以弹簧动画跟随选中项
 *
 * 插槽化设计:
 * - tabContent: 每个 Tab 的内容插槽, 简单场景可直接用 [WrapContentTabRowDefaults.Tab]
 * - indicator: 指示器插槽(普通 @Composable () -> Unit, 与 divider 一致), 默认
 *   [WrapContentTabRowDefaults.Indicator], 传 {} 可不绘制
 * - divider: 分割线插槽, 默认 HorizontalDivider, 传 {} 可不绘制
 *
 */

/**
 * 与 HorizontalPager 联动的用法。
 *
 * @param pagerState Pager 状态, 指示器跟随其 currentPage + currentPageOffsetFraction 插值
 * @param tabCount Tab 数量, 默认取 pagerState.pageCount
 * @param tabSpacing Tab 之间的间隔
 * @param onTabClick Tab 点击行为, 默认 animateScrollToPage 滚动到对应页
 */
@Composable
fun WrapContentTabRow(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    tabCount: Int = pagerState.pageCount,
    tabSpacing: Dp = 0.dp,
    onTabClick: ((Int) -> Unit)? = null,
    indicator: @Composable () -> Unit = { WrapContentTabRowDefaults.Indicator() },
    divider: @Composable () -> Unit = { HorizontalDivider() },
    tabContent: @Composable (index: Int, selected: Boolean, onClick: () -> Unit) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val handleTabClick: (Int) -> Unit = onTabClick ?: { index ->
        scope.launch { pagerState.animateScrollToPage(index) }
    }
    WrapContentTabRowImpl(
        tabCount = tabCount,
        // 以 lambda 形式延迟读取: 滑动偏移在指示器的 layout 阶段读取, 滑动过程零重组;
        // selectedIndex 用 targetPage(目标页)而非 currentPage, 跨页动画时不经过中间页,
        // 避免点击不相邻 Tab 时中间 Tab 出现「选中又立即取消」的闪烁
        position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
        selectedIndex = pagerState.targetPage,
        onTabClick = handleTabClick,
        tabSpacing = tabSpacing,
        modifier = modifier,
        indicator = indicator,
        divider = divider,
        tabContent = tabContent,
    )
}

/**
 * 脱离 Pager 独立使用的用法, 指示器以 [animationSpec] 动画跟随选中项。
 *
 * @param selectedTabIndex 当前选中的 Tab 下标
 * @param onTabSelected Tab 点击回调
 * @param tabCount Tab 数量
 * @param tabSpacing Tab 之间的间隔
 */
@Composable
fun WrapContentTabRow(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabCount: Int,
    modifier: Modifier = Modifier,
    tabSpacing: Dp = 0.dp,
    animationSpec: AnimationSpec<Float> = spring(stiffness = Spring.StiffnessMediumLow),
    indicator: @Composable () -> Unit = { WrapContentTabRowDefaults.Indicator() },
    divider: @Composable () -> Unit = { HorizontalDivider() },
    tabContent: @Composable (index: Int, selected: Boolean, onClick: () -> Unit) -> Unit,
) {
    val animatedPosition = remember { Animatable(selectedTabIndex.toFloat()) }
    LaunchedEffect(selectedTabIndex) {
        animatedPosition.animateTo(selectedTabIndex.toFloat(), animationSpec)
    }
    WrapContentTabRowImpl(
        tabCount = tabCount,
        // 同样延迟读取动画值: 动画期间不重组, 只触发指示器重新布局
        position = { animatedPosition.value },
        selectedIndex = selectedTabIndex,
        onTabClick = onTabSelected,
        tabSpacing = tabSpacing,
        modifier = modifier,
        indicator = indicator,
        divider = divider,
        tabContent = tabContent,
    )
}

/**
 * [WrapContentTabRow] 指示器作用域, 通过 [LocalWrapContentTabRowIndicatorScope] 提供给指示器插槽。
 * 提供绘制指示器所需的实时数据(均为绝对坐标, x 恒从 Tab 组内容区左边缘计, 不随 RTL 镜像)。
 *
 * 自定义指示器通常无需直接接触本接口, 用顶层 [tabIndicatorOffset] 即可完成
 * 「跟随 Tab 的测量 + 定位」; 需要更底层控制时再读取 [tabBounds] / [interpolatedBounds]。
 */
@Stable
interface WrapContentTabRowIndicatorScope {

    /** 连续滑动位置(整数页 + 偏移), 联动 Pager 时逐帧变化; 逻辑页码, RTL 下语义不变 */
    val position: Float

    /** 第 [index] 个 Tab 实测 bounds(绝对坐标, 相对 Tab 组内容区左上角), 首帧布局完成前为 null */
    fun tabBounds(index: Int): Rect?

    /** 在 [position] 相邻两个 Tab 的 bounds 间线性插值得到的区域(绝对坐标), 数据不足时为 null */
    fun interpolatedBounds(): Rect?
}

/** 在 [WrapContentTabRow] 内部为指示器插槽提供 [WrapContentTabRowIndicatorScope]。 */
val LocalWrapContentTabRowIndicatorScope =
    staticCompositionLocalOf<WrapContentTabRowIndicatorScope?> { null }

/**
 * 将内容测量并定位到插值后的 Tab bounds, 供指示器复用(自定义指示器可用)。
 *
 * - [widthFraction]: 内容宽度占 Tab 插值宽度的比例, 1f 填满 Tab, 0.5f 为一半
 * - [horizontalAlignment]: 内容宽度小于 Tab 时, 在 Tab 水平范围内的对齐方式(默认为居中)
 * - 高度按内容自身高度, 底边与 Tab 底边对齐
 *
 * 在 layout 阶段读取 [WrapContentTabRowIndicatorScope.interpolatedBounds],
 * 滑动时只触发重新布局、不触发重组; bounds 未就绪(首帧)时不占位不绘制。
 */
@Composable
fun Modifier.tabIndicatorOffset(
    widthFraction: Float = 1f,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
): Modifier {
    val scope = LocalWrapContentTabRowIndicatorScope.current ?: return this
    return this.layout { measurable, _ ->
        val bounds = scope.interpolatedBounds()
        if (bounds == null) {
            layout(0, 0) {}
        } else {
            val widthPx = (bounds.width * widthFraction.coerceIn(0f, 1f)).roundToInt()
            val placeable = measurable.measure(Constraints.fixedWidth(widthPx))
            val xPx = when (horizontalAlignment) {
                Alignment.Start -> bounds.left
                Alignment.CenterHorizontally -> bounds.center.x - placeable.width / 2f
                else -> bounds.right - placeable.width
            }.roundToInt()
            // 底边对齐 Tab 底边(绝对坐标放置, 不随 RTL 镜像), 与 bounds 坐标系一致
            val yPx = (bounds.bottom - placeable.height).roundToInt()
            layout(placeable.width, placeable.height) {
                placeable.place(xPx, yPx)
            }
        }
    }
}

private class WrapContentTabRowIndicatorScopeImpl(
    private val tabCount: Int,
    private val positionProvider: () -> Float,
    private val bounds: Map<Int, Rect>,
) : WrapContentTabRowIndicatorScope {

    override val position: Float
        get() = positionProvider().coerceIn(0f, (tabCount - 1).coerceAtLeast(0).toFloat())

    override fun tabBounds(index: Int): Rect? = bounds[index]

    override fun interpolatedBounds(): Rect? {
        val fromIndex = floor(position).toInt()
        val toIndex = ceil(position).toInt()
        val from = bounds[fromIndex] ?: return null
        val to = bounds[toIndex] ?: from
        val fraction = position - fromIndex
        return Rect(
            left = from.left + (to.left - from.left) * fraction,
            top = from.top,
            right = from.right + (to.right - from.right) * fraction,
            bottom = from.bottom,
        )
    }
}

/** [WrapContentTabRow] 的默认组件: Tab / 文字 Tab 与 M3 风格短指示器。 */
object WrapContentTabRowDefaults {

    /**
     * M3 风格短指示器: 宽度为 Tab 的 [widthFraction]、居中于 Tab 下方, 位置与宽度随滑动位置插值。
     *
     * 测量 + 定位完全复用顶层 [tabIndicatorOffset], 这里只叠加视觉(高度/形状/颜色),
     * 自定义指示器也可照此模式组合。
     *
     * @param shape 指示器形状, 默认顶部圆角(圆角半径取 [height]), 可传入任意 [Shape] 自定义
     */
    @Composable
    fun Indicator(
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.primary,
        height: Dp = 3.dp,
        widthFraction: Float = 0.5f,
        shape: Shape = RoundedCornerShape(topStart = height, topEnd = height),
    ) {
        Box(
            modifier = modifier
                .tabIndicatorOffset(widthFraction = widthFraction)
                .height(height)
                .clip(shape)
                .background(color)
        )
    }

    /**
     * 内容插槽化的 Tab: 容器负责高度填充、点击区域、内边距与选中颜色过渡,
     * 内容由 content 插槽绘制, 便于自定义(图标 + 文字、任意 composable 等)。
     *
     * content 插槽接收动画后的 contentColor, 用于给自定义内容着色;
     * 内容在 Tab 内默认居中, 也可用 BoxScope.align 覆盖对齐方式。
     *
     * @param contentPadding Tab 内容的内边距, 置于点击区域之内(点击区含 padding)
     */
    @Composable
    fun Tab(
        selected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        contentPadding: PaddingValues = PaddingValues(0.dp),
        selectedContentColor: Color = MaterialTheme.colorScheme.primary,
        unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        content: @Composable BoxScope.(contentColor: Color) -> Unit,
    ) {
        val contentColor by animateColorAsState(
            targetValue = if (selected) selectedContentColor else unselectedContentColor,
            label = "tabContentColor"
        )
        Box(
            modifier = modifier
                .fillMaxHeight()
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = null,
                    indication = null,
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            content(contentColor)
        }
    }

    /**
     * 文字 Tab 便捷实现: 在 [Tab] 的内容插槽中绘制标题文字, 参数同 [Tab]。
     */
    @Composable
    fun TextTab(
        text: String,
        selected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        contentPadding: PaddingValues = PaddingValues(0.dp),
        selectedContentColor: Color = MaterialTheme.colorScheme.primary,
        unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Tab(
            selected = selected,
            onClick = onClick,
            modifier = modifier,
            contentPadding = contentPadding,
            selectedContentColor = selectedContentColor,
            unselectedContentColor = unselectedContentColor,
        ) { contentColor ->
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun WrapContentTabRowImpl(
    tabCount: Int,
    position: () -> Float,
    selectedIndex: Int,
    onTabClick: (Int) -> Unit,
    tabSpacing: Dp,
    modifier: Modifier,
    indicator: @Composable () -> Unit,
    divider: @Composable () -> Unit,
    tabContent: @Composable (index: Int, selected: Boolean, onClick: () -> Unit) -> Unit,
) {
    // 记录每个 Tab 在 Row 中的实际位置和尺寸(Row 与指示器同处于一个 Box, 原点一致)
    val tabBounds = remember { mutableStateMapOf<Int, Rect>() }

    Column(modifier = modifier) {
        // weight(1f): 调用方约束了高度时 Tab 区填满(扣除 divider), 未约束时按内容高度
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .fillMaxHeight()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(tabSpacing)) {
                    repeat(tabCount) { index ->
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .onGloballyPositioned {
                                    tabBounds[index] = it.boundsInParent()
                                }
                        ) {
                            tabContent(index, selectedIndex == index) { onTabClick(index) }
                        }
                    }
                }
                // position 以 provider 传入, 组合阶段不读取, 避免滑动偏移触发重组
                val indicatorScope =
                    WrapContentTabRowIndicatorScopeImpl(tabCount, position, tabBounds)
                CompositionLocalProvider(LocalWrapContentTabRowIndicatorScope provides indicatorScope) {
                    indicator()
                }
            }
        }
        divider()
    }
}


@Preview(name = "LTR", showBackground = true)
@Composable
private fun WrapContentTabRowLtrPreview() {
    MaterialTheme {
        WrapContentTabRow(
            selectedTabIndex = 1,
            onTabSelected = {},
            tabCount = 3,
            modifier = Modifier.height(48.dp),
            indicator = {
                WrapContentTabRowDefaults.Indicator(
                    height = 4.dp,
                    shape = RoundedCornerShape(4.dp)
                )
            },
            tabSpacing = 24.dp,
        ) { index, selected, onClick ->
            WrapContentTabRowDefaults.TextTab(
                text = listOf("探索", "广场", "问答")[index],
                selected = selected,
                onClick = onClick,
            )
        }
    }
}

/** locale = "ar" 让 Preview 以 RTL 布局方向渲染, 用于验证指示器在 RTL 下的定位 */
@Preview(name = "RTL", showBackground = true, locale = "ar")
@Composable
private fun WrapContentTabRowRtlPreview() {
    MaterialTheme {
        WrapContentTabRow(
            selectedTabIndex = 1,
            onTabSelected = {},
            tabCount = 3,
            modifier = Modifier.height(48.dp),
            tabSpacing = 24.dp,
        ) { index, selected, onClick ->
            WrapContentTabRowDefaults.TextTab(
                text = listOf("استكشاف", "الساحة", "الأسئلة")[index],
                selected = selected,
                onClick = onClick,
            )
        }
    }
}
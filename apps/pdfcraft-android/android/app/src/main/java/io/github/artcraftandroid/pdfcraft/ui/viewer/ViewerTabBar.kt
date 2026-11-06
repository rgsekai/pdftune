package io.github.artcraftandroid.pdfcraft.ui.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.pdfcraft.ui.AppViewModel
import io.github.artcraftandroid.pdfcraft.ui.LucideIcons
import io.github.artcraftandroid.pdfcraft.ui.OpenDocument
import io.github.artcraftandroid.pdfcraft.ui.pdfColors

val ViewerTabBarHeight = 40.dp

/**
 * A horizontal tab bar shown below the top bar in the viewer.
 * Supports:
 * - Switching tabs by tapping
 * - Swipe left / right gesture to switch between adjacent tabs
 * - Close button (X) on each tab
 * - Plus button (+) on the right to open additional documents
 */
@Composable
fun ViewerTabBar(
    vm: AppViewModel,
    activeDoc: OpenDocument,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = pdfColors
    val docs = vm.openDocuments
    var totalDrag by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ViewerTabBarHeight)
            .background(c.surface)
            .drawBehind {
                val line = 1.dp.toPx()
                drawRect(c.divider, Offset(0f, size.height - line), Size(size.width, line))
            }
            .pointerInput(docs.size, activeDoc) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        val threshold = 70.dp.toPx()
                        if (totalDrag < -threshold) {
                            vm.cycleTab(1) // swipe left -> next tab
                        } else if (totalDrag > threshold) {
                            vm.cycleTab(-1) // swipe right -> previous tab
                        }
                        totalDrag = 0f
                    },
                    onDragCancel = { totalDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    }
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Scrollable tabs strip
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (doc in docs) {
                val isSelected = (doc == activeDoc)
                val tabBg = if (isSelected) c.surfaceRaised else Color.Transparent
                val textColor = if (isSelected) c.text else c.textSecondary
                val textWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal

                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(tabBg)
                        .clickable(role = Role.Tab) { vm.selectDocument(doc) }
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = doc.title.removeSuffix(".pdf"),
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = textWeight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 140.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { vm.closeTab(doc) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LucideIcons.X,
                            contentDescription = "Close tab",
                            tint = if (isSelected) c.icon else c.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }

        // Plus icon button on the right
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .clickable(role = Role.Button, onClick = onBrowse),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LucideIcons.Plus,
                contentDescription = "Open new document",
                tint = c.accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}


package com.marlin.codelibrary.studio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageVector
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marlin.codelibrary.architecture.DocumentSummary
import com.marlin.codelibrary.core.MarlinIcon
import com.marlin.codelibrary.core.MarlinIconRegistry
import com.marlin.codelibrary.core.MarlinPalette
import com.marlin.codelibrary.core.MarlinSpace
import com.marlin.codelibrary.core.requireIcon

@Composable
fun StudioScreen(
    projects: List<DocumentSummary>,
    icons: MarlinIconRegistry,
    onCreateProject: () -> Unit,
    onOpenProject: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    palette: MarlinPalette = MarlinPalette(),
) {
    Column(
        modifier = modifier.fillMaxSize()
            .background(palette.background)
            .padding(horizontal = MarlinSpace.lg),
        verticalArrangement = Arrangement.spacedBy(MarlinSpace.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText(
                    "MARLIN",
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    ),
                )
                BasicText(
                    "Your creative studio",
                    style = TextStyle(
                        color = palette.foreground,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
            StudioIconAction(
                icon = icons.requireIcon(MarlinIcon.SEARCH),
                label = "Search projects",
                palette = palette,
                onClick = onSearch,
            )
        }

        CreateProjectCard(
            plusIcon = icons.requireIcon(MarlinIcon.PLUS),
            onClick = onCreateProject,
            palette = palette,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                "Recent projects",
                style = TextStyle(color = palette.foreground, fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
            )
            BasicText(
                "${projects.size} projects",
                style = TextStyle(color = palette.foregroundMuted, fontSize = 12.sp),
            )
        }

        if (projects.isEmpty()) {
            EmptyProjects(palette = palette)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        palette = palette,
                        onClick = { onOpenProject(project.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateProjectCard(
    plusIcon: ImageVector,
    onClick: () -> Unit,
    palette: MarlinPalette,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.accentContainer)
            .border(1.dp, palette.accent.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.accent),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                imageVector = plusIcon,
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(23.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BasicText(
                "Create new design",
                style = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            )
            BasicText(
                "Start with a blank canvas or custom size",
                style = TextStyle(color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp),
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: DocumentSummary,
    palette: MarlinPalette,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(16.dp))
            .background(palette.surface)
            .border(1.dp, palette.outline, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        ProjectArtworkPreview(palette = palette, modifier = Modifier.fillMaxWidth().height(112.dp))
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            BasicText(
                project.title,
                style = TextStyle(color = palette.foreground, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
            BasicText(
                "${project.width.toInt()} × ${project.height.toInt()} ${project.unit.name.lowercase()}",
                style = TextStyle(color = palette.foregroundMuted, fontSize = 11.sp),
                maxLines = 1,
            )
        }
    }
}

/** Lightweight vector thumbnail placeholder; replace with cached document previews when available. */
@Composable
private fun ProjectArtworkPreview(palette: MarlinPalette, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(palette.surfaceRaised)) {
        val unit = size.minDimension
        drawRoundRect(
            color = Color(0xFFF4F2EE),
            topLeft = Offset(size.width * 0.25f, size.height * 0.12f),
            size = Size(size.width * 0.5f, size.height * 0.76f),
            cornerRadius = CornerRadius(unit * 0.035f),
        )
        drawCircle(
            color = palette.accent,
            radius = unit * 0.12f,
            center = Offset(size.width * 0.5f, size.height * 0.43f),
        )
        val mark = Path().apply {
            moveTo(size.width * 0.38f, size.height * 0.62f)
            lineTo(size.width * 0.5f, size.height * 0.5f)
            lineTo(size.width * 0.62f, size.height * 0.62f)
            close()
        }
        drawPath(mark, color = palette.secondaryAccent)
    }
}

@Composable
private fun EmptyProjects(palette: MarlinPalette) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            "No designs yet",
            style = TextStyle(color = palette.foreground, fontSize = 17.sp, fontWeight = FontWeight.Medium),
        )
        BasicText(
            "Your next idea starts with a blank canvas.",
            style = TextStyle(color = palette.foregroundMuted, fontSize = 13.sp),
        )
    }
}

@Composable
private fun StudioIconAction(
    icon: ImageVector,
    label: String,
    palette: MarlinPalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp))
            .background(palette.surface)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = icon,
            contentDescription = label,
            colorFilter = ColorFilter.tint(palette.foreground),
            modifier = Modifier.size(21.dp),
        )
    }
}

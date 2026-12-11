package com.marlin.codelibrary.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marlin.codelibrary.core.MarlinPalette
import com.marlin.codelibrary.core.MarlinSpace
import com.marlin.codelibrary.architecture.DocumentSummary

@Composable
fun StudioScreen(
    projects: List<DocumentSummary>,
    onCreateProject: () -> Unit,
    onOpenProject: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    palette: MarlinPalette = MarlinPalette(),
) {
    Column(
        modifier = modifier.fillMaxSize().background(palette.background)
            .padding(horizontal = MarlinSpace.lg),
        verticalArrangement = Arrangement.spacedBy(MarlinSpace.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText("MARLIN", style = TextStyle(color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
                BasicText("Your creative studio", style = TextStyle(color = palette.foreground, fontSize = 26.sp, fontWeight = FontWeight.SemiBold))
            }
            StudioAction(label = "Search", onClick = onSearch, palette = palette)
        }

        CreateProjectCard(onClick = onCreateProject, palette = palette)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicText("Recent projects", style = TextStyle(color = palette.foreground, fontSize = 19.sp, fontWeight = FontWeight.SemiBold))
            BasicText("${projects.size} files", style = TextStyle(color = palette.mutedForeground, fontSize = 12.sp))
        }

        if (projects.isEmpty()) {
            EmptyProjects(palette = palette)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(project = project, palette = palette, onClick = { onOpenProject(project.id) })
                }
            }
        }
    }
}

@Composable
private fun CreateProjectCard(onClick: () -> Unit, palette: MarlinPalette) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(palette.accentSoft).border(1.dp, palette.accent.copy(alpha = .35f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicText("+", style = TextStyle(color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light))
        BasicText("Create new design", style = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
        BasicText("Start with a blank canvas or a custom size", style = TextStyle(color = Color.White.copy(alpha = .72f), fontSize = 13.sp))
    }
}

@Composable
private fun ProjectCard(project: DocumentSummary, palette: MarlinPalette, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(palette.surface)
            .border(1.dp, palette.outline, RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(112.dp).background(palette.elevatedSurface),
            contentAlignment = Alignment.Center
        ) {
            BasicText(" ◇ ", style = TextStyle(color = palette.secondaryAccent, fontSize = 34.sp))
        }
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            BasicText(project.title, style = TextStyle(color = palette.foreground, fontSize = 14.sp, fontWeight = FontWeight.SemiBold), maxLines = 1)
            BasicText("${project.width.toInt()} × ${project.height.toInt()} px", style = TextStyle(color = palette.mutedForeground, fontSize = 11.sp))
        }
    }
}

@Composable
private fun EmptyProjects(palette: MarlinPalette) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicText("No designs yet", style = TextStyle(color = palette.foreground, fontSize = 17.sp, fontWeight = FontWeight.Medium))
        BasicText("Your next idea starts with a blank canvas.", style = TextStyle(color = palette.mutedForeground, fontSize = 13.sp))
    }
}

@Composable
private fun StudioAction(label: String, onClick: () -> Unit, palette: MarlinPalette) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(palette.surface)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        BasicText(label, style = TextStyle(color = palette.foreground, fontSize = 13.sp, fontWeight = FontWeight.Medium))
    }
}

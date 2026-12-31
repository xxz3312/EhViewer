package com.hippo.ehviewer.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class ExpressiveMenuAction(
    val label: String,
    val icon: ImageVector? = null,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(min = 208.dp, max = 320.dp)
            .heightIn(max = 480.dp)
            .verticalScroll(rememberScrollState())
            .padding(4.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MenuDefaults.GroupSpacing)) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveActionMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    groups: List<List<ExpressiveMenuAction>>,
    modifier: Modifier = Modifier,
) {
    val visibleGroups = groups.filter { it.isNotEmpty() }
    ExpressiveMenuPopup(expanded, onDismissRequest, modifier) {
        visibleGroups.forEachIndexed { groupIndex, actions ->
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShape(groupIndex, visibleGroups.size),
                modifier = Modifier.fillMaxWidth(),
            ) {
                actions.forEachIndexed { index, action ->
                    DropdownMenuItem(
                        text = { Text(action.label) },
                        onClick = {
                            onDismissRequest()
                            action.onClick()
                        },
                        shape = MenuDefaults.itemShape(index, actions.size).shape,
                        leadingIcon = action.icon?.let { icon ->
                            { Icon(icon, contentDescription = null) }
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveChoiceMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveMenuPopup(expanded, onDismissRequest, modifier) {
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(0, 1),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items.forEachIndexed { index, label ->
                DropdownMenuItem(
                    text = { Text(label) },
                    selected = selectedIndex == index,
                    onClick = {
                        onDismissRequest()
                        onSelect(index)
                    },
                    shapes = MenuDefaults.itemShape(index, items.size),
                    checkedLeadingIcon = { Icon(Icons.Default.Check, contentDescription = null) },
                )
            }
        }
    }
}

/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package me.zhanghai.compose.preference

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hippo.ehviewer.ui.main.ExpressiveChoiceMenu

@Composable
fun <T> DropdownListPreference(
    state: MutableState<T>,
    items: Map<T, String>,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    summary: @Composable (() -> Unit)? = null,
) {
    val (value, onValueChange) = state
    DropdownListPreference(
        value = value,
        onValueChange = onValueChange,
        items = items,
        title = title,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        summary = summary,
    )
}

@Composable
fun <T> DropdownListPreference(
    value: T,
    onValueChange: (T) -> Unit,
    items: Map<T, String>,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    summary: @Composable (() -> Unit)? = null,
) {
    var openSelector by rememberSaveable { mutableStateOf(false) }
    val choices = items.entries.toList()
    Box(modifier = Modifier.fillMaxWidth()) {
        Preference(
            title = title,
            modifier = modifier,
            enabled = enabled,
            icon = icon,
            summary = summary,
        ) {
            openSelector = true
        }
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            ExpressiveChoiceMenu(
                expanded = openSelector,
                onDismissRequest = { openSelector = false },
                items = choices.map { it.value },
                selectedIndex = choices.indexOfFirst { it.key == value },
                onSelect = { onValueChange(choices[it].key) },
            )
        }
    }
}

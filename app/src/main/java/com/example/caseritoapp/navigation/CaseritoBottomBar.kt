package com.example.caseritoapp.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun CaseritoBottomBar(
    navController: NavController,
    modifier: Modifier = Modifier,
    alertasNoLeidas: Int = 0
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val merchant = Screen.merchantTabs.any { it.route == currentRoute }
    val tabs = if (merchant) Screen.merchantTabs else Screen.bottomNavItems
    val selected = if (merchant) tabs.find { it.route == currentRoute } else Screen.buyerTab(currentRoute)
    androidx.compose.material3.Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min = 64.dp).selectableGroup()) {
            tabs.forEach { tab ->
                val active = selected == tab
                val tint by animateColorAsState(
                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    tween(160), label = "Color de pestaña"
                )
                val indicador by animateFloatAsState(if (active) 1f else 0f, tween(180), label = "Indicador de pestaña")
                val fondoIndicador = MaterialTheme.colorScheme.primaryContainer
                Column(
                    modifier = Modifier.weight(1f).selectable(
                        selected = active, role = Role.Tab,
                        onClick = {
                            if (currentRoute != tab.route) navController.navigate(tab.route) {
                                if (merchant) popUpTo(Screen.Merchant.route) else {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    restoreState = true
                                }
                                launchSingleTop = true
                            }
                        }
                    ).heightIn(min = 64.dp).padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(Modifier.size(width = 48.dp, height = 26.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.fillMaxSize().scale(indicador, 1f).background(fondoIndicador, CircleShape))
                        BadgedBox(badge = {
                            if (tab == Screen.Alerts && alertasNoLeidas > 0) Badge(containerColor = MaterialTheme.colorScheme.primary)
                        }) {
                            Icon(if (active) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = if (tab == Screen.Alerts && alertasNoLeidas > 0) "$alertasNoLeidas sin leer" else null,
                                tint = tint, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(tab.title, color = tint, style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

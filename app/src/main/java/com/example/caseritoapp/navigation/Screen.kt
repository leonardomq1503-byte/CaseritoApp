package com.example.caseritoapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        title = "Explorar",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront
    )

    data object Welcome : Screen("welcome", "Bienvenido", Icons.Filled.Home, Icons.Outlined.Home)
    data object StoreRegistration : Screen("store-registration", "Registrar tienda", Icons.Filled.Person, Icons.Outlined.Person)
    data object Merchant : Screen("merchant", "Panel", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    data object MerchantOffers : Screen("merchant-offers", "Ofertas", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer)
    data object MerchantStore : Screen("merchant-store", "Mi tienda", Icons.Filled.Storefront, Icons.Outlined.Storefront)
    data object ProductDetail : Screen("product-detail/{productId}", "Detalle del producto", Icons.Filled.Search, Icons.Outlined.Search) {
        fun createRoute(productId: Long) = "product-detail/$productId"
    }
    data object StoreDetail : Screen("store-detail/{storeId}", "Detalle de la tienda", Icons.Filled.LocationOn, Icons.Outlined.LocationOn) {
        fun createRoute(storeId: Long) = "store-detail/$storeId"
    }

    data object Search : Screen(
        route = "search?query={query}",
        title = "Buscar",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    ) {
        fun createRoute(query: String) = "search?query=${android.net.Uri.encode(query)}"
    }

    data object Map : Screen(
        route = "map",
        title = "Mapa",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore
    )

    data object Alerts : Screen(
        route = "alerts",
        title = "Alertas",
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    )

    data object Profile : Screen(
        route = "profile",
        title = "Perfil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )

    data object Reservations : Screen(
        route = "reservations",
        title = "Reservas",
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong
    )

    data object Favorites : Screen(
        route = "favorites",
        title = "Mis Favoritos",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )

    data object Login : Screen(
        route = "login",
        title = "Iniciar Sesión",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )

    data object Register : Screen(
        route = "register",
        title = "Registro",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )

    data object Verification : Screen(
        route = "verification/{destination}",
        title = "Verificación",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    ) {
        fun createRoute(destination: String = "correo") = "verification/$destination"
    }

    companion object {
        // Se calcula al consultar la barra y no durante la inicialización del companion.
        // Así se evita una lista con objetos aún no inicializados al arrancar la app.
        val bottomNavItems: List<Screen>
            get() = listOf(Home, Map, Reservations, Alerts, Profile)

        val merchantTabs get() = listOf(Merchant, MerchantOffers, MerchantStore)

        fun buyerTab(route: String?) = when (route) {
            Search.route, ProductDetail.route, StoreDetail.route -> Home
            Favorites.route -> Profile
            else -> bottomNavItems.find { it.route == route }
        }
    }
}

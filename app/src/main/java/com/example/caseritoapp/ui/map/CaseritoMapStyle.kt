package com.example.caseritoapp.ui.map

object CaseritoMapStyle {

    // Estilo Clean / Minimalista Caserito:
    // - Oculta negocios comerciales genéricos para destacar solo los comercios de Caserito
    // - Parques en verde esmeralda suave (#006947)
    // - Océano Pacífico (Costa Verde) en azul limpio (#CDE5F7)
    // - Avenidas principales en tonos cálidos y fondo despejado
    val JSON_STYLE = """
        [
          {
            "featureType": "poi.business",
            "stylers": [
              { "visibility": "off" }
            ]
          },
          {
            "featureType": "poi.medical",
            "stylers": [
              { "visibility": "off" }
            ]
          },
          {
            "featureType": "poi.park",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#e8f5ed" }
            ]
          },
          {
            "featureType": "poi.park",
            "elementType": "labels.text.fill",
            "stylers": [
              { "color": "#006947" }
            ]
          },
          {
            "featureType": "road",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#ffffff" }
            ]
          },
          {
            "featureType": "road",
            "elementType": "geometry.stroke",
            "stylers": [
              { "color": "#e2e6ef" }
            ]
          },
          {
            "featureType": "road.arterial",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#fff0ee" }
            ]
          },
          {
            "featureType": "road.arterial",
            "elementType": "geometry.stroke",
            "stylers": [
              { "color": "#f8c4be" }
            ]
          },
          {
            "featureType": "road.highway",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#ffdad3" }
            ]
          },
          {
            "featureType": "road.highway",
            "elementType": "geometry.stroke",
            "stylers": [
              { "color": "#b0260d" },
              { "weight": 0.5 }
            ]
          },
          {
            "featureType": "water",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#cde5f7" }
            ]
          },
          {
            "featureType": "water",
            "elementType": "labels.text.fill",
            "stylers": [
              { "color": "#5b92ba" }
            ]
          },
          {
            "featureType": "landscape.man_made",
            "elementType": "geometry.fill",
            "stylers": [
              { "color": "#fafafa" }
            ]
          },
          {
            "featureType": "transit",
            "stylers": [
              { "visibility": "simplified" }
            ]
          }
        ]
    """.trimIndent()
}

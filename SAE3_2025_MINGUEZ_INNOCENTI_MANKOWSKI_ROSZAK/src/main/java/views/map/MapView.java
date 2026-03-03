package views.map;

import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import javax.swing.JPanel;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import controllers.MapViewController;
import models.Contact;
import models.Location;
import models.dao.DaoLocation;
import views.ParkingManager;

/**
 * Vue affichant la carte interactive avec les parkings.
 * Utilise OpenStreetMap + Leaflet via JavaFX WebView.
 */
@SuppressWarnings("restriction")
public class MapView extends JPanel {

	private static final long serialVersionUID = 1L;

	// Empêche JavaFX de s'arrêter lors du dispose de la fenêtre
	static {
		try {
			// Initialiser JavaFX en créant un JFXPanel
			new JFXPanel();
			// Empêcher JavaFX de s'arrêter quand la dernière fenêtre est fermée
			Platform.setImplicitExit(false);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// Coordonnées de Toulouse
	private static final double TOULOUSE_LAT = 43.6047;
	private static final double TOULOUSE_LNG = 1.4442;

	private ParkingManager parentManager;
	private Contact contact;
	private JFXPanel jfxPanel;
	private WebEngine webEngine;
	private List<Location> parkings;
	private DaoLocation daoLocation;
	private boolean initialized = false;

	// Référence forte pour éviter le garbage collection
	private MapBridge mapBridge;
	private MapViewController controller;

	public MapView(ParkingManager parent, Contact contact) {
		this.parentManager = parent;
		this.contact = contact;
		this.daoLocation = new DaoLocation();
		setLayout(new BorderLayout());

		// Chargement des parkings
		try {
			this.parkings = daoLocation.findAllParking();
		} catch (SQLException e) {
			e.printStackTrace();
			this.parkings = java.util.Collections.emptyList();
		}

		jfxPanel = new JFXPanel();
		add(jfxPanel, BorderLayout.CENTER);

		// Initialisation différée jusqu'à ce que le panel soit visible
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				initializeIfNeeded();
			}

			@Override
			public void componentShown(ComponentEvent e) {
				initializeIfNeeded();
			}
		});

		this.controller = new MapViewController(this, parent, contact);
		this.controller.init();
	}

	private void initializeIfNeeded() {
		if (!initialized && getWidth() > 0 && getHeight() > 0 && isShowing()) {
			initialized = true;
			Platform.runLater(this::createScene);
		}
	}

	private void createScene() {
		WebView webView = new WebView();
		webEngine = webView.getEngine();

		webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
			if (newState == Worker.State.SUCCEEDED) {
				JSObject window = (JSObject) webEngine.executeScript("window");
				mapBridge = new MapBridge(this);
				window.setMember("jsBridge", mapBridge);
				addParkingMarkers();
				webEngine.executeScript("setTimeout(function() { map.invalidateSize(); }, 200);");
			}
		});

		String html = generateMapHtml();
		webEngine.loadContent(html);

		Scene scene = new Scene(webView);
		jfxPanel.setScene(scene);
	}

	private String generateMapHtml() {
		StringBuilder html = new StringBuilder();
		html.append("<!DOCTYPE html>");
		html.append("<html>");
		html.append("<head>");
		html.append("    <meta charset=\"UTF-8\">");
		html.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
		html.append(
				"    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.8.0/dist/leaflet.css\" crossorigin=\"\"/>");
		html.append("    <style>");
		html.append("        html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; }");
		html.append("        .info-window { font-family: 'Segoe UI', Arial, sans-serif; min-width: 200px; }");
		html.append("        .info-window h3 { margin: 0 0 8px 0; color: #333; font-size: 16px; }");
		html.append("        .info-window p { margin: 4px 0; color: #666; font-size: 13px; }");
		html.append("        .info-window .places { color: #4CAF50; font-weight: bold; }");
		html.append(
				"        .info-window .btn-park { display: block; width: 100%; margin-top: 12px; padding: 10px 16px; ");
		html.append("            background-color: #4CAF50; color: white; border: none; border-radius: 4px; ");
		html.append("            cursor: pointer; font-size: 13px; font-weight: bold; text-align: center; }");
		html.append("        .info-window .btn-park:hover { background-color: #45a049; }");
		// Zone filter panel styles
		html.append("        .zone-control { background: white; padding: 0; border-radius: 8px; ");
		html.append("            box-shadow: 0 2px 8px rgba(0,0,0,0.2); font-family: 'Segoe UI', Arial, sans-serif; ");
		html.append("            overflow: hidden; transition: all 0.3s ease; }");
		html.append(
				"        .zone-control-header { display: flex; justify-content: space-between; align-items: center; ");
		html.append(
				"            padding: 10px 12px; cursor: pointer; background: #f8f8f8; border-bottom: 1px solid #eee; }");
		html.append("        .zone-control-header:hover { background: #f0f0f0; }");
		html.append("        .zone-control h4 { margin: 0; font-size: 13px; color: #333; }");
		html.append("        .zone-control-toggle { font-size: 12px; color: #666; transition: transform 0.3s; }");
		html.append(
				"        .zone-control-content { padding: 8px 12px; max-height: 300px; transition: max-height 0.3s ease, padding 0.3s ease; }");
		html.append("        .zone-control-content.collapsed { max-height: 0; padding: 0 12px; overflow: hidden; }");
		html.append(
				"        .zone-control label { display: flex; align-items: center; margin: 6px 0; cursor: pointer; ");
		html.append("            font-size: 12px; color: #444; }");
		html.append("        .zone-control input[type='checkbox'] { margin-right: 8px; cursor: pointer; }");
		html.append("        .zone-color { width: 14px; height: 14px; border-radius: 3px; margin-right: 6px; ");
		html.append("            display: inline-block; border: 1px solid rgba(0,0,0,0.2); }");
		html.append("        .zone-popup { font-family: 'Segoe UI', Arial, sans-serif; }");
		html.append("        .zone-popup h4 { margin: 0 0 8px 0; }");
		html.append("        .zone-popup p { margin: 4px 0; font-size: 12px; color: #555; }");
		// Address search control styles
		html.append("        .search-control { background: white; padding: 0; border-radius: 8px; ");
		html.append("            box-shadow: 0 2px 8px rgba(0,0,0,0.2); font-family: 'Segoe UI', Arial, sans-serif; ");
		html.append("            width: 280px; overflow: hidden; }");
		html.append(
				"        .search-control-header { display: flex; justify-content: space-between; align-items: center; ");
		html.append(
				"            padding: 10px 12px; cursor: pointer; background: #f8f8f8; border-bottom: 1px solid #eee; }");
		html.append("        .search-control-header:hover { background: #f0f0f0; }");
		html.append("        .search-control h4 { margin: 0; font-size: 13px; color: #333; }");
		html.append("        .search-control-toggle { font-size: 12px; color: #666; }");
		html.append("        .search-control-content { padding: 10px 12px; }");
		html.append("        .search-control-content.collapsed { display: none; }");
		html.append("        .search-input-wrapper { display: flex; gap: 6px; margin-bottom: 8px; }");
		html.append("        .search-input { flex: 1; padding: 8px 10px; border: 1px solid #ddd; border-radius: 4px; ");
		html.append("            font-size: 12px; outline: none; }");
		html.append("        .search-input:focus { border-color: #4CAF50; }");
		html.append("        .search-btn { padding: 8px 12px; background: #4CAF50; color: white; border: none; ");
		html.append("            border-radius: 4px; cursor: pointer; font-size: 12px; }");
		html.append("        .search-btn:hover { background: #45a049; }");
		html.append("        .search-btn:disabled { background: #ccc; cursor: not-allowed; }");
		html.append("        .search-suggestions { max-height: 150px; overflow-y: auto; border: 1px solid #ddd; ");
		html.append("            border-radius: 4px; display: none; }");
		html.append("        .search-suggestions.visible { display: block; }");
		html.append("        .search-suggestion { padding: 8px 10px; font-size: 11px; cursor: pointer; ");
		html.append("            border-bottom: 1px solid #eee; }");
		html.append("        .search-suggestion:hover { background: #f5f5f5; }");
		html.append("        .search-suggestion:last-child { border-bottom: none; }");
		html.append("        .search-result { margin-top: 10px; padding: 10px; background: #e8f5e9; ");
		html.append("            border-radius: 4px; font-size: 12px; display: none; }");
		html.append("        .search-result.visible { display: block; }");
		html.append("        .search-result .parking-name { font-weight: bold; color: #2e7d32; }");
		html.append("        .search-result .distance { color: #666; }");
		html.append("    </style>");
		html.append("</head>");
		html.append("<body>");
		html.append("    <div id=\"map\"></div>");
		html.append("    <script src=\"https://unpkg.com/leaflet@1.8.0/dist/leaflet.js\" crossorigin=\"\"></script>");
		html.append("    <script>");
		html.append("        var map = L.map('map').setView([").append(TOULOUSE_LAT).append(", ").append(TOULOUSE_LNG)
				.append("], 13);");
		html.append("        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {");
		html.append("            maxZoom: 19,");
		html.append(
				"            attribution: '&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a>'");
		html.append("        }).addTo(map);");
		html.append("        var markers = [];");
		// Add zone definitions and controls
		html.append(generateZonesScript());
		html.append("        function addMarker(name, address, city, places, lat, lng, parkingType, height) {");
		html.append("            var marker = L.marker([lat, lng]).addTo(map);");
		html.append("            var heightDisplay = height > 0 ? height.toFixed(2) + ' m' : 'Non spécifiée';");
		html.append("            var content = '<div class=\"info-window\">' +");
		html.append("                '<h3>' + name + '</h3>' +");
		html.append("                '<p><strong>Adresse:</strong> ' + address + '</p>' +");
		html.append("                '<p><strong>Ville:</strong> ' + city + '</p>' +");
		html.append("                '<p class=\"places\"><strong>Places disponibles:</strong> ' + places + '</p>' +");
		html.append("                '<p><strong>Type:</strong> ' + (parkingType || 'Parking') + '</p>' +");
		html.append("                '<p><strong>Hauteur max:</strong> ' + heightDisplay + '</p>' +");
		html.append(
				"                '<button class=\"btn-park\" data-parking=\"' + name.replace(/\"/g, '&quot;') + '\">Se garer dans ce parking</button>' +");
		html.append("            '</div>';");
		html.append("            marker.bindPopup(content);");
		html.append("            markers.push(marker);");
		html.append("        }");
		html.append("        document.addEventListener('click', function(e) {");
		html.append("            if (e.target && e.target.classList.contains('btn-park')) {");
		html.append("                var parkingName = e.target.getAttribute('data-parking');");
		html.append("                selectParking(parkingName);");
		html.append("            }");
		html.append("        });");
		html.append("        function selectParking(parkingName) {");
		html.append("            if (window.jsBridge) {");
		html.append("                window.jsBridge.selectParking(parkingName);");
		html.append("            }");
		html.append("        }");
		// Add address search functionality
		html.append(generateAddressSearchScript());
		html.append("    </script>");
		html.append("</body>");
		html.append("</html>");
		return html.toString();
	}

	/**
	 * Génère le script JavaScript pour les zones de stationnement.
	 * Coordonnées précises basées sur la carte officielle de Toulouse.
	 * - Zone Jaune et Orange : polygones
	 * - Zone Rouge et Bleue : polylignes (rues)
	 * - Zone Moyenne Durée : couleur bleu clair
	 */
	private String generateZonesScript() {
		StringBuilder js = new StringBuilder();

		// ===== POLYGONES (zones remplies) =====
		js.append("var polygonZones = {");

		// Zone Jaune - Centre-ville (polygone central autour du Capitole)
		js.append("  jaune: {");
		js.append("    name: 'Zone Jaune - Centre-ville',");
		js.append("    color: '#F5D742',");
		js.append(
				"    info: 'Payant lundi-samedi 9h-20h<br>Durée max: 2h30<br>Tarif: 1,50€/h - 3€/2h - Majoration 30€ au-delà',");
		js.append("    type: 'polygon',");
		js.append("    coords: [");
		// Polygone précis du centre-ville de Toulouse
		js.append("      [43.6108, 1.4328], [43.6125, 1.4355], [43.6130, 1.4395],");
		js.append("      [43.6128, 1.4435], [43.6115, 1.4470], [43.6095, 1.4495],");
		js.append("      [43.6070, 1.4510], [43.6045, 1.4515], [43.6020, 1.4510],");
		js.append("      [43.5995, 1.4495], [43.5975, 1.4470], [43.5962, 1.4435],");
		js.append("      [43.5958, 1.4395], [43.5962, 1.4355], [43.5975, 1.4320],");
		js.append("      [43.5995, 1.4295], [43.6020, 1.4280], [43.6045, 1.4275],");
		js.append("      [43.6070, 1.4280], [43.6095, 1.4295], [43.6108, 1.4328]");
		js.append("    ]");
		js.append("  },");

		// Zone Orange - Faubourgs (polygone entourant la zone jaune)
		js.append("  orange: {");
		js.append("    name: 'Zone Orange - Faubourgs',");
		js.append("    color: '#F5A742',");
		js.append(
				"    info: 'Payant lundi-samedi 9h-19h<br>Durée max: 5h<br>Tarif: 1€/h - 2€/2h - 4€/3h - 6€/4h - Majoration 30€ au-delà',");
		js.append("    type: 'polygon',");
		js.append("    coords: [");
		// Polygone des faubourgs - zone plus large
		// Nord-Ouest
		js.append("      [43.6195, 1.4180], [43.6210, 1.4250], [43.6215, 1.4320],");
		// Nord
		js.append("      [43.6208, 1.4390], [43.6190, 1.4450], [43.6165, 1.4510],");
		// Nord-Est
		js.append("      [43.6130, 1.4560], [43.6085, 1.4600], [43.6040, 1.4620],");
		// Est
		js.append("      [43.5990, 1.4630], [43.5940, 1.4625], [43.5895, 1.4610],");
		// Sud-Est
		js.append("      [43.5855, 1.4580], [43.5825, 1.4540], [43.5805, 1.4490],");
		// Sud
		js.append("      [43.5795, 1.4430], [43.5798, 1.4370], [43.5810, 1.4310],");
		// Sud-Ouest
		js.append("      [43.5835, 1.4255], [43.5870, 1.4210], [43.5915, 1.4175],");
		// Ouest
		js.append("      [43.5965, 1.4155], [43.6020, 1.4145], [43.6075, 1.4150],");
		// Retour Nord-Ouest
		js.append("      [43.6130, 1.4165], [43.6165, 1.4175], [43.6195, 1.4180]");
		js.append("    ]");
		js.append("  }");
		js.append("};");

		// ===== POLYLIGNES (rues - zones rouge et bleue) =====
		js.append("var lineZones = {");

		// Zone Rouge - Faubourg Commerçant (lignes rouges sur les axes commerciaux)
		js.append("  rouge: {");
		js.append("    name: 'Zone Rouge - Faubourg Commerçant',");
		js.append("    color: '#DC143C',");
		js.append(
				"    info: 'Payant lundi-samedi 9h-19h (places job: 8h-19h)<br>Durée max: 3h<br>30min gratuit/demi-journée - 1€/h - 2€/2h - Majoration 30€ au-delà',");
		js.append("    type: 'polyline',");
		js.append("    lines: [");
		// Avenue Jean Jaurès (nord)
		js.append("      [[43.6135, 1.4485], [43.6175, 1.4520], [43.6195, 1.4555]],");
		// Route de Narbonne (sud)
		js.append("      [[43.5958, 1.4485], [43.5920, 1.4510], [43.5880, 1.4540]],");
		// Allées Jean Jaurès centre
		js.append("      [[43.6050, 1.4545], [43.6030, 1.4580], [43.6010, 1.4615]],");
		// Boulevard de Strasbourg
		js.append("      [[43.6085, 1.4530], [43.6065, 1.4565], [43.6045, 1.4600]],");
		// Rue Alsace-Lorraine prolongée
		js.append("      [[43.6100, 1.4480], [43.6120, 1.4510]]");
		js.append("    ]");
		js.append("  },");

		// Zone Bleue - Gratuite (lignes bleues - parking gratuit avec disque)
		js.append("  bleue: {");
		js.append("    name: 'Zone Bleue - Gratuite',");
		js.append("    color: '#0066CC',");
		js.append("    info: 'GRATUIT avec disque bleu<br>Durée max: 1h30<br>Lundi-samedi 9h-12h et 14h-19h',");
		js.append("    type: 'polyline',");
		js.append("    lines: [");
		// Quartier Saint-Cyprien (ouest)
		js.append("      [[43.5995, 1.4255], [43.5965, 1.4220], [43.5935, 1.4185]],");
		// Quartier des Carmes
		js.append("      [[43.5985, 1.4320], [43.5950, 1.4295], [43.5920, 1.4270]],");
		// Autour du Canal du Midi
		js.append("      [[43.5890, 1.4545], [43.5865, 1.4505], [43.5840, 1.4465]]");
		js.append("    ]");
		js.append("  }");
		js.append("};");

		// Zone Moyenne Durée - couleur bleu clair (cyan)
		js.append("var moyenneDuree = {");
		js.append("  name: 'Zone Moyenne Durée',");
		js.append("  color: '#40E0D0',");
		js.append(
				"  info: 'Payant lundi-samedi 9h-19h<br>Durée max: 5h<br>Tarif: 0,50€/h - 1€/2h - 1,50€/3h - 2€/4h - Majoration 30€ au-delà',");
		js.append("  type: 'polygon',");
		js.append("  coords: [");
		// Petite zone au sud (exemple près de la gare)
		js.append("    [43.5895, 1.4445], [43.5905, 1.4475], [43.5895, 1.4505],");
		js.append("    [43.5875, 1.4515], [43.5855, 1.4505], [43.5845, 1.4475],");
		js.append("    [43.5855, 1.4445], [43.5875, 1.4435], [43.5895, 1.4445]");
		js.append("  ]");
		js.append("};");

		// ===== Création des couches =====
		js.append("var zoneLayers = {};");

		// Créer les polygones dans l'ordre: Orange d'abord, puis Jaune (pour que Jaune
		// soit au-dessus)
		js.append("var polygonOrder = ['orange', 'jaune'];");
		js.append("polygonOrder.forEach(function(key) {");
		js.append("  var zone = polygonZones[key];");
		js.append("  var polygon = L.polygon(zone.coords, {");
		js.append("    color: zone.color,");
		js.append("    fillColor: zone.color,");
		js.append("    fillOpacity: 0.35,");
		js.append("    weight: 2");
		js.append("  }).addTo(map);");
		js.append(
				"  polygon.bindPopup('<div class=\"zone-popup\"><h4 style=\"color:' + zone.color + '\">' + zone.name + '</h4><p>' + zone.info + '</p></div>');");
		js.append("  zoneLayers[key] = polygon;");
		js.append("});");

		// Créer les polylignes (Rouge et Bleue)
		js.append("for (var key in lineZones) {");
		js.append("  var zone = lineZones[key];");
		js.append("  var layerGroup = L.layerGroup();");
		js.append("  zone.lines.forEach(function(lineCoords) {");
		js.append("    var polyline = L.polyline(lineCoords, {");
		js.append("      color: zone.color,");
		js.append("      weight: 5,");
		js.append("      opacity: 0.8");
		js.append("    });");
		js.append(
				"    polyline.bindPopup('<div class=\"zone-popup\"><h4 style=\"color:' + zone.color + '\">' + zone.name + '</h4><p>' + zone.info + '</p></div>');");
		js.append("    layerGroup.addLayer(polyline);");
		js.append("  });");
		js.append("  layerGroup.addTo(map);");
		js.append("  zoneLayers[key] = layerGroup;");
		js.append("}");

		// Créer la zone Moyenne Durée (bleu clair)
		js.append("var moyenneDureePolygon = L.polygon(moyenneDuree.coords, {");
		js.append("  color: moyenneDuree.color,");
		js.append("  fillColor: moyenneDuree.color,");
		js.append("  fillOpacity: 0.35,");
		js.append("  weight: 2");
		js.append("}).addTo(map);");
		js.append(
				"moyenneDureePolygon.bindPopup('<div class=\"zone-popup\"><h4 style=\"color:' + moyenneDuree.color + '\">' + moyenneDuree.name + '</h4><p>' + moyenneDuree.info + '</p></div>');");
		js.append("zoneLayers['moyenneDuree'] = moyenneDureePolygon;");

		// Données consolidées pour le contrôle de filtre
		js.append("var allZones = {");
		js.append("  jaune: { name: 'Jaune - Centre-ville', color: '#F5D742' },");
		js.append("  orange: { name: 'Orange - Faubourgs', color: '#F5A742' },");
		js.append("  rouge: { name: 'Rouge - Commerçant', color: '#DC143C' },");
		js.append("  bleue: { name: 'Bleue - Gratuite', color: '#0066CC' },");
		js.append("  moyenneDuree: { name: 'Moyenne Durée', color: '#40E0D0' }");
		js.append("};");

		// Create custom control for zone filtering (collapsible)
		js.append("L.Control.ZoneFilter = L.Control.extend({");
		js.append("  options: { position: 'topright' },");
		js.append("  onAdd: function(map) {");
		js.append("    var container = L.DomUtil.create('div', 'zone-control leaflet-bar');");
		// Header with toggle
		js.append("    var header = L.DomUtil.create('div', 'zone-control-header', container);");
		js.append("    header.innerHTML = '<h4>Zones</h4><span class=\"zone-control-toggle\">v</span>';");
		// Content container
		js.append("    var content = L.DomUtil.create('div', 'zone-control-content', container);");
		js.append("    for (var key in allZones) {");
		js.append("      var zone = allZones[key];");
		js.append("      var label = L.DomUtil.create('label', '', content);");
		js.append("      var checkbox = L.DomUtil.create('input', '', label);");
		js.append("      checkbox.type = 'checkbox';");
		js.append("      checkbox.checked = true;");
		js.append("      checkbox.dataset.zone = key;");
		js.append("      var colorBox = L.DomUtil.create('span', 'zone-color', label);");
		js.append("      colorBox.style.backgroundColor = zone.color;");
		js.append("      label.appendChild(document.createTextNode(zone.name));");
		js.append("      checkbox.addEventListener('change', function(e) {");
		js.append("        var zoneKey = e.target.dataset.zone;");
		js.append("        if (e.target.checked) {");
		js.append("          zoneLayers[zoneKey].addTo(map);");
		js.append("        } else {");
		js.append("          map.removeLayer(zoneLayers[zoneKey]);");
		js.append("        }");
		js.append("      });");
		js.append("    }");
		// Toggle functionality
		js.append("    var toggle = header.querySelector('.zone-control-toggle');");
		js.append("    header.addEventListener('click', function() {");
		js.append("      content.classList.toggle('collapsed');");
		js.append("      toggle.textContent = content.classList.contains('collapsed') ? '>' : 'v';");
		js.append("    });");
		js.append("    L.DomEvent.disableClickPropagation(container);");
		js.append("    return container;");
		js.append("  }");
		js.append("});");
		js.append("new L.Control.ZoneFilter().addTo(map);");

		return js.toString();
	}

	/**
	 * Génère le script JavaScript pour la recherche d'adresse avec géocodage.
	 * Utilise l'API Nominatim (OpenStreetMap) pour convertir les adresses en
	 * coordonnées.
	 */
	private String generateAddressSearchScript() {
		StringBuilder js = new StringBuilder();

		// Variables pour la recherche
		js.append("var searchMarker = null;");
		js.append("var nearestParkingMarker = null;");
		js.append("var searchLine = null;");

		// Fonction de calcul de distance (Haversine)
		js.append("function calculateDistance(lat1, lon1, lat2, lon2) {");
		js.append("  var R = 6371;");
		js.append("  var dLat = (lat2 - lat1) * Math.PI / 180;");
		js.append("  var dLon = (lon2 - lon1) * Math.PI / 180;");
		js.append("  var a = Math.sin(dLat/2) * Math.sin(dLat/2) +");
		js.append("          Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *");
		js.append("          Math.sin(dLon/2) * Math.sin(dLon/2);");
		js.append("  var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));");
		js.append("  return R * c;");
		js.append("}");

		// Fonction pour trouver le parking le plus proche
		js.append("function findNearestParking(lat, lng) {");
		js.append("  var nearest = null;");
		js.append("  var minDist = Infinity;");
		js.append("  markers.forEach(function(m) {");
		js.append("    var mLatLng = m.getLatLng();");
		js.append("    var dist = calculateDistance(lat, lng, mLatLng.lat, mLatLng.lng);");
		js.append("    if (dist < minDist) { minDist = dist; nearest = m; }");
		js.append("  });");
		js.append("  return { marker: nearest, distance: minDist };");
		js.append("}");

		// Fonction de recherche d'adresse via Nominatim
		js.append("function searchAddress(query) {");
		js.append("  var suggestionsDiv = document.getElementById('search-suggestions');");
		js.append("  var resultDiv = document.getElementById('search-result');");
		js.append("  var searchBtn = document.getElementById('search-btn');");
		js.append("  searchBtn.disabled = true;");
		js.append("  searchBtn.textContent = '...';");
		js.append("  suggestionsDiv.innerHTML = '';");
		js.append("  suggestionsDiv.classList.remove('visible');");
		js.append("  resultDiv.classList.remove('visible');");
		js.append(
				"  var url = 'https://nominatim.openstreetmap.org/search?q=' + encodeURIComponent(query + ', Toulouse, France') +");
		js.append("            '&format=json&limit=5&addressdetails=1';");
		js.append("  fetch(url, { headers: { 'Accept': 'application/json' } })");
		js.append("    .then(function(r) { return r.json(); })");
		js.append("    .then(function(data) {");
		js.append("      searchBtn.disabled = false;");
		js.append("      searchBtn.textContent = 'OK';");
		js.append("      if (data.length === 0) {");
		js.append("        suggestionsDiv.innerHTML = '<div class=\"search-suggestion\">Aucun résultat</div>';");
		js.append("        suggestionsDiv.classList.add('visible');");
		js.append("        return;");
		js.append("      }");
		js.append("      data.forEach(function(item) {");
		js.append("        var div = document.createElement('div');");
		js.append("        div.className = 'search-suggestion';");
		js.append(
				"        div.textContent = item.display_name.substring(0, 60) + (item.display_name.length > 60 ? '...' : '');");
		js.append("        div.onclick = function() { selectAddress(item); };");
		js.append("        suggestionsDiv.appendChild(div);");
		js.append("      });");
		js.append("      suggestionsDiv.classList.add('visible');");
		js.append("    })");
		js.append("    .catch(function(e) {");
		js.append("      searchBtn.disabled = false;");
		js.append("      searchBtn.textContent = 'OK';");
		js.append("      console.error('Erreur geocoding:', e);");
		js.append("    });");
		js.append("}");

		// Fonction de sélection d'une adresse
		js.append("function selectAddress(item) {");
		js.append("  var lat = parseFloat(item.lat);");
		js.append("  var lng = parseFloat(item.lon);");
		js.append("  var suggestionsDiv = document.getElementById('search-suggestions');");
		js.append("  var resultDiv = document.getElementById('search-result');");
		js.append("  suggestionsDiv.classList.remove('visible');");
		// Supprimer les anciens marqueurs
		js.append("  if (searchMarker) { map.removeLayer(searchMarker); }");
		js.append("  if (searchLine) { map.removeLayer(searchLine); }");
		// Créer le marqueur de recherche (rouge)
		js.append("  var redIcon = L.icon({");
		js.append(
				"    iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-red.png',");
		js.append("    shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.8.0/images/marker-shadow.png',");
		js.append("    iconSize: [25, 41], iconAnchor: [12, 41], popupAnchor: [1, -34], shadowSize: [41, 41]");
		js.append("  });");
		js.append("  searchMarker = L.marker([lat, lng], { icon: redIcon }).addTo(map);");
		js.append(
				"  searchMarker.bindPopup('<b>Votre position</b><br>' + item.display_name.substring(0, 50)).openPopup();");
		// Trouver le parking le plus proche
		js.append("  var result = findNearestParking(lat, lng);");
		js.append("  if (result.marker) {");
		js.append("    var pLatLng = result.marker.getLatLng();");
		// Tracer une ligne entre les deux points
		js.append("    searchLine = L.polyline([[lat, lng], [pLatLng.lat, pLatLng.lng]], {");
		js.append("      color: '#4CAF50', weight: 3, dashArray: '10, 10', opacity: 0.8");
		js.append("    }).addTo(map);");
		// Ouvrir le popup du parking
		js.append("    setTimeout(function() { result.marker.openPopup(); }, 500);");
		// Afficher le résultat
		js.append(
				"    var distText = result.distance < 1 ? (result.distance * 1000).toFixed(0) + ' m' : result.distance.toFixed(2) + ' km';");
		js.append("    resultDiv.innerHTML = 'Parking le plus proche:<br><span class=\"parking-name\">' + ");
		js.append("      result.marker.getPopup().getContent().match(/<h3>([^<]+)<\\/h3>/)[1] + '</span><br>' +");
		js.append("      '<span class=\"distance\">Distance: ' + distText + '</span>';");
		js.append("    resultDiv.classList.add('visible');");
		// Ajuster la vue pour voir les deux points
		js.append("    var bounds = L.latLngBounds([[lat, lng], [pLatLng.lat, pLatLng.lng]]);");
		js.append("    map.fitBounds(bounds, { padding: [50, 50] });");
		js.append("  }");
		js.append("}");

		// Créer le contrôle de recherche
		js.append("L.Control.AddressSearch = L.Control.extend({");
		js.append("  options: { position: 'topleft' },");
		js.append("  onAdd: function(map) {");
		js.append("    var container = L.DomUtil.create('div', 'search-control leaflet-bar');");
		// Header
		js.append("    var header = L.DomUtil.create('div', 'search-control-header', container);");
		js.append(
				"    header.innerHTML = '<h4>Rechercher une adresse</h4><span class=\"search-control-toggle\">v</span>';");
		// Content
		js.append("    var content = L.DomUtil.create('div', 'search-control-content', container);");
		js.append("    content.id = 'search-content';");
		// Input wrapper
		js.append("    var inputWrapper = L.DomUtil.create('div', 'search-input-wrapper', content);");
		js.append("    var input = L.DomUtil.create('input', 'search-input', inputWrapper);");
		js.append("    input.type = 'text';");
		js.append("    input.id = 'search-input';");
		js.append("    input.placeholder = 'Ex: Place du Capitole';");
		js.append("    var btn = L.DomUtil.create('button', 'search-btn', inputWrapper);");
		js.append("    btn.id = 'search-btn';");
		js.append("    btn.textContent = 'OK';");
		js.append("    btn.onclick = function() { searchAddress(input.value); };");
		js.append("    input.onkeypress = function(e) { if (e.key === 'Enter') searchAddress(input.value); };");
		// Suggestions container
		js.append("    var suggestions = L.DomUtil.create('div', 'search-suggestions', content);");
		js.append("    suggestions.id = 'search-suggestions';");
		// Result container
		js.append("    var result = L.DomUtil.create('div', 'search-result', content);");
		js.append("    result.id = 'search-result';");
		// Toggle functionality
		js.append("    var toggle = header.querySelector('.search-control-toggle');");
		js.append("    header.addEventListener('click', function() {");
		js.append("      content.classList.toggle('collapsed');");
		js.append("      toggle.textContent = content.classList.contains('collapsed') ? '>' : 'v';");
		js.append("    });");
		js.append("    L.DomEvent.disableClickPropagation(container);");
		js.append("    return container;");
		js.append("  }");
		js.append("});");
		js.append("new L.Control.AddressSearch().addTo(map);");

		return js.toString();
	}

	private void addParkingMarkers() {
		if (parkings == null || parkings.isEmpty())
			return;

		for (Location parking : parkings) {
			String name = escapeJs(parking.getLabel());
			String address = escapeJs(parking.getAddress());
			String city = escapeJs(parking.getCity());
			int places = parking.getNbPlace();
			double lat = parking.getLatitude();
			double lng = parking.getLongitude();
			String parkingType = escapeJs(parking.getTypeParking());
			double height = parking.getHeight();

			if (lat == 0 && lng == 0)
				continue;

			String script = String.format(Locale.US,
					"addMarker('%s', '%s', '%s', %d, %f, %f, '%s', %f);",
					name, address, city, places, lat, lng, parkingType, height);
			webEngine.executeScript(script);
		}
	}

	private String escapeJs(String str) {
		if (str == null)
			return "";
		return str.replace("\\", "\\\\")
				.replace("'", "\\'")
				.replace("\"", "\\\"")
				.replace("\n", "\\n")
				.replace("\r", "");
	}

	/**
	 * Appelé depuis MapBridge lors de la sélection d'un parking.
	 */
	public void navigateToParking(String parkingName) {
		controller.navigateToParking(parkingName);
	}

	public ParkingManager getParentManager() {
		return parentManager;
	}

	public Contact getContact() {
		return contact;
	}
}

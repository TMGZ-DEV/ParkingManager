package views.map;


import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JPanel;

import models.Parking;
import services.ConfigProperties;
import services.SQLService;
import views.ParkingManager;

public class MapView extends JPanel {

	private static final long serialVersionUID = 1L;
	
	private ParkingManager parent;
	private SQLService serviceSQL;

	
	private final double latitude = 43.59810334289857;
	private final double longitude = 1.4391146154597734;
	
	public MapView(ParkingManager parent, SQLService serviceSQL) {
		this.parent = parent;
		this.serviceSQL = serviceSQL;
		setLayout(new BorderLayout());

	}
	
	public void loadMap() {


    }
	
    private static String safe(String s) {
        if (s == null) {
        	return "";
        }
        return s.replace("\"", "\\\"");
    }
    
    private String buildHtml(String apiKey, String markersJsonArray) {
        return "<!DOCTYPE html>\n"
            + "<html>\n"
            + "<head>\n"
            + "  <meta charset='utf-8'>\n"
            + "  <meta name='viewport' content='width=device-width, initial-scale=1'>\n"
            + "  <style>\n"
            + "    html, body, #map { height:100%; width:100%; margin:0; padding:0; }\n"
            + "    .gm-style-iw-d { max-width: 240px; }\n"
            + "  </style>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <div id='map'></div>\n"
            + "  <script>\n"
            + "    const PARKINGS = " + markersJsonArray + ";\n"
            + "    let map;\n"
            + "    window.initMap = function initMap(){\n"
            + "      map = new google.maps.Map(document.getElementById('map'), {\n"
            + "        center: {lat: " + this.latitude + ", lng: " + this.longitude + "},\n"
            + "        zoom: 13,\n"
            + "        mapTypeId: 'roadmap',\n"
            + "      });\n"
            + "      const info = new google.maps.InfoWindow();\n"
            + "      PARKINGS.forEach(p => {\n"
            + "        if (!isFinite(p.lat) || !isFinite(p.lng)) return;\n"
            + "        const marker = new google.maps.Marker({\n"
            + "          position: {lat: Number(p.lat), lng: Number(p.lng)},\n"
            + "          map: map,\n"
            + "          title: p.name || 'Parking'\n"
            + "        });\n"
            + "        marker.addListener('click', () => {\n"
            + "          info.setContent(`<b>${p.name || 'Parking'}</b><br/>Lat: ${p.lat}, Lng: ${p.lng}`);\n"
            + "          info.open(map, marker);\n"
            + "        });\n"
            + "      });\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script src='https://maps.googleapis.com/maps/api/js?key=" + apiKey + "&callback=initMap' async defer></script>\n"
            + "</body>\n"
            + "</html>";
    }

}

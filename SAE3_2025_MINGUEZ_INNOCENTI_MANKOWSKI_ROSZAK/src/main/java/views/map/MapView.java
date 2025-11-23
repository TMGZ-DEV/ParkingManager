package views.map;



import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JPanel;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import models.Location;
import services.ConfigProperties;
import services.SQLService;
import views.ParkingManager;

public class MapView extends JPanel {
    private static final long serialVersionUID = 1L;
    private ParkingManager parent;
    private SQLService serviceSQL;
    private final JFXPanel jfxPanel = new JFXPanel();
    private WebEngine webEngine;

    public MapView(ParkingManager parent, SQLService serviceSQL) {
        this.parent = parent;
        this.serviceSQL = serviceSQL;
        setLayout(new BorderLayout());
        add(jfxPanel, BorderLayout.CENTER);

        Platform.runLater(() -> {
            WebView webView = new WebView();
            webEngine = webView.getEngine();

            // UA moderne pour éviter les livraisons “legacy” incompatibles
            webEngine.setUserAgent(
            	    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
            	  + "(KHTML, like Gecko) Chrome/70.0 Safari/537.36");

            jfxPanel.setScene(new Scene(webView));
            loadMap();
        });
    }

    public void loadMap() {
        try {
            List<Location> parkings = this.serviceSQL.selectParkings();
            String json = parkings.stream()
                    .filter(p -> p != null)
                    .map(p -> {
                        String name = safe(p.getLabel());
                        String lat  = String.valueOf(p.getLatitude());
                        String lng  = String.valueOf(p.getLongitude());
                        return String.format("{\"name\":\"%s\",\"lat\":%s,\"lng\":%s}", name, lat, lng);
                    })
                    .collect(Collectors.joining(","));
            String apiKey = ConfigProperties.get("GOOGLE_MAPS_API_KEY");
            String html = buildHtml(apiKey, "[" + json + "]");
            Platform.runLater(() -> webEngine.loadContent(html, "text/html"));
        } catch (Exception ex) {
            Platform.runLater(() -> webEngine.loadContent(
                "<html><body style='font-family:sans-serif'>"
              + "<h3>Erreur</h3><pre>" + ex.getMessage() + "</pre></body></html>",
              "text/html"));
        }
    }

    private static String safe(String s){ return s==null ? "" : s.replace("\"","\\\""); }

    private static String buildHtml(String apiKey, String markersJsonArray) {
        return "<!DOCTYPE html><html><head><meta charset='utf-8'>"
          + "<style>html,body,#map{height:100%;width:100%;margin:0}</style>"
          + "</head><body><div id='map'></div>"
          + "<script>const PARKINGS="+markersJsonArray+";let map;"
          + "window.initMap=function(){"
          + " map=new google.maps.Map(document.getElementById('map'),{"
          + "   center:{lat:43.6045,lng:1.4440},zoom:13,mapTypeId:'roadmap',"
          + "   tilt:0  // évite le basculement 3D\n"
          + " });"
          + " const info=new google.maps.InfoWindow();"
          + " PARKINGS.forEach(p=>{if(!isFinite(p.lat)||!isFinite(p.lng))return;"
          + "   const m=new google.maps.Marker({position:{lat:+p.lat,lng:+p.lng},map:map,title:p.name||'Parking'});"
          + "   m.addListener('click',()=>{info.setContent('<b>'+ (p.name||'Parking') +'</b>');info.open(map,m);});"
          + " });};</script>"
          + "<script>\n"
          + "  // Force raster mode by disabling WebGL in this WebView\n"
          + "  try{Object.defineProperty(window,'WebGLRenderingContext',{value:undefined});"
          + "      Object.defineProperty(window,'WebGL2RenderingContext',{value:undefined});}"
          + "  catch(e){window.WebGLRenderingContext=undefined;window.WebGL2RenderingContext=undefined;}\n"
          + "</script>\n"
          + "<script src='https://maps.googleapis.com/maps/api/js?key="+apiKey+"&v=quarterly&callback=initMap' async defer></script>"
          + "</body></html>";
    }
}

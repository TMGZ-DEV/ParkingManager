package views.map;

/**
 * Pont entre JavaScript et Java pour la communication carte-application.
 */
public class MapBridge {

    private final MapView mapView;

    public MapBridge(MapView mapView) {
        this.mapView = mapView;
    }

    /**
     * Appelé depuis JavaScript lors du clic sur "Se garer dans ce parking".
     * 
     * @param parkingName Nom du parking sélectionné
     */
    public void selectParking(String parkingName) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            mapView.navigateToParking(parkingName);
        });
    }
}

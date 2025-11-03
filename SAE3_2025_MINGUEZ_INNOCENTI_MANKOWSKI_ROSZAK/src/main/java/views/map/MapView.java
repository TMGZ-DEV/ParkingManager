package views.map;

import java.awt.BorderLayout;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.CenterMapListener;
import org.jxmapviewer.input.PanKeyListener;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import views.ParkingManager;

public class MapView extends JPanel {

	private static final long serialVersionUID = 1L;
	
	private ParkingManager parent;
	private final JXMapViewer mapViewer;
	
	private final double longitude = 43.59810334289857;
	private final double latitude = 1.4391146154597734;
	private final int zoom = 5;
	
	
	public MapView(ParkingManager parent) {
		super(new BorderLayout());
		this.parent = parent;
		
		this.mapViewer = new JXMapViewer();
		
		TileFactoryInfo info = new OSMHttpsTileFactoryInfo();      
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(8);                               
        this.mapViewer.setTileFactory(tileFactory);
        
        GeoPosition center = new GeoPosition(this.longitude, this.latitude);
        this.mapViewer.setAddressLocation(center);
        this.mapViewer.setZoom(this.zoom);
        
        PanMouseInputListener pan = new PanMouseInputListener(this.mapViewer);
        this.mapViewer.addMouseListener(pan);
        this.mapViewer.addMouseMotionListener(pan);
        this.mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(this.mapViewer));
        this.mapViewer.addMouseListener(new CenterMapListener(this.mapViewer));
        this.mapViewer.addKeyListener(new PanKeyListener(this.mapViewer));
        this.mapViewer.setFocusable(true);
        
        Set<Waypoint> waypoints = new HashSet<>();
        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);
        this.mapViewer.setOverlayPainter(waypointPainter);

        addWaypoint(43.61047965122694, 1.4392377608014684);
        
        add(this.mapViewer, BorderLayout.CENTER);
		
	}
	
	public void addWaypoint(double longitude, double latitude) {
        // Récupère l’éventuel painter existant ou en crée un
		Painter<? super JXMapViewer> currentPainter = mapViewer.getOverlayPainter();
        Set<Waypoint> waypoints = new HashSet<>();

        if (currentPainter instanceof WaypointPainter) {
            @SuppressWarnings("unchecked")
            WaypointPainter<Waypoint> wp = (WaypointPainter<Waypoint>) currentPainter;
            waypoints.add(new DefaultWaypoint(new GeoPosition(longitude, latitude)));
            wp.setWaypoints(waypoints);
        } else {
            waypoints.add(new DefaultWaypoint(new GeoPosition(longitude, latitude)));
            WaypointPainter<Waypoint> wp = new WaypointPainter<>();
            wp.setWaypoints(waypoints);
            mapViewer.setOverlayPainter(wp);
        }
        mapViewer.repaint();
    }

}

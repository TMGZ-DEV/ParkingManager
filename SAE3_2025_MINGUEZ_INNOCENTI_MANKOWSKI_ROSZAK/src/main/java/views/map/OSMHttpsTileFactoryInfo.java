package views.map;

import org.jxmapviewer.viewer.TileFactoryInfo;

public class OSMHttpsTileFactoryInfo extends TileFactoryInfo {
	
	public OSMHttpsTileFactoryInfo() {
        super(0, 19, 19, 256, true, true, 
              "https://tile.openstreetmap.org", 
              "x", "y", "z");
    }
	
	@Override
    public String getTileUrl(int x, int y, int zoom) {
        int z = this.getTotalMapZoom() - zoom;
        return String.format("%s/%d/%d/%d.png", this.baseURL, z, x, y);
    }

}

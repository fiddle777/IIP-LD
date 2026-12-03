package com.example.iip_ld;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MainActivity extends AppCompatActivity {
    private MapView map;    // the map on the screen
    private Marker marker;  // the pin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // OpenStreetMap asks every app to identify itself with a clear name,
        // otherwise its servers refuse the map pictures (error 403).
        Configuration.getInstance().setUserAgentValue("IIP-LD9/1.0 (" + getPackageName() + ")");
        // Folder where downloaded map pictures are kept, so they load faster next time.
        Configuration.getInstance().setOsmdroidTileCache(getDir("osm_tiles", MODE_PRIVATE));
        setContentView(R.layout.activity_main);

        map = findViewById(R.id.map);
        // Where to download the map pictures from: OpenStreetMap's server,
        // zoom levels 0-19, 256x256 px PNG pictures.
        map.setTileSource(new XYTileSource("OpenStreetMap", 0, 19, 256, ".png",
                new String[]{"https://tile.openstreetmap.org/"}));
        // Allow pinch-to-zoom with two fingers.
        map.setMultiTouchControls(true);
        // Start zoomed out a bit, centred on Kaunas (latitude 54.8985, longitude 23.9036).
        map.getController().setZoom(8.0);
        map.getController().setCenter(new GeoPoint(54.8985, 23.9036));

        // Create the pin once and add it to the map's "overlays" (things drawn on top of the map).
        marker = new Marker(map);
        map.getOverlays().add(marker);

        EditText longitude = findViewById(R.id.longitude);
        EditText latitude = findViewById(R.id.latitude);

        // "Įvesti koordinates" button: move the pin to the typed coordinates.
        findViewById(R.id.show_coordinates).setOnClickListener(view -> {
            try {
                // Turn the typed text into numbers. If it isn't a number, we jump to "catch".
                double lon = Double.parseDouble(longitude.getText().toString());
                double lat = Double.parseDouble(latitude.getText().toString());

                // Note: GeoPoint wants latitude FIRST, then longitude.
                GeoPoint point = new GeoPoint(lat, lon);
                marker.setPosition(point);
                map.getController().setCenter(point);
                map.invalidate();  // redraw the map
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Įveskite ilgumą ir platumą skaičiais", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

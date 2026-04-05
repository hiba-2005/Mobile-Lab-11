package ma.ensa.localisation;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapsActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_CODE = 100;

    private TextView txtPosition;
    private Button btnPosition;
    private GeoPoint lastPoint;

    private MapView map;
    private LocationManager locationManager;
    private Marker currentMarker;
    private LocationListener gpsListener;
    private LocationListener networkListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_maps);

        txtPosition = findViewById(R.id.txtPosition);
        btnPosition = findViewById(R.id.btnPosition);
        map = findViewById(R.id.map);

        map.setMultiTouchControls(true);
        map.getController().setZoom(16.0);

        btnPosition.setOnClickListener(v -> {
            if (lastPoint != null) {
                map.getController().setCenter(lastPoint);
                map.getController().setZoom(17.0);
                map.invalidate();
            } else {
                Toast.makeText(this, "Position non disponible", Toast.LENGTH_SHORT).show();
            }
        });

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );
        } else {
            startLocationTracking();
        }
    }

    private void startLocationTracking() {
        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!gpsEnabled && !networkEnabled) {
            showGpsDialog();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        gpsListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                updatePosition(location);
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                Toast.makeText(MapsActivity.this, "GPS désactivé", Toast.LENGTH_SHORT).show();
            }
        };

        networkListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                updatePosition(location);
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                Toast.makeText(MapsActivity.this, "Réseau désactivé", Toast.LENGTH_SHORT).show();
            }
        };

        if (gpsEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000,
                    0,
                    gpsListener
            );
        }

        if (networkEnabled) {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    1000,
                    0,
                    networkListener
            );
        }

        Location lastKnown = null;

        if (gpsEnabled) {
            lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        }

        if (lastKnown == null && networkEnabled) {
            lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (lastKnown != null) {
            updatePosition(lastKnown);
        } else {
            Toast.makeText(this, "En attente de la position...", Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePosition(Location location) {
        double lat = location.getLatitude();
        double lon = location.getLongitude();

        GeoPoint point = new GeoPoint(lat, lon);
        lastPoint = point;

        txtPosition.setText("Lat: " + lat + "\nLng: " + lon);

        if (currentMarker == null) {
            currentMarker = new Marker(map);
            currentMarker.setTitle("Ma position");
            currentMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

            

            map.getOverlays().add(currentMarker);
        }

        currentMarker.setPosition(point);
        map.getController().setCenter(point);
        map.invalidate();
    }

    private void showGpsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Localisation désactivée")
                .setMessage("Voulez-vous activer le GPS ?")
                .setPositiveButton("Oui", (dialog, which) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationTracking();
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) {
            map.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (map != null) {
            map.onPause();
        }

        if (locationManager != null) {
            if (gpsListener != null) {
                locationManager.removeUpdates(gpsListener);
            }
            if (networkListener != null) {
                locationManager.removeUpdates(networkListener);
            }
        }
    }
}
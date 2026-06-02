package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;

public class HomeMapActivity2 extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private HashMap<String, String> markerUrls = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userRole = sharedPreferences.getString("USER_ROLE", "BLAYAN");

        // אם המשתמש הוא DJ, הוא לא אמור להיות במפה - מעבירים אותו לדף העסקי שלו
        if ("DJ".equals(userRole)) {
            startActivity(new Intent(this, DJProfileActivity4.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_home_map2);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.google_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_map);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity3.class));
                return true;
            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(this, PartyCommunicationActivity5.class));
                return true;
            }
            return id == R.id.nav_map;
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        LatLng telAviv = new LatLng(32.0776, 34.7744);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(telAviv, 14.5f));
        mMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Override
            public View getInfoWindow(@NonNull Marker marker) { return null; }
            @Override
            public View getInfoContents(@NonNull Marker marker) {
                View v = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
                TextView title = v.findViewById(android.R.id.text1);
                TextView snippet = v.findViewById(android.R.id.text2);
                title.setText(marker.getTitle());
                snippet.setText(marker.getSnippet() + "\nלחצו למעבר לאתר");
                return v;
            }
        });
        addClubMarker(32.0625, 34.7701, "The Block", "Techno & Electronic | Tel Aviv", "https://www.theblock-club.com");
        addClubMarker(32.0678, 34.7675, "Breakfast Club", "House & Deep | Rothschild 6", "https://www.facebook.com/breakfastclubtav");
        addClubMarker(32.0494, 34.7644, "Duplex Club", "Rock, Hip-Hop & Mainstream", "http://www.duplexclub.co.il");
        addClubMarker(32.0633, 34.7725, "B-Side", "Mainstream & Hip Hop", "https://www.bside.co.il");
        addClubMarker(32.0934, 34.7731, "Shalvata", "Mainstream | Tel Aviv Port", "https://www.shalvata.co.il");
        addClubMarker(32.0722, 34.7777, "Drama", "Alternative & House", "https://www.dramatlv.com");
        mMap.setOnInfoWindowClickListener(marker -> {
            String url = markerUrls.get(marker.getId());
            if (url != null) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });
    }

    private void addClubMarker(double lat, double lng, String name, String snippet, String url) {
        Marker m = mMap.addMarker(new MarkerOptions()
                .position(new LatLng(lat, lng))
                .title(name)
                .snippet(snippet)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)));
        if (m != null) markerUrls.put(m.getId(), url);
    }
}

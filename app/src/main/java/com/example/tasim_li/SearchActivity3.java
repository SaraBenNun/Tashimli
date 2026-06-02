package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity3 extends AppCompatActivity {

    private RecyclerView rvDjs;
    private DJAdapter adapter;
    private List<DJ> fullDjList;
    private android.widget.AutoCompleteTextView etSearch;
    private android.widget.ImageButton btnSearchGo;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search3);

        etSearch = findViewById(R.id.et_search);
        btnSearchGo = findViewById(R.id.btn_search_go);
        rvDjs = findViewById(R.id.rv_djs);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        btnSearchGo.setOnClickListener(v -> filter(etSearch.getText().toString()));

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userRole = sharedPreferences.getString("USER_ROLE", "BLAYAN");

        // Force update menu for DJ
        bottomNavigationView.post(() -> {
            if ("DJ".equalsIgnoreCase(userRole)) {
                Menu menu = bottomNavigationView.getMenu();
                MenuItem mapItem = menu.findItem(R.id.nav_map);
                if (mapItem != null) {
                    mapItem.setTitle("לדף העסקי");
                    mapItem.setIcon(R.drawable.ic_person_24);
                }
                MenuItem chatItem = menu.findItem(R.id.nav_chat);
                if (chatItem != null) {
                    chatItem.setTitle("הודעות מהבליינים");
                    chatItem.setIcon(android.R.drawable.stat_notify_chat);
                }
            }
        });

        initDjList();
        setupSearchAutocomplete();

        rvDjs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DJAdapter(new ArrayList<>(fullDjList), dj -> {
            Intent intent = new Intent(SearchActivity3.this, DJProfileActivity4.class);
            intent.putExtra("dj_name", dj.getName());
            startActivity(intent);
        });
        rvDjs.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_search);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                if ("DJ".equalsIgnoreCase(userRole)) {
                    startActivity(new Intent(this, DJProfileActivity4.class));
                    finish();
                } else {
                    startActivity(new Intent(this, HomeMapActivity2.class));
                    finish();
                }
                return true;
            } else if (id == R.id.nav_search) {
                return true;
            } else if (id == R.id.nav_chat) {
                if ("DJ".equalsIgnoreCase(userRole)) {
                    startActivity(new Intent(this, DjPanelActivity5.class));
                } else {
                    startActivity(new Intent(this, PartyCommunicationActivity5.class));
                }
                return true;
            }
            return false;
        });
    }

    private void initDjList() {
        fullDjList = new ArrayList<>();
        
        // טעינת DJ-ים רשומים מהמאגר הגלובלי
        SharedPreferences globalPrefs = getSharedPreferences("GlobalDjDatabase", MODE_PRIVATE);
        Set<String> djSet = globalPrefs.getStringSet("all_djs", new java.util.HashSet<>());
        for (String djInfo : djSet) {
            String[] parts = djInfo.split("\\|");
            if (parts.length >= 2) {
                String fullName = parts[0];
                String username = parts[1];
                // שליפת מידע נוסף אם קיים (ז'אנר וכו')
                SharedPreferences djData = getSharedPreferences("DJ_DATA_" + username, MODE_PRIVATE);
                String genre = djData.getString("genre", "Melodic Techno");
                fullDjList.add(new DJ(fullName, genre, "מערכת", "DJ רשום", 5.0f));
            }
        }

        // DJ-ים ברירת מחדל
        fullDjList.add(new DJ("DJ Alice", "Techno", "Tel Aviv", "Expert in dark techno", 4.9f));
        fullDjList.add(new DJ("DJ Bob", "House", "Haifa", "Melodic house vibes", 4.7f));
        fullDjList.add(new DJ("DJ Charlie", "Trance", "Eilat", "Psytrance master", 4.5f));
        fullDjList.add(new DJ("DJ David", "Pop", "Jerusalem", "Top hits remixer", 4.8f));
        fullDjList.add(new DJ("DJ Eyal", "Hip Hop", "Rishon LeZion", "Old school beats", 4.6f));
        fullDjList.add(new DJ("DJ ORI", "Techno / House", "Tel Aviv", "Energetic sounds", 4.9f));

        Collections.sort(fullDjList, (d1, d2) -> d1.getName().compareToIgnoreCase(d2.getName()));
    }

    private void setupSearchAutocomplete() {
        ArrayList<String> names = new ArrayList<>();
        for (DJ dj : fullDjList) names.add(dj.getName());
        
        android.widget.ArrayAdapter<String> autoAdapter = new android.widget.ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, names);
        etSearch.setAdapter(autoAdapter);
    }

    private void filter(String text) {
        List<DJ> filteredList = new ArrayList<>();
        for (DJ dj : fullDjList) {
            if (dj.getName().toLowerCase().contains(text.toLowerCase()) ||
                dj.getGenre().toLowerCase().contains(text.toLowerCase()) ||
                dj.getLocation().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(dj);
            }
        }
        adapter.updateList(filteredList);
    }
}

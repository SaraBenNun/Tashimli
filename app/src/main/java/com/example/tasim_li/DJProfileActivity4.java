package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.HashSet;
import java.util.Set;

public class DJProfileActivity4 extends AppCompatActivity {

    private TextView tvDjName, tvDjGenre, tvDjBio, tvDjShows, tvCurrentLocation;
    private EditText etEditName, etEditGenre, etEditBio, etEditShows, etEditClub;
    private Button btnSaveChanges, btnUploadMedia, btnUploadMp3;
    private ImageButton btnEditProfile;
    private LinearLayout llEditFields, llSetsContainer;
    private LinearLayout mediaContainer;
    private BottomNavigationView bottomNavigationView;
    private SharedPreferences sharedPreferences;

    private String profileDjName;
    private boolean isMyProfile;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    addMediaToView(uri);
                    saveMediaUri(uri.toString());
                }
            }
    );

    private final ActivityResultLauncher<String> mp3Launcher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    addSetToView(uri.getLastPathSegment(), uri.toString());
                    saveSetUri(uri.toString(), uri.getLastPathSegment());
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_djprofile4);

        tvDjName = findViewById(R.id.tv_dj_name);
        tvDjGenre = findViewById(R.id.tv_dj_genre);
        tvDjBio = findViewById(R.id.tv_dj_bio);
        tvDjShows = findViewById(R.id.tv_dj_shows);
        tvCurrentLocation = findViewById(R.id.tv_current_location);
        
        etEditName = findViewById(R.id.et_edit_name);
        etEditGenre = findViewById(R.id.et_edit_genre);
        etEditBio = findViewById(R.id.et_edit_bio);
        etEditShows = findViewById(R.id.et_edit_shows);
        etEditClub = findViewById(R.id.et_edit_club);
        
        btnSaveChanges = findViewById(R.id.btn_save_changes);
        btnUploadMedia = findViewById(R.id.btn_upload_media);
        btnUploadMp3 = findViewById(R.id.btn_upload_mp3);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        llEditFields = findViewById(R.id.ll_edit_fields);
        llSetsContainer = findViewById(R.id.ll_sets_container);
        mediaContainer = (LinearLayout) ((android.view.ViewGroup)findViewById(R.id.hsv_media)).getChildAt(0);
        
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        String userRole = sharedPreferences.getString("USER_ROLE", "BLAYAN");
        String loggedInUser = sharedPreferences.getString("CURRENT_USER", "");

        profileDjName = getIntent().getStringExtra("dj_name");
        if (profileDjName == null || profileDjName.isEmpty() || profileDjName.equals(loggedInUser)) {
            profileDjName = loggedInUser;
            isMyProfile = "DJ".equalsIgnoreCase(userRole);
        } else {
            isMyProfile = false;
        }

        tvDjName.setText(profileDjName);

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
                if (isMyProfile) {
                    bottomNavigationView.setSelectedItemId(R.id.nav_map);
                }
            }
        });

        if (isMyProfile) {
            btnEditProfile.setVisibility(View.VISIBLE);
            btnUploadMedia.setVisibility(View.VISIBLE);
            btnUploadMp3.setVisibility(View.VISIBLE);
        } else {
            btnEditProfile.setVisibility(View.GONE);
            btnUploadMedia.setVisibility(View.GONE);
            btnUploadMp3.setVisibility(View.GONE);
        }

        loadData();
        loadMediaAndSets();

        btnEditProfile.setOnClickListener(v -> {
            if (llEditFields.getVisibility() == View.GONE) {
                llEditFields.setVisibility(View.VISIBLE);
                etEditName.setText(tvDjName.getText());
                etEditGenre.setText(tvDjGenre.getText());
                etEditBio.setText(tvDjBio.getText());
                etEditShows.setText(tvDjShows.getText());
                etEditClub.setText(sharedPreferences.getString("DJ_CLUB_" + profileDjName, ""));
            } else {
                llEditFields.setVisibility(View.GONE);
            }
        });

        btnSaveChanges.setOnClickListener(v -> {
            saveData();
            llEditFields.setVisibility(View.GONE);
            Toast.makeText(this, "הפרופיל עודכן בהצלחה!", Toast.LENGTH_SHORT).show();
        });

        btnUploadMedia.setOnClickListener(v -> galleryLauncher.launch("image/* video/*"));
        btnUploadMp3.setOnClickListener(v -> mp3Launcher.launch("audio/mpeg"));

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                if ("DJ".equalsIgnoreCase(userRole)) {
                    if (!isMyProfile) {
                        startActivity(new Intent(this, DJProfileActivity4.class));
                        finish();
                    }
                } else {
                    startActivity(new Intent(this, HomeMapActivity2.class));
                    finish();
                }
                return true;
            } else if (id == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity3.class));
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

    private void loadData() {
        SharedPreferences data = getSharedPreferences("DJ_DATA_" + profileDjName, MODE_PRIVATE);
        tvDjName.setText(data.getString("name", profileDjName));
        tvDjGenre.setText(data.getString("genre", "סגנון מוזיקלי"));
        tvDjBio.setText(data.getString("bio", "נא להוסיף ביוגרפיה..."));
        tvDjShows.setText(data.getString("shows", "אין הופעות קרובות כרגע"));
        String club = data.getString("current_club", "");
        tvCurrentLocation.setText("📍 מנגן עכשיו ב: " + (club.isEmpty() ? "-" : club));
    }

    private void saveData() {
        String newClub = etEditClub.getText().toString().trim();
        SharedPreferences.Editor editor = getSharedPreferences("DJ_DATA_" + profileDjName, MODE_PRIVATE).edit();
        editor.putString("name", etEditName.getText().toString());
        editor.putString("genre", etEditGenre.getText().toString());
        editor.putString("bio", etEditBio.getText().toString());
        editor.putString("shows", etEditShows.getText().toString());
        editor.putString("current_club", newClub);
        editor.apply();

        if (!newClub.isEmpty()) {
            SharedPreferences registry = getSharedPreferences("GlobalClubRegistry", MODE_PRIVATE);
            registry.edit().putString(newClub, profileDjName).apply();
            Set<String> allClubs = new HashSet<>(registry.getStringSet("all_clubs_list", new HashSet<>()));
            allClubs.add(newClub);
            registry.edit().putStringSet("all_clubs_list", allClubs).apply();
        }
        loadData();
    }

    private void addMediaToView(Uri uri) {
        ImageView iv = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(300, 300);
        params.setMargins(0, 0, 20, 0);
        iv.setLayoutParams(params);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setImageURI(uri);
        // Fallback icon if image doesn't load (permissions etc)
        if (iv.getDrawable() == null) iv.setImageResource(android.R.drawable.ic_menu_gallery);
        mediaContainer.addView(iv, 0);
    }

    private void addSetToView(String name, String uriString) {
        TextView tv = new TextView(this);
        tv.setText("▶ " + name);
        tv.setTextColor(Color.WHITE);
        tv.setPadding(30, 30, 30, 30);
        tv.setBackgroundResource(android.R.drawable.list_selector_background);
        tv.setBackgroundColor(Color.parseColor("#1A1B23"));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 15);
        tv.setLayoutParams(params);
        
        tv.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(uriString), "audio/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "לא ניתן להפעיל קובץ זה", Toast.LENGTH_SHORT).show();
            }
        });
        
        llSetsContainer.addView(tv, 0);
    }

    private void saveMediaUri(String uri) {
        SharedPreferences prefs = getSharedPreferences("DJ_MEDIA_" + profileDjName, MODE_PRIVATE);
        Set<String> media = new HashSet<>(prefs.getStringSet("list", new HashSet<>()));
        media.add(uri);
        prefs.edit().putStringSet("list", media).apply();
    }

    private void saveSetUri(String uri, String name) {
        SharedPreferences prefs = getSharedPreferences("DJ_SETS_" + profileDjName, MODE_PRIVATE);
        Set<String> sets = new HashSet<>(prefs.getStringSet("list", new HashSet<>()));
        sets.add(name + "|" + uri);
        prefs.edit().putStringSet("list", sets).apply();
    }

    private void loadMediaAndSets() {
        SharedPreferences mPrefs = getSharedPreferences("DJ_MEDIA_" + profileDjName, MODE_PRIVATE);
        Set<String> media = mPrefs.getStringSet("list", new HashSet<>());
        for (String uri : media) {
            try { addMediaToView(Uri.parse(uri)); } catch (Exception ignored) {}
        }
        SharedPreferences sPrefs = getSharedPreferences("DJ_SETS_" + profileDjName, MODE_PRIVATE);
        Set<String> sets = sPrefs.getStringSet("list", new HashSet<>());
        for (String setInfo : sets) {
            String[] parts = setInfo.split("\\|");
            if (parts.length >= 2) {
                addSetToView(parts[0], parts[1]);
            }
        }
    }
}

package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class DjPanelActivity5 extends AppCompatActivity {

    private CheckBox cbSelectAll;
    private RecyclerView rvDjRequests;
    private Button btnSendApprovals;
    private TextView tvEmptyState;
    private BottomNavigationView bottomNavigationView;

    private DjRequestAdapter adapter;
    private ArrayList<String> incomingRequests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dj_panel5);

        cbSelectAll = findViewById(R.id.cb_select_all);
        rvDjRequests = findViewById(R.id.rv_dj_requests);
        btnSendApprovals = findViewById(R.id.btn_send_approvals);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String currentUser = userPrefs.getString("CURRENT_USER", "DJ ORI");
        String userRole = userPrefs.getString("USER_ROLE", "BLAYAN");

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

        bottomNavigationView.setSelectedItemId(R.id.nav_chat);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, DJProfileActivity4.class));
                finish();
                return true;
            } else if (id == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity3.class));
                return true;
            }
            return id == R.id.nav_chat;
        });

        rvDjRequests.setLayoutManager(new LinearLayoutManager(this));

        createNotificationChannel();
        loadMessages(currentUser);

        adapter = new DjRequestAdapter(incomingRequests);
        rvDjRequests.setAdapter(adapter);

        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            adapter.selectAll(isChecked);
        });

        btnSendApprovals.setOnClickListener(v -> {
            ArrayList<String> selected = adapter.getSelectedRequests();
            if (!selected.isEmpty()) {
                clearSelectedMessages(currentUser, selected);
                Toast.makeText(this, "אישרת " + selected.size() + " הודעות!", Toast.LENGTH_LONG).show();
                cbSelectAll.setChecked(false);
                loadMessages(currentUser);
                adapter.updateList(incomingRequests);
            } else {
                Toast.makeText(this, "לא נבחרו הודעות לטיפול", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMessages(String djName) {
        SharedPreferences msgPrefs = getSharedPreferences("DjMessages_" + djName, Context.MODE_PRIVATE);
        Set<String> messages = msgPrefs.getStringSet("messages", new HashSet<>());
        incomingRequests.clear();
        incomingRequests.addAll(messages);
        
        if (incomingRequests.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvDjRequests.setVisibility(View.GONE);
            cbSelectAll.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvDjRequests.setVisibility(View.VISIBLE);
            cbSelectAll.setVisibility(View.VISIBLE);
        }
    }

    private void clearSelectedMessages(String djName, ArrayList<String> selected) {
        SharedPreferences msgPrefs = getSharedPreferences("DjMessages_" + djName, Context.MODE_PRIVATE);
        Set<String> messages = msgPrefs.getStringSet("messages", new HashSet<>());
        Set<String> newMessages = new HashSet<>(messages);
        newMessages.removeAll(selected);
        msgPrefs.edit().putStringSet("messages", newMessages).apply();
        
        // שליחת התראה (סימולציה של פוש לבליין)
        sendPushNotification(selected);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "DjChannel";
            String description = "Channel for DJ updates";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("DJ_CHANNEL", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void sendPushNotification(ArrayList<String> messages) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "DJ_CHANNEL")
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("עדכון מה-DJ")
                .setContentText("ה-DJ קיבל את הבקשה שלך!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        try {
            notificationManager.notify(1, builder.build());
        } catch (SecurityException e) {
            // טיפול במקרה של חוסר הרשאות באנדרואיד 13+
            Toast.makeText(this, "הבקשה אושרה והודעה נשלחה!", Toast.LENGTH_SHORT).show();
        }
    }
}

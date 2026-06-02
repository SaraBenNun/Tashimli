package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class PartyCommunicationActivity5 extends AppCompatActivity {

    private Spinner spClubs;
    private TextView tvDjInfo;
    private android.widget.AutoCompleteTextView actvDjManual;
    private LinearLayout llMessageArea;
    private EditText etMessageContent;
    private Button btnSendToDj;
    private RadioGroup rgMessageType;
    private String selectedDj = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_party_communication5);

        spClubs = findViewById(R.id.sp_clubs);
        tvDjInfo = findViewById(R.id.tv_dj_info);
        actvDjManual = findViewById(R.id.actv_dj_manual);
        llMessageArea = findViewById(R.id.ll_message_area);
        etMessageContent = findViewById(R.id.et_message_content);
        btnSendToDj = findViewById(R.id.btn_send_to_dj);
        rgMessageType = findViewById(R.id.rg_message_type);

        setupClubSpinner();
        setupDjAutocomplete();

        btnSendToDj.setOnClickListener(v -> {
            String content = etMessageContent.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "בבקשה לכתוב משהו לפני השליחה", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = rgMessageType.getCheckedRadioButtonId();
            RadioButton rb = findViewById(selectedId);
            String type = rb.getText().toString();

            // Save message for the DJ
            saveMessageForDj(type, content);

            Toast.makeText(this, type + " נשלחה בהצלחה ל-" + selectedDj + "!", Toast.LENGTH_LONG).show();
            etMessageContent.setText("");
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_chat);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, HomeMapActivity2.class));
                return true;
            } else if (id == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity3.class));
                return true;
            }
            return id == R.id.nav_chat;
        });
    }

    private void saveMessageForDj(String type, String content) {
        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String currentUser = userPrefs.getString("CURRENT_USER", "בליין");
        
        SharedPreferences msgPrefs = getSharedPreferences("DjMessages_" + selectedDj, Context.MODE_PRIVATE);
        Set<String> messages = msgPrefs.getStringSet("messages", new HashSet<>());
        Set<String> newMessages = new HashSet<>(messages);
        newMessages.add(currentUser + ": [" + type + "] " + content);
        msgPrefs.edit().putStringSet("messages", newMessages).apply();
    }

    private void setupClubSpinner() {
        SharedPreferences registry = getSharedPreferences("GlobalClubRegistry", MODE_PRIVATE);
        Set<String> clubSet = registry.getStringSet("all_clubs_list", new HashSet<>());
        
        ArrayList<String> clubs = new ArrayList<>();
        clubs.add("בחר מועדון...");
        clubs.addAll(clubSet);
        
        // הוספת מועדונים בסיסיים אם הרשימה ריקה
        if (clubs.size() == 1) {
            clubs.add("The Block");
            clubs.add("Breakfast Club");
            clubs.add("Duplex Club");
            clubs.add("B-Side");
        }

        ArrayAdapter<String> clubAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, clubs);
        spClubs.setAdapter(clubAdapter);

        spClubs.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    detectDj(clubs.get(position));
                } else {
                    llMessageArea.setVisibility(View.GONE);
                    actvDjManual.setVisibility(View.GONE);
                    tvDjInfo.setText("");
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupDjAutocomplete() {
        // רשימת DJ לדוגמה - בעתיד ניתן למשוך ממאגר משתמשים אמיתי
        String[] djs = {"DJ Alice", "DJ Bob", "DJ Charlie", "DJ David", "DJ Eyal", "DJ ORI"};
        ArrayAdapter<String> djAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, djs);
        actvDjManual.setAdapter(djAdapter);

        actvDjManual.setOnItemClickListener((parent, view, position, id) -> {
            selectedDj = (String) parent.getItemAtPosition(position);
            llMessageArea.setVisibility(View.VISIBLE);
        });
    }

    private void detectDj(String clubName) {
        SharedPreferences registry = getSharedPreferences("GlobalClubRegistry", MODE_PRIVATE);
        selectedDj = registry.getString(clubName, "");

        if (selectedDj.isEmpty()) {
            // אם לא נמצא DJ אוטומטי, מאפשרים הזנה ידנית
            tvDjInfo.setText("לא מצאנו מי מנגן ב-" + clubName + ". בחר DJ:");
            actvDjManual.setVisibility(View.VISIBLE);
            llMessageArea.setVisibility(View.GONE);
        } else {
            tvDjInfo.setText("האם אתה כעת בהופעה של " + selectedDj + "?");
            actvDjManual.setVisibility(View.GONE);
            llMessageArea.setVisibility(View.VISIBLE);
        }
    }
}

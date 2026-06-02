package com.example.tasim_li;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashSet;
import java.util.Set;

public class SignUpActivity extends AppCompatActivity {

    private EditText etFullname, etUsername, etPassword;
    private Button btnCompleteSignup;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        userRole = getIntent().getStringExtra("USER_ROLE");

        etFullname = findViewById(R.id.et_new_fullname);
        etUsername = findViewById(R.id.et_new_username);
        etPassword = findViewById(R.id.et_new_password);
        btnCompleteSignup = findViewById(R.id.btn_complete_signup);

        btnCompleteSignup.setOnClickListener(v -> {
            String name = etFullname.getText().toString().trim();
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "נא למלא את כל השדות", Toast.LENGTH_SHORT).show();
                return;
            }

            // שמירה ב-SharedPreferences (מאגר משתמשים פשוט)
            SharedPreferences prefs = getSharedPreferences("UserDatabase", MODE_PRIVATE);
            if (prefs.contains(user)) {
                Toast.makeText(this, "שם משתמש כבר קיים במערכת", Toast.LENGTH_SHORT).show();
            } else {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(user + "_password", pass);
                editor.putString(user + "_name", name);
                editor.putString(user + "_role", userRole);
                editor.apply();

                // אם זה DJ, נוסיף אותו למאגר ה-DJ-ים הגלובלי לחיפוש
                if ("DJ".equalsIgnoreCase(userRole)) {
                    addDjToSearchDatabase(user, name);
                }

                Toast.makeText(this, "נרשמת בהצלחה! כעת ניתן להתחבר", Toast.LENGTH_LONG).show();
                
                // חזרה למסך ההתחברות
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    private void addDjToSearchDatabase(String username, String fullName) {
        SharedPreferences prefs = getSharedPreferences("GlobalDjDatabase", MODE_PRIVATE);
        Set<String> djSet = prefs.getStringSet("all_djs", new java.util.HashSet<>());
        Set<String> updatedSet = new java.util.HashSet<>(djSet);
        // שומרים פורמט של "שם|שם_משתמש" כדי שנוכל לשלוף בחיפוש
        updatedSet.add(fullName + "|" + username);
        prefs.edit().putStringSet("all_djs", updatedSet).apply();
    }
}

package com.example.tasim_li;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoToRegister = findViewById(R.id.tv_go_to_register);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "נא להזין שם משתמש וסיסמה", Toast.LENGTH_SHORT).show();
                return;
            }

            // אימות מול "מאגר המשתמשים"
            SharedPreferences prefs = getSharedPreferences("UserDatabase", Context.MODE_PRIVATE);
            String savedPass = prefs.getString(user + "_password", null);

            if (savedPass != null && savedPass.equals(pass)) {
                // התחברות מוצלחת
                String role = prefs.getString(user + "_role", "BLAYAN");
                
                SharedPreferences userPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                userPrefs.edit()
                        .putString("CURRENT_USER", user)
                        .putString("USER_ROLE", role)
                        .apply();

                Toast.makeText(this, "התחברת בהצלחה!", Toast.LENGTH_SHORT).show();
                
                if ("DJ".equals(role)) {
                    startActivity(new Intent(this, DJProfileActivity4.class));
                } else {
                    startActivity(new Intent(this, HomeMapActivity2.class));
                }
                finish();
            } else {
                Toast.makeText(this, "שם משתמש או סיסמה שגויים, או שאינך רשום במערכת", Toast.LENGTH_LONG).show();
            }
        });

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, RegisterActivity0.class));
        });
    }
}

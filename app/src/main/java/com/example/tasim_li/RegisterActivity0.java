package com.example.tasim_li;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class RegisterActivity0 extends AppCompatActivity {

    private CardView cardPartygoer, cardDj;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register0);

        cardPartygoer = findViewById(R.id.card_partygoer);
        cardDj = findViewById(R.id.card_dj);

        // לחיצה על כרטיס הבליין - מעבר למילוי פרטים
        cardPartygoer.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity0.this, SignUpActivity.class);
            intent.putExtra("USER_ROLE", "BLAYAN");
            startActivity(intent);
        });

        // לחיצה על כרטיס ה-DJ - מעבר למילוי פרטים
        cardDj.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity0.this, SignUpActivity.class);
            intent.putExtra("USER_ROLE", "DJ");
            startActivity(intent);
        });
    }
}

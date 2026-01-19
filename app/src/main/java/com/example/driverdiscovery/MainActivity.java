package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnUserLogin, btnDriverLogin, btnAdminLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize buttons
        btnUserLogin = findViewById(R.id.btnUserLogin);
        btnDriverLogin = findViewById(R.id.btnDriverLogin);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        // User Login click
        btnUserLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, UserMainActivity.class);
                startActivity(intent);
            }
        });

        // Driver Login click
        btnDriverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, DriverMainActivity.class);
                startActivity(intent);
            }
        });

        // Admin Login click
        btnAdminLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(MainActivity.this, "Wait for Admin Module Developer is busy Now...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
                startActivity(intent);
            }
        });
    }
}

package com.example.cs360nagyappproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    EditText editName;
    EditText editTextPassword;
    Button buttonLogin;
    Button buttonNewAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        editName = findViewById(R.id.editName);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonNewAccount = findViewById(R.id.buttonNewAccount);

        UserBase userBase = new UserBase(getApplicationContext());

        buttonLogin.setOnClickListener(v -> {
            String username = editName.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            int user = userBase.getLogin(username, password);
            if (user != 0) {
                long userId = userBase.getUserIdByName(username);
                Intent intent = new Intent(MainActivity.this, WeightView.class);
                intent.putExtra("userId", userId);
                startActivity(intent);
            } else {
                Toast.makeText(MainActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });

        buttonNewAccount.setOnClickListener(v -> {
            String username = editName.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            userBase.addUser(username, password);
            long userId = userBase.getUserIdByName(username);
            Intent intent = new Intent(MainActivity.this, WeightView.class);
            intent.putExtra("userId", userId); // Fixed: "userId" (lowercase d)
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}

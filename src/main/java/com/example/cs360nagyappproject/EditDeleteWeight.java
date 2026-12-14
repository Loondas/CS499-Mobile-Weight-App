package com.example.cs360nagyappproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;

public class EditDeleteWeight extends AppCompatActivity {

    Button buttonUpdate;
    Button buttonDelete;
    EditText textWeight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_delete_weight);

        buttonDelete = findViewById(R.id.buttonDelete);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        textWeight = findViewById(R.id.editTextWeight);

        UserWeight weightDb = new UserWeight(getApplicationContext());

        Intent intent = getIntent();
        String screenIntent = intent.getStringExtra("activity");
        long userId = intent.getLongExtra("userId", 0);
        long weightId = intent.getLongExtra("entryId", 0);
        String originalDate = intent.getStringExtra("entryDate");

        buttonDelete.setEnabled(!"start".equals(screenIntent) && !"goal".equals(screenIntent) && !"current".equals(screenIntent));

        buttonUpdate.setOnClickListener(v -> {
            String newWeight = textWeight.getText().toString().trim();
            Intent returnIntent = new Intent();

            if (newWeight.isEmpty()) {
                Toast.makeText(EditDeleteWeight.this, "Please enter a weight", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("start".equals(screenIntent)) {
                weightDb.updateStart(userId, newWeight);
            } else if ("goal".equals(screenIntent)) {
                weightDb.updateGoal(userId, newWeight);
            } else if ("current".equals(screenIntent)) {
                String today = LocalDate.now().toString();
                long newRowId = weightDb.AddUserWeight(userId, newWeight, LocalDate.now());
                returnIntent.putExtra("Return", "Add");
                returnIntent.putExtra("ID", newRowId);
                returnIntent.putExtra("Value", newWeight);
                returnIntent.putExtra("Date", today);
            } else if ("edit".equals(screenIntent) && weightId != 0) {
                weightDb.updateUserWeight(weightId, newWeight);
                returnIntent.putExtra("Return", "Edit");
                returnIntent.putExtra("Value", newWeight);
                returnIntent.putExtra("ID", weightId);
                // Preserve original date instead of overwriting with LocalDate.now()
                returnIntent.putExtra("Date", originalDate != null ? originalDate : LocalDate.now().toString());
            }

            setResult(AppCompatActivity.RESULT_OK, returnIntent);
            finish();
        });

        buttonDelete.setOnClickListener(v -> {
            if (weightId != 0) {
                weightDb.deleteUserWeight(weightId);
            }
            Intent returnIntent = new Intent();
            returnIntent.putExtra("Return", "Delete");
            returnIntent.putExtra("ID", weightId);
            setResult(AppCompatActivity.RESULT_OK, returnIntent);
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}

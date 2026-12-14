package com.example.cs360nagyappproject;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WeightView extends AppCompatActivity {

    Button buttonCurrent;
    Button buttonStart;
    Button buttonGoal;
    UserWeight weightData;
    ScrollView weightScrollView;
    LinearLayout weightContainer;
    long userId;
    Map<Long, WeightEntry> entries;
    List<Map.Entry<Long,WeightEntry>> sortedEntries;

    private final ActivityResultLauncher<Intent> returnEditDeleteLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String returnAct = data.getStringExtra("Return");
                    if (returnAct == null) {
                        refreshWeightButtons();
                        return;
                    }
                    Long returnID = data.getLongExtra("ID", -1L);
                    if (returnID == -1L) return;

                    if (returnAct.equals("Delete")){
                        deleteWeightHistory(returnID);
                    }  else if ("Add".equals(returnAct) || "Edit".equals(returnAct)) {
                        String returnVal = data.getStringExtra("Value");
                        String returnDate = data.getStringExtra("Date");
                        WeightEntry entry = new WeightEntry(userId, returnID, returnVal, returnDate);
                        addWeightHistory(returnID, entry);
                    }
                    refreshHistoryUI();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weight_view);

        buttonCurrent = findViewById(R.id.buttonCurrent);
        buttonStart = findViewById(R.id.buttonStart);
        buttonGoal = findViewById(R.id.buttonGoal);
        weightScrollView = findViewById(R.id.scrollView2);

        weightData = new UserWeight(getApplicationContext()); //database

        weightContainer = new LinearLayout(this);
        weightContainer.setOrientation(LinearLayout.VERTICAL);
        weightContainer.setLayoutParams(new ViewGroup.LayoutParams( //Lay buttons on this
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        //Prevent placeholder views
        weightScrollView.removeAllViews();
        weightScrollView.addView(weightContainer);

        Intent intent = getIntent();
        userId = intent.getLongExtra("userId", 0);

        //Replaced with lambdas, carry entry id
        buttonStart.setOnClickListener(v -> openEditScreen("start", -1, null));
        buttonGoal.setOnClickListener(v -> openEditScreen("goal", -1, null));
        buttonCurrent.setOnClickListener(v -> openEditScreen("current", -1, null));
        loadWeightHistory();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    private void loadWeightHistory() {
        entries = weightData.getUserWeights(userId);
        if (entries == null) {
            entries = new java.util.HashMap<>(); // 2. Prevent NullPointerException on first Add
        }
        refreshHistoryUI();
    }

    private List<Map.Entry<Long, WeightEntry>> sortEntries() {
        sortedEntries = new ArrayList<>(entries.entrySet());
        sortedEntries.sort((entry1, entry2) -> {
            String date1 = entry1.getValue().getDate();
            String date2 = entry2.getValue().getDate();
            int dateComparison;

            if (date1 == null && date2 == null) dateComparison = 0; //Some null dates were in testing, this handles them
            else if (date1 == null) return 1;  // Push null dates to the bottom
            else if (date2 == null) return -1;
            else dateComparison = date2.compareTo(date1);

            if (dateComparison == 0) {
                return Long.compare(entry2.getKey(), entry1.getKey());
            }
            return dateComparison;
        });
        return sortedEntries;
    }
    private void refreshHistoryUI() {
        weightContainer.removeAllViews(); // Clear old buttons

        if (entries == null || entries.isEmpty()) {
            buttonCurrent.setText("Click Here");
            return;
        }

        sortedEntries = sortEntries();
        populateWeight();
    }

    private void populateWeight(){
        for (Map.Entry<Long, WeightEntry> entry : sortedEntries) { // Add button per entry
            Button button = getButton(entry);
            weightContainer.addView(button);
        }
    }

    private void addWeightHistory(long id, WeightEntry enter) {
        entries.put(id, enter);
    }
    private void deleteWeightHistory(long id) {
        entries.remove(id);
    }

    @NonNull // will never be null
    private Button getButton(Map.Entry<Long, WeightEntry> entry) {
        Long entryId = entry.getKey();
        WeightEntry value = entry.getValue();

        Button button = new Button(this);
        String dateStr = (value.getDate() != null) ? value.getDate() : "No date"; // Handle null
        String placeText = value.getWeight() + " lbs, " + dateStr; // Format
        button.setText(placeText);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        button.setLayoutParams(params);

        button.setOnClickListener(v -> openEditScreen("edit", entryId, value.getDate()));
        return button;
    }

    @Override
    protected void onResume() { // Prevents old data displaying
        super.onResume();
        refreshWeightButtons();
    }

    private void refreshWeightButtons() { // Top 3
        String userIdStr = Long.toString(userId);

        String startWeight = weightData.GetUserStart(userIdStr);

        if (startWeight == null || "0".equals(startWeight)) {
            weightData.AddUserStart(userIdStr, "100");
            startWeight = "100";
        }

        buttonStart.setText(startWeight);

        String goalWeight = weightData.GetUserGoal(userIdStr);
        if (goalWeight == null || "0".equals(goalWeight)) {
            weightData.AddUserGoal(userIdStr, "100");
            goalWeight = "100";
        }
        buttonGoal.setText(goalWeight);

        String currentWeight = weightData.GetLatestWeight(userId);
        if (currentWeight == null)
            currentWeight = ("Click Here");
        buttonCurrent.setText(currentWeight);
    }

    private void openEditScreen(String activityType, long entryId, String entryDate) {
        Intent intent = new Intent(WeightView.this, EditDeleteWeight.class);
        intent.putExtra("userId", userId);
        intent.putExtra("activity", activityType);
        if (entryId != -1) {
            intent.putExtra("entryId", entryId);
        }
        if (entryDate != null) {
            intent.putExtra("entryDate", entryDate);
        }
        returnEditDeleteLauncher.launch(intent);
    }

}

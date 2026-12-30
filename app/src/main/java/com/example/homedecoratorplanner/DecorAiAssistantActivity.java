package com.example.homedecoratorplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DecorAiAssistantActivity extends AppCompatActivity {

    private Spinner spinnerRoomType, spinnerStyle;
    private EditText etBudget;
    private TextView tvAiOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_decor_ai);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        spinnerRoomType = findViewById(R.id.spinnerRoomType);
        spinnerStyle = findViewById(R.id.spinnerStyle);
        etBudget = findViewById(R.id.etBudget);
        tvAiOutput = findViewById(R.id.tvAiOutput);

        String[] rooms = {"Living Room", "Bedroom", "Kitchen", "Home Office", "Bathroom"};
        String[] styles = {"Contemporary", "Bohemian", "Scandinavian", "Industrial"};

        spinnerRoomType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, rooms));
        spinnerStyle.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, styles));

        findViewById(R.id.btnGenerateAi).setOnClickListener(v -> generateAiPlan());
    }

    private void generateAiPlan() {
        String room = spinnerRoomType.getSelectedItem().toString();
        String style = spinnerStyle.getSelectedItem().toString();
        String budgetStr = etBudget.getText().toString().trim();

        double budget = 1000.0;
        if (!budgetStr.isEmpty()) {
            try {
                budget = Double.parseDouble(budgetStr);
            } catch (NumberFormatException ignored) {}
        }

        DecorAiEngine.AiRecommendation rec = DecorAiEngine.generatePlan(room, style, budget);

        String output = "🤖 AI Decor Assistant Report\n"
                + "━━━━━━━━━━━━━━━━━━━━━━━━\n"
                + "🎯 Match Score: " + rec.matchScore + "%\n"
                + "✨ Concept: " + rec.styleName + "\n\n"
                + "🎨 Color Palette:\n" + rec.colorPalette + "\n\n"
                + "🪑 Recommended Pieces:\n" + rec.furnitureSuggestion + "\n\n"
                + "💰 Smart Budget Breakdown:\n" + rec.budgetAllocation + "\n\n"
                + "💡 AI Tip:\n" + rec.aiAdvice;

        tvAiOutput.setText(output);
        Toast.makeText(this, "AI Plan Generated!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, DecorListActivity.class);
        NotificationHelper.showNotification(this,
                "AI Decor Plan Ready 🤖",
                "Generated " + rec.styleName + " plan for your " + room + ".",
                intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

package com.example.homedecoratorplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.homeToolbar);
        setSupportActionBar(toolbar);

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // 1. SQLite Offline Storage Catalog
        findViewById(R.id.cardDecor).setOnClickListener(v -> openDecorList(null));
        findViewById(R.id.cardRooms).setOnClickListener(v -> openDecorList("Living Room"));
        findViewById(R.id.cardFavorites).setOnClickListener(v -> openDecorList("ALL"));

        // 2. Web Services & Postman Testing
        findViewById(R.id.cardWebServices).setOnClickListener(v ->
                startActivity(new Intent(this, WebServiceActivity.class)));

        // 3. Mini Web Browser (WebView)
        findViewById(R.id.cardMiniBrowser).setOnClickListener(v ->
                startActivity(new Intent(this, DecorWebActivity.class)));

        // 4. Map & Store Locator
        findViewById(R.id.cardStoreFinder).setOnClickListener(v ->
                startActivity(new Intent(this, StoreLocatorActivity.class)));

        // 5. In-App Instant Alerts & Notifications
        findViewById(R.id.cardNotifications).setOnClickListener(v -> {
            Intent intent = new Intent(this, DecorListActivity.class);
            NotificationHelper.showNotification(this,
                    "Instant Alert Broadcasting",
                    "Notification broadcast system test. Click to open catalog.",
                    intent);
            Toast.makeText(this, "Notification broadcast sent!", Toast.LENGTH_SHORT).show();
        });

        // 6. AI Decor Assistant
        findViewById(R.id.cardAiAssistant).setOnClickListener(v ->
                startActivity(new Intent(this, DecorAiAssistantActivity.class)));
    }

    private void openDecorList(String category) {
        Intent intent = new Intent(this, DecorListActivity.class);
        if (category != null) {
            intent.putExtra("CATEGORY", category);
        }
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_decor_catalog) {
            openDecorList(null);
            return true;
        } else if (id == R.id.action_ai) {
            startActivity(new Intent(this, DecorAiAssistantActivity.class));
            return true;
        } else if (id == R.id.action_web_service) {
            startActivity(new Intent(this, WebServiceActivity.class));
            return true;
        } else if (id == R.id.action_browser) {
            startActivity(new Intent(this, DecorWebActivity.class));
            return true;
        } else if (id == R.id.action_stores) {
            startActivity(new Intent(this, StoreLocatorActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

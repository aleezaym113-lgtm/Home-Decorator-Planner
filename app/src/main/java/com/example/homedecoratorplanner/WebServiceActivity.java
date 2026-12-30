package com.example.homedecoratorplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WebServiceActivity extends AppCompatActivity {

    private DecorAdapter adapter;
    private List<DecorItem> apiItems;
    private TextView tvStatus, tvPostmanInfo;
    private PreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_service);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefsManager = new PreferencesManager(this);
        tvStatus = findViewById(R.id.tvStatus);
        tvPostmanInfo = findViewById(R.id.tvPostmanInfo);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewApi);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        apiItems = new ArrayList<>();
        adapter = new DecorAdapter(apiItems, (item, pos) ->
                Toast.makeText(this, "API Item: " + item.getTitle(), Toast.LENGTH_SHORT).show(),
                (item, pos, v) -> {},
                (item, pos, v) -> {});
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnFetchApi).setOnClickListener(v -> fetchApiData());
        findViewById(R.id.btnTestPostman).setOnClickListener(v -> showPostmanCollection());
        findViewById(R.id.btnSyncCloud).setOnClickListener(v -> triggerCloudSync());

        fetchApiData();
    }

    private void fetchApiData() {
        tvStatus.setText("Connecting to REST API (https://jsonplaceholder.typicode.com)...");
        DecorApiClient.fetchOnlineInspiration(new DecorApiClient.ApiCallback<List<DecorItem>>() {
            @Override
            public void onSuccess(List<DecorItem> result) {
                runOnUiThread(() -> {
                    apiItems.clear();
                    apiItems.addAll(result);
                    adapter.notifyDataSetChanged();
                    tvStatus.setText("Fetched " + result.size() + " online trends via HTTP GET REST API.");
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> tvStatus.setText("Error: " + errorMessage));
            }
        });
    }

    private void triggerCloudSync() {
        if (apiItems.isEmpty()) {
            Toast.makeText(this, "No items to sync", Toast.LENGTH_SHORT).show();
            return;
        }
        DecorItem sample = apiItems.get(0);
        tvStatus.setText("Syncing item '" + sample.getTitle() + "' to cloud API...");
        DecorApiClient.syncDecorItemToCloud(sample, new DecorApiClient.ApiCallback<String>() {
            @Override
            public void onSuccess(String result) {
                runOnUiThread(() -> {
                    String timeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
                    prefsManager.setLastSyncTime(timeStr);
                    tvStatus.setText(result + " at " + timeStr);

                    Intent intent = new Intent(WebServiceActivity.this, DecorListActivity.class);
                    NotificationHelper.showNotification(WebServiceActivity.this,
                            "Cloud Sync Complete",
                            "Synced decor item '" + sample.getTitle() + "' to remote server.",
                            intent);
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> tvStatus.setText("Sync failed: " + errorMessage));
            }
        });
    }

    private void showPostmanCollection() {
        String json = DecorApiClient.getPostmanSampleCollectionJson();
        tvPostmanInfo.setText("Postman API Test Collection Payload:\n\n" + json);
        Toast.makeText(this, "Postman Collection JSON ready for API Testing", Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

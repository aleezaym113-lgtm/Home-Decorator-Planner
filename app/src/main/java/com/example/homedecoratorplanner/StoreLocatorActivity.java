package com.example.homedecoratorplanner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class StoreLocatorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_locator);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        findViewById(R.id.btnMap1).setOnClickListener(v -> openMapLocation("37.7749,-122.4194", "Urban Decor Studio San Francisco"));
        findViewById(R.id.btnMap2).setOnClickListener(v -> openMapLocation("40.7128,-74.0060", "Luxury Furniture Hub New York"));
        findViewById(R.id.btnMap3).setOnClickListener(v -> openMapLocation("34.0522,-118.2437", "Boho Interior Gallery Los Angeles"));

        findViewById(R.id.btnCallStore).setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:18005553326"));
            startActivity(callIntent);
        });

        findViewById(R.id.btnOpenMapsApp).setOnClickListener(v -> openMapSearch("home decor furniture store near me"));
    }

    private void openMapLocation(String latLng, String title) {
        Uri geoUri = Uri.parse("geo:" + latLng + "?q=" + Uri.encode(title));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent webMapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(title)));
            startActivity(webMapIntent);
        }
    }

    private void openMapSearch(String query) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        startActivity(mapIntent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

package com.example.homedecoratorplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DecorListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DecorAdapter adapter;
    private TextView tvEmptyState;
    private DatabaseHelper dbHelper;
    private List<DecorItem> masterItemList;
    private List<DecorItem> displayedItemList;
    private String currentCategoryFilter = "ALL";
    private boolean favoritesOnlyFilter = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_decor_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load data from SQLite database
        loadDataFromDatabase();

        registerForContextMenu(recyclerView);

        displayedItemList = new ArrayList<>(masterItemList);
        adapter = new DecorAdapter(displayedItemList,
                this::onItemClicked,
                (item, pos, v) -> {},
                this::showPopupMenu);

        recyclerView.setAdapter(adapter);
        updateEmptyState();

        findViewById(R.id.btnFilterAll).setOnClickListener(v -> applyCategoryFilter("ALL"));
        findViewById(R.id.btnFilterLiving).setOnClickListener(v -> applyCategoryFilter("Living Room"));
        findViewById(R.id.btnFilterBedroom).setOnClickListener(v -> applyCategoryFilter("Bedroom"));
        findViewById(R.id.btnFilterKitchen).setOnClickListener(v -> applyCategoryFilter("Kitchen"));
        findViewById(R.id.btnFilterFav).setOnClickListener(v -> {
            favoritesOnlyFilter = !favoritesOnlyFilter;
            applyFilters();
            Toast.makeText(this, favoritesOnlyFilter ? "Showing Favorites" : "Showing All Items", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.fabAdd).setOnClickListener(v -> showAddEditDialog(null));

        if (getIntent() != null && getIntent().hasExtra("CATEGORY")) {
            String cat = getIntent().getStringExtra("CATEGORY");
            if (cat != null && !cat.isEmpty()) {
                applyCategoryFilter(cat);
            }
        }
    }

    private void loadDataFromDatabase() {
        masterItemList = dbHelper.getAllDecorItems();
    }

    // -------------------------------------------------------------
    // 1. OPTIONS MENU IMPLEMENTATION
    // -------------------------------------------------------------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add) {
            showAddEditDialog(null);
            return true;
        } else if (id == R.id.action_sort_title) {
            Collections.sort(displayedItemList, (o1, o2) -> o1.getTitle().compareToIgnoreCase(o2.getTitle()));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Sorted by Name", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_price) {
            Collections.sort(displayedItemList, (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice()));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Sorted by Price", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_filter_all) {
            favoritesOnlyFilter = false;
            applyCategoryFilter("ALL");
            return true;
        } else if (id == R.id.action_filter_fav) {
            favoritesOnlyFilter = true;
            applyFilters();
            Toast.makeText(this, "Filter: Favorites Only", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_refresh) {
            loadDataFromDatabase();
            applyFilters();
            Toast.makeText(this, "Refreshed from local SQLite database", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // -------------------------------------------------------------
    // 2. CONTEXT MENU IMPLEMENTATION
    // -------------------------------------------------------------
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        int pos = adapter.getSelectedPosition();
        DecorItem item = adapter.getItem(pos);
        if (item != null) {
            menu.setHeaderTitle(item.getTitle());
            getMenuInflater().inflate(R.menu.context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int pos = adapter.getSelectedPosition();
        DecorItem decorItem = adapter.getItem(pos);
        if (decorItem == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.context_view) {
            showItemDetailsDialog(decorItem);
            return true;
        } else if (itemId == R.id.context_edit) {
            showAddEditDialog(decorItem);
            return true;
        } else if (itemId == R.id.context_toggle_fav) {
            decorItem.setFavorite(!decorItem.isFavorite());
            dbHelper.updateDecorItem(decorItem);
            adapter.notifyItemChanged(pos);
            Toast.makeText(this, decorItem.isFavorite() ? "Added to Favorites ❤️" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.context_delete) {
            deleteItem(decorItem);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // -------------------------------------------------------------
    // 3. POPUP MENU IMPLEMENTATION
    // -------------------------------------------------------------
    private void showPopupMenu(DecorItem decorItem, int position, View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.popup_share) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Decor Plan: " + decorItem.getTitle());
                shareIntent.putExtra(Intent.EXTRA_TEXT, String.format(Locale.US,
                        "Check out this decor item for %s: %s ($%.2f)\n%s",
                        decorItem.getCategory(), decorItem.getTitle(), decorItem.getPrice(), decorItem.getDescription()));
                startActivity(Intent.createChooser(shareIntent, "Share Decor Item"));
                return true;
            } else if (itemId == R.id.popup_duplicate) {
                DecorItem copy = new DecorItem(0, decorItem.getTitle() + " (Copy)",
                        decorItem.getCategory(), decorItem.getPrice(), decorItem.getDescription(), decorItem.isFavorite());
                dbHelper.insertDecorItem(copy);
                loadDataFromDatabase();
                applyFilters();
                Toast.makeText(this, "Duplicated: " + copy.getTitle(), Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.popup_category) {
                showQuickTagDialog(decorItem);
                return true;
            } else if (itemId == R.id.popup_delete) {
                deleteItem(decorItem);
                return true;
            }
            return false;
        });

        popup.show();
    }

    private void onItemClicked(DecorItem item, int position) {
        showItemDetailsDialog(item);
    }

    private void showItemDetailsDialog(DecorItem item) {
        new AlertDialog.Builder(this)
                .setTitle(item.getTitle())
                .setMessage(String.format(Locale.US,
                        "Category: %s\nPrice: $%.2f\nFavorite: %s\n\nNotes:\n%s",
                        item.getCategory(), item.getPrice(),
                        item.isFavorite() ? "Yes ❤️" : "No",
                        item.getDescription()))
                .setPositiveButton("OK", null)
                .setNeutralButton("Edit", (dialog, which) -> showAddEditDialog(item))
                .show();
    }

    private void showAddEditDialog(DecorItem existingItem) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_decor, null);
        builder.setView(view);

        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        EditText etTitle = view.findViewById(R.id.etItemTitle);
        EditText etCategory = view.findViewById(R.id.etItemCategory);
        EditText etPrice = view.findViewById(R.id.etItemPrice);
        EditText etDesc = view.findViewById(R.id.etItemDescription);
        CheckBox cbFav = view.findViewById(R.id.cbIsFavorite);

        if (existingItem != null) {
            tvDialogTitle.setText("Edit Decor Item");
            etTitle.setText(existingItem.getTitle());
            etCategory.setText(existingItem.getCategory());
            etPrice.setText(String.valueOf(existingItem.getPrice()));
            etDesc.setText(existingItem.getDescription());
            cbFav.setChecked(existingItem.isFavorite());
        } else {
            tvDialogTitle.setText("Add New Decor Item");
        }

        builder.setPositiveButton(existingItem != null ? "Update" : "Add", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            boolean isFav = cbFav.isChecked();

            if (title.isEmpty()) {
                Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (category.isEmpty()) category = "General";
            double price = 0.0;
            if (!priceStr.isEmpty()) {
                try {
                    price = Double.parseDouble(priceStr);
                } catch (NumberFormatException ignored) {}
            }

            if (existingItem != null) {
                existingItem.setTitle(title);
                existingItem.setCategory(category);
                existingItem.setPrice(price);
                existingItem.setDescription(desc);
                existingItem.setFavorite(isFav);
                dbHelper.updateDecorItem(existingItem);
                Toast.makeText(this, "Item updated in SQLite DB!", Toast.LENGTH_SHORT).show();
            } else {
                DecorItem newItem = new DecorItem(0, title, category, price, desc, isFav);
                dbHelper.insertDecorItem(newItem);
                Toast.makeText(this, "Item saved to SQLite DB!", Toast.LENGTH_SHORT).show();

                // Send Device Notification Area Broadcast
                NotificationHelper.showNotification(this,
                        "New Decor Plan Added",
                        "Saved '" + title + "' to your local database.",
                        new Intent(this, DecorListActivity.class));
            }
            loadDataFromDatabase();
            applyFilters();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showQuickTagDialog(DecorItem item) {
        String[] categories = {"Living Room", "Bedroom", "Kitchen", "Outdoor", "Office", "Bathroom"};
        new AlertDialog.Builder(this)
                .setTitle("Change Category for " + item.getTitle())
                .setItems(categories, (dialog, which) -> {
                    item.setCategory(categories[which]);
                    dbHelper.updateDecorItem(item);
                    applyFilters();
                    Toast.makeText(this, "Category updated to " + categories[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(DecorItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + item.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteDecorItem(item.getId());
                    loadDataFromDatabase();
                    applyFilters();
                    Toast.makeText(this, "Item deleted from SQLite DB", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyCategoryFilter(String category) {
        this.currentCategoryFilter = category;
        applyFilters();
    }

    private void applyFilters() {
        displayedItemList.clear();
        for (DecorItem item : masterItemList) {
            boolean matchesCategory = currentCategoryFilter.equalsIgnoreCase("ALL") ||
                    item.getCategory().equalsIgnoreCase(currentCategoryFilter);
            boolean matchesFav = !favoritesOnlyFilter || item.isFavorite();

            if (matchesCategory && matchesFav) {
                displayedItemList.add(item);
            }
        }
        adapter.updateList(displayedItemList);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (displayedItemList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}

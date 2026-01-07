package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import com.developerths.calculator.adapters.VaultAdapter;
import com.developerths.calculator.models.VaultItem;
import com.developerths.calculator.utils.VaultDatabase;
import android.util.Log;

public class MainActivity extends AppCompatActivity implements VaultAdapter.OnVaultItemClickListener {

    private static final String TAG = "harshit";
    private MaterialToolbar toolbar;
    private MaterialCardView cardAppLock, cardExplore;
    private RecyclerView rvVaultItems;
    private FloatingActionButton fabAdd;
    private ImageView ivSort, ivFilter;
    private VaultAdapter adapter;
    private List<VaultItem> vaultItems;
    private SharedPreferences themePrefs;
    private VaultDatabase vaultDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "MainActivity: onCreate");
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vaultDb = new VaultDatabase(this);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        loadVaultItems();
    }

    private void applyTheme() {
        String currentTheme = themePrefs.getString("selected_theme", "Red");

        switch (currentTheme) {
            case "Blue":
                setTheme(R.style.AppTheme_Blue);
                break;
            case "Dark":
                setTheme(R.style.AppTheme_Dark);
                break;
            case "Purple":
                setTheme(R.style.AppTheme_Purple);
                break;
            case "Green":
                setTheme(R.style.AppTheme_Green);
                break;
            case "Orange":
                setTheme(R.style.AppTheme_Orange);
                break;
            case "Red":
                setTheme(R.style.AppTheme_Red);
                break;
            case "Pink":
                setTheme(R.style.AppTheme_Pink);
                break;
            case "Teal":
                setTheme(R.style.AppTheme_Teal);
                break;
            case "Gold":
                setTheme(R.style.AppTheme_Gold);
                break;
            case "Ocean":
                setTheme(R.style.AppTheme_Ocean);
                break;
            default:
                setTheme(R.style.AppTheme_Blue);
                break;
        }
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        cardAppLock = findViewById(R.id.cardAppLock);
        cardExplore = findViewById(R.id.cardExplore);
        rvVaultItems = findViewById(R.id.rvVaultItems);
        fabAdd = findViewById(R.id.fabAdd);
        ivSort = findViewById(R.id.ivSort);
        ivFilter = findViewById(R.id.ivFilter);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        vaultItems = new ArrayList<>();
        adapter = new VaultAdapter(this, vaultItems, this);
        rvVaultItems.setLayoutManager(new LinearLayoutManager(this));
        rvVaultItems.setAdapter(adapter);
    }

    private void setupClickListeners() {
        cardAppLock.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AppLockActivity.class));
        });

        cardExplore.setOnClickListener(v -> {
            // Navigate to Explore screen
        });

        fabAdd.setOnClickListener(v -> {
        });

        ivSort.setOnClickListener(v -> {
            showSortOptions();
        });

        ivFilter.setOnClickListener(v -> {
            showFilterOptions();
        });
    }

    private void loadVaultItems() {
        vaultItems.clear();

        int photoCount = vaultDb.getMediaCountByType("image");
        int videoCount = vaultDb.getMediaCountByType("video");
        int audioCount = vaultDb.getMediaCountByType("audio");
        int documentCount = vaultDb.getMediaCountByType("document");
        int recycleCount = vaultDb.getRecycleBinCount();

        vaultItems.add(new VaultItem("Photos", photoCount, R.drawable.ic_photo, "image"));
        vaultItems.add(new VaultItem("Videos", videoCount, R.drawable.ic_video, "video"));
        vaultItems.add(new VaultItem("Audio", audioCount, R.drawable.ic_audio, "audio"));
        vaultItems.add(new VaultItem("Documents", documentCount, R.drawable.ic_document, "document"));
        vaultItems.add(new VaultItem("Recycle Bin", recycleCount, R.drawable.ic_delete, "recycle"));

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onVaultItemClick(VaultItem item) {
//        Intent intent = new Intent(this, VaultMediaViewActivity.class);
//        intent.putExtra("category", item.getCategory());
//        intent.putExtra("title", item.getTitle());
//        startActivity(intent);
    }

    private void showSortOptions() {
        // Implement sort options dialog
    }

    private void showFilterOptions() {
        // Implement filter options dialog
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vault, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVaultItems();
    }
}
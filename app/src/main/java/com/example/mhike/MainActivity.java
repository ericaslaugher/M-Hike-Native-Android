package com.example.mhike;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView hikeRecyclerView;
    private FloatingActionButton fabAddHike;
    private DatabaseHelper dbHelper;
    private List<Hike> hikeList;
    private HikeAdapter hikeAdapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý Chuyến đi");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        dbHelper = new DatabaseHelper(this);

        hikeRecyclerView = findViewById(R.id.hikeRecyclerView);
        fabAddHike = findViewById(R.id.fab_add_hike);
        emptyView = findViewById(R.id.emptyView);

        hikeRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        hikeList = new ArrayList<>();
        hikeAdapter = new HikeAdapter(this, hikeList);
        hikeRecyclerView.setAdapter(hikeAdapter);

        loadHikesFromDatabase();

        fabAddHike.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(intent);
        });
    }

    public void loadHikesFromDatabase() {
        hikeList = dbHelper.getAllHikes();
        hikeAdapter.setHikes(hikeList);
        checkEmptyList();
    }

    private void checkEmptyList() {
        if (hikeList.isEmpty()) {
            hikeRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Không có chuyến đi nào. \nNhấn (+) để thêm.");
        } else {
            hikeRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikesFromDatabase();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Tìm theo tên chuyến đi...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterHikes(newText);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.action_delete_all) {
            showDeleteAllConfirmationDialog();
            return true;
        }


        return super.onOptionsItemSelected(item);
    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }


    private void filterHikes(String query) {
        List<Hike> filteredList = dbHelper.searchHikes(query);
        hikeAdapter.setHikes(filteredList);

        if (filteredList.isEmpty()) {
            hikeRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyView.setText("Không tìm thấy kết quả nào");
        } else {
            hikeRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    private void showDeleteAllConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa tất cả chuyến đi?")
                .setMessage("Bạn có chắc chắn muốn xóa toàn bộ dữ liệu?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.deleteAllHikes();
                    Toast.makeText(MainActivity.this, "Đã xóa tất cả", Toast.LENGTH_SHORT).show();
                    loadHikesFromDatabase();
                })
                .setNegativeButton("Hủy", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}
package com.example.mhike;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private Context context;
    private List<Hike> hikeList;
    private DatabaseHelper dbHelper;

    public HikeAdapter(Context context, List<Hike> hikeList) {
        this.context = context;
        this.hikeList = hikeList;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikeList.get(position);
        holder.hikeName.setText(hike.getName());
        holder.hikeLocation.setText(hike.getLocation());
        holder.hikeDate.setText(hike.getHikeDate());
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewHikeActivity.class);
            intent.putExtra(ViewHikeActivity.EXTRA_HIKE_ID, hike.getId());
            context.startActivity(intent);
        });

        holder.itemMenuButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.itemMenuButton);
            popup.getMenuInflater().inflate(R.menu.hike_item_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.menu_edit_hike) {
                    Intent intent = new Intent(context, AddHikeActivity.class);
                    intent.putExtra("HIKE_ID_TO_EDIT", hike.getId());
                    context.startActivity(intent);
                    return true;
                } else if (item.getItemId() == R.id.menu_delete_hike) {
                    showDeleteConfirmationDialog(hike);
                    return true;
                }
                return false;
            });
            popup.show();
        });

    }


    private void showDeleteConfirmationDialog(Hike hikeToDelete) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete? '" + hikeToDelete.getName() + "'? This action cannot be undone..")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteHike(hikeToDelete.getId());
                    if (context instanceof MainActivity) {
                        ((MainActivity) context).loadHikesFromDatabase();
                    }

                    Toast.makeText(context, "Deleted: " + hikeToDelete.getName(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }


    @Override
    public int getItemCount() {
        return hikeList.size();
    }

    public void setHikes(List<Hike> hikes) {
        this.hikeList.clear();
        this.hikeList.addAll(hikes);
        notifyDataSetChanged();
    }

    public static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView hikeName, hikeLocation, hikeDate;
        ImageButton itemMenuButton;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            hikeName = itemView.findViewById(R.id.item_hike_name);
            hikeLocation = itemView.findViewById(R.id.item_hike_location);
            hikeDate = itemView.findViewById(R.id.item_hike_date);
            itemMenuButton = itemView.findViewById(R.id.item_menu_button);
        }
    }
}
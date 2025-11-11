package com.example.mhike; // (Đảm bảo package name này khớp)

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    private Context context;
    private ArrayList<Observation> observationList;


    public ObservationAdapter(Context context, ArrayList<Observation> observationList) {
        this.context = context;
        this.observationList = observationList;
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_observation, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation obs = observationList.get(position);
        holder.txtObsName.setText(obs.getObservation());
        holder.txtObsTime.setText(obs.getTime_of_observation());
        if (obs.getComments() != null && !obs.getComments().isEmpty()) {
            holder.txtObsComment.setText(obs.getComments());
            holder.txtObsComment.setVisibility(View.VISIBLE);
        } else {
            holder.txtObsComment.setVisibility(View.GONE);
        }

        String imagePath = obs.getImagePath();


        if (imagePath != null && !imagePath.isEmpty()) {
            holder.obsImage.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(Uri.parse(imagePath))
                    .into(holder.obsImage);
        } else {
            holder.obsImage.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return observationList.size();
    }
    public static class ObservationViewHolder extends RecyclerView.ViewHolder {

        TextView txtObsName, txtObsTime, txtObsComment;
        ImageView obsImage;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            txtObsName = itemView.findViewById(R.id.item_obs_name);
            txtObsTime = itemView.findViewById(R.id.item_obs_time);
            txtObsComment = itemView.findViewById(R.id.item_obs_comment);
            obsImage = itemView.findViewById(R.id.item_obs_image);
        }
    }
}
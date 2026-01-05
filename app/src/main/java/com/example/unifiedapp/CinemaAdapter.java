package com.example.unifiedapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CinemaAdapter extends RecyclerView.Adapter<CinemaAdapter.CinemaViewHolder> {

    private final Activity activity;
    private List<Cinema> cinemaList;

    private static final String PREFS_NAME = "CinemaPrefs";
    private static final String KEY_SELECTED_CINEMA_ID = "selected_cinema_id";

    public CinemaAdapter(Activity activity, List<Cinema> cinemaList) {
        this.activity = activity;
        this.cinemaList = cinemaList;
    }

    public void updateList(List<Cinema> newList) {
        this.cinemaList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CinemaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity)
                .inflate(R.layout.item_location_card, parent, false);
        return new CinemaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CinemaViewHolder holder, int position) {
        Cinema cinema = cinemaList.get(position);

        holder.tvLocationTitle.setText(
                cinema.getName() != null ? cinema.getName() : "Unknown Cinema"
        );

        holder.tvChainName.setText(
                cinema.getChainName() != null ? cinema.getChainName() : "-"
        );

        holder.tvAddress.setText(
                cinema.getAddress() != null ? cinema.getAddress() : "-"
        );

        if (cinema.getDistance() > 0) {
            holder.tvDistance.setText(String.format("%.1f km away", cinema.getDistance()));
        } else {
            holder.tvDistance.setText("Distance unknown");
        }

        holder.btnSelect.setOnClickListener(v -> selectCinema(cinema));
        holder.cardView.setOnClickListener(v -> holder.btnSelect.performClick());
    }

    private void selectCinema(Cinema cinema) {
        if (cinema == null) return;

        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_SELECTED_CINEMA_ID, cinema.getCinemaId())
                .apply();

        Intent resultIntent = new Intent();
        resultIntent.putExtra("selectedCinema", cinema.getName());

        activity.setResult(Activity.RESULT_OK, resultIntent);
        activity.finish();

        Toast.makeText(activity, "Selected: " + cinema.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public int getItemCount() {
        return cinemaList != null ? cinemaList.size() : 0;
    }

    static class CinemaViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvLocationTitle, tvChainName, tvAddress, tvDistance;
        Button btnSelect;

        public CinemaViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvLocationTitle = itemView.findViewById(R.id.tvLocationTitle);
            tvChainName = itemView.findViewById(R.id.tvChainName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            btnSelect = itemView.findViewById(R.id.btnSelect);
        }
    }
}

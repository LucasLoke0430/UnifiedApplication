package com.example.unifiedapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.function.Consumer;

public class ShowtimeAdapter extends RecyclerView.Adapter<ShowtimeAdapter.ShowtimeViewHolder> {

    private final Context context;
    private final List<BookingActivity.Showtime> showtimes;
    private final Consumer<BookingActivity.Showtime> onShowtimeClick;
    private BookingActivity.Showtime selectedShowtime;

    // Colors
    private static final int COLOR_RED_PRIMARY = Color.parseColor("#E50914");
    private static final int COLOR_WHITE = Color.WHITE;
    private static final int COLOR_GRAY_BORDER = Color.parseColor("#CCCCCC");

    private final int STROKE_WIDTH_PX;


    public ShowtimeAdapter(Context context, List<BookingActivity.Showtime> showtimes, Consumer<BookingActivity.Showtime> onShowtimeClick) {
        this.context = context;
        this.showtimes = showtimes;
        this.onShowtimeClick = onShowtimeClick;
        // Calculate a rough pixel value for 1dp stroke width
        STROKE_WIDTH_PX = (int) (1 * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public void setSelectedShowtime(BookingActivity.Showtime selectedShowtime) {
        this.selectedShowtime = selectedShowtime;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShowtimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.showtime_item, parent, false);
        return new ShowtimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShowtimeViewHolder holder, int position) {
        BookingActivity.Showtime showtime = showtimes.get(position);

        // Set time and the new screen type
        holder.tvShowtimeTime.setText(showtime.getTimeString());
        holder.tvScreenType.setText(showtime.getScreenType()); // Display the screen type

        boolean isSelected = selectedShowtime != null && selectedShowtime.getDocId().equals(showtime.getDocId());

        // Update styling based on selection
        if (isSelected) {
            holder.cardShowtime.setCardBackgroundColor(COLOR_RED_PRIMARY);
            holder.tvShowtimeTime.setTextColor(COLOR_WHITE);
            holder.tvScreenType.setTextColor(COLOR_WHITE);
            // Hide stroke when selected
            holder.cardShowtime.setStrokeWidth(0);
        } else {
            holder.cardShowtime.setCardBackgroundColor(COLOR_WHITE);
            holder.tvShowtimeTime.setTextColor(Color.BLACK);
            holder.tvScreenType.setTextColor(Color.BLACK);
            holder.cardShowtime.setCardElevation(1f);
            // Re-apply stroke color and width using MaterialCardView methods
            holder.cardShowtime.setStrokeColor(COLOR_GRAY_BORDER);
            holder.cardShowtime.setStrokeWidth(STROKE_WIDTH_PX);
        }

        // Set click listener directly on the MaterialCardView (Fix for selection issue)
        holder.cardShowtime.setOnClickListener(v -> {
            if (isSelected) {
                // If already selected, unselect it (pass null to callback)
                onShowtimeClick.accept(null);
            } else {
                // Select the current showtime
                onShowtimeClick.accept(showtime);
            }
        });
    }

    @Override
    public int getItemCount() {
        return showtimes.size();
    }

    public static class ShowtimeViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardShowtime;
        final TextView tvShowtimeTime;
        final TextView tvScreenType;

        public ShowtimeViewHolder(@NonNull View itemView) {
            super(itemView);
            // Assign to MaterialCardView
            cardShowtime = itemView.findViewById(R.id.cardShowtime);
            tvShowtimeTime = itemView.findViewById(R.id.tvShowtimeTime);
            tvScreenType = itemView.findViewById(R.id.tvScreenType);
        }
    }
}
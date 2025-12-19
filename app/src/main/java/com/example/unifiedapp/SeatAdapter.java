package com.example.unifiedapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter for the RecyclerView displaying the cinema seat map.
 * Manages the visual state (available, selected, reserved) of each seat using an ImageView.
 */
public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private List<BookingActivity.Seat> seatList;
    private final SeatClickListener clickListener;

    // Interface for handling seat clicks in the BookingActivity
    public interface SeatClickListener {
        void onSeatClicked(BookingActivity.Seat seat);
    }

    public SeatAdapter(List<BookingActivity.Seat> seatList, SeatClickListener clickListener) {
        this.seatList = seatList;
        this.clickListener = clickListener;
    }

    /**
     * ESSENTIAL: Updates the data source and notifies the adapter of changes.
     */
    public void updateSeats(List<BookingActivity.Seat> newSeats) {
        this.seatList = newSeats;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.seat_item, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        BookingActivity.Seat seat = seatList.get(position);

        // 1. Set Seat Name
        holder.tvSeatName.setText(seat.getName());


        int color;
        int textColor;

        switch (seat.getStatus()) {
            case AVAILABLE:
                color = 0xFFFFFF; // white
                textColor = Color.WHITE;
                break;
            case SELECTED:
                color = 0xFF4CAF50; // green
                textColor = Color.WHITE;
                break;
            case RESERVED:
                color = 0xFFF44336; // Red
                textColor = Color.DKGRAY;
                break;
            default:
                color = 0xFFCCCCCC; // Grey
                textColor = Color.BLACK;
                break;
        }

        // 2. Apply color filter to the ImageView and update TextView color
        holder.imgSeatIcon.setColorFilter(color);
        holder.tvSeatName.setTextColor(textColor);

        // Ensure reserved seats don't respond to clicks
        holder.itemView.setClickable(seat.getStatus() != BookingActivity.Seat.Status.RESERVED);


        // 3. Set Click Listener
        holder.itemView.setOnClickListener(v -> {
            // Only allow interaction if the seat is not reserved
            if (seat.getStatus() != BookingActivity.Seat.Status.RESERVED) {
                clickListener.onSeatClicked(seat);
            }
        });
    }

    @Override
    public int getItemCount() {
        return seatList.size();
    }

    public static class SeatViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgSeatIcon;
        final TextView tvSeatName;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSeatIcon = itemView.findViewById(R.id.imgSeatIcon);
            tvSeatName = itemView.findViewById(R.id.tvSeatName);
        }
    }
}
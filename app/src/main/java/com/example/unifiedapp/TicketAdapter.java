package com.example.unifiedapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private List<Order> orderList;

    public TicketAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket_card, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvMovieTitle.setText(order.getMovie());
        holder.tvCinema.setText(order.getCinemaLocation());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "RM %.2f", order.getTotal()));
        holder.tvOrderId.setText("ID: " + order.getOrderId());

        if (order.getSeats() != null && !order.getSeats().isEmpty()) {
            holder.tvSeats.setText(String.join(", ", order.getSeats()));
        } else {
            holder.tvSeats.setText("No Seats");
        }

        if (order.getTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM • HH:mm", Locale.getDefault());
            holder.tvDate.setText(sdf.format(order.getTimestamp().toDate()));
        } else {
            holder.tvDate.setText("N/A");
        }

        // Make Card Clickable
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), TicketDetailsActivity.class);

            // Pass all required data
            intent.putExtra(TicketDetailsActivity.EXTRA_MOVIE_TITLE, order.getMovie());
            intent.putExtra(TicketDetailsActivity.EXTRA_CINEMA_NAME, order.getCinemaLocation());
            intent.putExtra(TicketDetailsActivity.EXTRA_TOTAL_PRICE, order.getTotal());
            intent.putExtra(TicketDetailsActivity.EXTRA_ORDER_ID, order.getOrderId());
            intent.putExtra(TicketDetailsActivity.EXTRA_HALL_NAME, order.getHallName());

            if (order.getTimestamp() != null)
                intent.putExtra(TicketDetailsActivity.EXTRA_SHOWTIME_MILLIS,
                        order.getTimestamp().toDate().getTime());

            // Convert List<String> → ArrayList<String>
            intent.putStringArrayListExtra(
                    TicketDetailsActivity.EXTRA_SEATS,
                    new ArrayList<>(order.getSeats() != null ? order.getSeats() : new ArrayList<>())
            );

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovieTitle, tvCinema, tvPrice, tvDate, tvSeats, tvOrderId;

        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMovieTitle = itemView.findViewById(R.id.tvMovieTitle);
            tvCinema = itemView.findViewById(R.id.tvCinema);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvSeats = itemView.findViewById(R.id.tvSeats);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
        }
    }
}

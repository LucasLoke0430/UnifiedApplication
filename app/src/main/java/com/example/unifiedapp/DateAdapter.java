package com.example.unifiedapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying a horizontal list of available dates.
 * Supports selecting and unselecting a date.
 */
public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateViewHolder> {

    private List<Date> dateList;
    private Date selectedDate;
    private final DateClickListener clickListener;
    private final SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());

    public interface DateClickListener {
        void onDateSelected(Date date);
    }

    public DateAdapter(List<Date> dateList, DateClickListener clickListener) {
        this.dateList = dateList;
        this.clickListener = clickListener;
    }

    public void updateDates(List<Date> newDates) {
        this.dateList = newDates;
        this.selectedDate = null; // Reset selection when dates are updated
        notifyDataSetChanged();
    }

    public void setSelectedDate(Date date) {
        this.selectedDate = date;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.date_item, parent, false);
        return new DateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DateViewHolder holder, int position) {
        Date date = dateList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvDay.setText(dayFormat.format(date));
        holder.tvDate.setText(dateFormat.format(date));

        // Check if this date is the selected date (compare by date string for simplicity)
        boolean isSelected;
        if (selectedDate != null) {
            String selectedDateStr = dateFormat.format(selectedDate);
            String currentDateStr = dateFormat.format(date);
            isSelected = selectedDateStr.equals(currentDateStr);
        } else {
            isSelected = false;
        }

        // Use colors for background and text
        int primaryRed = Color.parseColor("#E50914"); // Netflix Red
        int white = Color.WHITE;
        int gray = Color.GRAY;

        if (isSelected) {
            holder.cardView.setCardBackgroundColor(primaryRed);
            holder.tvDay.setTextColor(white);
            holder.tvDate.setTextColor(white);
        } else {
            holder.cardView.setCardBackgroundColor(white);
            holder.tvDay.setTextColor(primaryRed);
            holder.tvDate.setTextColor(gray);
        }

        holder.itemView.setOnClickListener(v -> {
            // If the selected date is clicked again, unselect it (pass null).
            if (isSelected) {
                clickListener.onDateSelected(null);
            } else {
                clickListener.onDateSelected(date);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dateList.size();
    }

    public static class DateViewHolder extends RecyclerView.ViewHolder {
        final CardView cardView;
        final TextView tvDay;
        final TextView tvDate;

        public DateViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewDate);
            tvDay = itemView.findViewById(R.id.tvDay);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
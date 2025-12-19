package com.example.unifiedapp;

import android.content.Context;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OnboardingPosterAdapter extends RecyclerView.Adapter<OnboardingPosterAdapter.PosterViewHolder> {

    private final List<Integer> posterResourceIds;

    public OnboardingPosterAdapter(List<Integer> posterResourceIds) {
        this.posterResourceIds = posterResourceIds;
    }

    @NonNull
    @Override
    public PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();

        // Define standard size and margin for consistency with PosterAdapter
        int size = (int) (context.getResources().getDisplayMetrics().density * 120); // 120dp wide
        int margin = (int) (context.getResources().getDisplayMetrics().density * 8); // 8dp margin

        ImageView imageView = new ImageView(context);
        RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(size, ViewGroup.LayoutParams.MATCH_PARENT);
        layoutParams.setMargins(0, 0, margin, 0);
        imageView.setLayoutParams(layoutParams);

        // ensures poster fills the bounds and corners are clipped
        imageView.setAdjustViewBounds(true);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setClipToOutline(true);

        // Try to apply a dark rounded background for visual consistency
        try {
            imageView.setBackgroundResource(R.drawable.cr16b1e1e1e);
        } catch (Exception e) {
            Log.w("OnboardingAdapter", "Could not set background drawable cr16b1e1e.");
        }

        return new PosterViewHolder(imageView);
    }

    @Override
    public void onBindViewHolder(@NonNull PosterViewHolder holder, int position) {
        // Load the drawable resource ID into the ImageView
        holder.poster.setImageResource(posterResourceIds.get(position));
        holder.poster.setContentDescription("Onboarding Poster " + (position + 1));

        // Onboarding posters generally aren't clickable, but a no-op listener is fine
        holder.poster.setOnClickListener(v -> {});
    }

    @Override
    public int getItemCount() {
        return posterResourceIds.size();
    }

    public static class PosterViewHolder extends RecyclerView.ViewHolder {
        ImageView poster;

        public PosterViewHolder(@NonNull ImageView itemView) {
            super(itemView);
            poster = itemView;
        }
    }
}
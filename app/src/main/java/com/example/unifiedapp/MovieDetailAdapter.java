package com.example.unifiedapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter specifically for displaying a horizontal list of CastMember objects
 * on the Movie Detail screen.
 */
public class MovieDetailAdapter extends RecyclerView.Adapter<MovieDetailAdapter.CastViewHolder> {

    private static final String TAG = "MovieDetailAdapter";
    // Data list now holds CastMember objects
    private List<CastMember> castList;
    private final Context context;

    public MovieDetailAdapter(Context context, List<CastMember> initialCastList) {
        this.context = context;
        this.castList = initialCastList != null ? initialCastList : new ArrayList<>();
    }

    // Method to update the data if needed (useful if cast loads separately)
    public void updateData(List<CastMember> newCast) {
        this.castList.clear();
        this.castList.addAll(newCast);
        notifyDataSetChanged();
        Log.d(TAG, "Cast Adapter updated with " + newCast.size() + " cast members.");
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout designed for a single cast member item
        View view = LayoutInflater.from(context).inflate(R.layout.item_cast_member, parent, false);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        CastMember member = castList.get(position);

        if (member == null) {
            Log.e(TAG, "CastMember object is null at position " + position);
            return;
        }

        // 1. Set Actor Name and Character Name
        holder.txtCastName.setText(member.getName());

        // 2. Load the image into the circular avatar using Glide
        if (member.getImageUrl() != null && !member.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(member.getImageUrl())
                    .placeholder(R.drawable.g) // Use a placeholder/default icon
                    .into(holder.imgCastAvatar);
        } else {
            // Set a default image if URL is missing
            holder.imgCastAvatar.setImageResource(R.drawable.g);
        }

        // Add click listener to view cast profile if implemented
        holder.itemView.setOnClickListener(v -> {
            Log.d(TAG, "Cast member clicked: " + member.getName());
            // Implementation for opening cast member profile goes here
        });
    }

    @Override
    public int getItemCount() {
        return castList.size();
    }

    /**
     * ViewHolder for holding the views of a single cast member item.
     */
    static class CastViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgCastAvatar;
        final TextView txtCastName;

        CastViewHolder(@NonNull View itemView) {
            super(itemView);
            // These IDs must match the views in R.layout.item_cast_member.xml
            imgCastAvatar = itemView.findViewById(R.id.posterCast);
            txtCastName = itemView.findViewById(R.id.chaname);
        }
    }
}
package com.example.unifiedapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class MyTicketsActivity extends AppCompatActivity {

    private RecyclerView rvTickets;
    private TicketAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private TextView tvNoTickets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.myticketactivity); // You need to create this layout

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        rvTickets = findViewById(R.id.rvTickets);
        tvNoTickets = findViewById(R.id.tvNoTickets);
        ImageView btnBack = findViewById(R.id.btnBack);

        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TicketAdapter(orderList);
        rvTickets.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        fetchTickets();
    }

    private void fetchTickets() {
        if (auth.getCurrentUser() == null) return;

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("orders")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    orderList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Order order = doc.toObject(Order.class);
                        orderList.add(order);
                    }

                    tvNoTickets.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("MyTickets", "Error fetching tickets", e);
                    Toast.makeText(this, "Failed to load tickets", Toast.LENGTH_SHORT).show();
                });
    }
}
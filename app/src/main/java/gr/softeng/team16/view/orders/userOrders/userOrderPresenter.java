package gr.softeng.team16.view.orders.userOrders;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import gr.softeng.team16.domain.Order;

public class userOrderPresenter {
    private userOrderView view;

    public userOrderPresenter(userOrderView view) {
        this.view = view;
    }

    public void loadOrders() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) {
            view.showNoOrders();
            return;
        }

        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("orders");

        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Order> orders = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Order order = ds.getValue(Order.class);
                    if (order != null) {
                        order.setFirebaseKey(ds.getKey()); // Store key for deletion
                        orders.add(order);
                    }
                }
                
                if (orders.isEmpty()) {
                    view.showNoOrders();
                } else {
                    view.showOrders(orders);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("userOrderPresenter", "Error: " + error.getMessage());
            }
        });
    }

    public void removeOrder(Order order) {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null || order.getFirebaseKey() == null) {
            view.showError("Could not remove order.");
            return;
        }

        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("users")
                .child(userId)
                .child("orders")
                .child(order.getFirebaseKey());

        orderRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                view.showSuccess("Order removed.");
            } else {
                view.showError("Failed to remove order.");
            }
        });
    }

    public void onBackClick() {
        view.navigateBack();
    }
}

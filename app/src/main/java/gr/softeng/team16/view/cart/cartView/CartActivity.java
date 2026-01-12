package gr.softeng.team16.view.cart.cartView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import gr.softeng.team16.R;
import gr.softeng.team16.domain.Cart;
import gr.softeng.team16.view.build.BuildPresenter;
import gr.softeng.team16.view.cart.personalDetails.fillPersonalDetailsActivity;
import gr.softeng.team16.view.home.HomeActivity;

public class CartActivity extends AppCompatActivity {

    private Cart cart;
    private CartAdapter adapter;
    private TextView totalPriceText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //cart = BuildPresenter.getInstance().getCart();

        totalPriceText = findViewById(R.id.total_price_text);

        RecyclerView recyclerView = findViewById(R.id.cart_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new CartAdapter(cart.getProductList(), new CartAdapter.Listener() {
            @Override
            public void onIncrease(int position) {
                cart.increaseQuantity(cart.getProductList().get(position));
                adapter.notifyItemChanged(position);
                updateTotalPrice();
            }

            @Override
            public void onDecrease(int position) {
                cart.decreaseQuantity(cart.getProductList().get(position));
                if (cart.getProductList().size() < adapter.getItemCount()) {
                    adapter.notifyDataSetChanged();
                } else {
                    adapter.notifyItemChanged(position);
                }
                updateTotalPrice();
            }

            @Override
            public void onRemove(int position) {
                cart.removeFromCart(cart.getProductList().get(position));
                adapter.notifyDataSetChanged();
                updateTotalPrice();
            }
        });
        
        recyclerView.setAdapter(adapter);

        Button btnBackToHome = findViewById(R.id.btnBackToHome);
        btnBackToHome.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        Button btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (cart.getProductList().isEmpty()) {
                Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(this, fillPersonalDetailsActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list and total price every time the activity comes to the foreground
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateTotalPrice();
    }

    private void updateTotalPrice() {
        if (totalPriceText != null && cart != null) {
            totalPriceText.setText(String.format(Locale.US, "%.2f€", cart.getTotalPrice()));
        }
    }
}

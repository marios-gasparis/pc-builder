package gr.softeng.team16.view.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import gr.softeng.team16.R;
import gr.softeng.team16.view.SavedBuilds.SavedBuildsActivity;
import gr.softeng.team16.view.build.BuildActivity;
import gr.softeng.team16.view.componentList.ComponentListActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBuild = findViewById(R.id.btnBuild);
        btnBuild.setOnClickListener(v -> startActivity(new Intent(this, BuildActivity.class)));

        ImageButton btnBrowse = findViewById(R.id.btnBrowse);
        btnBrowse.setOnClickListener(v -> startActivity(new Intent(this, ComponentListActivity.class)));

        ImageButton btnOpenCart = findViewById(R.id.btnOpenCart);

        ImageButton btnPCs = findViewById(R.id.btnPCs);

        ImageButton btnSavedBuilds = findViewById(R.id.btnPCs);
        btnSavedBuilds.setOnClickListener(v->{
            Intent intent = new Intent(this, SavedBuildsActivity.class);
            startActivity(intent);
        });
    }

}
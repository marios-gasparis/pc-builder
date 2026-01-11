package gr.softeng.team16.view.build;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;
import java.util.Locale;

import gr.softeng.team16.R;
import gr.softeng.team16.data.FirebaseRepository;
import gr.softeng.team16.domain.*;
import gr.softeng.team16.view.componentList.ComponentListActivity;

public class BuildActivity extends AppCompatActivity implements BuildView {

    private BuildViewModel viewModel;
    private BuildPresenter presenter;
    private boolean isAdmin;

    LinearLayout listTower;
    LinearLayout listMotherboard;
    LinearLayout listCPU;
    LinearLayout listGPU;
    LinearLayout listMemory;
    LinearLayout listStorage;
    LinearLayout listCooler;
    LinearLayout listPSU;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_build);

        isAdmin = getIntent().getBooleanExtra("Admin", false);

        viewModel = new ViewModelProvider(this).get(BuildViewModel.class);
        presenter = viewModel.getPresenter();
        presenter.setView(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnAdd = findViewById(R.id.btnAddComponent);
        btnAdd.setOnClickListener(v -> addComponent());

        Button btnSave = findViewById(R.id.btnSaveBuild);
        btnSave.setOnClickListener(v -> saveBuild());


        Button btnExit = findViewById(R.id.btnExitBuid);
        btnExit.setOnClickListener(v -> exitBuild());

        Button btnAddCart = findViewById(R.id.btnAddBuildCart);
        if (isAdmin) {
            btnAddCart.setText("Upload");
            btnAddCart.setOnClickListener(v -> uploadBuild());
        }
        else {
            btnAddCart.setOnClickListener(v -> addToCart());
        }

        Button btnNew = findViewById(R.id.btnNewBuild);
        btnNew.setOnClickListener(v -> createNewBuild());

        // Initialize and setup the Rename button
        Button btnRename = findViewById(R.id.btnRename);
        if (btnRename != null) {
            btnRename.setOnClickListener(v -> {
                String newName = getBuildName();
                if (!newName.isEmpty()) {
                    renameBuild(newName);
                } else {
                    Toast.makeText(this, "Please enter a name first", Toast.LENGTH_SHORT).show();
                }
            });
        }

        listTower = findViewById(R.id.tower_components_list);
        listMotherboard = findViewById(R.id.motherboard_components_list);
        listCPU = findViewById(R.id.cpu_components_list);
        listGPU = findViewById(R.id.gpu_components_list);
        listMemory = findViewById(R.id.memory_components_list);
        listStorage = findViewById(R.id.storage_components_list);
        listCooler = findViewById(R.id.cooler_components_list);
        listPSU = findViewById(R.id.psu_components_list);

        setupObserver();
    }

    private void setupObserver() {
        presenter.getBuild().observe(this, this::showBuild);
    }

    @Override
    public String getBuildName() {
        TextInputEditText buildNameField = findViewById(R.id.build_name);
        return buildNameField.getText() != null ? buildNameField.getText().toString().trim() : "";
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void askDiscountedPrice(double originalPrice) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(String.format(Locale.US, "Original: %.2f€", originalPrice));

        new AlertDialog.Builder(this)
                .setTitle("Set Discounted Price")
                .setMessage("Enter a new price for this build or leave empty to keep the original price.")
                .setView(input)
                .setPositiveButton("Set Price", (dialog, which) -> {
                    String value = input.getText().toString();
                    double newPrice = value.isEmpty() ? originalPrice : Double.parseDouble(value);
                    presenter.onDiscountedPriceEntered(newPrice);
                })
                .setNegativeButton("Keep Original", (dialog, which) -> presenter.onDiscountedPriceEntered(originalPrice))
                .show();

    }

    @Override
    public void removeComponent(Component component) {
        presenter.removeComponentFromBuild(component);
    }

    @Override
    public void exitBuild() {
        presenter.exitBuild();
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public void addToCart() {
        if (presenter.addToCart()) {
            Toast.makeText(this, "Build added to cart", Toast.LENGTH_SHORT).show();
        }
        else {
            Toast.makeText(this, "Build is not complete", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void uploadBuild() {
        presenter.uploadBuild();
    }

    @Override
    public void renameBuild(String name) {
        presenter.renameBuild(name);
    }

    @Override
    public void saveBuild() {
        if (presenter.saveBuild()) {
            Toast.makeText(this, "Build saved", Toast.LENGTH_SHORT).show();
        }
        else {
            Toast.makeText(this, "Build is not complete", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void addComponent() {
        Intent intent = new Intent(this, ComponentListActivity.class);
        startActivity(intent);
    }

    @Override
    public void createNewBuild() {
        presenter.createNewBuild();
    }

    @Override
    public void setBuildName(String name) {
        TextInputEditText buildNameField = findViewById(R.id.build_name);
        buildNameField.setText(name);
    }

    @Override
    public void showBuild(Build build) {
        if (build == null) return;

        TextInputEditText buildName = findViewById(R.id.build_name);
        if (build.getName() != null && !build.getName().equals(buildName.getText().toString())){
            buildName.setText(build.getName());
        }

        TextView buildSpecs = findViewById(R.id.buildSpecs);
        buildSpecs.setText(build.toString());

        // Clear all current views
        listTower.removeAllViews();
        listMotherboard.removeAllViews();
        listCPU.removeAllViews();
        listGPU.removeAllViews();
        listMemory.removeAllViews();
        listStorage.removeAllViews();
        listCooler.removeAllViews();
        listPSU.removeAllViews();

        // Add components to the UI
        if (build.getTower() != null) {
            addComponentView(listTower, build.getTower());
        }
        if (build.getMotherboard() != null) {
            addComponentView(listMotherboard, build.getMotherboard());
        }
        if (build.getCpu() != null) {
            addComponentView(listCPU, build.getCpu());
        }
        for (Component component : build.getGpu()) {
            addComponentView(listGPU, component);
        }
        for (Component component : build.getMemory()) {
            addComponentView(listMemory, component);
        }
        for (Component component : build.getStorage()) {
            addComponentView(listStorage, component);
        }
        if (build.getCooler() != null) {
            addComponentView(listCooler, build.getCooler());
        }
        if (build.getPsu() != null) {
            addComponentView(listPSU, build.getPsu());
        }

        showErrors(presenter.getErrorMessages());
        updateButtons();
    }

    @Override
    public void showErrors(String[] errors) {
        TextView towerErrors = findViewById(R.id.tower_errors);
        TextView motherboardErrors = findViewById(R.id.motherboard_errors);
        TextView cpuErrors = findViewById(R.id.cpu_errors);
        TextView gpuErrors = findViewById(R.id.gpu_errors);
        TextView memoryErrors = findViewById(R.id.memory_errors);
        TextView coolerErrors = findViewById(R.id.cooler_errors);
        TextView storageErrors = findViewById(R.id.storage_errors);
        TextView psuErrors = findViewById(R.id.psu_errors);

        towerErrors.setText(errors[0]);
        motherboardErrors.setText(errors[1]);
        cpuErrors.setText(errors[2]);
        gpuErrors.setText(errors[3]);
        memoryErrors.setText(errors[4]);
        coolerErrors.setText(errors[5]);
        storageErrors.setText(errors[6]);
        psuErrors.setText(errors[7]);
    }

    /**
     * Method to add a component to the UI
     * @param container The container to add the component to
     * @param component The component to add
     */
    private void addComponentView(LinearLayout container, Component component) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View componentView = inflater.inflate(R.layout.build_component_item, container, false);

        TextView name = componentView.findViewById(R.id.product_name);
        TextView description = componentView.findViewById(R.id.product_description);
        TextView price = componentView.findViewById(R.id.priceView);
        TextView id = componentView.findViewById(R.id.product_id);
        Button removeButton = componentView.findViewById(R.id.btnRemoveComp);
        ImageView image = componentView.findViewById(R.id.product_image);


        name.setText(component.getName());
        description.setText(component.toString());
        price.setText(String.format(Locale.US, "€%.2f", component.getPrice()));
        id.setText(String.valueOf(component.getId()));
        String url = component.getImg();
        Glide.with(image.getContext()).load(url)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(image);

        removeButton.setOnClickListener(v -> removeComponent(component));

        container.addView(componentView);
    }

    /**
     * Method to update the buttons' background colors based on the build's state
     */
    private void updateButtons() {
        Button btnSave = findViewById(R.id.btnSaveBuild);
        if (presenter.buildIsComplete()) {
            btnSave.setBackgroundColor(getColor(R.color.app_color));
        }
        else {
            btnSave.setBackgroundColor(getColor(R.color.gray));
        }

        Button btnAddCart = findViewById(R.id.btnAddBuildCart);
        if (presenter.buildIsComplete()) {
            btnAddCart.setBackgroundColor(getColor(R.color.app_color));
        }
        else {
            btnAddCart.setBackgroundColor(getColor(R.color.gray));
        }
    }
}

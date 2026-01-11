package gr.softeng.team16.data;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import gr.softeng.team16.domain.*;

public class FirebaseRepository implements DataRepository {

    private static FirebaseRepository instance;
    private final DatabaseReference componentsRef;
    private final DatabaseReference offeredBuildsRef;


    private FirebaseRepository() {
        componentsRef = FirebaseDatabase.getInstance().getReference("components");
        offeredBuildsRef = FirebaseDatabase.getInstance().getReference("offered_builds");
    }

    public static synchronized FirebaseRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseRepository();
        }
        return instance;
    }

    @Override
    public void getComponents(String type, Class<? extends Component> clazz, final LoadCallback<List<? extends Component>> callback) {
        componentsRef.child(type.toLowerCase())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Component> list = new ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Component component = child.getValue(clazz);
                            if (component != null) {
                                list.add(component);
                            }
                        }
                        callback.onLoaded(list);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error);
                    }
                });
    }

    @Override
    public void editComponent(Component component) {
        componentsRef.child(component.getClass().getSimpleName().toLowerCase())
                .child(String.valueOf(component.getId())).setValue(component);
    }

    @Override
    public void deleteComponent(Component component) {
        componentsRef.child(component.getClass().getSimpleName().toLowerCase())
                .child(String.valueOf(component.getId())).removeValue();
    }

    @Override
    public void getOfferedBuilds(final LoadCallback<List<Build>> callback) {
        offeredBuildsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Build> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Build build = mapSnapshotToBuild(child);
                    if (build != null) {
                        list.add(build);
                    }
                }
                callback.onLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error);
            }
        });
    }

    @Override
    public void addOfferedBuild(Build build) {
        offeredBuildsRef.child(String.valueOf(build.getId())).setValue(build);
    }

    @Override
    public void deleteOfferedBuild(Build build) {
        offeredBuildsRef.child(String.valueOf(build.getId())).removeValue();
    }


    /**
     * Helper method to map a DataSnapshot to a Build object
     * @param snapshot The DataSnapshot to map
     * @return The mapped Build object
     */
    private Build mapSnapshotToBuild(DataSnapshot snapshot) {
        if (!snapshot.exists()) return null;

        // 1. Initialize the basic Build object
        Build build = new Build();
        // 2. Map basic fields
        build.setId(snapshot.child("id").getValue(Integer.class));
        build.setPrice(snapshot.child("price").getValue(Double.class));
        build.setDiscountedPrice(snapshot.child("discountedPrice").getValue(Double.class));
        build.setName(snapshot.child("name").getValue(String.class));
        build.setCompleted(snapshot.child("completed").getValue(Boolean.class));
        build.setFirebaseKey(snapshot.getKey()); // Important if you need to update/delete later

        // 3. Map complex single objects
        if (snapshot.hasChild("tower")) {
            build.addTower(snapshot.child("tower").getValue(Tower.class));
        }
        if (snapshot.hasChild("motherboard")) {
            build.addMotherboard(snapshot.child("motherboard").getValue(Motherboard.class));
        }
        // 4. Map the PeripheralComponents Map manually to preserve Subclasses
        DataSnapshot pcSnapshot = snapshot.child("peripheralComponents");
        // CPU
        if (pcSnapshot.hasChild("CPU")) {
            for (DataSnapshot child : pcSnapshot.child("CPU").getChildren()) {
                CPU cpu = child.getValue(CPU.class);
                build.addPeripheralComponent(cpu);
            }
        }
        // GPU
        if (pcSnapshot.hasChild("GPU")) {
            for (DataSnapshot child : pcSnapshot.child("GPU").getChildren()) {
                GPU gpu = child.getValue(GPU.class);
                build.addPeripheralComponent(gpu);
            }
        }
        // Memory
        if (pcSnapshot.hasChild("Memory")) {
            for (DataSnapshot child : pcSnapshot.child("Memory").getChildren()) {
                Memory ram = child.getValue(Memory.class);
                build.addPeripheralComponent(ram);
            }
        }
        // Storage
        if (pcSnapshot.hasChild("Storage")) {
            for (DataSnapshot child : pcSnapshot.child("Storage").getChildren()) {
                Storage storage = child.getValue(Storage.class);
                build.addPeripheralComponent(storage);
            }
        }
        // PSU
        if (pcSnapshot.hasChild("PSU")) {
            for (DataSnapshot child : pcSnapshot.child("PSU").getChildren()) {
                PSU psu = child.getValue(PSU.class);
                build.addPeripheralComponent(psu);
            }
        }
        // Cooler
        if (pcSnapshot.hasChild("Cooler")) {
            for (DataSnapshot child : pcSnapshot.child("Cooler").getChildren()) {
                Cooler cooler = child.getValue(Cooler.class);
                build.addPeripheralComponent(cooler);
            }
        }

        return build;
    }

}

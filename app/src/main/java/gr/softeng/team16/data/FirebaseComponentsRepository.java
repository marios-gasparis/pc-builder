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

public class FirebaseComponentsRepository {

    private static FirebaseComponentsRepository instance;
    private final DatabaseReference componentsRef;

    private FirebaseComponentsRepository() {
        componentsRef = FirebaseDatabase.getInstance().getReference("components");
    }

    public static synchronized FirebaseComponentsRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseComponentsRepository();
        }
        return instance;
    }

    public void getTowers(final LoadCallback<List<Tower>> callback) {
        componentsRef.child("tower")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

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
}

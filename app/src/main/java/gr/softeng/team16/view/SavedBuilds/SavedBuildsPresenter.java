package gr.softeng.team16.view.SavedBuilds;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import gr.softeng.team16.domain.Build;

/**
 * Presenter for the Saved Builds view.
 * Handles loading and deleting saved builds from Firebase.
 */
public class SavedBuildsPresenter {
    private SavedBuildsView view;
    private DatabaseReference dbRef;

    /**
     * Constructor initializing the presenter with a Firebase DatabaseReference.
     * @param dbRef Reference to the Firebase database location for saved builds.
     */
    public SavedBuildsPresenter(DatabaseReference dbRef) {
        this.dbRef = dbRef;

    }

    public void setView(SavedBuildsView view){
        this.view = view;
    }

    /**
     * Loads saved builds from Firebase and updates the view.
     */
    public void loadBuilds(){
        if(dbRef == null) return;

        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Build> builds = new ArrayList<>();// Initialize the list to hold builds
                // Iterate through each child snapshot and convert it to a Build object
                for (DataSnapshot child : snapshot.getChildren()) {
                    Build build = child.getValue(Build.class);
                    if (build != null) {
                        build.setFirebaseKey(child.getKey());
                        builds.add(build);
                    }
                }
                if(builds.isEmpty()) view.showEmptyMessage();
                else view.displaySavedBuilds(builds);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                view.showError("Failed to load builds: " + error.getMessage());

            }
        });
    }
    /**
     * Deletes a build from Firebase and updates the view.
     * @param build The build to be deleted.
     */
    public void deleteBuild(Build build){
        // Remove the build from Firebase
        if(dbRef != null && build.getFirebaseKey() != null){
            dbRef.child(build.getFirebaseKey()).removeValue().addOnSuccessListener(aVoid -> {
            });
        }
        if(view!=null){
            view.onBuildDeleted(build);

        }
    }


}

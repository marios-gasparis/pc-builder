package gr.softeng.team16.view.SavedBuilds;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SavedBuildsViewModel extends AndroidViewModel {

    private DatabaseReference buildsRef;

    private SavedBuildsPresenter presenter;

    public SavedBuildsViewModel(@NonNull Application application) {
        super(application);

        String uid = FirebaseAuth.getInstance().getUid();

        if (uid != null) {
            buildsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("saved_builds");
        }
        presenter = new SavedBuildsPresenter(buildsRef);

    }
    public DatabaseReference getBuildsRef() {
        return buildsRef;
    }

    public SavedBuildsPresenter getPresenter() {
        return presenter;
    }


}

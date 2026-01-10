package gr.softeng.team16.view.offeredBuilds;

import com.google.firebase.database.DatabaseError;

import java.util.List;

import gr.softeng.team16.data.FirebaseRepository;
import gr.softeng.team16.data.LoadCallback;
import gr.softeng.team16.domain.Build;
import gr.softeng.team16.view.build.BuildPresenter;

public class OfferedBuildsPresenter {

    private static OfferedBuildsPresenter instance;
    private OfferedBuildsView view;
    private final FirebaseRepository repo;

    private OfferedBuildsPresenter() {
        repo = FirebaseRepository.getInstance();
    }

    public static OfferedBuildsPresenter getInstance() {
        if (instance == null) {
            instance = new OfferedBuildsPresenter();
        }
        return instance;
    }

    public void setView(OfferedBuildsView view) {
        this.view = view;
    }


    public void openInBuilder(Build build) {
        BuildPresenter.getInstance().setBuild(build);
        view.showSuccess(build.getName() + " opened in builder");
    }

    public void removeBuild(Build build) {
        repo.deleteOfferedBuild(build);
        view.showSuccess(build.getName() + " removed from Offered Builds");
        loadBuilds();
    }

    public void addToCart(Build build) {
        // TODO: Add to cart logic
    }

    public void loadBuilds() {
        repo.getOfferedBuilds(new LoadCallback<List<Build>>() {
            @Override
            public void onLoaded(List<Build> result) {
                view.loadBuilds(result);
            }

            @Override
            public void onError(DatabaseError error) {
                view.showSuccess("Error loading builds");
            }
        });
    }
}

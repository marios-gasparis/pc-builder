package gr.softeng.team16.view.SavedBuilds;

import java.util.List;

import gr.softeng.team16.domain.Build;

public interface SavedBuildsView {
    void displaySavedBuilds(List<Build> builds);
    void showError(String message);
    void showEmptyMessage();

    void onBuildDeleted(Build build);

}

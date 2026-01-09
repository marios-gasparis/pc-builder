package gr.softeng.team16.view.SavedBuilds;

import java.util.List;

import gr.softeng.team16.domain.Build;

public class SavedBuildsViewStub implements SavedBuildsView{
    public boolean displaySavedBuildsCalled = false;
    public boolean onBuildDeletedCalled = false;

    public Build deleteBuild;
    @Override
    public void displaySavedBuilds(List<Build> builds) {
        displaySavedBuildsCalled = true;

    }

    @Override
    public void showError(String message) {

    }

    @Override
    public void showEmptyMessage() {

    }

    @Override
    public void onBuildDeleted(Build build) {
        onBuildDeletedCalled = true;
        deleteBuild = build;

    }
}

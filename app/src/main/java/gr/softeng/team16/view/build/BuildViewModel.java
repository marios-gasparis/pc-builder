package gr.softeng.team16.view.build;

import androidx.lifecycle.ViewModel;

public class BuildViewModel extends ViewModel {

    private BuildPresenter presenter;

    public BuildViewModel() {
        this.presenter = BuildPresenter.getInstance();
    }

    public BuildPresenter getPresenter() {
        return presenter;
    }
}

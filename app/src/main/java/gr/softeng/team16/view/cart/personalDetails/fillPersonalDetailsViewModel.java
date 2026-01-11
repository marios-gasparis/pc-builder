package gr.softeng.team16.view.cart.personalDetails;

import androidx.lifecycle.ViewModel;

public class fillPersonalDetailsViewModel extends ViewModel {
    private fillPersonalDetailsPresenter presenter;

    public fillPersonalDetailsPresenter getPresenter() {
        if (presenter == null) {
            presenter = new fillPersonalDetailsPresenter();
        }
        return presenter;
    }
}

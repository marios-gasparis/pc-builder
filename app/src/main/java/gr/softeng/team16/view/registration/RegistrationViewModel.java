package gr.softeng.team16.view.registration;

import androidx.lifecycle.ViewModel;

/**
 * Viewmodel class for the Registration screen.
 */
public class RegistrationViewModel extends ViewModel {

    private RegistrationPresenter presenter;

    /**
     * Retrieves the initialized RegistrationPresenter.
     * If the presenter does not exist, it initializes a new one.
     * @return active RegistrationPresenter.
     */
    public RegistrationPresenter getPresenter() {
        if (presenter == null) {
            //Create a new instance if it's the first time the activity starts.
            presenter = new RegistrationPresenter();
        }
        return  presenter;//Retains the same instance through lifecycle events.
    }
}

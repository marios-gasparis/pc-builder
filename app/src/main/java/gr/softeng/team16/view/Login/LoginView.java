package gr.softeng.team16.view.Login;

/**
 * Defines how the Presenter communicates with the login screen to show results like success or errors.
 */
public interface LoginView {

    /**
     * Shows the user if the username they typed is already taken or available.
     * @param exist exist True if the username is found, false otherwise.
     */
    void setUsernameValidity(boolean exist);

    /**
     *Shows the user if the password they entered is right or wrong.
     * @param correct orrect True if the password is valid, false otherwise.
     */
    void setPasswordValidity(boolean correct);

    /**
     * Shows a success message once the user logs in.
     * @param message The success message to be shown
     */
    void showLoginSuccess(String message);

    /**
     * Navigates the user away from the login screen, usually returning to the main menu.
     */
    void navigateToMain();

}

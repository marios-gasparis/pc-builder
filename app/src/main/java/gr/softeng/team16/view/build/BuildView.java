package gr.softeng.team16.view.build;

import gr.softeng.team16.domain.Build;
import gr.softeng.team16.domain.Component;

public interface BuildView {
    /**
     * Method to show the build in the UI
     * @param build The build to show
     */
    void showBuild(Build build);

    /**
     * Method to show the errors in the UI
     * @param errors The errors to show
     */
    void showErrors(String[] errors);

    /**
     * Method to add a component to the build
     */
    void addComponent();

    /**
     * Method to create a new build
     */
    void createNewBuild();

    /**
     * Method to remove a component from the build
     * @param component The component to remove
     */
    void removeComponent(Component component);

    /**
     * Method to exit the build activity
     */
    void exitBuild();

    /**
     * Method to add the build to the cart
     */
    void addToCart();

    /**
     * Method to save the build
     */
    void saveBuild();
}

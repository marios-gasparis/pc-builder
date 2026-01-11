package gr.softeng.team16.data;

import java.util.List;

import gr.softeng.team16.domain.*;

public interface DataRepository {
    /**
     * Method to get a list of components from the database
     * @param type The type of components to get
     * @param clazz The class of the components to get
     * @param callback The callback to call when the data is loaded
     */
    void getComponents(String type, Class<? extends Component> clazz, LoadCallback<List<? extends Component>> callback);

    /**
     * Method to edit a component in the database
     * @param component The component to edit
     */
    void editComponent(Component component);

    /**
     * Method to delete a component from the database
     * @param component The component to delete
     */
    void deleteComponent(Component component);

    /**
     * Method to get a list of offered builds from the database
     * @param callback The callback to call when the data is loaded
     */
    void getOfferedBuilds(LoadCallback<List<Build>> callback);

    /**
     * Method to add an offered build to the database
     * @param build The build to add
     */
    void addOfferedBuild(Build build);

    /**
     * Method to delete an offered build from the database
     * @param build The build to delete
     */
    void deleteOfferedBuild(Build build);

}

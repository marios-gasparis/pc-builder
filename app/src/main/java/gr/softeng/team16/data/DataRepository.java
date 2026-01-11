package gr.softeng.team16.data;

import java.util.List;

import gr.softeng.team16.domain.*;

public interface DataRepository {

    /**
     * Retrieves a list of components of a specific type and class.
     * @param type The type of components to retrieve.
     * @param clazz The class of components to retrieve.
     * @param callback A callback to handle the result.
     */
    void getComponents(String type, Class<? extends Component> clazz, LoadCallback<List<? extends Component>> callback);

    /**
     * Edits a component in the repository or creates a new one if it doesn't exist.
     * @param component The component to edit.
     */
    void editComponent(Component component);

    /**
     * Deletes a component from the repository.
     * @param component The component to delete.
     */
    void deleteComponent(Component component);

    /**
     * Retrieves a list of offered builds from the repository.
     * @param callback A callback to handle the result.
     */
    void getOfferedBuilds(LoadCallback<List<Build>> callback);

    /**
     * Adds an offered build to the repository.
     * @param build The build to add.
     */
    void addOfferedBuild(Build build);

    /**
     * Deletes an offered build from the repository.
     * @param build The build to delete.
     */
    void deleteOfferedBuild(Build build);
}

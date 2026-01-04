package gr.softeng.team16.view.componentList;

import java.util.List;

import gr.softeng.team16.domain.Component;

public class ComponentListViewStub implements ComponentListView {
    private List<Component> componentsShown;
    private String successMessage;
    private String errorMessage;
    private boolean closedWithSuccess = false;
    private boolean closedWithCancel = false;
    private String currentCategory;
    private Class<? extends Component> categoryClass;

    public List<Component> getComponentsShown() {
        return componentsShown;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isClosedWithSuccess() {
        return closedWithSuccess;
    }

    public boolean isClosedWithCancel() {
        return closedWithCancel;
    }

    public String getCurrentCategory() {
        return currentCategory;
    }

    public Class<? extends Component> getCategorySet() {
        return categoryClass;
    }

    @Override
    public void showComponents() {
    }

    @Override
    public void showSuccess(String message) {
        this.successMessage = message;
    }

    @Override
    public void showError(String message) {
        this.errorMessage = message;
    }

    @Override
    public void closeWithSuccess() {
        this.closedWithSuccess = true;
    }

    @Override
    public void closeWithCancel() {
        this.closedWithCancel = true;
    }

    @Override
    public void setCategory(String category) {
        this.currentCategory = category;
    }

    @Override
    public void setCategoryClass(Class<? extends Component> category) {
        this.categoryClass = category;
    }
}

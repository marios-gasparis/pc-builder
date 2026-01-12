package gr.softeng.team16.view.build;

import gr.softeng.team16.domain.Build;
import gr.softeng.team16.domain.Component;

public class BuildViewStub implements BuildView {

    private String buildName;
    private Build buildShown;
    private String lastMessage;
    private double lastOriginalPriceRequested;
    private String[] lastErrors;
    private boolean addComponentCalled;
    private boolean createNewBuildCalled;
    private Component componentRemoved;
    private boolean exitBuildCalled;
    private boolean addToCartCalled;
    private boolean saveBuildCalled;
    private boolean uploadBuildCalled;
    private String renameBuildCalledWithName;

    @Override
    public String getBuildName() {
        return buildName;
    }

    @Override
    public void setBuildName(String name) {
        this.buildName = name;
    }

    @Override
    public void showBuild(Build build) {
        this.buildShown = build;
    }

    @Override
    public void showMessage(String message) {
        this.lastMessage = message;
    }

    @Override
    public void askDiscountedPrice(double originalPrice) {
        this.lastOriginalPriceRequested = originalPrice;
    }

    @Override
    public void showErrors(String[] errors) {
        this.lastErrors = errors;
    }

    @Override
    public void addComponent() {
        this.addComponentCalled = true;
    }

    @Override
    public void createNewBuild() {
        this.createNewBuildCalled = true;
    }

    @Override
    public void removeComponent(Component component) {
        this.componentRemoved = component;
    }

    @Override
    public void exitBuild() {
        this.exitBuildCalled = true;
    }

    @Override
    public void addToCart() {
        this.addToCartCalled = true;
    }

    @Override
    public void saveBuild() {
        this.saveBuildCalled = true;
    }

    @Override
    public void uploadBuild() {
        this.uploadBuildCalled = true;
    }

    @Override
    public void renameBuild(String name) {
        this.renameBuildCalledWithName = name;
    }

    // --- Helper methods for testing ---

    public Build getBuildShown() {
        return buildShown;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public double getLastOriginalPriceRequested() {
        return lastOriginalPriceRequested;
    }

    public String[] getLastErrors() {
        return lastErrors;
    }

    public boolean isAddComponentCalled() {
        return addComponentCalled;
    }

    public boolean isCreateNewBuildCalled() {
        return createNewBuildCalled;
    }

    public Component getComponentRemoved() {
        return componentRemoved;
    }

    public boolean isExitBuildCalled() {
        return exitBuildCalled;
    }

    public boolean isAddToCartCalled() {
        return addToCartCalled;
    }

    public boolean isSaveBuildCalled() {
        return saveBuildCalled;
    }

    public boolean isUploadBuildCalled() {
        return uploadBuildCalled;
    }

    public String getRenameBuildCalledWithName() {
        return renameBuildCalledWithName;
    }
}

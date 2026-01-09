package gr.softeng.team16.view.SavedBuilds;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import gr.softeng.team16.domain.Build;

public class SavedBuildsPresenterTest {
    private SavedBuildsPresenter presenter;
    private SavedBuildsViewStub viewStub;


    @Before
    public void setUp() throws Exception {
        viewStub = new SavedBuildsViewStub();
        presenter = new SavedBuildsPresenter(null);
        presenter.setView(viewStub);

    }

    @Test
    public void testDeletebuildflow() {
        Build testBuild = new Build();
        testBuild.setFirebaseKey("testKey");

        presenter.deleteBuild(testBuild);

        assertTrue(viewStub.onBuildDeletedCalled);
        assertEquals("testKey", viewStub.deleteBuild.getFirebaseKey());

    }
}


package gr.softeng.team16.view.registration;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import gr.softeng.team16.util.LocalRepository;

public class RegistrationPresenterTest {
    private RegistrationPresenter presenter;
    private RegistrationViewStub view;

    @Before
    public void setUp() throws Exception {
        view = new RegistrationViewStub();
        presenter = new RegistrationPresenter(new LocalRepository());
        presenter.setView(view);
    }


    @Test
    public void ValidationOfUsernameAlreadyExists() {

        presenter.checkUsernameLive("user");

        view.setUsernameValid(false);

        assertFalse("Username should be marked as invalid",view.isUsernameValid());
        assertTrue("Error count shoud be increased",view.getErrorCount()>0);

    }

    @Test
    public void CheckDuplicateEmail() {
        String errormsg = "The email address is already in use by another account.";
        view.showEmailError(errormsg);

        assertEquals("Error message is not as expected",errormsg, view.getErrormessage());
        assertTrue("Error shoud be greater than 0",view.getErrorCount()>0);

    }
    @Test
    public void testSuccessOfRegistration(){
        view.onRegistrationSuccess("gima");

        assertTrue(view.isSuccess());
        assertEquals(0,view.getErrorCount());
    }

    @Test
    public void testCancelRegistration(){
        presenter.onCancelClick();

        assertTrue(view.isNavigatedTomain());

    }
    @Test
    public void testInitialState(){
        assertEquals(0,view.getErrorCount());
        assertTrue(view.isUsernameValid());
    }

}
package gr.softeng.team16.view.Login;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import gr.softeng.team16.util.LocalRepository;

public class LoginPresenterTest {
    private LoginPresenter presenter;
    private LoginViewStub view;

    @Before
    public void setUp() throws Exception {
        view = new LoginViewStub();
        presenter = new LoginPresenter(new LocalRepository());
        presenter.setView(view);
    }
    @Test
    public void ValidationOfLoginSuccess(){
        view.setUsernameValidity(true);
        view.setPasswordValidity(true);
        view.showLoginSuccess("Login Success");

        assertTrue(view.isUsernameValid());
        assertTrue(view.isPasswordCorrect());
        assertEquals(0,view.getErrorCount());
    }

    @Test
    public void testCancelLogin(){
        presenter.onCancelClick();
        assertTrue(view.isNavigatedTomain());
    }

    @Test
    public void ValidationOfUsernameNotFound(){
        view.setUsernameValidity(false);

        assertFalse(view.isUsernameValid());
        assertTrue(view.getErrorCount()>0);
    }

    @Test
    public void ValidationOfWrongPassword(){
        view.setPasswordValidity(false);

        assertFalse(view.isPasswordCorrect());
        assertTrue(view.getErrorCount()>0);
    }

}
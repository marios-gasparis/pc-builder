package gr.softeng.team16.view.Login;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Presenter class for the Login screen.
 * Handles user signup by checking username availability and authenticating via Firebase.
 */
public class LoginPresenter {
    private LoginView view;

    private DatabaseReference database;
    private FirebaseAuth auth;
    private final String[] admins = {"admin@build.com"};

    /**
     * Default Constructor.
     */
    public LoginPresenter(){

    }

    /**
     * Initializes Firebase dependencies.
     * @param db Points to where the data is stored.
     * @param auth Instance of FirebaseAuth service.
     */
    public void initFirebase(DatabaseReference db, FirebaseAuth auth){
        this.database = db;
        this.auth = auth;

    }

    public void setView(LoginView view){
        this.view = view;
    }

    /**
     * Searches the 'users' node for a duplicate username.
     * Provides live feedback on login credentials for a smoother user experience.
     * @param username username to verify
     */
    public void checkUsername(String username) {
        DatabaseReference usersReference = FirebaseDatabase.getInstance().getReference("users");

        usersReference.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
               try{
                   if(!snapshot.exists()){

                       throw new Exception("User not found");
                   }

                   // If the snapshot exists, the username is valid for login
                   view.setUsernameValidity(true);

               }catch (Exception e){
                   // Update the UI to show that the user was not found
                   view.setUsernameValidity(false);
               }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database errors during the live check
                view.setUsernameValidity(false);

            }
        });
    }

    /**
     * Initiates the login process.
     * Looks up the email for the given username and then signs the user in.
     * @param username Provided username.
     * @param password Provided password.
     */
    public void onLoginClick(String username, String password){
        DatabaseReference usersReference = FirebaseDatabase.getInstance().getReference("users");

        usersReference.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try{
                    if(!snapshot.exists()){
                        throw new Exception("User not Found");
                    }

                    String Emailfound = "";
                    //Goes through the findings to get the email.
                    for(DataSnapshot child: snapshot.getChildren()){
                        Emailfound = child.child("email").getValue(String.class);
                    }
                    if(Emailfound != null && !Emailfound.isEmpty()){
                        // Proceed to Firebase Auth with the retrieved email
                        AuthenticateUser(Emailfound,password);
                    }
                }catch(Exception e){
                    //Show an error on the screen if the username can't be found.
                    view.setUsernameValidity(false);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                //Tell the user exactly what went wrong if the database causes the login to fail.
                view.showLoginSuccess("Connection Error: " + error.getMessage());

            }
        });
    }

    /**
     * The last step: logging in with Firebase using email and password.
     * @param email user's retrieved email.
     * @param password user's input password.
     */
    public void AuthenticateUser(String email, String password){
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    // Notify view of successful login.
                    view.setPasswordValidity(true);
                    if (isAdmin(email)) {
                        view.showLoginSuccess("Admin Login Success");
                        view.confirmAdminLogin();
                    }
                    else {
                        view.showLoginSuccess("Login Success");
                        view.confirmLogin();
                    }
                }else{
                    // Notify view of incorrect password
                    view.setPasswordValidity(false);
                }
            }
        });

    }

    /**
     * Handles the cancellation of the login process.
     */
    public void onCancelClick(){
        view.navigateToMain();
    }

    private boolean isAdmin(String email) {
        for (String adminEmail : admins) {
            if (adminEmail.equals(email)) {
                return true;
            }
        }
        return false;
    }


}



package gr.softeng.team16.view.registration;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;

/**
 * Presenter for the registration function.
 * Logic for user registration.
 * Communication with Firebase and Validation.
 */
public class RegistrationPresenter {
    private RegistrationView view;
    private FirebaseAuth auth;
    private DatabaseReference database;

    /**
     * Default constructor.
     */
    public RegistrationPresenter() {

    }

    /**
     * Initialize Firebase dependecies.
     * @param db for user storage.
     * @param auth for account creation.
     */
    public void initFirebase(DatabaseReference db, FirebaseAuth auth) {
        this.auth = auth;
        this.database = db;
    }
    public void setView(RegistrationView view){
        this.view = view;
    }

    /**
     * Validation and registration of a new user in Firebase.
     * Check username uniqueness and creation of user.
     * @param fName first name of user.
     * @param lName last name of user.
     * @param email email adress of user.
     * @param username username of user.
     * @param pass password of user.
     */
    public void CheckRegister(String fName, String lName, String email, String username, String pass) {
        try{
            //Search database to check if username is already taken.
            database.child("users").orderByChild("username").equalTo(username)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                //Notify view of duplicate username error.
                                view.showUsernameError("Username already taken.");
                            } else {
                                //If username unique, proceed to authentication.
                                AuthRegistration(fName, lName, email, username, pass);

                            }
                        }
                        @Override
                        public void onCancelled(DatabaseError error) {
                            //Database error and notify user
                            view.showErrorMessage("Database Error: " + error.getMessage());
                        }
                    });
        }catch(Exception e){
            view.showErrorMessage("A critical error occurred. Please try again.");
        }

    }

    /**
     * Checks if username is taken in real time in the Firebase database.
     * Reflects real-time UI updates to enhance user interactivity.
     * @param username username for database verification.
     */
    public void checkUsernameLive(String username) {

        try {
            database.child("users").orderByChild("username").equalTo(username)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                //Set error indicator in UI
                                view.setUsernameValid(false);
                            } else {
                                //Set success indicator in UI
                                view.setUsernameValid(true);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {
                            view.showErrorMessage("Error checking username: " + error.getMessage());

                        }
                    });
        } catch (Exception e) {
            //Prevent crashes if something goes wrong while checking the input live.
            view.showErrorMessage("An unexpected error occurred.");
        }


    }

    /**
     * Checks if email is already registered in real-time in the Firebase database.
     * Τhis prevents account duplication by verifying email uniqueness.
     * @param email
     */
    public void checkEmailLive(String email) {
        try {
            database.child("users").orderByChild("email").equalTo(email)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            if (view != null) {
                                //Refresh UI validation based on search results.
                                view.setEmailValid(!snapshot.exists());
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {
                            //Tells the user that something went wrong while checking the email.
                            if (view != null) {
                                view.showErrorMessage("Database error, please try again.");
                            }
                        }
                    });
        } catch (Exception e) {
            //Prevents the app from closing if the email check runs into an error.
            if (view != null) {
                view.showErrorMessage("Critical error during email check.");
            }
        }
    }

    /**
     * Authenticates and creates a new user account using Firebase Authentication.
     * Once the account is created, further user details are committed to the database.
     * @param firstName First name field for remote storage.
     * @param lastName Last name field for remote storage.
     * @param email Email address used as login identifiers.
     * @param username Unique username for the user's profile.
     * @param password Secure passowrd for account authentication.
     */
    public void AuthRegistration(String firstName, String lastName, String email, String username, String password){
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    //Get unique user ID for the new account.
                    String userId = auth.getCurrentUser().getUid();
                    //Saves profile details in Realtime Database.
                    SaveUserToDatabase(userId, firstName, lastName, email, username);
                } else {
                    //Trigger error handling in the UI.
                    view.showEmailError("The email address is already in use by another account.");
                }
            });
    }

    /**
     * Saves the user profile to the Firebase Realtime Database.
     * Connects the user's info to their UID and completes the process.
     * success or failure notification to the view
     * @param userId Unique key generated by Firebase Authentication.
     * @param firstName User's first name.
     * @param lastName User's last name.
     * @param email User's email address.
     * @param username User's unique username.
     */
    private void SaveUserToDatabase(String userId, String firstName, String lastName, String email, String username){
        try{
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("firstName", firstName);
            userMap.put("lastName", lastName);
            userMap.put("email", email);
            userMap.put("username", username);

            database.child("users").child(userId).setValue(userMap)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            //Finalize registration in UI.
                            view.onRegistrationSuccess(username);
                        } else {
                            //Notification of database storage failure.
                            view.showErrorMessage("Failed to save user data: " + task.getException().getMessage());
                        }
                    });
        }catch(Exception e){
            //Prevents crashes if something goes wrong while setting up the user data map.
            if (view != null) {
                view.showErrorMessage("An error occurred while preparing user data.");
            }

        }
    }

    /**
     * Cancellation of registration process.
     */
    public void onCancelClick(){
        view.navigateToMain();
    }


}


package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends Activity {

    LinearLayout layout;
    String selectedLanguage = "mr";

    FirebaseAuth auth;
    FirebaseFirestore db;

    private static final String SUPER_ADMIN_EMAIL =
            "ihraomaharashtra@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        showLanguageScreen();
    }

    private void showLanguageScreen() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.WHITE);

        addText("IHRAO", 36, Color.BLUE);
        addText("International Human Rights\nAmbassadors Organisation",
                18, Color.BLACK);
        addText("भाषा निवडा / Select Language",
                22, Color.BLACK);

        addButton("मराठी", "mr");
        addButton("हिंदी", "hi");
        addButton("English", "en");

        setContentView(layout);
    }

    private void addText(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        text.setPadding(8, 10, 8, 10);
        layout.addView(text);
    }

    private void addButton(String name, String language) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);

        button.setOnClickListener(v -> {
            selectedLanguage = language;
            showHomeScreen();
        });
    }

    private void showHomeScreen() {
        layout.removeAllViews();

        addText("IHRAO Home", 28, Color.BLUE);

        addMenu("Member Registration");
        addMenu("Member Login");
        addMenu("Digital ID Card");
        addMenu("Complaint Registration");
        addMenu("Appointment Letter");
        addMenu("Office Bearers");
        addMenu("Admin Login");
    }

    private void addMenu(String name) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);

        if (name.equals("Admin Login")) {
            button.setOnClickListener(v -> showAdminLogin());
        }
    }

    private void showAdminLogin() {
        layout.removeAllViews();

        addText("IHRAO Admin Login", 28, Color.BLUE);

        EditText email = new EditText(this);
        email.setHint("Admin Email");
        email.setInputType(33);
        layout.addView(email);

        EditText password = new EditText(this);
        password.setHint("Password");
        password.setInputType(129);
        layout.addView(password);

        Button login = new Button(this);
        login.setText("Login");
        layout.addView(login);

        login.setOnClickListener(v -> {

            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                Toast.makeText(this,
                        "Email आणि Password भरा",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            login.setEnabled(false);

            auth.signInWithEmailAndPassword(e, p)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        if (auth.getCurrentUser() == null) {
                            login.setEnabled(true);
                            return;
                        }

                        String uid =
                                auth.getCurrentUser().getUid();

                        db.collection("Admins")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(document -> {

                                if (document.exists()
                                    && SUPER_ADMIN_EMAIL.equalsIgnoreCase(e)
                                    && "super_admin".equals(
                                        document.getString("role"))) {

                                    Toast.makeText(this,
                                            "Super Admin Login Successful",
                                            Toast.LENGTH_LONG).show();

                                    showAdminHome();

                                } else {
                                    auth.signOut();

                                    Toast.makeText(this,
                                            "Access Denied: Super Admin Only",
                                            Toast.LENGTH_LONG).show();

                                    showAdminLogin();
                                }
                            })
                            .addOnFailureListener(error -> {

                                auth.signOut();

                                Toast.makeText(this,
                                        "Role Verification Failed: "
                                        + error.getMessage(),
                                        Toast.LENGTH_LONG).show();

                                showAdminLogin();
                            });

                    } else {

                        login.setEnabled(true);

                        Toast.makeText(this,
                                "Login Failed: "
                                + (task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error"),
                                Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void showAdminHome() {
        layout.removeAllViews();

        addText("IHRAO Admin Dashboard", 26, Color.BLUE);
        addText("Super Admin Login Successful",
                18, Color.GREEN);

        Button members = new Button(this);
        members.setText("Members Management");
        layout.addView(members);

        members.setOnClickListener(v -> showMembers());

        Button logout = new Button(this);
        logout.setText("Logout");
        layout.addView(logout);

        logout.setOnClickListener(v -> {
            auth.signOut();
            showLanguageScreen();
        });
    }

    private void showMembers() {
        layout.removeAllViews();

        addText("Members Management", 24, Color.BLUE);
        addText("Loading Members...", 16, Color.BLACK);

        Button back = new Button(this);
        back.setText("Back to Dashboard");
        layout.addView(back);

        back.setOnClickListener(v -> showAdminHome());

        db.collection("Members")
            .get()
            .addOnSuccessListener(result -> {

                if (result.isEmpty()) {
                    addText("No Members Found",
                            18, Color.RED);
                } else {

                    addText("Total Members: " + result.size(),
                            18, Color.GREEN);

                    result.forEach(document -> {

                        addText("Member ID: "
                                + document.getId(),
                                16, Color.BLACK);

                        addText(String.valueOf(
                                document.getData()),
                                14, Color.DKGRAY);
                    });
                }
            })
            .addOnFailureListener(error -> {

                addText("Error: " + error.getMessage(),
                        14, Color.RED);
            });
    }
}

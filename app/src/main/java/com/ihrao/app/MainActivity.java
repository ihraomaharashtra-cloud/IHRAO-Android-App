
package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.DocumentReference;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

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

        } else if (name.equals("Member Registration")) {
            button.setOnClickListener(v -> showMemberRegistration());

        } else if (name.equals("Member Login")) {
            button.setOnClickListener(v -> showMemberLogin());

        } else if (name.equals("Digital ID Card")) {
            button.setOnClickListener(v -> showMemberLogin());
        }
    }

    private void showMemberRegistration() {
        layout.removeAllViews();

        addText("Member Registration", 26, Color.BLUE);

        EditText name = new EditText(this);
        name.setHint("Full Name");
        layout.addView(name);

        EditText phone = new EditText(this);
        phone.setHint("Mobile Number");
        phone.setInputType(3);
        layout.addView(phone);

        EditText email = new EditText(this);
        email.setHint("Email Address");
        email.setInputType(33);
        layout.addView(email);

        EditText address = new EditText(this);
        address.setHint("Full Address");
        layout.addView(address);

        EditText password = new EditText(this);
        password.setHint("Create Password");
        password.setInputType(129);
        layout.addView(password);

        Button register = new Button(this);
        register.setText("Register");
        layout.addView(register);

        Button back = new Button(this);
        back.setText("Back");
        layout.addView(back);

        back.setOnClickListener(v -> showHomeScreen());

        register.setOnClickListener(v -> {

            String n = name.getText().toString().trim();
            String ph = phone.getText().toString().trim();
            String em = email.getText().toString().trim();
            String ad = address.getText().toString().trim();
            String pw = password.getText().toString();

            if (n.isEmpty() || ph.isEmpty()
                    || em.isEmpty() || ad.isEmpty()
                    || pw.isEmpty()) {

                Toast.makeText(this,
                        "Please fill all details",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (ph.length() != 10) {
                Toast.makeText(this,
                        "Enter valid 10 digit mobile number",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (pw.length() < 6) {
                Toast.makeText(this,
                        "Password must be at least 6 characters",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            register.setEnabled(false);

            auth.createUserWithEmailAndPassword(em, pw)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()
                            && auth.getCurrentUser() != null) {

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> member =
                                new HashMap<>();

                        member.put("name", n);
                        member.put("phone", ph);
                        member.put("email", em);
                        member.put("address", ad);
                        member.put("status", "pending");
                        member.put("createdAt",
                                FieldValue.serverTimestamp());

                        db.collection("Members")
                            .document(uid)
                            .set(member)
                            .addOnSuccessListener(result -> {

                                auth.signOut();

                                Toast.makeText(this,
                                        "Registration Successful",
                                        Toast.LENGTH_LONG).show();

                                showHomeScreen();
                            })
                            .addOnFailureListener(error -> {

                                auth.signOut();

                                Toast.makeText(this,
                                        "Registration Save Failed: "
                                        + error.getMessage(),
                                        Toast.LENGTH_LONG).show();

                                showHomeScreen();
                            });

                    } else {

                        register.setEnabled(true);

                        String message =
                                task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";

                        Toast.makeText(this,
                                "Registration Failed: " + message,
                                Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void showMemberLogin() {
        layout.removeAllViews();

        addText("IHRAO Member Login", 26, Color.BLUE);

        EditText email = new EditText(this);
        email.setHint("Registered Email");
        email.setInputType(33);
        layout.addView(email);

        EditText password = new EditText(this);
        password.setHint("Password");
        password.setInputType(129);
        layout.addView(password);

        Button login = new Button(this);
        login.setText("Member Login");
        layout.addView(login);

        Button back = new Button(this);
        back.setText("Back");
        layout.addView(back);

        back.setOnClickListener(v -> showHomeScreen());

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

                    if (task.isSuccessful()
                            && auth.getCurrentUser() != null) {

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("Members")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(document -> {

                                if (document.exists()) {
                                    showMemberProfile(document.getData());
                                } else {
                                    auth.signOut();

                                    Toast.makeText(this,
                                            "Member Record Not Found",
                                            Toast.LENGTH_LONG).show();

                                    showHomeScreen();
                                }
                            })
                            .addOnFailureListener(error -> {

                                auth.signOut();

                                Toast.makeText(this,
                                        "Profile Error: "
                                        + error.getMessage(),
                                        Toast.LENGTH_LONG).show();

                                showHomeScreen();
                            });

                    } else {
                        login.setEnabled(true);

                        Toast.makeText(this,
                                "Member Login Failed",
                                Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void showMemberProfile(Map<String, Object> data) {
        layout.removeAllViews();

        addText("IHRAO Member Profile", 26, Color.BLUE);

        addText("Name: " + data.get("name"),
                18, Color.BLACK);

        addText("Mobile: " + data.get("phone"),
                18, Color.BLACK);

        addText("Email: " + data.get("email"),
                18, Color.BLACK);

        addText("Address: " + data.get("address"),
                18, Color.BLACK);

        String status = String.valueOf(data.get("status"));

        addText("Status: " + status,
                18, Color.GREEN);

        if ("approved".equals(status)
                && data.get("memberId") != null) {

            addText("IHRAO MEMBER ID",
                    20, Color.BLUE);

            addText(String.valueOf(data.get("memberId")),
                    24, Color.GREEN);

            addText("Approval Date: "
                    + data.get("approvedAt"),
                    16, Color.BLACK);
        }

        Button logout = new Button(this);
        logout.setText("Logout");
        layout.addView(logout);

        logout.setOnClickListener(v -> {
            auth.signOut();
            showHomeScreen();
        });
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

        Button back = new Button(this);
        back.setText("Back");
        layout.addView(back);

        back.setOnClickListener(v -> showHomeScreen());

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

                    if (task.isSuccessful()
                            && auth.getCurrentUser() != null) {

                        String uid = auth.getCurrentUser().getUid();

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
                                "Login Failed",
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
                    addText("No Members Found", 18, Color.RED);
                    return;
                }

                addText("Total Members: " + result.size(),
                        18, Color.GREEN);

                for (DocumentSnapshot document : result.getDocuments()) {

                    addText("Name: " + document.getString("name"),
                            18, Color.BLACK);

                    addText("Mobile: " + document.getString("phone"),
                            16, Color.BLACK);

                    addText("Email: " + document.getString("email"),
                            16, Color.BLACK);

                    String status = document.getString("status");
                    String memberDocId = document.getId();

                    addText("Status: " + status,
                            18, Color.BLUE);

                    if ("approved".equals(status)) {
                        addText("Member ID: "
                                + document.getString("memberId"),
                                18, Color.GREEN);

                        addText("Approval Date: "
                                + document.getTimestamp("approvedAt"),
                                16, Color.BLACK);
                    }

                    if ("pending".equals(status)) {

                        Button approve = new Button(this);
                        approve.setText("Approve Member");
                        layout.addView(approve);

                        approve.setOnClickListener(v -> {
                            approve.setEnabled(false);

                            DocumentReference counterRef =
                                    db.collection("Counters")
                                    .document("memberId");

                            DocumentReference memberRef =
                                    db.collection("Members")
                                    .document(memberDocId);

                            db.runTransaction(transaction -> {

                                DocumentSnapshot counter =
                                        transaction.get(counterRef);

                                DocumentSnapshot member =
                                        transaction.get(memberRef);

                                if (!counter.exists()) {
                                    throw new IllegalStateException(
                                            "Counter document not found");
                                }

                                if (!member.exists()
                                        || !"pending".equals(
                                        member.getString("status"))) {
                                    throw new IllegalStateException(
                                            "Member is not pending");
                                }

                                Long lastNumber =
                                        counter.getLong("lastNumber");

                                if (lastNumber == null) {
                                    throw new IllegalStateException(
                                            "Counter number missing");
                                }

                                long nextNumber = lastNumber + 1;

                                String newMemberId =
                                        String.format(
                                        Locale.US,
                                        "IHRAO-MH-%04d",
                                        nextNumber);

                                transaction.update(
                                        counterRef,
                                        "lastNumber",
                                        nextNumber);

                                transaction.update(
                                        memberRef,
                                        "status", "approved",
                                        "memberId", newMemberId,
                                        "approvedAt",
                                        FieldValue.serverTimestamp());

                                return newMemberId;

                            }).addOnSuccessListener(newMemberId -> {

                                Toast.makeText(this,
                                        "Approved! Member ID: "
                                        + newMemberId,
                                        Toast.LENGTH_LONG).show();

                                showMembers();

                            }).addOnFailureListener(error -> {

                                approve.setEnabled(true);

                                Toast.makeText(this,
                                        "Approval Error: "
                                        + error.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                        });

                        Button reject = new Button(this);
                        reject.setText("Reject Member");
                        layout.addView(reject);

                        reject.setOnClickListener(v -> {
                            reject.setEnabled(false);

                            db.collection("Members")
                                .document(memberDocId)
                                .update("status", "rejected")
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this,
                                            "Member Rejected",
                                            Toast.LENGTH_SHORT).show();
                                    showMembers();
                                })
                                .addOnFailureListener(error -> {
                                    reject.setEnabled(true);
                                    Toast.makeText(this,
                                            "Error: " + error.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                        });
                    }

                    addText("--------------------",
                            14, Color.GRAY);
                }
            })
            .addOnFailureListener(error -> {
                addText("Error: " + error.getMessage(),
                        14, Color.RED);
            });
    }
}

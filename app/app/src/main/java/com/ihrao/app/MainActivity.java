
package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String selectedLanguage = "mr";

    private static final String SUPER_ADMIN_EMAIL =
            "ihraomaharashtra@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        showLanguageScreen();
    }

    private void setupLayout() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(20, 20, 20, 20);
        layout.setBackgroundColor(Color.WHITE);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
    }

    private void addText(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        text.setPadding(8, 12, 8, 12);
        layout.addView(text);
    }

    private EditText addInput(String hint, int inputType) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setInputType(inputType);
        layout.addView(input);
        return input;
    }

    private Button addButton(String title, Runnable action) {
        Button button = new Button(this);
        button.setText(title);
        layout.addView(button);
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void showLanguageScreen() {
        setupLayout();

        addText("IHRAO", 36, Color.BLUE);
        addText(
                "International Human Rights\nAmbassadors Organisation",
                18, Color.BLACK
        );

        addText("भाषा निवडा / Select Language", 22, Color.BLACK);

        addButton("मराठी", () -> {
            selectedLanguage = "mr";
            showHomeScreen();
        });

        addButton("हिंदी", () -> {
            selectedLanguage = "hi";
            showHomeScreen();
        });

        addButton("English", () -> {
            selectedLanguage = "en";
            showHomeScreen();
        });
    }

    private void showHomeScreen() {
        setupLayout();

        addText("IHRAO HOME", 28, Color.BLUE);

        addButton("Member Registration",
                this::showMemberRegistration);

        addButton("Member Login",
                this::showMemberLogin);

        addButton("Admin Login",
                this::showAdminLogin);

        addButton("Exit", this::finish);
    }
    private void showMemberRegistration() {
        setupLayout();

        addText("Member Registration", 26, Color.BLUE);

        EditText name = addInput("Full Name", 1);
        EditText phone = addInput("Mobile Number", 3);
        EditText email = addInput("Email Address", 33);
        EditText address = addInput("Full Address", 1);
        EditText password = addInput("Create Password", 129);

        addButton("REGISTER", () -> {
            String n = name.getText().toString().trim();
            String ph = phone.getText().toString().trim();
            String em = email.getText().toString().trim();
            String ad = address.getText().toString().trim();
            String pw = password.getText().toString();

            if (n.isEmpty() || ph.isEmpty() || em.isEmpty()
                    || ad.isEmpty() || pw.isEmpty()) {
                toast("Please fill all details");
                return;
            }

            if (ph.length() != 10 || pw.length() < 6) {
                toast("Check mobile number or password");
                return;
            }

            auth.createUserWithEmailAndPassword(em, pw)
                    .addOnCompleteListener(this, task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Registration failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> member = new HashMap<>();
                        member.put("name", n);
                        member.put("phone", ph);
                        member.put("email", em);
                        member.put("address", ad);
                        member.put("status", "pending");
                        member.put("createdAt",
                                FieldValue.serverTimestamp());

                        db.collection("Members").document(uid)
                                .set(member)
                                .addOnSuccessListener(result -> {
                                    auth.signOut();
                                    toast("Registration successful");
                                    showHomeScreen();
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast("Save failed: "
                                            + error.getMessage());
                                    showHomeScreen();
                                });
                    });
        });

        addButton("BACK", this::showHomeScreen);
    }

    private void showMemberLogin() {
        setupLayout();

        addText("Member Login", 26, Color.BLUE);

        EditText email = addInput("Registered Email", 33);
        EditText password = addInput("Password", 129);

        addButton("LOGIN", () -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Email आणि Password भरा");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(this, task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Member Login Failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("Members").document(uid)
                                .get()
                                .addOnSuccessListener(document -> {
                                    if (document.exists()) {
                                        showMemberProfile(document);
                                    } else {
                                        auth.signOut();
                                        toast("Member record not found");
                                        showHomeScreen();
                                    }
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast("Profile error: "
                                            + error.getMessage());
                                    showHomeScreen();
                                });
                    });
        });

        addButton("BACK", this::showHomeScreen);
    }

    private void showMemberProfile(DocumentSnapshot document) {
        setupLayout();

        addText("IHRAO MEMBER PROFILE", 25, Color.BLUE);
        addText("Name: " + document.getString("name"),
                18, Color.BLACK);
        addText("Mobile: " + document.getString("phone"),
                18, Color.BLACK);
        addText("Email: " + document.getString("email"),
                18, Color.BLACK);
        addText("Address: " + document.getString("address"),
                18, Color.BLACK);
        addText("Status: " + document.getString("status"),
                18, Color.GREEN);

        addButton("LOGOUT", () -> {
            auth.signOut();
            showHomeScreen();
        });
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
        private void showAdminLogin() {
        setupLayout();

        addText("IHRAO ADMIN LOGIN", 26, Color.BLUE);

        EditText email = addInput("Admin Email", 33);
        EditText password = addInput("Password", 129);

        addButton("LOGIN", () -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Email आणि Password भरा");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(this, task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Login Failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("Admins").document(uid)
                                .get()
                                .addOnSuccessListener(document -> {
                                    boolean allowed =
                                            document.exists()
                                            && SUPER_ADMIN_EMAIL
                                            .equalsIgnoreCase(e)
                                            && "super_admin".equals(
                                            document.getString("role"));

                                    if (allowed) {
                                        toast("Super Admin Login Successful");
                                        showAdminHome();
                                    } else {
                                        auth.signOut();
                                        toast("Access Denied");
                                        showHomeScreen();
                                    }
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast("Role check failed: "
                                            + error.getMessage());
                                    showHomeScreen();
                                });
                    });
        });

        addButton("BACK", this::showHomeScreen);
    }

    private void showAdminHome() {
        setupLayout();

        addText("IHRAO ADMIN DASHBOARD", 26, Color.BLUE);
        addText("Super Admin", 18, Color.GREEN);

        addButton("Members Management", this::showMembers);

        addButton("Logout", () -> {
            auth.signOut();
            showLanguageScreen();
        });
    }

    private void showMembers() {
        setupLayout();

        addText("MEMBERS MANAGEMENT", 24, Color.BLUE);
        addText("Loading Members...", 16, Color.BLACK);

        addButton("BACK", this::showAdminHome);

        db.collection("Members")
                .get()
                .addOnSuccessListener(result -> {
                    addText("Total Members: " + result.size(),
                            18, Color.GREEN);

                    if (result.isEmpty()) {
                        addText("No Members Found",
                                18, Color.RED);
                        return;
                    }

                    for (DocumentSnapshot document : result) {
                        addText("Name: "
                                + document.getString("name"),
                                17, Color.BLACK);

                        addText("Mobile: "
                                + document.getString("phone"),
                                16, Color.BLACK);

                        addText("Status: "
                                + document.getString("status"),
                                16, Color.BLUE);

                        if ("pending".equals(
                                document.getString("status"))) {
                            addButton("APPROVE",
                                    () -> approveMember(document));

                            addButton("REJECT",
                                    () -> rejectMember(document));
                        }

                        addText("----------------------",
                                14, Color.GRAY);
                    }
                })
                .addOnFailureListener(error ->
                        toast("Members Error: "
                                + error.getMessage()));
    }

    private void rejectMember(DocumentSnapshot document) {
        db.collection("Members")
                .document(document.getId())
                .update("status", "rejected")
                .addOnSuccessListener(result -> {
                    toast("Member Rejected");
                    showMembers();
                })
                .addOnFailureListener(error ->
                        toast("Reject Failed: "
                                + error.getMessage()));
    }
        private void approveMember(DocumentSnapshot document) {
        EditText designation = new EditText(this);
        designation.setHint("Designation");

        EditText district = new EditText(this);
        district.setHint("District");

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.addView(designation);
        form.addView(district);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Approve Member")
                .setView(form)
                .setPositiveButton("APPROVE", (dialog, which) -> {
                    String des = designation.getText()
                            .toString().trim();
                    String dis = district.getText()
                            .toString().trim();

                    if (des.isEmpty() || dis.isEmpty()) {
                        toast("Designation आणि District भरा");
                        return;
                    }

                    allocateMemberId(
                            document.getId(), des, dis);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void allocateMemberId(
            String uid, String designation, String district) {

        db.runTransaction(transaction -> {
            com.google.firebase.firestore.DocumentReference counter =
                    db.collection("Counters").document("memberId");

            DocumentSnapshot snapshot = transaction.get(counter);

            if (!snapshot.exists()) {
                throw new IllegalStateException(
                        "Counters/memberId मध्ये lastNumber: 0 तयार करा");
            }

            Long oldNumber = snapshot.getLong("lastNumber");

            if (oldNumber == null) {
                throw new IllegalStateException(
                        "Counter lastNumber missing");
            }

            long nextNumber = oldNumber + 1;

            String memberId = String.format(
                    java.util.Locale.US,
                    "IHRAO-MH-%04d", nextNumber);

            com.google.firebase.firestore.DocumentReference member =
                    db.collection("Members").document(uid);

            transaction.update(counter, "lastNumber", nextNumber);

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "approved");
            updates.put("memberId", memberId);
            updates.put("approvedAt", FieldValue.serverTimestamp());
            updates.put("designation", designation);
            updates.put("district", district);

            transaction.update(member, updates);

            return memberId;

        }).addOnSuccessListener(memberId -> {
            toast("Approved! Member ID: " + memberId);
            showMembers();
        }).addOnFailureListener(error -> {
            toast("Approval Failed: " + error.getMessage());
        });
    }
        @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}

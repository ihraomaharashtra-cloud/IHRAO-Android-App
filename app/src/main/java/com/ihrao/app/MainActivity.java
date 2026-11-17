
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

    LinearLayout layout;
    FirebaseAuth auth;
    FirebaseFirestore db;

    String memberUid = "";
    String memberName = "";
    String adminRole = "";

    private static final String SUPER_ADMIN_EMAIL =
            "ihraomaharashtra@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        showLanguageScreen();
    }

    private void setup(String title) {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);
        layout.setBackgroundColor(Color.WHITE);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        if (title != null) {
            addText(title, 25, Color.BLUE);
        }
    }

    private void addText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(8, 10, 8, 10);
        layout.addView(t);
    }

    private EditText addInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        layout.addView(e);
        return e;
    }

    private EditText addNumberInput(String hint) {
        EditText e = addInput(hint);
        e.setInputType(2);
        return e;
    }

    private void addButton(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        layout.addView(b);
        b.setOnClickListener(v -> action.run());
    }

    private void showLanguageScreen() {
        setup(null);

        addText("IHRAO", 36, Color.BLUE);
        addText("International Human Rights\nAmbassadors Organisation",
                18, Color.BLACK);
        addText("Select Language / भाषा निवडा", 20, Color.BLACK);

        addButton("मराठी", this::showHomeScreen);
        addButton("हिंदी", this::showHomeScreen);
        addButton("English", this::showHomeScreen);
    }

    private void showHomeScreen() {
        setup("IHRAO Home");

        addButton("Member Registration",
                this::showMemberRegistration);

        addButton("Member Login",
                this::showMemberLogin);

        addButton("Digital ID Card",
                this::showMemberLogin);

        addButton("Complaint Registration",
                this::checkMemberForComplaint);

        addButton("Appointment Letter",
                this::checkMemberForLetters);

        addButton("Office Bearers",
                this::showOfficeBearers);

        addButton("Admin Login",
                this::showAdminLogin);
    }

    // MEMBER REGISTRATION

    private void showMemberRegistration() {
        setup("Member Registration");

        EditText name = addInput("Full Name");
        EditText phone = addNumberInput("Mobile Number");
        EditText email = addInput("Email Address");
        email.setInputType(33);

        EditText address = addInput("Full Address");
        EditText password = addInput("Create Password");
        password.setInputType(129);

        addButton("Register", () -> {
            String n = name.getText().toString().trim();
            String p = phone.getText().toString().trim();
            String e = email.getText().toString().trim();
            String a = address.getText().toString().trim();
            String pw = password.getText().toString();

            if (n.isEmpty() || p.length() != 10
                    || e.isEmpty() || a.isEmpty()
                    || pw.length() < 6) {
                toast("Please enter valid details");
                return;
            }

            auth.createUserWithEmailAndPassword(e, pw)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Registration Failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> data = new HashMap<>();
                        data.put("name", n);
                        data.put("phone", p);
                        data.put("email", e);
                        data.put("address", a);
                        data.put("status", "pending");
                        data.put("createdAt",
                                FieldValue.serverTimestamp());

                        db.collection("Members")
                                .document(uid)
                                .set(data)
                                .addOnSuccessListener(x -> {
                                    auth.signOut();
                                    toast("Registration Successful");
                                    showHomeScreen();
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast("Save Failed: "
                                            + error.getMessage());
                                    showHomeScreen();
                                });
                    });
        });

        addButton("Back", this::showHomeScreen);
    }

    // MEMBER LOGIN

    private void showMemberLogin() {
        setup("IHRAO Member Login");

        EditText email = addInput("Registered Email");
        email.setInputType(33);

        EditText password = addInput("Password");
        password.setInputType(129);

        addButton("Login", () -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Enter Email and Password");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Member Login Failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("Members")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    if (doc.exists()) {
                                        memberUid = uid;
                                        memberName =
                                                doc.getString("name");
                                        showMemberProfile(doc);
                                    } else {
                                        auth.signOut();
                                        toast("Member Record Not Found");
                                        showHomeScreen();
                                    }
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast(error.getMessage());
                                    showHomeScreen();
                                });
                    });
        });

        addButton("Back", this::showHomeScreen);
    }

    private void showMemberProfile(DocumentSnapshot doc) {
        setup("IHRAO Member Profile");

        addText("Name: " + value(doc, "name"),
                18, Color.BLACK);
        addText("Mobile: " + value(doc, "phone"),
                18, Color.BLACK);
        addText("Email: " + value(doc, "email"),
                18, Color.BLACK);
        addText("Address: " + value(doc, "address"),
                18, Color.BLACK);
        addText("Status: " + value(doc, "status"),
                18, Color.BLUE);

        if ("approved".equals(value(doc, "status"))) {
            addText("Member ID: " + value(doc, "memberId"),
                    20, Color.GREEN);

            addButton("Digital ID Card",
                    () -> showDigitalId(doc));
        }

        addButton("Complaint Registration",
                this::showComplaintRegistration);

        addButton("Appointment Letters",
                this::showMyLetters);

        addButton("Office Bearers",
                this::showOfficeBearers);

        addButton("Logout", () -> {
            auth.signOut();
            memberUid = "";
            showHomeScreen();
        });
    }

    private void showDigitalId(DocumentSnapshot doc) {
        setup("IHRAO DIGITAL ID CARD");

        addText("INTERNATIONAL HUMAN RIGHTS\n"
                + "AMBASSADORS ORGANISATION",
                16, Color.BLACK);

        addText("Member Name: " + value(doc, "name"),
                19, Color.BLACK);
        addText("Member ID: " + value(doc, "memberId"),
                22, Color.BLUE);
        addText("Mobile: " + value(doc, "phone"),
                17, Color.BLACK);
        addText("Designation: " + value(doc, "designation"),
                17, Color.BLACK);
        addText("District: " + value(doc, "district"),
                17, Color.BLACK);

        addButton("Back", () -> showMemberProfile(doc));
    }

    // OFFICE BEARERS

    private void showOfficeBearers() {
        setup("IHRAO Office Bearers");

        addText("All Members Can View This List",
                15, Color.GREEN);

        addButton("Back", this::showHomeScreen);

        db.collection("OfficeBearers")
                .get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        addText("No Office Bearers Found",
                                18, Color.RED);
                        return;
                    }

                    for (DocumentSnapshot doc : result) {
                        addText("--------------------",
                                14, Color.GRAY);
                        addText("Name: " + value(doc, "name"),
                                18, Color.BLACK);
                        addText("Designation: "
                                + value(doc, "designation"),
                                17, Color.BLUE);
                        addText("Level: " + value(doc, "level"),
                                16, Color.BLACK);
                        addText("District: "
                                + value(doc, "district"),
                                16, Color.BLACK);
                        addText("Mobile: "
                                + value(doc, "phone"),
                                16, Color.BLACK);
                    }
                })
                .addOnFailureListener(error ->
                        toast("Error: " + error.getMessage()));
    }

    private void showManageBearers() {
        setup("Manage Office Bearers");

        EditText name = addInput("Full Name");
        EditText designation = addInput("Designation / पद");
        EditText level = addInput(
                "Level: National / State / District / Taluka");
        EditText district = addInput("District");
        EditText phone = addNumberInput("Mobile Number");

        addButton("Add Office Bearer", () -> {
            String n = name.getText().toString().trim();
            String d = designation.getText().toString().trim();
            String l = level.getText().toString().trim();
            String dist = district.getText().toString().trim();
            String p = phone.getText().toString().trim();

            if (n.isEmpty() || d.isEmpty() || l.isEmpty()) {
                toast("Fill required details");
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("name", n);
            data.put("designation", d);
            data.put("level", l);
            data.put("district", dist);
            data.put("phone", p);
            data.put("createdAt", FieldValue.serverTimestamp());

            db.collection("OfficeBearers")
                    .add(data)
                    .addOnSuccessListener(ref -> {
                        toast("Office Bearer Added");
                        showManageBearers();
                    })
                    .addOnFailureListener(error ->
                            toast("Error: " + error.getMessage()));
        });

        addText("Existing Office Bearers", 20, Color.BLUE);

        db.collection("OfficeBearers")
                .get()
                .addOnSuccessListener(result -> {
                    for (DocumentSnapshot doc : result) {
                        addText(value(doc, "name") + " - "
                                + value(doc, "designation"),
                                17, Color.BLACK);

                        addButton("Delete: " + value(doc, "name"),
                                () -> db.collection("OfficeBearers")
                                        .document(doc.getId())
                                        .delete()
                                        .addOnSuccessListener(x -> {
                                            toast("Deleted");
                                            showManageBearers();
                                        })
                                        .addOnFailureListener(error ->
                                                toast(error.getMessage())));
                    }
                });

        addButton("Back", this::showAdminHome);
    }

    // COMPLAINT REGISTRATION

    private void checkMemberForComplaint() {
        if (auth.getCurrentUser() != null) {
            memberUid = auth.getCurrentUser().getUid();
            showComplaintRegistration();
        } else {
            showMemberLogin();
        }
    }

    private void showComplaintRegistration() {
        setup("Complaint Registration");

        EditText subject = addInput("Complaint Subject");
        EditText details = addInput("Complaint Details");
        details.setMinLines(4);

        addButton("Submit Complaint", () -> {
            String s = subject.getText().toString().trim();
            String d = details.getText().toString().trim();

            if (s.isEmpty() || d.isEmpty()) {
                toast("Enter Complaint Details");
                return;
            }

            if (auth.getCurrentUser() == null) {
                toast("Please Login First");
                showMemberLogin();
                return;
            }

            String uid = auth.getCurrentUser().getUid();

            Map<String, Object> complaint = new HashMap<>();
            complaint.put("memberUid", uid);
            complaint.put("memberName", memberName);
            complaint.put("subject", s);
            complaint.put("details", d);
            complaint.put("status", "Pending");
            complaint.put("createdAt",
                    FieldValue.serverTimestamp());

            db.collection("Complaints")
                    .add(complaint)
                    .addOnSuccessListener(ref -> {
                        toast("Complaint Registered. ID: "
                                + ref.getId());
                        showMyComplaints();
                    })
                    .addOnFailureListener(error ->
                            toast("Failed: " + error.getMessage()));
        });

        addButton("My Complaints", this::showMyComplaints);
        addButton("Back", this::showHomeScreen);
    }

    private void showMyComplaints() {
        setup("My Complaints");

        if (auth.getCurrentUser() == null) {
            showMemberLogin();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("Complaints")
                .whereEqualTo("memberUid", uid)
                .get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        addText("No Complaints Found",
                                18, Color.RED);
                    }

                    for (DocumentSnapshot doc : result) {
                        addText("Complaint ID: " + doc.getId(),
                                14, Color.GRAY);
                        addText("Subject: "
                                + value(doc, "subject"),
                                18, Color.BLACK);
                        addText("Status: "
                                + value(doc, "status"),
                                18, Color.BLUE);
                    }
                })
                .addOnFailureListener(error ->
                        toast(error.getMessage()));

        addButton("Back", this::showComplaintRegistration);
    }

    private void showAllComplaints() {
        setup("Complaint Management");

        db.collection("Complaints")
                .get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        addText("No Complaints Found",
                                18, Color.RED);
                    }

                    for (DocumentSnapshot doc : result) {
                        addText("--------------------",
                                14, Color.GRAY);
                        addText("Complaint ID: " + doc.getId(),
                                13, Color.GRAY);
                        addText("Member: "
                                + value(doc, "memberName"),
                                17, Color.BLACK);
                        addText("Subject: "
                                + value(doc, "subject"),
                                18, Color.BLACK);
                        addText("Details: "
                                + value(doc, "details"),
                                16, Color.BLACK);
                        addText("Status: "
                                + value(doc, "status"),
                                18, Color.BLUE);

                        addButton("Mark In Progress",
                                () -> updateComplaint(
                                        doc.getId(), "In Progress"));

                        addButton("Mark Resolved",
                                () -> updateComplaint(
                                        doc.getId(), "Resolved"));
                    }
                })
                .addOnFailureListener(error ->
                        toast("Error: " + error.getMessage()));

        addButton("Back", this::showAdminHome);
    }

    private void updateComplaint(String id, String status) {
        db.collection("Complaints")
                .document(id)
                .update("status", status,
                        "updatedAt", FieldValue.serverTimestamp())
                .addOnSuccessListener(x -> {
                    toast("Complaint Updated");
                    showAllComplaints();
                })
                .addOnFailureListener(error ->
                        toast(error.getMessage()));
    }

    // APPOINTMENT LETTERS

    private void checkMemberForLetters() {
        if (auth.getCurrentUser() != null) {
            memberUid = auth.getCurrentUser().getUid();
            showMyLetters();
        } else {
            showMemberLogin();
        }
    }

    private void showIssueLetter() {
        setup("Issue Appointment Letter");

        EditText uid = addInput("Member UID");
        EditText designation = addInput("Appointment Designation");
        EditText subject = addInput("Letter Subject");
        EditText body = addInput("Letter Details");
        body.setMinLines(5);

        addButton("Issue Appointment Letter", () -> {
            String u = uid.getText().toString().trim();
            String d = designation.getText().toString().trim();
            String s = subject.getText().toString().trim();
            String b = body.getText().toString().trim();

            if (u.isEmpty() || d.isEmpty()
                    || s.isEmpty() || b.isEmpty()) {
                toast("Fill All Details");
                return;
            }

            db.collection("Members")
                    .document(u)
                    .get()
                    .addOnSuccessListener(member -> {
                        if (!member.exists()) {
                            toast("Member UID Not Found");
                            return;
                        }

                        Map<String, Object> letter =
                                new HashMap<>();

                        letter.put("memberUid", u);
                        letter.put("memberName",
                                member.getString("name"));
                        letter.put("designation", d);
                        letter.put("subject", s);
                        letter.put("body", b);
                        letter.put("status", "Issued");
                        letter.put("createdAt",
                                FieldValue.serverTimestamp());
                        letter.put("issuedBy",
                                auth.getCurrentUser().getUid());

                        db.collection("AppointmentLetters")
                                .add(letter)
                                .addOnSuccessListener(ref -> {
                                    toast("Appointment Letter Issued");
                                    showAdminHome();
                                })
                                .addOnFailureListener(error ->
                                        toast(error.getMessage()));
                    })
                    .addOnFailureListener(error ->
                            toast(error.getMessage()));
        });

        addButton("Back", this::showAdminHome);
    }

    private void showMyLetters() {
        setup("My Appointment Letters");

        if (auth.getCurrentUser() == null) {
            showMemberLogin();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("AppointmentLetters")
                .whereEqualTo("memberUid", uid)
                .get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        addText("No Appointment Letters Found",
                                18, Color.RED);
                    }

                    for (DocumentSnapshot doc : result) {
                        addText("--------------------",
                                14, Color.GRAY);
                        addText("Subject: "
                                + value(doc, "subject"),
                                19, Color.BLUE);
                        addText("Name: "
                                + value(doc, "memberName"),
                                17, Color.BLACK);
                        addText("Designation: "
                                + value(doc, "designation"),
                                17, Color.BLACK);
                        addText("Letter Details:\n"
                                + value(doc, "body"),
                                17, Color.BLACK);
                        addText("Status: "
                                + value(doc, "status"),
                                17, Color.GREEN);
                    }
                })
                .addOnFailureListener(error ->
                        toast(error.getMessage()));

        addButton("Back", this::showHomeScreen);
    }

    // ADMIN LOGIN

    private void showAdminLogin() {
        setup("IHRAO Admin Login");

        EditText email = addInput("Admin Email");
        email.setInputType(33);

        EditText password = addInput("Password");
        password.setInputType(129);

        addButton("Login", () -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("Enter Email and Password");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()
                                || auth.getCurrentUser() == null) {
                            toast("Admin Login Failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("Admins")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    String role = doc.getString("role");

                                    if (doc.exists()
                                            && ("admin".equals(role)
                                            || "super_admin".equals(role))) {

                                        if (SUPER_ADMIN_EMAIL.equalsIgnoreCase(e)
                                                && !"super_admin".equals(role)) {
                                            auth.signOut();
                                            toast("Super Admin Role Required");
                                            showAdminLogin();
                                            return;
                                        }

                                        adminRole = role;
                                        toast("Admin Login Successful");
                                        showAdminHome();

                                    } else {
                                        auth.signOut();
                                        toast("Access Denied");
                                        showAdminLogin();
                                    }
                                })
                                .addOnFailureListener(error -> {
                                    auth.signOut();
                                    toast("Role Check Failed: "
                                            + error.getMessage());
                                    showAdminLogin();
                                });
                    });
        });

        addButton("Back", this::showHomeScreen);
    }

    // ADMIN DASHBOARD

    private void showAdminHome() {
        setup("IHRAO Admin Dashboard");

        addText("Role: " + adminRole, 18, Color.GREEN);

        addButton("Members Management",
                this::showMembers);

        addButton("Office Bearers Management",
                this::showManageBearers);

        addButton("Issue Appointment Letter",
                this::showIssueLetter);

        addButton("Complaint Management",
                this::showAllComplaints);

        addButton("Logout", () -> {
            auth.signOut();
            adminRole = "";
            showLanguageScreen();
        });
    }

    private void showMembers() {
        setup("Members Management");

        db.collection("Members")
                .get()
                .addOnSuccessListener(result -> {
                    addText("Total Members: " + result.size(),
                            18, Color.GREEN);

                    for (DocumentSnapshot doc : result) {
                        addText("--------------------",
                                14, Color.GRAY);
                        addText("Name: " + value(doc, "name"),
                                18, Color.BLACK);
                        addText("Mobile: " + value(doc, "phone"),
                                16, Color.BLACK);
                        addText("Email: " + value(doc, "email"),
                                16, Color.BLACK);
                        addText("Status: " + value(doc, "status"),
                                17, Color.BLUE);
                        addText("Member UID: " + doc.getId(),
                                12, Color.GRAY);

                        if (!"approved".equals(
                                value(doc, "status"))) {
                            addButton("Approve Member",
                                    () -> approveMember(doc));
                        }
                    }
                })
                .addOnFailureListener(error ->
                        toast("Members Error: "
                                + error.getMessage()));

        addButton("Back", this::showAdminHome);
    }

    private void approveMember(DocumentSnapshot doc) {
        String memberId = "IHRAO-" +
                System.currentTimeMillis();

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "approved");
        updates.put("memberId", memberId);
        updates.put("approvedAt", FieldValue.serverTimestamp());

        db.collection("Members")
                .document(doc.getId())
                .update(updates)
                .addOnSuccessListener(x -> {
                    toast("Member Approved: " + memberId);
                    showMembers();
                })
                .addOnFailureListener(error ->
                        toast("Approval Failed: "
                                + error.getMessage()));
    }

    private String value(DocumentSnapshot doc, String key) {
        Object v = doc.get(key);
        return v == null ? "Not Updated" : String.valueOf(v);
    }

    private void toast(String message) {
        Toast.makeText(this, message,
                Toast.LENGTH_LONG).show();
    }
}

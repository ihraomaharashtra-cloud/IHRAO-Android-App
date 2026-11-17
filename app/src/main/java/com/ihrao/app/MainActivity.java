
package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.view.Gravity;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.Timestamp;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    LinearLayout layout;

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

        button.setOnClickListener(v -> showHomeScreen());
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
        } else if (name.equals("Member Login")
                || name.equals("Digital ID Card")) {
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
                Toast.makeText(this, "Please fill all details",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (ph.length() != 10) {
                Toast.makeText(this, "Enter valid 10 digit mobile number",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (pw.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            register.setEnabled(false);

            auth.createUserWithEmailAndPassword(em, pw)
                    .addOnCompleteListener(this, task -> {

                if (task.isSuccessful()
                        && auth.getCurrentUser() != null) {

                    String uid = auth.getCurrentUser().getUid();

                    Map<String, Object> member = new HashMap<>();
                    member.put("name", n);
                    member.put("phone", ph);
                    member.put("email", em);
                    member.put("address", ad);
                    member.put("status", "pending");
                    member.put("createdAt", FieldValue.serverTimestamp());

                    db.collection("Members").document(uid)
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
                    String message = task.getException() != null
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
                Toast.makeText(this, "Email आणि Password भरा",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            login.setEnabled(false);

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(this, task -> {

                if (task.isSuccessful()
                        && auth.getCurrentUser() != null) {

                    String uid = auth.getCurrentUser().getUid();

                    db.collection("Members").document(uid)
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
                    Toast.makeText(this, "Member Login Failed",
                            Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void showMemberProfile(Map<String, Object> data) {
        layout.removeAllViews();

        addText("IHRAO Member Profile", 26, Color.BLUE);

        addText("Name: " + data.get("name"), 18, Color.BLACK);
        addText("Mobile: " + data.get("phone"), 18, Color.BLACK);
        addText("Email: " + data.get("email"), 18, Color.BLACK);
        addText("Address: " + data.get("address"), 18, Color.BLACK);

        String status = String.valueOf(data.get("status"));
        addText("Status: " + status, 18, Color.GREEN);

        if ("approved".equals(status)
                && data.get("memberId") != null) {

            addText("IHRAO MEMBER ID", 20, Color.BLUE);
            addText(String.valueOf(data.get("memberId")),
                    24, Color.GREEN);

            Button idCard = new Button(this);
            idCard.setText("View Digital ID Card");
            layout.addView(idCard);

            idCard.setOnClickListener(v -> showDigitalIdCard(data));
        }

        Button logout = new Button(this);
        logout.setText("Logout");
        layout.addView(logout);

        logout.setOnClickListener(v -> {
            auth.signOut();
            showHomeScreen();
        });
    }

    private void showDigitalIdCard(Map<String, Object> data) {
        layout.removeAllViews();

        addText("IHRAO DIGITAL ID CARD", 26, Color.BLUE);
        addText("INTERNATIONAL HUMAN RIGHTS\nAMBASSADORS ORGANISATION",
                15, Color.BLACK);

        addText("PROFILE PHOTO", 16, Color.GRAY);
        addText("👤", 45, Color.BLUE);

        addText("Full Name: " + data.get("name"), 18, Color.BLACK);
        addText("Member ID: " + data.get("memberId"), 20, Color.BLUE);
        addText("Mobile: " + data.get("phone"), 16, Color.BLACK);
        addText("Email: " + data.get("email"), 16, Color.BLACK);
        addText("Address: " + data.get("address"), 16, Color.BLACK);
        addText("Designation: " + valueOf(data.get("designation")),
                17, Color.BLACK);
        addText("District: " + valueOf(data.get("district")),
                17, Color.BLACK);
        addText("Approval Date: " + formatDate(data.get("approvedAt")),
                16, Color.BLACK);

        addText("QR CODE", 18, Color.BLUE);

        ImageView qrImage = new ImageView(this);
        qrImage.setAdjustViewBounds(true);
        qrImage.setPadding(15, 15, 15, 15);
        layout.addView(qrImage);

        try {
            String memberId = String.valueOf(data.get("memberId"));

            BitMatrix matrix = new MultiFormatWriter().encode(
                    memberId,
                    BarcodeFormat.QR_CODE,
                    350,
                    350
            );

            Bitmap bitmap = Bitmap.createBitmap(
                    350, 350, Bitmap.Config.RGB_565);

            for (int x = 0; x < 350; x++) {
                for (int y = 0; y < 350; y++) {
                    bitmap.setPixel(x, y,
                            matrix.get(x, y)
                                    ? Color.BLACK : Color.WHITE);
                }
            }

            qrImage.setImageBitmap(bitmap);

        } catch (Exception error) {
            addText("QR Code Error: " + error.getMessage(),
                    14, Color.RED);
        }

        Button back = new Button(this);
        back.setText("Back to Profile");
        layout.addView(back);

        back.setOnClickListener(v -> showMemberProfile(data));
    }

    private String valueOf(Object value) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return "Not Updated";
        }
        return String.valueOf(value);
    }

    private String formatDate(Object value) {
        if (value instanceof Timestamp) {
            Date date = ((Timestamp) value).toDate();
            SimpleDateFormat format =
                    new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            return format.format(date);
        }
        return "Not Available";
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
                Toast.makeText(this, "Email आणि Password भरा",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            login.setEnabled(false);

            auth.signInWithEmailAndPassword(e, p)
                    .addOnCompleteListener(this, task -> {

                if (task.isSuccessful()
                        && auth.getCurrentUser() != null) {

                    String uid = auth.getCurrentUser().getUid();

                    db.collection("Admins").document(uid)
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
                    Toast.makeText(this, "Login Failed",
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

                addText("--------------------", 14, Color.GRAY);

                addText("Name: " + document.getString("name"),
                        18, Color.BLACK);

                addText("Mobile: " + document.getString("phone"),
                        16, Color.BLACK);

                addText("Email: " + document.getString("email"),
                        16, Color.BLACK);

                String status = document.getString("status");
                String memberDocId = document.getId();

                addText("Status: " + status, 18, Color.BLUE);

                if ("approved".equals(status)) {

                    addText("Member ID: "
                            + document.getString("memberId"),
                            18, Color.GREEN);

                    addText("Approval Date: "
                            + formatDate(document.get("approvedAt")),
                            16, Color.BLACK);

                    EditText designation = new EditText(this);
                    designation.setHint("Update Designation / पद");
                    designation.setText(
                            valueOf(document.get("designation"))
                                    .equals("Not Updated")
                                    ? "" : valueOf(document.get("designation")));
                    layout.addView(designation);

                    EditText district = new EditText(this);
                    district.setHint("Update District / जिल्हा");
                    district.setText(
                            valueOf(document.get("district"))
                                    .equals("Not Updated")
                                    ? "" : valueOf(document.get("district")));
                    layout.addView(district);

                    Button update = new Button(this);
                    update.setText("Update पद आणि जिल्हा");
                    layout.addView(update);

                    update.setOnClickListener(v -> {

                        String d = designation.getText().toString().trim();
                        String dist = district.getText().toString().trim();

                        if (d.isEmpty() || dist.isEmpty()) {
                            Toast.makeText(this,
                                    "पद आणि जिल्हा दोन्ही भरा",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        update.setEnabled(false);

                        Map<String, Object> changes = new HashMap<>();
                        changes.put("designation", d);
                        changes.put("district", dist);

                        db.collection("Members")
                                .document(memberDocId)
                                .update(changes)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this,
                                            "पद आणि जिल्हा अपडेट झाले",
                                            Toast.LENGTH_SHORT).show();
                                    showMembers();
                                })
                                .addOnFailureListener(error -> {
                                    update.setEnabled(true);
                                    Toast.makeText(this,
                                            "Update Error: "
                                                    + error.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                    });
                }

                if ("pending".equals(status)) {

                    EditText designation = new EditText(this);
                    designation.setHint("Designation / पद");
                    layout.addView(designation);

                    EditText district = new EditText(this);
                    district.setHint("District / जिल्हा");
                    layout.addView(district);

                    Button approve = new Button(this);
                    approve.setText("Approve Member");
                    layout.addView(approve);

                    approve.setOnClickListener(v -> {

                        String d = designation.getText().toString().trim();
                        String dist = district.getText().toString().trim();

                        if (d.isEmpty() || dist.isEmpty()) {
                            Toast.makeText(this,
                                    "मंजुरीपूर्वी पद आणि जिल्हा भरा",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        approve.setEnabled(false);

                        DocumentReference counterRef =
                                db.collection("Counters").document("memberId");

                        DocumentReference memberRef =
                                db.collection("Members").document(memberDocId);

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

                            Long lastNumber = counter.getLong("lastNumber");

                            if (lastNumber == null) {
                                throw new IllegalStateException(
                                        "Counter number missing");
                            }

                            long nextNumber = lastNumber + 1;

                            String newMemberId = String.format(
                                    Locale.US, "IHRAO-MH-%04d", nextNumber);

                            transaction.update(counterRef,
                                    "lastNumber", nextNumber);

                            transaction.update(memberRef,
                                    "status", "approved",
                                    "memberId", newMemberId,
                                    "approvedAt", FieldValue.serverTimestamp(),
                                    "designation", d,
                                    "district", dist);

                            return newMemberId;

                        }).addOnSuccessListener(newMemberId -> {
                            Toast.makeText(this,
                                    "Approved! Member ID: " + newMemberId,
                                    Toast.LENGTH_LONG).show();
                            showMembers();

                        }).addOnFailureListener(error -> {
                            approve.setEnabled(true);
                            Toast.makeText(this,
                                    "Approval Error: " + error.getMessage(),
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
            }
        }).addOnFailureListener(error ->
                addText("Error: " + error.getMessage(), 14, Color.RED));
    }
}

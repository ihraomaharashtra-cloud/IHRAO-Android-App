package com.ihrao.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String currentRole = "member";
    private String selectedLanguage = "mr";

    private String cloudinaryCloudName = "grogdsqs";
    private String cloudinaryUploadPreset = "ihrao_members";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final int PICK_IMAGE = 501;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        showHomeScreen();
    }

    private void setupLayout() {

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 28);
        layout.setBackgroundColor(Color.rgb(248, 250, 255));

        scroll.addView(layout);
        setContentView(scroll);
    }

    private void addText(String value, int size, int color) {

        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(4, 10, 4, 10);

        layout.addView(t);
    }

    private EditText addInput(String hint, int type) {

        EditText e = new EditText(this);

        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(12, 8, 12, 8);

        layout.addView(e);

        return e;
    }

    private void addButton(String title, Runnable action) {

        Button b = new Button(this);

        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        p.setMargins(0, 7, 0, 7);

        layout.addView(b, p);
    }

    private void toast(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private String text(EditText e) {

        return e.getText().toString().trim();
    }

    private void showHomeScreen() {

        setupLayout();

        addText("IHRAO - महाराष्ट्र", 28, Color.BLUE);

        addText(
                "Indian Human Rights Association",
                16,
                Color.DKGRAY
        );

        addButton(
                "सदस्य नोंदणी / Member Registration",
                this::showRegistration
        );

        addButton(
                "सदस्य Login",
                this::showMemberLogin
        );

        addButton(
                "Admin Login",
                this::showAdminLogin
        );

        addButton(
                "Office Bearers",
                this::showOfficeBearers
        );

        addButton(
                "भाषा / Language",
                this::showLanguage
        );
    }

    private void showLanguage() {

        setupLayout();

        addText("Select Language", 24, Color.BLUE);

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

        addButton("Back", this::showHomeScreen);
    }    private void showRegistration() {
        setupLayout();
        addText("IHRAO MEMBER REGISTRATION", 23, Color.BLUE);

        EditText name = addInput("पूर्ण नाव / Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = addInput("मोबाईल नंबर", InputType.TYPE_CLASS_PHONE);
        EditText email = addInput("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText address = addInput("पूर्ण पत्ता", InputType.TYPE_CLASS_TEXT);
        EditText password = addInput("Password (किमान 6 अक्षरे)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        addButton("Register", () -> {
            String n = text(name), ph = text(phone), em = text(email);
            String ad = text(address), pw = text(password);

            if (n.isEmpty() || ph.isEmpty() || em.isEmpty()
                    || ad.isEmpty() || pw.length() < 6) {
                toast("सर्व माहिती भरा. Password किमान 6 अक्षरांचा असावा.");
                return;
            }

            auth.createUserWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user == null) {
                    toast("Registration failed");
                    return;
                }

                Map<String, Object> data = new HashMap<>();
                data.put("uid", user.getUid());
                data.put("name", n);
                data.put("phone", ph);
                data.put("email", em);
                data.put("address", ad);
                data.put("status", "pending");
                data.put("createdAt", FieldValue.serverTimestamp());
                data.put("memberId", "");

                db.collection("Members").document(user.getUid()).set(data)
                        .addOnSuccessListener(v -> {
                            toast("नोंदणी यशस्वी. Admin मंजुरीची प्रतीक्षा करा.");
                            showHomeScreen();
                        })
                        .addOnFailureListener(e ->
                                toast("Firestore Error: " + e.getMessage()));

            }).addOnFailureListener(e ->
                    toast("Registration Error: " + e.getMessage()));
        });

        addButton("Back", this::showHomeScreen);
    }

    private void showMemberLogin() {
        setupLayout();
        addText("MEMBER LOGIN", 24, Color.BLUE);

        EditText email = addInput("Email",
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        addButton("Login", () -> login(email, password, false));
        addButton("Back", this::showHomeScreen);
    }

    private void showAdminLogin() {
        setupLayout();
        addText("IHRAO ADMIN LOGIN", 24, Color.BLUE);

        EditText email = addInput("Admin Email",
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = addInput("Password",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        addButton("Admin Login", () -> login(email, password, true));
        addButton("Back", this::showHomeScreen);
    }

    private void login(EditText email, EditText password, boolean admin) {
        String em = text(email), pw = text(password);

        if (em.isEmpty() || pw.isEmpty()) {
            toast("Email आणि Password भरा");
            return;
        }

        auth.signInWithEmailAndPassword(em, pw).addOnSuccessListener(result -> {
            FirebaseUser user = result.getUser();

            if (user == null) {
                toast("Login failed");
                return;
            }

            if (admin) {
                db.collection("Admins").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            String role = doc.getString("role");

                            if ("super_admin".equals(role) || "admin".equals(role)) {
                                currentRole = role;
                                showAdminDashboard();
                            } else {
                                auth.signOut();
                                toast("या खात्याला Admin परवानगी नाही.");
                            }
                        })
                        .addOnFailureListener(e ->
                                toast("Admin तपासणी अयशस्वी: " + e.getMessage()));

            } else {
                db.collection("Members").document(user.getUid()).get()
                        .addOnSuccessListener(doc -> {
                            if (!doc.exists()) {
                                toast("Member record सापडला नाही.");
                                return;
                            }

                            if ("approved".equals(doc.getString("status"))) {
                                showMemberProfile(doc);
                            } else {
                                toast("तुमचे खाते अजून मंजूर झालेले नाही.");
                            }
                        })
                        .addOnFailureListener(e ->
                                toast("Login Error: " + e.getMessage()));
            }

        }).addOnFailureListener(e ->
                toast("Login Error: " + e.getMessage()));
    }

    private void showMemberProfile(DocumentSnapshot doc) {
        setupLayout();
        addText("IHRAO MEMBER PROFILE", 24, Color.BLUE);

        addText("Name: " + safe(doc, "name"), 18, Color.BLACK);
        addText("Mobile: " + safe(doc, "phone"), 18, Color.BLACK);
        addText("Email: " + safe(doc, "email"), 18, Color.BLACK);
        addText("Address: " + safe(doc, "address"), 18, Color.BLACK);
        addText("Member ID: " + safe(doc, "memberId"), 20, Color.rgb(0, 100, 0));
        addText("Designation: " + safe(doc, "designation"), 17, Color.BLACK);
        addText("District: " + safe(doc, "district"), 17, Color.BLACK);

        String photo = doc.getString("photoUrl");
        if (photo != null && !photo.isEmpty()) {
            addText("Profile Photo URL: " + photo, 12, Color.DKGRAY);
        }

        addButton("Upload / Change Photo", () -> {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(
                    Intent.createChooser(pick, "Select Photo"), PICK_IMAGE);
        });

        addButton("Digital ID Card + QR", () -> showDigitalId(doc));
        addButton("Submit Complaint", this::showComplaintForm);
        addButton("My Appointment Letters", () -> showMyLetters(doc.getId()));

        addButton("Logout", () -> {
            auth.signOut();
            showHomeScreen();
        });
    }    private String safe(DocumentSnapshot doc, String key) {
        String value = doc.getString(key);
        return value == null ? "" : value;
    }

    private void showDigitalId(DocumentSnapshot doc) {
        setupLayout();

        addText("IHRAO DIGITAL ID CARD", 24, Color.BLUE);
        addText("INDIAN HUMAN RIGHTS ASSOCIATION", 14, Color.DKGRAY);
        addText("Name: " + safe(doc, "name"), 18, Color.BLACK);
        addText("Member ID: " + safe(doc, "memberId"), 20, Color.GREEN);
        addText("Designation: " + safe(doc, "designation"), 16, Color.BLACK);
        addText("District: " + safe(doc, "district"), 16, Color.BLACK);

        ImageView qrView = new ImageView(this);

        try {
            String id = safe(doc, "memberId");

            if (!id.isEmpty()) {
                BitMatrix matrix = new QRCodeWriter().encode(
                        id, BarcodeFormat.QR_CODE, 500, 500);

                Bitmap bitmap = Bitmap.createBitmap(
                        500, 500, Bitmap.Config.ARGB_8888);

                for (int x = 0; x < 500; x++) {
                    for (int y = 0; y < 500; y++) {
                        bitmap.setPixel(x, y,
                                matrix.get(x, y) ? Color.BLACK : Color.WHITE);
                    }
                }

                qrView.setImageBitmap(bitmap);
                qrView.setAdjustViewBounds(true);
                layout.addView(qrView);
            }

        } catch (WriterException e) {
            toast("QR तयार करता आला नाही: " + e.getMessage());
        }

        addText("टीप: QR मध्ये फक्त Member ID आहे.", 13, Color.DKGRAY);

        addButton("Back to Profile", this::reloadMemberProfile);
    }

    private void reloadMemberProfile() {
        if (auth.getCurrentUser() == null) {
            showHomeScreen();
            return;
        }

        db.collection("Members")
                .document(auth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(this::showMemberProfile)
                .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void showAdminDashboard() {
        setupLayout();

        addText("IHRAO ADMIN DASHBOARD", 24, Color.BLUE);

        addButton("All Members / Pending Approval",
                this::showMembers);

        addButton("Office Bearers Management",
                this::showBearersAdmin);

        addButton("View Complaints",
                this::showAllComplaints);

        addButton("Issue Appointment Letter",
                this::showIssueLetter);

        addButton("Logout", () -> {
            auth.signOut();
            currentRole = "member";
            showHomeScreen();
        });
    }

    private void showMembers() {
        setupLayout();

        addText("MEMBER MANAGEMENT", 23, Color.BLUE);

        if (!"super_admin".equals(currentRole)) {
            addText(
                    "Members list फक्त Super Admin साठी उपलब्ध आहे.",
                    16, Color.RED);

            addButton("Back", this::showAdminDashboard);
            return;
        }

        db.collection("Members").get()
                .addOnSuccessListener(snapshot -> {

                    for (DocumentSnapshot d : snapshot.getDocuments()) {

                        addText(
                                safe(d, "name") + " | "
                                + safe(d, "phone") + " | "
                                + safe(d, "status"),
                                16, Color.BLACK);

                        if ("pending".equals(d.getString("status"))) {

                            addButton("Approve: " + safe(d, "name"),
                                    () -> showApprovalDialog(d));

                            addButton("Reject: " + safe(d, "name"),
                                    () -> rejectMember(d.getId()));
                        }
                    }
                })
                .addOnFailureListener(e ->
                        toast("Members Error: " + e.getMessage()));

        addButton("Back", this::showAdminDashboard);
    }    private void showApprovalDialog(DocumentSnapshot memberDoc) {

        LinearLayout box = new LinearLayout(this);
        box.setPadding(30, 20, 30, 10);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText designation = new EditText(this);
        designation.setHint("Designation");

        EditText district = new EditText(this);
        district.setHint("District");

        box.addView(designation);
        box.addView(district);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Approve Member")
                .setView(box)
                .setPositiveButton("Approve", (dialog, which) ->
                        approveMember(
                                memberDoc.getId(),
                                text(designation),
                                text(district)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void approveMember(
            String uid,
            String designation,
            String district) {

        if (designation.isEmpty() || district.isEmpty()) {
            toast("Designation आणि District भरा.");
            return;
        }

        com.google.firebase.firestore.DocumentReference member =
                db.collection("Members").document(uid);

        com.google.firebase.firestore.DocumentReference counter =
                db.collection("Counters").document("memberId");

        db.runTransaction(transaction -> {

            DocumentSnapshot counterDoc = transaction.get(counter);
            DocumentSnapshot memberDoc = transaction.get(member);

            if (!counterDoc.exists()) {
                throw new IllegalStateException(
                        "Counters/memberId मध्ये lastNumber: 0 तयार करा.");
            }

            if (!memberDoc.exists()
                    || !"pending".equals(memberDoc.getString("status"))) {
                throw new IllegalStateException(
                        "Member pending स्थितीत नाही.");
            }

            Long last = counterDoc.getLong("lastNumber");

            if (last == null) {
                throw new IllegalStateException(
                        "Counter lastNumber चुकीचा आहे.");
            }

            long next = last + 1;

            String memberId = String.format(
                    java.util.Locale.US,
                    "IHRAO-MH-%04d",
                    next);

            Map<String, Object> counterUpdate = new HashMap<>();
            counterUpdate.put("lastNumber", next);
            transaction.update(counter, counterUpdate);

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "approved");
            updates.put("memberId", memberId);
            updates.put("approvedAt", FieldValue.serverTimestamp());
            updates.put("designation", designation);
            updates.put("district", district);

            transaction.update(member, updates);

            return memberId;

        }).addOnSuccessListener(id -> {
            toast("Approved! Member ID: " + id);
            showMembers();

        }).addOnFailureListener(e -> {
            toast("Approval Failed: " + e.getMessage());
        });
    }

    private void rejectMember(String uid) {

        db.collection("Members")
                .document(uid)
                .update("status", "rejected")
                .addOnSuccessListener(v -> {
                    toast("Member rejected");
                    showMembers();
                })
                .addOnFailureListener(e ->
                        toast("Reject Error: " + e.getMessage()));
    }

    private void showOfficeBearers() {

        setupLayout();

        addText("IHRAO OFFICE BEARERS", 23, Color.BLUE);

        db.collection("OfficeBearers").get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {
                        addText(
                                "सध्या माहिती उपलब्ध नाही.",
                                16, Color.DKGRAY);
                    }

                    for (DocumentSnapshot d : snapshot.getDocuments()) {

                        addText(
                                safe(d, "name") + "\n"
                                + safe(d, "designation") + "\n"
                                + safe(d, "district") + "\n"
                                + safe(d, "phone"),
                                17, Color.BLACK);
                    }
                })
                .addOnFailureListener(e ->
                        toast("Office Bearers: " + e.getMessage()));

        addButton("Back", this::showHomeScreen);
    }

    private void showBearersAdmin() {

        setupLayout();

        addText("OFFICE BEARERS MANAGEMENT", 22, Color.BLUE);

        EditText name = addInput(
                "Name", InputType.TYPE_CLASS_TEXT);

        EditText designation = addInput(
                "Designation", InputType.TYPE_CLASS_TEXT);

        EditText district = addInput(
                "District", InputType.TYPE_CLASS_TEXT);

        EditText phone = addInput(
                "Phone", InputType.TYPE_CLASS_PHONE);

        addButton("Add Office Bearer", () -> {

            if (text(name).isEmpty()
                    || text(designation).isEmpty()) {
                toast("Name आणि Designation आवश्यक.");
                return;
            }

            Map<String, Object> data = new HashMap<>();

            data.put("name", text(name));
            data.put("designation", text(designation));
            data.put("district", text(district));
            data.put("phone", text(phone));

            db.collection("OfficeBearers")
                    .add(data)
                    .addOnSuccessListener(r ->
                            toast("Office Bearer added"))
                    .addOnFailureListener(e ->
                            toast("Add failed: " + e.getMessage()));
        });

        addButton("View Office Bearers", this::showOfficeBearers);
        addButton("Back", this::showAdminDashboard);
    }    private void showComplaintForm() {

        setupLayout();

        addText("SUBMIT COMPLAINT", 23, Color.BLUE);

        EditText subject = addInput(
                "Complaint Subject", InputType.TYPE_CLASS_TEXT);

        EditText message = addInput(
                "Complaint Details", InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        addButton("Submit Complaint", () -> {

            if (text(subject).isEmpty()
                    || text(message).isEmpty()) {
                toast("सर्व माहिती भरा.");
                return;
            }

            if (auth.getCurrentUser() == null) {
                toast("कृपया Login करा.");
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("uid", auth.getCurrentUser().getUid());
            data.put("subject", text(subject));
            data.put("message", text(message));
            data.put("status", "pending");
            data.put("createdAt", FieldValue.serverTimestamp());

            db.collection("Complaints")
                    .add(data)
                    .addOnSuccessListener(r -> {
                        toast("Complaint Submitted");
                        showHomeScreen();
                    })
                    .addOnFailureListener(e ->
                            toast("Error: " + e.getMessage()));
        });

        addButton("Back", this::showHomeScreen);
    }

    private void showAllComplaints() {

        setupLayout();

        addText("ALL COMPLAINTS", 23, Color.BLUE);

        db.collection("Complaints")
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {
                        addText("No Complaints Found",
                                16, Color.DKGRAY);
                        return;
                    }

                    for (DocumentSnapshot d :
                            snapshot.getDocuments()) {

                        addText(
                                "Subject: " + safe(d, "subject")
                                + "\nMessage: " + safe(d, "message")
                                + "\nStatus: " + safe(d, "status")
                                + "\nUID: " + safe(d, "uid"),
                                16, Color.BLACK);
                    }
                })
                .addOnFailureListener(e ->
                        toast("Error: " + e.getMessage()));

        addButton("Back", this::showAdminDashboard);
    }

    private void issueAppointmentLetter() {

        setupLayout();

        addText("ISSUE APPOINTMENT LETTER", 22, Color.BLUE);

        EditText uid = addInput(
                "Member UID", InputType.TYPE_CLASS_TEXT);

        EditText title = addInput(
                "Appointment Designation", InputType.TYPE_CLASS_TEXT);

        EditText details = addInput(
                "Letter Details", InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        addButton("Issue Letter", () -> {

            if (text(uid).isEmpty()
                    || text(title).isEmpty()
                    || text(details).isEmpty()) {
                toast("सर्व माहिती भरा.");
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("uid", text(uid));
            data.put("designation", text(title));
            data.put("details", text(details));
            data.put("createdAt", FieldValue.serverTimestamp());

            db.collection("AppointmentLetters")
                    .add(data)
                    .addOnSuccessListener(r ->
                            toast("Appointment Letter Issued"))
                    .addOnFailureListener(e ->
                            toast("Error: " + e.getMessage()));
        });

        addButton("Back", this::showAdminDashboard);
    }

    private void showMyLetters() {

        setupLayout();

        addText("MY APPOINTMENT LETTERS", 22, Color.BLUE);

        if (auth.getCurrentUser() == null) {
            toast("कृपया Login करा.");
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("AppointmentLetters")
                .whereEqualTo("uid", uid)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {
                        addText("No Letters Found",
                                16, Color.DKGRAY);
                        return;
                    }

                    for (DocumentSnapshot d :
                            snapshot.getDocuments()) {

                        addText(
                                "Designation: "
                                + safe(d, "designation")
                                + "\nDetails: "
                                + safe(d, "details"),
                                17, Color.BLACK);
                    }
                })
                .addOnFailureListener(e ->
                        toast("Error: " + e.getMessage()));

        addButton("Back", this::showHomeScreen);
    }

    private void writeField(
            String collection,
            String documentId,
            String field,
            Object value) {

        Map<String, Object> data = new HashMap<>();
        data.put(field, value);

        db.collection(collection)
                .document(documentId)
                .update(data)
                .addOnFailureListener(e ->
                        toast("Update Error: " + e.getMessage()));
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            android.content.Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            uploadPhoto(data.getData());
        }
    }

    private void uploadPhoto(android.net.Uri imageUri) {
        toast("Photo upload साठी Cloudinary upload प्रक्रिया जोडणे बाकी आहे.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}


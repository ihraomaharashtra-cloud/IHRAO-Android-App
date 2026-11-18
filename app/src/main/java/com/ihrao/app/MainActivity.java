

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
            if (e.isEmpty() || p.isEmpty()) { toast("Enter Email and Password"); return; }
            auth.signInWithEmailAndPassword(e, p).addOnCompleteListener(task -> {
                if (!task.isSuccessful() || auth.getCurrentUser() == null) { toast("Admin Login Failed"); return; }
                String uid = auth.getCurrentUser().getUid();
                db.collection("Admins").document(uid).get().addOnSuccessListener(doc -> {
                    String role = doc.getString("role");
                    if (doc.exists() && ("admin".equals(role) || "super_admin".equals(role))) {
                        if (SUPER_ADMIN_EMAIL.equalsIgnoreCase(e) && !"super_admin".equals(role)) {
                            auth.signOut(); toast("Super Admin Role Required"); showAdminLogin(); return;
                        }
                        adminRole = role;
                        toast("Admin Login Successful");
                        showAdminHome();
                    } else {
                        auth.signOut(); toast("Access Denied"); showAdminLogin();
                    }
                }).addOnFailureListener(error -> { auth.signOut(); toast("Role Check Failed: " + error.getMessage()); });
            });
        });
        addButton("Back", this::showHomeScreen);
    }

    private void showAdminHome() {
        setup("IHRAO Admin Dashboard");
        addText("Role: " + adminRole, 18, Color.GREEN);
        addButton("Members Management", this::showMembers);
        addButton("Office Bearers Management", this::showManageBearers);
        addButton("Issue Appointment Letter", this::showIssueLetter);
        addButton("Complaint Management", this::showAllComplaints);
        addButton("Logout", () -> { auth.signOut(); adminRole = ""; showLanguageScreen(); });
    }

    private void showMembers() {
        setup("Members Management");
        db.collection("Members").get().addOnSuccessListener(result -> {
            addText("Total Members: " + result.size(), 18, Color.GREEN);
            for (DocumentSnapshot doc : result) {
                addText("--------------------", 14, Color.GRAY);
                addText("Name: " + value(doc, "name"), 18, Color.BLACK);
                addText("Mobile: " + value(doc, "phone"), 16, Color.BLACK);
                addText("Email: " + value(doc, "email"), 16, Color.BLACK);
                addText("Status: " + value(doc, "status"), 17, Color.BLUE);
                addText("Member UID: " + doc.getId(), 12, Color.GRAY);
                if (!"approved".equals(value(doc, "status"))) {
                    addButton("Approve Member", () -> showApproveForm(doc));
                    addButton("Reject Member", () -> rejectMember(doc));
                }
            }
        }).addOnFailureListener(error -> toast("Members Error: " + error.getMessage()));
        addButton("Back", this::showAdminHome);
    }

    private void showApproveForm(DocumentSnapshot doc) {
        setup("Approve Member");
        addText("Member: " + value(doc, "name"), 18, Color.BLACK);
        EditText designation = addInput("Designation / पद");
        EditText district = addInput("District / जिल्हा");
        addButton("Confirm Approval", () -> {
            String d = designation.getText().toString().trim();
            String dist = district.getText().toString().trim();
            if (d.isEmpty() || dist.isEmpty()) { toast("Enter designation and district"); return; }
            allocateMemberIdAndApprove(doc, d, dist);
        });
        addButton("Back", this::showMembers);
    }

    private void allocateMemberIdAndApprove(DocumentSnapshot member, String designation, String district) {
        db.runTransaction(transaction -> {
            DocumentSnapshot counter = transaction.get(db.collection("Counters").document("memberId"));
            long next;
            if (!counter.exists()) next = 1;
            else next = counter.getLong("lastNumber") == null ? 1 : counter.getLong("lastNumber") + 1;
            String newId = String.format(java.util.Locale.US, "IHRAO-MH-%04d", next);
            Map<String, Object> counterData = new HashMap<>();
            counterData.put("lastNumber", next);
            transaction.set(db.collection("Counters").document("memberId"), counterData, SetOptions.merge());

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "approved");
            updates.put("memberId", newId);
            updates.put("approvedAt", FieldValue.serverTimestamp());
            updates.put("designation", designation);
            updates.put("district", district);
            transaction.update(db.collection("Members").document(member.getId()), updates);
            return newId;
        }).addOnSuccessListener(id -> {
            toast("Member Approved: " + id);
            showMembers();
        }).addOnFailureListener(error ->
            toast("Approval Failed. Check Firestore Rules and Counter: " + error.getMessage()));
    }

    private void rejectMember(DocumentSnapshot doc) {
        db.collection("Members").document(doc.getId()).update("status", "rejected")
            .addOnSuccessListener(x -> { toast("Member Rejected"); showMembers(); })
            .addOnFailureListener(e -> toast("Reject Failed: " + e.getMessage()));
    }
}


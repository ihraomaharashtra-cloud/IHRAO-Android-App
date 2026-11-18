        db.collection("Complaints").get().addOnSuccessListener(snapshot -> {
            for (DocumentSnapshot d : snapshot.getDocuments()) {
                addText("Subject: " + safe(d, "subject") + "\nDetails: " + safe(d, "details") +
                        "\nStatus: " + safe(d, "status") + "\nMember UID: " + safe(d, "uid"), 16, Color.BLACK);
            }
        }).addOnFailureListener(e -> toast("Complaints access: Rules तपासा. " + e.getMessage()));
        addButton("Back", this::showAdminDashboard);
    }

    private void showIssueLetter() {
        setupLayout();
        addText("ISSUE APPOINTMENT LETTER", 22, Color.BLUE);
        EditText uid = addInput("Member UID", InputType.TYPE_CLASS_TEXT);
        EditText title = addInput("Letter / Appointment Title", InputType.TYPE_CLASS_TEXT);
        EditText body = new EditText(this);
        body.setHint("Letter मजकूर");
        body.setMinLines(5);
        body.setGravity(Gravity.TOP);
        layout.addView(body);
        addButton("Issue Letter", () -> {
            if (text(uid).isEmpty() || text(title).isEmpty() || body.getText().toString().trim().isEmpty()) {
                toast("सर्व माहिती भरा."); return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("memberUid", text(uid));
            data.put("title", text(title));
            data.put("body", body.getText().toString().trim());
            data.put("createdAt", FieldValue.serverTimestamp());
            data.put("issuedBy", auth.getCurrentUser() == null ? "" : auth.getCurrentUser().getUid());
            db.collection("AppointmentLetters").add(data)
                    .addOnSuccessListener(r -> toast("Appointment Letter issued"))
                    .addOnFailureListener(e -> toast("Letter failed: " + e.getMessage()));
        });
        addButton("Back", this::showAdminDashboard);
    }

    private void showMyLetters(String uid) {
        setupLayout();
        addText("MY APPOINTMENT LETTERS", 22, Color.BLUE);
        db.collection("AppointmentLetters").whereEqualTo("memberUid", uid).get()
                .addOnSuccessListener(snapshot -> {
                    for (DocumentSnapshot d : snapshot.getDocuments()) {
                        addText(safe(d, "title") + "\n" + safe(d, "body"), 16, Color.BLACK);
                    }
                    if (snapshot.isEmpty()) addText("अजून पत्र उपलब्ध नाही.", 16, Color.DKGRAY);
                }).addOnFailureListener(e -> toast("Letters access: Rules तपासा. " + e.getMessage()));
        addButton("Back", this::reloadMemberProfile);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            uploadPhoto(uri);
        }
    }

    private void uploadPhoto(Uri uri) {
        if (auth.getCurrentUser() == null) { toast("Login करा."); return; }
        toast("Photo upload सुरू आहे...");
        String uid = auth.getCurrentUser().getUid();
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String boundary = "----IHRAO" + System.currentTimeMillis();
                URL url = new URL("https://api.cloudinary.com/v1_1/" + cloudinaryCloudName + "/image/upload");
                connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                DataOutputStream out = new DataOutputStream(connection.getOutputStream());
                writeField(out, boundary, "upload_preset", cloudinaryUploadPreset);
                out.writeBytes("--" + boundary + "\r\n");
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"member.jpg\"\r\n");
                out.writeBytes("Content-Type: application/octet-stream\r\n\r\n");
                InputStream in = getContentResolver().openInputStream(uri);
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) out.write(buffer, 0, len);
                in.close();
                out.writeBytes("\r\n--" + boundary + "--\r\n");
                out.flush();
                out.close();
                int response = connection.getResponseCode();
                InputStream responseStream = response >= 200 && response < 300 ?
                        connection.getInputStream() : connection.getErrorStream();
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[2048];
                while ((len = responseStream.read(b)) != -1) bytes.write(b, 0, len);
                responseStream.close();
                String result = new String(bytes.toByteArray(), "UTF-8");
                if (response < 200 || response >= 300) throw new Exception("Cloudinary HTTP " + response + ": " + result);
                org.json.JSONObject json = new org.json.JSONObject(result);
                String imageUrl = json.getString("secure_url");
                runOnUiThread(() -> db.collection("Members").document(uid)
                        .update("photoUrl", imageUrl)
                        .addOnSuccessListener(v -> { toast("Photo uploaded"); reloadMemberProfile(); })
                        .addOnFailureListener(e -> toast("Photo saved नाही. Firestore Rules मध्ये photoUrl update परवानगी आवश्यक: " + e.getMessage())));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Photo upload failed: " + e.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void writeField(DataOutputStream out, String boundary, String name, String value) throws Exception {
        out.writeBytes("--" + boundary + "\r\n");
        out.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
        out.writeBytes(value + "\r\n");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

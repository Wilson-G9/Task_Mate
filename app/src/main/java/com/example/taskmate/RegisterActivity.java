package com.example.taskmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskmate.data.AuthPreferences;
import com.example.taskmate.network.SupabaseAuthApi;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirm;
    private Button btnRegister;

    private SupabaseAuthApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        api = new SupabaseAuthApi();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String name = etName.getText().toString().trim(); // hiện tại chưa dùng trong auth
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        if (pass.isEmpty()) {
            etPassword.setError("Password is required");
            return;
        }
        if (pass.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!pass.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        btnRegister.setEnabled(false);

        api.signUp(email, pass, new SupabaseAuthApi.Callback() {
            @Override
            public void onSuccess(String accessToken, String userId) {
                // signup có thể không trả session nếu bật email confirm

                api.login(email, pass, new SupabaseAuthApi.Callback() {
                    @Override
                    public void onSuccess(String accessToken, String userId) {
                        runOnUiThread(() -> {
                            btnRegister.setEnabled(true);

                            AuthPreferences.save(RegisterActivity.this, accessToken, userId);

                            Intent i = new Intent(RegisterActivity.this, MainActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        });
                    }

                    @Override
                    public void onError(String msg) {
                        runOnUiThread(() -> {
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this, "Login failed: " + msg, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            }

            @Override
            public void onError(String msg) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Sign up failed: " + msg, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}

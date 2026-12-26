package com.example.nabd_news;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.data.AuthRepository;
import com.example.nabd_news.utils.AppExecutors;
import com.example.nabd_news.utils.FieldErrors;
import com.example.nabd_news.utils.PasswordHasher;
import com.google.android.material.textfield.TextInputLayout;

public class RegistreActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilEmail, tilPassword, tilConfirmPassword;
    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private ProgressBar progressRegister;
    private TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registre);

        tilUsername = findViewById(R.id.tilUsername);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        progressRegister = findViewById(R.id.progressRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        FieldErrors.clearOnEdit(tilUsername, tilEmail, tilPassword, tilConfirmPassword);
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        // --- Input validation (cahier des charges: sécurité) ---
        if (TextUtils.isEmpty(username)) {
            FieldErrors.show(tilUsername, getString(R.string.error_required));
            return;
        }
        // "@" is what tells an e-mail from a username at login
        if (username.contains("@")) {
            FieldErrors.show(tilUsername, getString(R.string.error_username_at));
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            FieldErrors.show(tilEmail, getString(R.string.error_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            FieldErrors.show(tilPassword, getString(R.string.error_short_password));
            return;
        }
        if (PasswordHasher.isTooLong(password)) {
            FieldErrors.show(tilPassword, getString(R.string.error_long_password));
            return;
        }
        if (!password.equals(confirm)) {
            FieldErrors.show(tilConfirmPassword, getString(R.string.error_password_mismatch));
            return;
        }

        setLoading(true);

        // --- SQLite and bcrypt on a background thread (cahier des charges : traitement asynchrone) ---
        AuthRepository accounts = new AuthRepository(this);
        AppExecutors.diskIO(() -> {
            AuthRepository.Registration result = accounts.register(username, email, password);
            AppExecutors.mainThread(() -> onRegisterResult(result));
        });
    }

    private void onRegisterResult(AuthRepository.Registration result) {
        if (isFinishing() || isDestroyed()) return; // the user left the screen in the meantime
        setLoading(false);
        switch (result) {
            case USERNAME_TAKEN:
                FieldErrors.show(tilUsername, getString(R.string.error_username_taken));
                break;
            case EMAIL_TAKEN:
                FieldErrors.show(tilEmail, getString(R.string.error_email_taken));
                break;
            case CREATED:
                showSuccessDialog();
                break;
        }
    }

    // --- Confirmation dialog (cahier des charges: boîte de dialogue) ---
    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_success_title)
                .setMessage(R.string.dialog_success_message)
                .setCancelable(false)
                .setPositiveButton(R.string.action_go_login, (dialog, which) -> {
                    finish(); // the login screen is right below
                })
                .show();
    }

    private void setLoading(boolean loading) {
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}

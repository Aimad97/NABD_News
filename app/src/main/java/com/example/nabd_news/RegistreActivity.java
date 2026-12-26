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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.model.AuthResponse;
import com.example.nabd_news.model.RegisterRequest;
import com.example.nabd_news.utils.FieldErrors;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            FieldErrors.show(tilEmail, getString(R.string.error_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            FieldErrors.show(tilPassword, getString(R.string.error_short_password));
            return;
        }
        if (!password.equals(confirm)) {
            FieldErrors.show(tilConfirmPassword, getString(R.string.error_password_mismatch));
            return;
        }

        setLoading(true);

        // The backend identifies accounts by e-mail only: it has no field for the username
        ApiClient.getApiService().register(new RegisterRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                if (isFinishing() || isDestroyed()) return; // the user left the screen in the meantime
                setLoading(false);
                if (response.isSuccessful()) {
                    showSuccessDialog();
                } else if (response.code() == 400 || response.code() == 409) {
                    FieldErrors.show(tilEmail, getString(R.string.error_email_taken));
                } else {
                    Toast.makeText(RegistreActivity.this, R.string.error_register_failed, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                Toast.makeText(RegistreActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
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

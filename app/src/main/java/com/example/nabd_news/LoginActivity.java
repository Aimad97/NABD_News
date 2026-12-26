package com.example.nabd_news;

import android.content.Intent;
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
import com.example.nabd_news.model.LoginRequest;
import com.example.nabd_news.utils.FieldErrors;
import com.example.nabd_news.utils.SessionManager;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressLogin;
    private TextView tvGoToRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        // Already logged in from a previous session? Skip straight to the app.
        // This is the persistence requirement in action: the session survives
        // the app being closed and reopened.
        if (sessionManager.isLoggedIn()) {
            goToMain();
            return;
        }

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressLogin = findViewById(R.id.progressLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        FieldErrors.clearOnEdit(tilEmail, tilPassword);
        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegistreActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Input validation (cahier des charges: sécurité) ---
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            FieldErrors.show(tilEmail, getString(R.string.error_invalid_email));
            return;
        }
        if (password.length() < 6) {
            FieldErrors.show(tilPassword, getString(R.string.error_short_password));
            return;
        }

        setLoading(true);

        // --- Network call runs on a background thread (Retrofit/OkHttp handle
        // this via enqueue); the ProgressBar keeps the UI thread free. ---
        ApiClient.getApiService().login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                if (isFinishing() || isDestroyed()) return; // the user left the screen in the meantime
                setLoading(false);
                AuthResponse body = response.body();
                if (response.isSuccessful() && body != null && body.getAccessToken() != null) {
                    sessionManager.saveSession(body.getAccessToken(), email);
                    Toast.makeText(LoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();
                    goToMain();
                } else if (response.code() == 401) {
                    FieldErrors.show(tilPassword, getString(R.string.error_login_failed));
                } else {
                    Toast.makeText(LoginActivity.this, R.string.error_server, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                // --- Connection error handling (cahier des charges: réseau) ---
                Toast.makeText(LoginActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void goToMain() {
        // Explicit Intent, passing data to the next screen
        // (cahier des charges: Intent explicite + transmission de données)
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("username", sessionManager.getUsername());
        startActivity(intent);
        finish();
    }
}

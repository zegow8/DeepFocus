package com.example.pomodoroapp.ui.auth;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.User;
import com.example.pomodoroapp.utils.HashUtils;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginLink;
    private ImageView ivLogo;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        database = AppDatabase.getInstance(this);

        initViews();

        btnRegister.setOnClickListener(v -> performRegister());

        tvLoginLink.setOnClickListener(v -> finish());
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_register_username);
        etPassword = findViewById(R.id.et_register_password);
        etConfirmPassword = findViewById(R.id.et_register_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvLoginLink = findViewById(R.id.tv_login_link);
        ivLogo = findViewById(R.id.iv_logo);
    }

    private void performRegister() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Username tidak boleh kosong");
            return;
        }

        if (username.length() < 3) {
            etUsername.setError("Username minimal 3 karakter");
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password tidak boleh kosong");
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Password minimal 4 karakter");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak sama");
            return;
        }

        new RegisterTask(username, password).execute();
    }

    private class RegisterTask extends AsyncTask<Void, Void, Long> {
        private String username;
        private String password;

        public RegisterTask(String username, String password) {
            this.username = username;
            this.password = password;
        }

        @Override
        protected Long doInBackground(Void... voids) {
            User existingUser = database.userDao().getUserByUsername(username);
            if (existingUser != null) {
                return -1L;
            }

            String hashedPassword = HashUtils.sha256(password);
            User newUser = new User(username, hashedPassword, "default", true);
            return database.userDao().insert(newUser);
        }

        @Override
        protected void onPostExecute(Long userId) {
            if (userId == -1) {
                Toast.makeText(RegisterActivity.this, "Username sudah terdaftar!", Toast.LENGTH_SHORT).show();
            } else if (userId > 0) {
                Toast.makeText(RegisterActivity.this, "Registrasi berhasil! Silahkan login.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, "Registrasi gagal! Silahkan coba lagi.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
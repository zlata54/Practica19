package com.example.practica19;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {
    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;
    private SharedPreferences preferences;
    private Animation errorAnimation;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        preferences = getSharedPreferences(UserStaticInfo.APP_PREFERENCES, Context.MODE_PRIVATE);
        errorAnimation = AnimationUtils.loadAnimation(this, R.anim.empty_field);
        Init();
        LoadSavedUser();
    }

    private void Init() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();
        tabHost.addTab(tabHost.newTabSpec("signin").setIndicator(getString(R.string.signIn))
                .setContent(R.id.tabSignIn));
        tabHost.addTab(tabHost.newTabSpec("signup").setIndicator(getString(R.string.signUp))
                .setContent(R.id.tabSignUp));

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void LoadSavedUser() {
        LoginTextView.setText(preferences.getString(UserStaticInfo.LOGIN, ""));
        PasswordTextView.setText(preferences.getString(UserStaticInfo.PASSWORD, ""));
    }

    public void SignIn(View view) {
        if (!Transform.StringIsNotNull(getLogin()) || !Transform.StringIsNotNull(getPassword())) {
            AnimateEmpty(LoginTextView, PasswordTextView);
            Transform.Vibrate(this);
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
            return;
        }
        CheckSignInInfo();
    }

    private void CheckSignInInfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_SIGN_IN_INFO);
        ref.child(getLogin()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                Object savedPassword = snapshot.child(UserStaticInfo.PASSWORD).getValue();
                Object savedProfileId = snapshot.child(UserStaticInfo.PROFILE_ID).getValue();
                if (savedPassword != null && savedPassword.toString().equals(getPassword()) && savedProfileId != null) {
                    UserStaticInfo.profileId = savedProfileId.toString();
                    Transform.SaveUser(preferences, getLogin(), getPassword());
                    goNext(UserStaticInfo.profileId);
                } else CantSignIn();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SignActivity.this, "Ошибка Firebase: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goNext(String profileId) {
        UserStaticInfo.profileId = profileId;
        startActivity(new Intent(this, LoadedUserDataActivity.class));
    }

    private void CantSignIn() {
        Toast.makeText(this, R.string.WrongLoginMessage, Toast.LENGTH_SHORT).show();
        AnimateEmpty(LoginTextView, PasswordTextView);
    }

    public void SignUp(View view) {
        if (!Transform.StringIsNotNull(getNewLogin()) || !Transform.StringIsNotNull(getNewPassword())
                || !Transform.StringIsNotNull(getNewName()) || !Transform.StringIsNotNull(NewAgeTextView.getText().toString())
                || !Transform.StringIsNotNull(getNewState())) {
            AnimateEmpty(NewLoginTextView, NewPasswordTextView, NewNameTextView, NewAgeTextView, NewStateTextView);
            Transform.Vibrate(this);
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
            return;
        }
        if (getNewLogin().matches(".*[.#$\\[\\]/].*")) {
            NewLoginTextView.startAnimation(errorAnimation);
            Toast.makeText(this, "В логине нельзя использовать символы . # $ [ ] /", Toast.LENGTH_LONG).show();
            return;
        }
        int age = Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), -1);
        if (age < 0) {
            NewAgeTextView.startAnimation(errorAnimation);
            Toast.makeText(this, "Возраст должен быть числом", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference loginRef = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(getNewLogin());
        loginRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.child(UserStaticInfo.PASSWORD).exists()) {
                    Toast.makeText(SignActivity.this, R.string.UserExistMessage, Toast.LENGTH_SHORT).show();
                    NewLoginTextView.startAnimation(errorAnimation);
                    return;
                }
                FirebaseDatabase database = FirebaseDatabase.getInstance();
                String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();
                if (id == null) {
                    Toast.makeText(SignActivity.this, "Не удалось создать профиль", Toast.LENGTH_SHORT).show();
                    return;
                }
                Map<String, Object> updates = new HashMap<>();
                String loginPath = UserStaticInfo.USERS_SIGN_IN_INFO + "/" + getNewLogin();
                String profilePath = UserStaticInfo.USERS_PROFILE_INFO + "/" + id;
                updates.put(loginPath + "/" + UserStaticInfo.PASSWORD, getNewPassword());
                updates.put(loginPath + "/" + UserStaticInfo.PROFILE_ID, id);
                updates.put(profilePath + "/" + UserStaticInfo.AGE, age);
                updates.put(profilePath + "/" + UserStaticInfo.NAME, getNewName());
                updates.put(profilePath + "/" + UserStaticInfo.STATE, getNewState());
                database.getReference().updateChildren(updates).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        UserStaticInfo.profileId = id;
                        Toast.makeText(SignActivity.this, "Регистрация выполнена", Toast.LENGTH_SHORT).show();
                        goNext(id);
                    } else {
                        Toast.makeText(SignActivity.this, "Не удалось сохранить данные", Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SignActivity.this, "Ошибка Firebase: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void AnimateEmpty(EditText... fields) {
        for (EditText field : fields) if (!Transform.StringIsNotNull(field.getText().toString())) field.startAnimation(errorAnimation);
    }
    private String getLogin() { return LoginTextView.getText().toString().trim(); }
    private String getPassword() { return PasswordTextView.getText().toString(); }
    private String getNewLogin() { return NewLoginTextView.getText().toString().trim(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString(); }
    private String getNewName() { return NewNameTextView.getText().toString().trim(); }
    private String getNewState() { return NewStateTextView.getText().toString().trim(); }
}

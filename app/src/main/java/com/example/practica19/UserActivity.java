package com.example.practica19;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {
    private User activeUser;
    private EditText NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        int position = getIntent().getIntExtra(UserStaticInfo.POSITION, 0);
        if (position < 0 || position >= UserStaticInfo.users.size()) {
            finish();
            return;
        }

        activeUser = UserStaticInfo.users.get(position);
        Init();
        setUserInfo();
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
    }

    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
        AgeTextView.setText(String.valueOf(activeUser.getAge()));
    }

    public void Back(View view) {
        onBackPressed();
    }

    public void Save(View view) {
        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());

        String age = AgeTextView.getText().toString();
        activeUser.setAge(Transform.parseIntOrDefault(age, activeUser.getAge()));

        MainActivity.UpdateListAndUserPanel(activeUser);
        finish();
    }
}

package com.example.practica19;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private ListView listView;
    private Context context;
    private LayoutInflater layoutInflater;
    private UserListAdapter userListAdapter;

    private FrameLayout UserPanel;
    private TextView NameTextView, StateTextView, AgeTextView;

    private int positionActiveUser = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        instance = this;

        new UserStaticInfo();
        String signedName = getIntent().getStringExtra(UserStaticInfo.NAME);
        if (signedName != null) {
            boolean exists = false;
            for (User user : UserStaticInfo.users) if (user.getName().equals(signedName)) exists = true;
            if (!exists) UserStaticInfo.users.add(0, new User(signedName,
                    getIntent().getStringExtra(UserStaticInfo.STATE),
                    getIntent().getIntExtra(UserStaticInfo.AGE, 0), 1));
        }
        Init();
        UserVisibility(false);
    }

    private void Init() {
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    private void UserVisibility(boolean visible) {
        UserPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public void BackToList(View view) {
        UserVisibility(false);
    }

    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    private void GoToUserProfile(int position) {
        Intent intent = new Intent(this, UserActivity.class);
        intent.putExtra(UserStaticInfo.POSITION, position);
        startActivity(intent);
    }

    private void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    public static void UpdateListAndUserPanel(User user) {
        if (instance != null) {
            instance.userListAdapter.notifyDataSetChanged();
            instance.InitPanel(user);
        }
    }

    private static MainActivity instance;

    @Override
    protected void onResume() {
        super.onResume();
        instance = this;
        if (userListAdapter != null) userListAdapter.notifyDataSetChanged();
    }

    private class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return UserStaticInfo.users.size();
        }

        @Override
        public User getItem(int position) {
            return UserStaticInfo.users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = getItem(position);

            if (currentView == null) {
                currentView = layoutInflater.inflate(R.layout.item_user, parent, false);
            }

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            FrameLayout stateRound = currentView.findViewById(R.id.StateRound);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            switch (currentUser.getStateSignal()) {
                case 0:
                    stateRound.setBackgroundResource(R.drawable.back_offline);
                    break;
                case 1:
                    stateRound.setBackgroundResource(R.drawable.back_online);
                    break;
                case 2:
                    stateRound.setBackgroundResource(R.drawable.back_departed);
                    break;
                default:
                    stateRound.setBackgroundResource(R.drawable.back_offline);
                    break;
            }

            currentView.setOnClickListener(v -> {
                positionActiveUser = position;
                InitPanel(getItem(position));
                UserVisibility(true);
            });

            return currentView;
        }
    }
}

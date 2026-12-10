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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private ListView listView;
    private Context context;
    private LayoutInflater layoutInflater;
    private UserListAdapter userListAdapter;

    private FrameLayout UserPanel;
    private TextView NameTextView, StateTextView, AgeTextView;

    private int positionActiveUser = 0;
    private ValueEventListener profilesListener;
    private DatabaseReference profilesReference;
    private final Map<String, ValueEventListener> messagesListeners = new HashMap<>();
    private final Map<String, ValueEventListener> readListeners = new HashMap<>();
    private final Map<String, DataSnapshot> messagesSnapshots = new HashMap<>();
    private final Map<String, Long> readTimestamps = new HashMap<>();
    private final Map<String, DatabaseReference> messagesReferences = new HashMap<>();
    private final Map<String, DatabaseReference> readReferences = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        instance = this;

        String signedName = getIntent().getStringExtra(UserStaticInfo.NAME);
        if (signedName != null) {
            currentName = signedName;
            currentState = getIntent().getStringExtra(UserStaticInfo.STATE);
            currentAge = getIntent().getIntExtra(UserStaticInfo.AGE, 0);
        }

        Init();
        UserVisibility(false);
        LoadUsers();
    }

    private String currentName;
    private String currentState;
    private int currentAge;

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

    private void LoadUsers() {
        profilesReference = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_PROFILE_INFO);
        profilesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserStaticInfo.users.clear();
                clearUnreadListeners();
                for (DataSnapshot item : snapshot.getChildren()) {
                    String profileId = item.getKey();
                    if (profileId == null || profileId.equals(UserStaticInfo.profileId)) continue;
                    String name = item.child(UserStaticInfo.NAME).getValue(String.class);
                    String state = item.child(UserStaticInfo.STATE).getValue(String.class);
                    Long ageValue = item.child(UserStaticInfo.AGE).getValue(Long.class);
                    if (name == null) name = "Пользователь";
                    if (state == null) state = "Статус не указан";
                    int age = ageValue == null ? 0 : ageValue.intValue();
                    User user = new User(name, state, age, 1, profileId);
                    UserStaticInfo.users.add(user);
                    attachUnreadListeners(user);
                }
                userListAdapter.notifyDataSetChanged();
                if (UserStaticInfo.users.isEmpty()) UserVisibility(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        profilesReference.addValueEventListener(profilesListener);
    }

    private String getChatId(String firstId, String secondId) {
        return firstId.compareTo(secondId) < 0
                ? firstId + "_" + secondId
                : secondId + "_" + firstId;
    }

    private void attachUnreadListeners(User user) {
        String chatId = getChatId(UserStaticInfo.profileId, user.getProfileId());
        DatabaseReference chatReference = FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.CHATS).child(chatId);
        DatabaseReference messagesReference = chatReference.child(UserStaticInfo.MESSAGES);
        DatabaseReference readReference = chatReference.child(UserStaticInfo.PARTICIPANTS)
                .child(UserStaticInfo.profileId).child(UserStaticInfo.LAST_READ_TIMESTAMP);

        ValueEventListener messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messagesSnapshots.put(user.getProfileId(), snapshot);
                updateUnreadCount(user);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };

        ValueEventListener readListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Long timestamp = snapshot.getValue(Long.class);
                readTimestamps.put(user.getProfileId(), timestamp == null ? 0L : timestamp);
                updateUnreadCount(user);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };

        messagesReferences.put(user.getProfileId(), messagesReference);
        readReferences.put(user.getProfileId(), readReference);
        messagesListeners.put(user.getProfileId(), messagesListener);
        readListeners.put(user.getProfileId(), readListener);
        messagesReference.addValueEventListener(messagesListener);
        readReference.addValueEventListener(readListener);
    }

    private void updateUnreadCount(User user) {
        DataSnapshot messages = messagesSnapshots.get(user.getProfileId());
        long lastRead = readTimestamps.containsKey(user.getProfileId())
                ? readTimestamps.get(user.getProfileId()) : 0L;
        int count = 0;
        if (messages != null) {
            for (DataSnapshot message : messages.getChildren()) {
                String senderId = message.child(UserStaticInfo.SENDER_ID).getValue(String.class);
                Long timestamp = message.child(UserStaticInfo.TIMESTAMP).getValue(Long.class);
                if (senderId != null && !senderId.equals(UserStaticInfo.profileId)
                        && timestamp != null && timestamp > lastRead) {
                    count++;
                }
            }
        }
        user.setUnreadCount(count);
        if (userListAdapter != null) userListAdapter.notifyDataSetChanged();
    }

    private void clearUnreadListeners() {
        for (Map.Entry<String, ValueEventListener> entry : messagesListeners.entrySet()) {
            DatabaseReference reference = messagesReferences.get(entry.getKey());
            if (reference != null) reference.removeEventListener(entry.getValue());
        }
        for (Map.Entry<String, ValueEventListener> entry : readListeners.entrySet()) {
            DatabaseReference reference = readReferences.get(entry.getKey());
            if (reference != null) reference.removeEventListener(entry.getValue());
        }
        messagesListeners.clear();
        readListeners.clear();
        messagesReferences.clear();
        readReferences.clear();
        messagesSnapshots.clear();
        readTimestamps.clear();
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

    public void OpenChat(View view) {
        if (positionActiveUser < 0 || positionActiveUser >= UserStaticInfo.users.size()) return;
        User user = UserStaticInfo.users.get(positionActiveUser);
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_USER_ID, user.getProfileId());
        intent.putExtra(ChatActivity.EXTRA_USER_NAME, user.getName());
        startActivity(intent);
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

    @Override
    protected void onDestroy() {
        clearUnreadListeners();
        if (profilesReference != null && profilesListener != null) {
            profilesReference.removeEventListener(profilesListener);
        }
        if (instance == this) instance = null;
        super.onDestroy();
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
            TextView unreadView = currentView.findViewById(R.id.UnreadCount);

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

            int unreadCount = currentUser.getUnreadCount();
            if (unreadCount > 0) {
                unreadView.setText(unreadCount > 99 ? "99+" : String.valueOf(unreadCount));
                unreadView.setVisibility(View.VISIBLE);
            } else {
                unreadView.setVisibility(View.GONE);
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

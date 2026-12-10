package com.example.practica19;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {
    public static final String EXTRA_USER_ID = "chatUserId";
    public static final String EXTRA_USER_NAME = "chatUserName";

    private String otherUserId;
    private String otherUserName;
    private String chatId;
    private DatabaseReference chatReference;
    private DatabaseReference messagesReference;
    private ValueEventListener messagesListener;
    private ListView messagesList;
    private EditText messageInput;
    private TextView titleView;
    private ArrayAdapter<String> adapter;
    private final ArrayList<String> messages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        otherUserId = getIntent().getStringExtra(EXTRA_USER_ID);
        otherUserName = getIntent().getStringExtra(EXTRA_USER_NAME);
        if (otherUserId == null || UserStaticInfo.profileId == null) {
            finish();
            return;
        }

        chatId = UserStaticInfo.profileId.compareTo(otherUserId) < 0
                ? UserStaticInfo.profileId + "_" + otherUserId
                : otherUserId + "_" + UserStaticInfo.profileId;

        titleView = findViewById(R.id.ChatTitle);
        messagesList = findViewById(R.id.MessagesList);
        messageInput = findViewById(R.id.MessageInput);
        titleView.setText(otherUserName == null ? "Диалог" : otherUserName);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, messages);
        messagesList.setAdapter(adapter);

        chatReference = FirebaseDatabase.getInstance().getReference(UserStaticInfo.CHATS).child(chatId);
        messagesReference = chatReference.child(UserStaticInfo.MESSAGES);
        initializeParticipants();
        listenMessages();
    }

    private void initializeParticipants() {
        DatabaseReference participants = chatReference.child(UserStaticInfo.PARTICIPANTS);
        participants.child(UserStaticInfo.profileId).child(UserStaticInfo.LAST_READ_TIMESTAMP)
                .setValue(ServerValue.TIMESTAMP);
        participants.child(otherUserId).child(UserStaticInfo.LAST_READ_TIMESTAMP)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            participants.child(otherUserId).child(UserStaticInfo.LAST_READ_TIMESTAMP).setValue(0);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    private void listenMessages() {
        messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    String senderId = item.child(UserStaticInfo.SENDER_ID).getValue(String.class);
                    String text = item.child(UserStaticInfo.MESSAGE_TEXT).getValue(String.class);
                    if (text == null) continue;
                    String senderName = UserStaticInfo.profileId.equals(senderId) ? "Вы" : otherUserName;
                    messages.add(senderName + ": " + text);
                }
                adapter.notifyDataSetChanged();
                if (!messages.isEmpty()) messagesList.setSelection(messages.size() - 1);
                chatReference.child(UserStaticInfo.PARTICIPANTS)
                        .child(UserStaticInfo.profileId)
                        .child(UserStaticInfo.LAST_READ_TIMESTAMP)
                        .setValue(ServerValue.TIMESTAMP);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this, "Не удалось загрузить сообщения", Toast.LENGTH_SHORT).show();
            }
        };
        messagesReference.addValueEventListener(messagesListener);
    }

    public void SendMessage(View view) {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String messageId = messagesReference.push().getKey();
        if (messageId == null) return;

        Map<String, Object> message = new HashMap<>();
        message.put(UserStaticInfo.SENDER_ID, UserStaticInfo.profileId);
        message.put(UserStaticInfo.MESSAGE_TEXT, text);
        message.put(UserStaticInfo.TIMESTAMP, ServerValue.TIMESTAMP);

        messagesReference.child(messageId).setValue(message).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                messageInput.setText("");
            } else {
                Toast.makeText(this, "Не удалось отправить сообщение", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void Back(View view) {
        finish();
    }

    @Override
    protected void onDestroy() {
        if (messagesReference != null && messagesListener != null) {
            messagesReference.removeEventListener(messagesListener);
        }
        super.onDestroy();
    }
}

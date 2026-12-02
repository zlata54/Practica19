package com.example.practica19;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoadedUserDataActivity extends AppCompatActivity {
    private MediaPlayer mPlayer;
    private boolean opened = false;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        if (mPlayer == null) {
            mPlayer = MediaPlayer.create(this, R.raw.noise);
            if (mPlayer != null) { mPlayer.setVolume(0.2f, 0.2f); mPlayer.setLooping(true); mPlayer.start(); }
        }
        new Handler(Looper.getMainLooper()).postDelayed(this::LoadProfile, 1800);
    }

    private void LoadProfile() {
        if (opened || UserStaticInfo.profileId == null) return;
        FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(UserStaticInfo.profileId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (opened) return;
                opened = true;
                String name = snapshot.child(UserStaticInfo.NAME).getValue(String.class);
                String state = snapshot.child(UserStaticInfo.STATE).getValue(String.class);
                Integer age = snapshot.child(UserStaticInfo.AGE).getValue(Integer.class);
                if (name == null) name = "Пользователь";
                if (state == null) state = "Статус не указан";
                Intent intent = new Intent(LoadedUserDataActivity.this, MainActivity.class);
                intent.putExtra(UserStaticInfo.NAME, name);
                intent.putExtra(UserStaticInfo.STATE, state);
                intent.putExtra(UserStaticInfo.AGE, age == null ? 0 : age);
                startActivity(intent);
                finish();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoadedUserDataActivity.this, "Не удалось загрузить профиль: " + error.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    @Override protected void onStart() { super.onStart(); if (mPlayer != null && !mPlayer.isPlaying()) mPlayer.start(); }
    @Override protected void onPause() { super.onPause(); if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause(); }
    @Override protected void onStop() { super.onStop(); if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause(); }
    @Override protected void onDestroy() { super.onDestroy(); if (mPlayer != null) { mPlayer.release(); mPlayer = null; } }
}

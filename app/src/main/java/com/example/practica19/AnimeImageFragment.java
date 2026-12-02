package com.example.practica19;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AnimeImageFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_anime_image, container, false);
        ImageView image = view.findViewById(R.id.imageForLoaded);
        Animation animation = AnimationUtils.loadAnimation(requireContext(), R.anim.logo_rotate_animation);
        image.startAnimation(animation);
        return view;
    }
}

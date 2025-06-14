package com.example.newsapp;

import com.google.firebase.auth.FirebaseAuth;

public class Utils {
    public static String getCurrentUserUid() {
        return FirebaseAuth.getInstance().getCurrentUser().getUid();
    }
}
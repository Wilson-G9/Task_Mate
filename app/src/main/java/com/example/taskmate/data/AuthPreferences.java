package com.example.taskmate.data;

import android.content.Context;
import android.content.SharedPreferences;
public class AuthPreferences {
    private static final String PREF = "auth_prefs";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_USER_ID = "user_id";

    public static void save(Context c, String accessToken, String userId){
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                .putString(KEY_ACCESS, accessToken)
                .putString(KEY_USER_ID, userId)
                .apply();
    }

    public static String token(Context c){
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_ACCESS, null);
    }

    public static String userId(Context c){
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY_USER_ID, null);
    }

    public static void logout(Context c){
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply();
    }
}

package it.saimao.maodatecounter;

import android.content.Context;
import android.content.SharedPreferences;

/*
Shared Preference
a : apple
b : ball
 */
public class MiniDatabase {

    public static final String KEY_MALE = "male";
    public static final String KEY_MALE_IMG = "male-picture";
    public static final String KEY_FEMALE = "female";
    public static final String KEY_FEMALE_IMG = "female-picture";
    public static final String KEY_START_DATE = "start-date";
    public static final String KEY_BACKGROUND_IMG = "background-image";
    public static void saveData(Context context, String key, String value) {
        SharedPreferences pref = context.getSharedPreferences("date-counter", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString(key, value);
        editor.apply();
    }

    public static String getData(Context context, String key) {
        SharedPreferences pref = context.getSharedPreferences("date-counter", Context.MODE_PRIVATE);
        String data = pref.getString(key, key);
        return data;
    }
}

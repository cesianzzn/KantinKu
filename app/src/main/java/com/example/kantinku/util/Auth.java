package com.example.kantinku.util;

import android.content.Context;
import android.content.Intent;

import com.example.kantinku.MainActivity;
import com.example.kantinku.StaffActivity;
import com.example.kantinku.model.User;

/** University email rules and role-based home screen. */
public final class Auth {
    public static final String STUDENT_DOMAIN = "@student.president.ac.id";
    public static final String STAFF_DOMAIN = "@president.ac.id";

    public static boolean isUniversityEmail(String email) {
        return email.endsWith(STUDENT_DOMAIN) || email.endsWith(STAFF_DOMAIN);
    }

    public static boolean matchesRole(String email, String role) {
        return email.endsWith("Student".equals(role) ? STUDENT_DOMAIN : STAFF_DOMAIN);
    }

    public static Intent home(Context c, User u) {
        boolean staff = u != null && "Staff".equals(u.role);
        return new Intent(c, staff ? StaffActivity.class : MainActivity.class);
    }
}

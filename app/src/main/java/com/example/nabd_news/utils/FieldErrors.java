package com.example.nabd_news.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

/**
 * Validation messages shown under a Material text field.
 * EditText.setError() would draw its icon on top of the "show password" button, and
 * unlike it, TextInputLayout.setError() does not clear itself while the user types.
 */
public final class FieldErrors {

    private FieldErrors() {}

    /** Shows the message under the field and moves the focus to it. */
    public static void show(TextInputLayout field, String message) {
        field.setError(message);
        field.requestFocus();
    }

    /** Removes the message as soon as the user edits the field. */
    public static void clearOnEdit(TextInputLayout... fields) {
        for (TextInputLayout field : fields) {
            EditText input = field.getEditText();
            if (input == null) continue;
            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    field.setError(null);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }
}

package com.example.pr7zauchivanieslov.ui

import android.app.Activity
import android.widget.Toast

fun Activity.showMessage(message: UiMessage) {
    Toast.makeText(this, message.text, Toast.LENGTH_SHORT).show()
}

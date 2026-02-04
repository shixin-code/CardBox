package com.freeme.cardbox.ui

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.freeme.cardbox.ui.theme.CardBoxTheme

@Composable
fun Greeting(name: String) {
    Text(text = "Hello $name!")
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CardBoxTheme {
        Surface {
            Greeting("Android")
        }
    }
}

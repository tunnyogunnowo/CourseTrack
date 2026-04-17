package com.example.coursetrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.coursetrack.navigation.CourseTrackNavGraph
import com.example.coursetrack.ui.theme.CourseTrackTheme
import com.example.coursetrack.ui.theme.ThemePreference

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CourseTrackTheme(darkTheme = ThemePreference.isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CourseTrackNavGraph()
                }
            }
        }
    }
}

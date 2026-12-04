package com.example.gameanimation

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var gestureDetector: GestureDetector
    private lateinit var button: Button
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        button=findViewById(R.id.button)

        gestureDetector= GestureDetector(this,GestureListener())
        val layout=findViewById<ConstraintLayout>(R.id.mainLayout)
        layout.setOnTouchListener {_,event ->
            gestureDetector.onTouchEvent(event)
            true
        }

        button.setOnClickListener {
            var intent= Intent(this, FlappyBird::class.java)
            startActivity(intent)
        }

    }

    inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if(e1==null) return false
            val diffx=e2.x-e1.x
            val diffy=e2.y-e1.y
            if(kotlin.math.abs(diffx)>kotlin.math.abs(diffy)){
                if(diffx>0){
                    startActivity(Intent(this@MainActivity, FlappyBird::class.java))
                    return true
                }
            }
            return false
        }
    }
}
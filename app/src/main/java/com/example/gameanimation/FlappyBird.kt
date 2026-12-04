package com.example.gameanimation

import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.random.Random

class FlappyBird : AppCompatActivity() {

    private lateinit var bird: ImageView
    private lateinit var scoreText: TextView
    private lateinit var livesText: TextView
    private lateinit var startButton: Button
    private lateinit var restartButton: Button
    private lateinit var arrow: ImageView
    private val blocks = mutableListOf<View>()

    private var birdY = 0f
    private var velocity = 0f
    private val gravity = 3f
    private val jumpForce = -35f

    private val blockSpeed = 15f
    private var score = 0
    private var lives = 3
    private var screenHeight = 0
    private var screenWidth = 0

    private var gameRunning = false

    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            if (gameRunning) {
                updateGame()
                handler.postDelayed(this, 30)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_flappy_bird)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.game)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bird = findViewById(R.id.bird)
        scoreText = findViewById(R.id.scoreText)
        livesText = findViewById(R.id.livesText)
        startButton = findViewById(R.id.startButton)
        restartButton = findViewById(R.id.restartButton)
        arrow = findViewById(R.id.imageView6)

        arrow.setOnClickListener {
            finish()
        }

        blocks.add(findViewById(R.id.block1))
        blocks.add(findViewById(R.id.block2))
        blocks.add(findViewById(R.id.block3))

        screenHeight = resources.displayMetrics.heightPixels
        screenWidth = resources.displayMetrics.widthPixels


        startButton.setOnClickListener {
            startButton.visibility = View.GONE
            restartButton.visibility = View.GONE
            startGame()
        }


        restartButton.setOnClickListener {
            restartButton.visibility = View.GONE
            startButton.visibility = View.GONE
            startGame()
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (gameRunning && event?.action == MotionEvent.ACTION_DOWN) {
            velocity = jumpForce
        }
        return true
    }

    private fun startGame() {
        score = 0
        lives = 3
        updateScore()
        updateLives()

        for (block in blocks) {
            block.visibility = View.VISIBLE
        }

        gameRunning = true
        restartRound()

        handler.post(gameLoop)
    }

    private fun updateGame() {
        velocity += gravity
        birdY += velocity
        bird.y = birdY

        for (block in blocks) {
            block.x -= blockSpeed

            if (block.x < -block.width) {
                block.x = screenWidth.toFloat() + 200f
                block.y = Random.nextInt(200, screenHeight - 400).toFloat()
                score++
                updateScore()
            }
        }
        checkCollision()
    }

    private fun restartRound() {
        birdY = screenHeight / 2f
        velocity = 0f
        bird.y = birdY

        var startX = screenWidth
        for (block in blocks) {
            block.x = startX.toFloat()
            block.y = Random.nextInt(200, screenHeight - 400).toFloat()
            startX += 600
        }
    }

    private fun updateScore() {
        scoreText.text = "Score: $score"
    }

    private fun updateLives() {
        livesText.text = "Lives: $lives"
    }

    private fun endGame() {
        gameRunning = false
        handler.removeCallbacks(gameLoop)
        scoreText.text = "Game Over, Score: $score!"


        restartButton.visibility = View.VISIBLE
        startButton.visibility = View.GONE
    }

    private fun checkCollision() {
        //ete kpnuma kubiknerin
        val birdRect = Rect(
            bird.x.toInt() + 30,
            bird.y.toInt() + 30,
            (bird.x + bird.width - 30).toInt(),
            (bird.y + bird.height - 30).toInt()
        )

        for (block in blocks) {
            val blockRect = Rect(
                block.x.toInt() + 35,
                block.y.toInt() + 35,
                (block.x + block.width - 15).toInt(),
                (block.y + block.height - 15).toInt()
            )

            if (Rect.intersects(birdRect, blockRect)) {
                lives--
                updateLives()
                if (lives <= 0) {
                    endGame()
                } else {
                    restartRound()
                }
                return
            }
        }

        // ete kpnuma getnin
        if (bird.y + bird.height > screenHeight || bird.y<0) {
            lives--
            updateLives()
            if (lives <= 0) {
                endGame()
            } else {
                restartRound()
            }
        }
    }
}

package com.example.gesturedetection

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.GestureDetector
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gestureText: TextView
    private lateinit var downX: TextView
    private lateinit var downY: TextView
    private lateinit var moveX: TextView
    private lateinit var moveY: TextView
    private lateinit var upX: TextView
    private lateinit var upY: TextView
    private lateinit var velocityX: TextView
    private lateinit var velocityY: TextView

    private lateinit var gestureArea: FrameLayout
    private lateinit var gestureDetector: GestureDetector
    private var velocityTracker: VelocityTracker? = null

    private val recentGestures = ArrayList<String>()

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gestureText = findViewById(R.id.gesture_text)
        downX = findViewById(R.id.down_x)
        downY = findViewById(R.id.down_y)
        moveX = findViewById(R.id.move_x)
        moveY = findViewById(R.id.move_y)
        upX = findViewById(R.id.up_x)
        upY = findViewById(R.id.up_y)
        velocityX = findViewById(R.id.velocity_x)
        velocityY = findViewById(R.id.velocity_y)
        gestureArea = findViewById(R.id.gesture_area)

        gestureText.text = "Последние жесты:"

        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean {
                updateGestures("onDown")
                return true
            }
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                updateGestures("onFling")
                return true
            }
            override fun onLongPress(e: MotionEvent) {
                updateGestures("onLongPress")
            }
            override fun onShowPress(event: MotionEvent) {
                updateGestures("onShowPress")
            }
            override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
                updateGestures("onScroll")
                return true
            }
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                updateGestures("onSingleTapUp")
                return true
            }
            override fun onDoubleTap(e: MotionEvent): Boolean {
                updateGestures("onDoubleTap")
                return true
            }
            override fun onDoubleTapEvent(event: MotionEvent): Boolean
            {
               updateGestures("OnDoubleTapEvent")
                return true
            }
            override fun onSingleTapConfirmed(event: MotionEvent):
                    Boolean {
                updateGestures("onSingleTapConfirmed")
                return true
            }
        })

        gestureArea.setOnTouchListener { _, event ->
            handleTouch(event)
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    @SuppressLint("SetTextI18n")
    private fun updateGestures(gesture: String) {
        recentGestures.add(gesture)
        if (recentGestures.size > 15) {
            recentGestures.removeAt(0)
        }
        gestureText.text = "Recently gestures:\n" + recentGestures.joinToString("\n")
    }

    @SuppressLint("SetTextI18n")
    private fun handleTouch(event: MotionEvent) {
        val x = event.x.toInt().toString()
        val y = event.y.toInt().toString()
        val index = event.actionIndex
        val pointerId = event.getPointerId(index)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (velocityTracker == null) velocityTracker = VelocityTracker.obtain() else velocityTracker?.clear()
                velocityTracker?.addMovement(event)
                downX.text = "Down X: $x"
                downY.text = "Down Y: $y"
            }

            MotionEvent.ACTION_MOVE -> {
                velocityTracker?.addMovement(event)
                velocityTracker?.computeCurrentVelocity(1000)
                velocityX.text = "Velocity X: ${velocityTracker?.getXVelocity(pointerId)?.toInt()}"
                velocityY.text = "Velocity Y: ${velocityTracker?.getYVelocity(pointerId)?.toInt()}"
                moveX.text = "Move X: $x"
                moveY.text = "Move Y: $y"
                upX.text = "Up X:"
                upY.text = "Up Y:"
            }

            MotionEvent.ACTION_UP -> {
                upX.text = "Up X: $x"
                upY.text = "Up Y: $y"
                moveX.text = "Move X:"
                moveY.text = "Move Y:"
                velocityTracker?.recycle()
                velocityTracker = null
            }

            MotionEvent.ACTION_CANCEL -> {
                velocityTracker?.recycle()
                velocityTracker = null
            }
        }
    }
}
package kr.co.telecons.taxi_passenger_android

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.ViewTreeObserver
import android.view.animation.LinearInterpolator
import androidx.core.content.res.ResourcesCompat
import kr.co.telecons.mapsdk.MzwMapMarker2

class RippleMarkerSample(context: Context, attrs: AttributeSet? = null): MzwMapMarker2(context, attrs) {
    private var rippleRadius = 0f
    private var maxRippleRadius = 0f
    private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private lateinit var rippleAnimator: ValueAnimator

    init {
        // Ripple 페인트 설정
        ripplePaint.style = Paint.Style.FILL_AND_STROKE
        viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                startRippleAnimation()
                viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        })
    }

    override fun onDraw(canvas: Canvas) {
        // 배경에 원 그리기
        canvas.drawCircle((width / 2).toFloat(), (height / 2).toFloat(), rippleRadius, ripplePaint)
        super.onDraw(canvas)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // View가 추가되었을 때 애니메이션을 시작
        startRippleAnimation()
    }

    private fun startRippleAnimation() {
        // 최대 리플 반경 계산
        maxRippleRadius = width.coerceAtLeast(height).toFloat()

        rippleAnimator = ValueAnimator.ofFloat(0f, maxRippleRadius)
        rippleAnimator.apply {
            duration = 1000 // 애니메이션 지속 시간 설정 (1초)
            interpolator = LinearInterpolator() // 선형 보간 사용
            repeatCount = ValueAnimator.INFINITE // 무한 반복 설정
            addUpdateListener { animator ->
                rippleRadius = animator.animatedValue as Float
                // 투명도를 조정하여 색상이 연해지도록 함
                val alpha = (255 * (1 - rippleRadius / maxRippleRadius)).toInt()
                ripplePaint.color = ResourcesCompat.getColor(resources, android.R.color.holo_blue_light, null)
                ripplePaint.alpha = alpha
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        rippleAnimator.cancel() // 뷰가 제거될 때 애니메이션 중지
    }
}
package com.aark.novaai
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.min
class OrbView @JvmOverloads constructor(c: Context, a: AttributeSet? = null) : View(c, a) {
 private val p = Paint(Paint.ANTI_ALIAS_FLAG)
 private var phase = 0f
 private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
  duration = 4200; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
  addUpdateListener { phase = it.animatedValue as Float; invalidate() }
 }
 init { anim.start() }
 override fun onDraw(canvas: Canvas) {
  super.onDraw(canvas); val x = width/2f; val y = height/2f; val r = min(width*.31f, height*.40f)
  p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = 0x6600D7E8.toInt()
  canvas.drawCircle(x,y,r*(1f+.035f*kotlin.math.sin(phase*6.28f)),p)
  p.strokeWidth = 1.4f; p.color = 0xCC00D7E8.toInt()
  canvas.drawArc(RectF(x-r*1.18f,y-r*1.18f,x+r*1.18f,y+r*1.18f),phase*360f,230f,false,p)
  p.color = 0x889A7BFF.toInt()
  canvas.drawArc(RectF(x-r*1.32f,y-r*1.32f,x+r*1.32f,y+r*1.32f),-phase*250f,115f,false,p)
  p.style = Paint.Style.FILL; p.color = 0x3300D7E8; canvas.drawCircle(x,y,r*.8f,p)
  p.color = 0xFF00D7E8.toInt(); canvas.drawCircle(x,y,r*.22f,p)
  p.color = 0xFFEAFBFF.toInt(); canvas.drawCircle(x,y,r*.08f,p)
  for (i in 0..7) { val a=phase*6.28f+i*.785f; canvas.drawCircle(x+kotlin.math.cos(a)*r*1.13f,y+kotlin.math.sin(a)*r*1.13f,2.5f,p) }
 }
 override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
}

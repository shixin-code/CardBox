package com.freeme.cardbox.ui.card

import android.graphics.Canvas
import android.widget.EdgeEffect
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import androidx.recyclerview.widget.RecyclerView

/**
 * 实现阻尼回弹效果的 EdgeEffectFactory
 */
class BounceEdgeEffectFactory : RecyclerView.EdgeEffectFactory() {

    override fun createEdgeEffect(view: RecyclerView, direction: Int): EdgeEffect {
        return object : EdgeEffect(view.context) {

            // 弹性动画
            private val springAnim = SpringAnimation(view, DynamicAnimation.TRANSLATION_Y)
                .setSpring(
                    SpringForce()
                        .setFinalPosition(0f)
                        .setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY)
                        .setStiffness(SpringForce.STIFFNESS_LOW)
                )

            override fun onPull(deltaDistance: Float, displacement: Float) {
                super.onPull(deltaDistance, displacement)
                handlePull(deltaDistance)
            }

            override fun onPull(deltaDistance: Float) {
                super.onPull(deltaDistance)
                handlePull(deltaDistance)
            }

            private fun handlePull(deltaDistance: Float) {
                // 根据拉动距离改变 translationY
                val sign = if (direction == DIRECTION_BOTTOM) -1 else 1
                val translationDelta = sign * view.width * deltaDistance * 0.2f
                view.translationY += translationDelta
                springAnim.cancel()
            }

            override fun onRelease() {
                super.onRelease()
                // 释放时启动回弹动画
                if (view.translationY != 0f) {
                    springAnim.start()
                }
            }

            override fun onAbsorb(velocity: Int) {
                super.onAbsorb(velocity)
                // 惯性到达边界时启动回弹动画
                val sign = if (direction == DIRECTION_BOTTOM) -1 else 1
                val translationVelocity = sign * velocity * 0.5f
                springAnim.setStartVelocity(translationVelocity).start()
            }

            override fun draw(canvas: Canvas?): Boolean {
                // 不绘制默认的边缘效果
                return false
            }

            override fun isFinished(): Boolean {
                return !springAnim.isRunning
            }
        }
    }
}

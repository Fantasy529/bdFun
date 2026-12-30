package com.aritxonly.bdfun

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Outline
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.lifecycleScope
import java.lang.ref.WeakReference
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec

private val Activity.secureWindow get() = window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
private val Activity.slideRoot get() = findViewById<FrameLayout>(android.R.id.content)
private val Activity.alive get() = !isFinishing && !isDestroyed

/** 只接管普通应用内启动。系统任务栈、带结果的启动和自带动画的入口由调用方负责。 */
internal fun BdFunActivity.launchSlide(intent: Intent, launch: (Intent, Boolean) -> Unit): Boolean {
    val component = intent.component ?: return false
    if (component.packageName != packageName || intent.flags != 0 || !alive || !hasWindowFocus() ||
        secureWindow || !AppGraph.settings.animationsEnabled || !android.animation.ValueAnimator.areAnimatorsEnabled()) return false
    val type = runCatching { classLoader.loadClass(component.className) }.getOrNull() ?: return false
    if (!BdFunActivity::class.java.isAssignableFrom(type) || MainActivity::class.java.isAssignableFrom(type)) return false
    val request = Intent(intent)
    captureOneTakeWindow(this) { image ->
        if (!alive || secureWindow || image == null) {
            image?.recycle()
            if (!isDestroyed) launch(request, false)
        } else {
            ActivitySlide.attach(this, request, image)
            launch(request, true)
        }
    }
    return true
}

private class SlideOrigin(source: BdFunActivity, val image: Bitmap) {
    val owner = WeakReference(source)
    val width = source.slideRoot.width
    val height = source.slideRoot.height
}

internal class ActivitySlide private constructor(private val activity: BdFunActivity, private val origin: SlideOrigin) {
    companion object {
        private const val EXTRA = "bdfun.activity.slide"
        private val pending = mutableMapOf<Long, SlideOrigin>()
        fun attach(source: BdFunActivity, intent: Intent, image: Bitmap) {
            val id = System.nanoTime()
            intent.putExtra(EXTRA, id)
            pending[id] = SlideOrigin(source, image)
            Handler(Looper.getMainLooper()).postDelayed({ pending.remove(id)?.image?.recycle() }, 4000)
        }
        fun consume(activity: BdFunActivity): ActivitySlide? {
            val id = activity.intent.getLongExtra(EXTRA, 0L)
            if (id == 0L) return null
            activity.intent.removeExtra(EXTRA)
            val origin = pending.remove(id) ?: return null
            if (activity.secureWindow) { origin.image.recycle(); return null }
            return ActivitySlide(activity, origin)
        }
    }

    private val root get() = activity.slideRoot
    private var layers: SlideLayers? = null
    private var animator: Job? = null
    private var fraction = 0f
    private var closing = false
    private var opened = false
    private var previewing = false
    private var captureId = 0
    private var capturing = false
    private var afterCapture: (() -> Unit)? = null
    private var foreground: Bitmap? = null

    fun open() {
        root.doOnPreDraw {
            if (!activity.alive || closing) return@doOnPreDraw
            val views = prepare() ?: return@doOnPreDraw
            fraction = 1f
            views.render(1f)
            settle(0f, NavMotion.Default.programmatic) { opened = true; reset() }
        }
    }

    private fun prepare(): SlideLayers? {
        if (activity.secureWindow || root.width != origin.width || root.height != origin.height) return null
        val page = root.getChildAt(0) ?: return null
        return layers ?: SlideLayers(root, page, origin.image).also { layers = it }
    }

    private fun reset() {
        layers?.remove()
        layers = null
        captureId++
        capturing = false
        afterCapture = null
        foreground?.recycle()
        foreground = null
    }

    fun preview(progress: Float) {
        if (!opened || closing || !AppGraph.settings.predictiveBackEnabled || !AppGraph.settings.animationsEnabled) return
        animator?.cancel()
        val views = prepare() ?: return
        // 请求复制上一帧（未位移的整页），手势期间仍显示真实页面并允许取消。
        if (!previewing && fraction == 0f) {
            val id = ++captureId
            capturing = true
            captureOneTakeWindow(activity) { image ->
                if (id != captureId) {
                    image?.recycle()
                } else {
                    capturing = false
                    val finish = afterCapture
                    afterCapture = null
                    if (finish != null) handOff(image, finish) else {
                        foreground?.recycle()
                        foreground = image
                    }
                }
            }
        }
        previewing = true
        fraction = progress.coerceIn(0f, 1f)
        views.render(fraction)
    }

    fun cancelPreview() {
        if (!previewing || closing) return
        previewing = false
        settle(0f, NavMotion.Default.cancel, ::reset)
    }

    fun close(finish: () -> Unit): Boolean {
        if (closing) return true
        if (!activity.hasWindowFocus() || !AppGraph.settings.animationsEnabled || prepare() == null) return false
        closing = true
        animator?.cancel()
        if (capturing) {
            afterCapture = finish
            return true
        }
        val image = foreground
        foreground = null
        if (opened && !previewing && fraction == 0f) {
            captureOneTakeWindow(activity) { handOff(it, finish) }
        } else handOff(image, finish)
        return true
    }

    private fun handOff(image: Bitmap?, finish: () -> Unit) {
        val motion = if (previewing) NavMotion.Default.commit else NavMotion.Default.programmatic
        val source = origin.owner.get()
        if (!activity.alive) { image?.recycle(); return }
        val parent = source?.takeIf { it.alive && it.taskId == activity.taskId && !it.secureWindow }?.slideRoot
        if (image == null || activity.secureWindow || source == null || parent == null || !parent.isAttachedToWindow ||
            parent.width != origin.width || parent.height != origin.height || parent.childCount != 1) {
            image?.recycle()
            settle(1f, motion, finish)
            return
        }
        // Overlay 不参与触摸分派。交接后由来源页持有动画，列表恢复焦点即可操作。
        val tail = SlideLayers(parent, parent.getChildAt(0), null, image)
        val start = fraction
        tail.render(start)
        source.lifecycleScope.launch(AndroidUiDispatcher.CurrentThread) {
            try {
                animateSlide(start, 1f, motion) { tail.render(it) }
            } finally {
                tail.remove()
                image.recycle()
            }
        }
        finish()
    }

    private fun settle(end: Float, motion: NavSettleSpec, done: () -> Unit) {
        animator?.cancel()
        animator = activity.lifecycleScope.launch(AndroidUiDispatcher.CurrentThread) {
            animateSlide(fraction, end, motion) { fraction = it; layers?.render(it) }
            done()
        }
    }

    fun dispose() {
        animator?.cancel()
        reset()
        origin.image.recycle()
    }
}

private suspend fun animateSlide(start: Float, end: Float, motion: NavSettleSpec, render: (Float) -> Unit) {
    val spec = when (motion) {
        is NavSettleSpec.Tween -> tween<Float>(motion.durationMillis, easing = motion.easing)
        is NavSettleSpec.Spring -> spring(motion.dampingRatio, motion.stiffness, .0025f)
    }
    animate(start, end, animationSpec = spec) { value, _ -> render(value) }
}

/** 同一套几何和压暗分别用于前台预览、来源页接管。 */
private class SlideLayers(
    private val host: FrameLayout, private val page: View, background: Bitmap?, foreground: Bitmap? = null,
) {
    private val rtl = host.layoutDirection == View.LAYOUT_DIRECTION_RTL
    private val live = foreground != null
    private val veil = View(host.context).apply { setBackgroundColor(android.graphics.Color.BLACK) }
    private val image = ImageView(host.context).apply {
        setImageBitmap(foreground ?: background)
        scaleType = ImageView.ScaleType.FIT_XY
    }
    private val front = if (live) image else page
    private val back = if (live) page else image
    private val previousOutline = front.outlineProvider
    private val previousClip = front.clipToOutline
    private val previousAlpha = back.alpha
    private val previousX = page.translationX

    init {
        val radius = host.rootWindowInsets.deviceCornerRadiusPx().takeIf { it > 0f }
            ?: 24f * host.resources.displayMetrics.density
        front.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                val extra = kotlin.math.ceil(radius).toInt()
                outline.setRoundRect(if (rtl) -extra else 0, 0, view.width + if (rtl) 0 else extra, view.height, radius)
            }
        }
        front.clipToOutline = true
        if (live) {
            host.overlay.add(veil)
            host.overlay.add(image)
        } else {
            host.addView(image, 0, FrameLayout.LayoutParams(-1, -1))
            host.addView(veil, 1, FrameLayout.LayoutParams(-1, -1))
        }
        for (view in listOf(image, veil)) {
            view.measure(View.MeasureSpec.makeMeasureSpec(host.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(host.height, View.MeasureSpec.EXACTLY))
            view.layout(0, 0, host.width, host.height)
        }
    }

    fun render(progress: Float) {
        val width = if (rtl) -host.width else host.width
        val transform = activitySlideTransform(progress)
        front.translationX = kotlin.math.round(width * transform.page)
        back.translationX = width * transform.backdrop
        back.alpha = previousAlpha * transform.alpha
        veil.alpha = transform.dim
    }

    fun remove() {
        front.outlineProvider = previousOutline
        front.clipToOutline = previousClip
        page.translationX = previousX
        back.alpha = previousAlpha
        if (live) {
            host.overlay.remove(image)
            host.overlay.remove(veil)
        } else {
            host.removeView(image)
            host.removeView(veil)
        }
        image.setImageDrawable(null)
    }
}

internal data class ActivitySlideTransform(val page: Float, val backdrop: Float, val alpha: Float, val dim: Float)
internal fun activitySlideTransform(progress: Float): ActivitySlideTransform {
    val p = progress.coerceIn(0f, 1f)
    return ActivitySlideTransform(p, -.25f + .25f * p, .9f + .1f * p, .5f * (1f - p))
}

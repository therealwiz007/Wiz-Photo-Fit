package com.wizlabs.photofit

import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizTheme
import com.wizlabs.photofit.ui.motion.LocalBackPeek
import com.wizlabs.photofit.ui.motion.MotionIdle
import com.wizlabs.photofit.ui.motion.ProvideWizMotion
import com.wizlabs.photofit.ui.motion.WizBackHandler
import com.wizlabs.photofit.ui.motion.WizMotion
import com.wizlabs.photofit.ui.motion.LocalWizFeel
import com.wizlabs.photofit.ui.motion.WizFeel
import com.wizlabs.photofit.ui.motion.WizSettings
import com.wizlabs.photofit.ui.motion.rememberMotionAllowed
import com.wizlabs.photofit.ui.motion.rememberWizFeel
import com.wizlabs.photofit.ui.components.S
import com.wizlabs.update.WizUpdate
import androidx.compose.runtime.CompositionLocalProvider
import com.wizlabs.photofit.ui.motion.backPeek
import com.wizlabs.photofit.ui.screens.AboutScreen
import com.wizlabs.photofit.ui.screens.HomeScreen

class MainActivity : ComponentActivity() {
    private var update: WizUpdate? = null
    private val feel by lazy { WizFeel(this) { window.decorView } }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        AdsSetup.debug = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        super.onCreate(savedInstanceState)
        S.init(this)
        WizSettings.load(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        val link = intent?.data?.toString()
        val route = intent?.getStringExtra(EXTRA_ROUTE)
        setContent {
            WizTheme {
                ProvideWizMotion {
                    val allowed = rememberMotionAllowed()
                    LaunchedEffect(allowed) { feel.reduceMotion = !allowed }
                    CompositionLocalProvider(LocalWizFeel provides feel) {
                        // Landscape cutouts: keep content out of the notch side (status/nav bars are handled per screen).
                        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))) {
                            App(link, route)
                        }
                    }
                }
            }
        }
        // Play update card (flexible, Home only) after the content is set.
        update = createWizUpdate(this)
        PhotoFitUi.hideCard = { update?.hideCard() }
    }

    override fun onResume() { super.onResume(); update?.onResume() }
    override fun onPause() { update?.onPause(); super.onPause() }
    /** The sound pool lives only while the app is visible. */
    override fun onStop() { feel.release(); super.onStop() }
    override fun onDestroy() { update?.onDestroy(); update = null; super.onDestroy() }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        // singleTask: a share link or a shortcut used while the app is open restarts the UI at the right screen
        if (intent.data != null || intent.hasExtra(EXTRA_ROUTE)) { setIntent(intent); recreate() }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) MotionIdle.onTouch()
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        /** Shortcut routing: `exams`, `compress`, `sizefix`, or `exam:<presetId>`. */
        const val EXTRA_ROUTE = "route"
    }
}

@Composable
private fun App(link: String?, route: String?) {
    val nav = remember { Nav() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { com.wizlabs.photofit.data.PresetRepo(ctx.applicationContext) }
    val feel = rememberWizFeel()
    var sizeSheet by remember { mutableStateOf(route == "sizefix") }
    var shareExam by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(link) { if (link != null && link.startsWith(com.wizlabs.photofit.data.ShareCode.LINK)) nav.push(Screen.Import(link)) }
    // Shortcuts (static + the dynamic "last exam"): open the right screen once.
    LaunchedEffect(route) {
        when {
            route == "exams" -> nav.push(Screen.ExamList)
            route == "compress" -> nav.push(Screen.Compress)
            route != null && route.startsWith("exam:") -> repo.find(route.removePrefix("exam:"))?.let { nav.push(Screen.ExamDetail(it.id)) }
        }
    }
    var intro by remember { mutableStateOf(!com.wizlabs.photofit.data.Recents.seenIntro(ctx)) }
    val peek = LocalBackPeek.current
    // Once the back transition has played, drop the peek so the next visit starts full size.
    LaunchedEffect(nav.top) { kotlinx.coroutines.delay(650); if (peek != null && !peek.dragging) peek.reset() }
    // The "Make both" run only lives while its screens are on the stack.
    LaunchedEffect(nav.top) {
        val t = nav.top
        if (com.wizlabs.photofit.data.Work.pairActive && t !is Screen.Editor && t !is Screen.PairNext && t != Screen.ResultPair) com.wizlabs.photofit.data.Work.endPair()
    }
    // The update card shows on the calm Home screen only (never in the Editor, Result, a sheet or the intro).
    PhotoFitUi.busy = nav.top != Screen.Home || sizeSheet || shareExam != null || intro
    LaunchedEffect(PhotoFitUi.busy) { if (PhotoFitUi.busy) PhotoFitUi.hideCard?.invoke() }
    WizBackHandler(nav.top.route, enabled = nav.canPop) {
        if (nav.top == Screen.Result) AdsSetup.resultExit(com.wizlabs.photofit.data.Work.savedUri != null) { nav.pop() } else nav.pop()
    }
    val goHome = { com.wizlabs.photofit.data.Work.endPair(); nav.popTo(Screen.Home) }

    if (intro) {
        WizBackHandler("intro", enabled = true) { com.wizlabs.photofit.data.Recents.setSeenIntro(ctx); intro = false }
        com.wizlabs.photofit.ui.screens.IntroGuide { com.wizlabs.photofit.data.Recents.setSeenIntro(ctx); intro = false }
        return
    }
    AnimatedContent(
        targetState = nav.top,
        transitionSpec = {
            val dir = if (nav.forward) 1 else -1
            (slideInHorizontally(tween(320, easing = WizMotion.Emphasized)) { dir * it * 12 / 100 } + fadeIn(tween(240))) togetherWith
                (slideOutHorizontally(tween(200)) { -dir * it / 12 } + fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.97f))
        },
        contentKey = { it.route },
        label = "screen",
        modifier = Modifier.fillMaxSize().background(Wiz.Bg),
    ) { s ->
        Box(Modifier.fillMaxSize().backPeek(s.route)) {
            when (s) {
                Screen.Home -> HomeScreen(repo, open = nav::push, onSizeFix = { sizeSheet = true }, onResume = { job ->
                    val p = repo.find(job.presetId)
                    if (p != null) {
                        com.wizlabs.photofit.data.Work.endPair(); com.wizlabs.photofit.data.Work.clearImages()
                        com.wizlabs.photofit.data.Work.preset = p; com.wizlabs.photofit.data.Work.partIndex = job.part
                        com.wizlabs.photofit.data.Work.sourceUri = android.net.Uri.parse(job.uri)
                        com.wizlabs.photofit.data.Work.resumeCrop = if (job.zoom > 0f && (job.cx != 0f || job.cy != 0f)) com.wizlabs.photofit.engine.CropState(job.cx, job.cy, job.zoom) else null
                        nav.push(Screen.Editor(p.id, job.part))
                    }
                })
                Screen.About -> AboutScreen(onBack = nav::pop, onShowIntro = { nav.pop(); intro = true }, onMoreApps = { nav.push(Screen.MoreApps) }, onPrivacy = { nav.push(Screen.Privacy) })
                Screen.Privacy -> com.wizlabs.photofit.ui.screens.PrivacyScreen(onBack = nav::pop)
                Screen.MoreApps -> com.wizlabs.photofit.ui.family.MoreWizAppsScreen(onBack = nav::pop)
                Screen.ExamList -> com.wizlabs.photofit.ui.screens.ExamListScreen(repo, nav::push, nav::pop)
                is Screen.ExamDetail -> com.wizlabs.photofit.ui.screens.ExamDetailScreen(repo, s.presetId, nav::push, nav::pop)
                is Screen.Editor -> com.wizlabs.photofit.ui.screens.EditorScreen(onDone = {
                    val w = com.wizlabs.photofit.data.Work
                    if (w.pairActive) { if (w.stashPairItem()) nav.replace(Screen.PairNext(w.preset?.id ?: "")) else nav.replace(Screen.ResultPair) }
                    else nav.replace(Screen.Result)
                }, onBack = nav::pop)
                is Screen.PairNext -> com.wizlabs.photofit.ui.screens.PairNextScreen(s.presetId,
                    onPicked = { idx -> nav.replace(Screen.Editor(s.presetId, idx)) },
                    onSkip = { nav.replace(Screen.ResultPair) }, onBack = nav::pop)
                Screen.ResultPair -> com.wizlabs.photofit.ui.screens.ResultPairScreen(
                    onFixSize = { sizeSheet = true }, onTellFriend = { shareExam = it }, onHome = goHome,
                    onBack = { com.wizlabs.photofit.data.Work.endPair(); nav.pop() })
                Screen.Result -> {
                    val next = com.wizlabs.photofit.data.Work.preset?.parts?.getOrNull(com.wizlabs.photofit.data.Work.partIndex + 1)
                    com.wizlabs.photofit.ui.screens.ResultScreen(
                        onNextPart = if (next != null) ({ nav.pop() }) else null,
                        onPrint = if (com.wizlabs.photofit.data.Work.preset?.group == com.wizlabs.photofit.data.IdPresets.GROUP || com.wizlabs.photofit.data.Work.part?.size?.phys != null) ({ nav.push(Screen.PrintSheet) }) else null,
                        onFixSize = { sizeSheet = true },
                        onTellFriend = { shareExam = com.wizlabs.photofit.data.Work.preset?.name ?: "" },
                        onHome = goHome,
                        onBack = { com.wizlabs.photofit.AdsSetup.resultExit(com.wizlabs.photofit.data.Work.savedUri != null) { nav.pop() } },
                    )
                }
                Screen.IdList -> com.wizlabs.photofit.ui.screens.IdListScreen(nav::push, nav::pop)
                Screen.PrintSheet -> com.wizlabs.photofit.ui.screens.PrintSheetScreen(nav::pop)
                Screen.Compress -> com.wizlabs.photofit.ui.screens.CompressScreen(onBack = nav::pop)
                Screen.Signature -> com.wizlabs.photofit.ui.screens.ExamDetailScreen(repo, com.wizlabs.photofit.ui.screens.GenericSignature.id, nav::push, nav::pop)
                Screen.Joiner -> com.wizlabs.photofit.ui.screens.JoinerScreen(onResult = { nav.push(Screen.Result) }, onBack = nav::pop)
                Screen.Saved -> com.wizlabs.photofit.ui.screens.SavedScreen(nav::pop)
                is Screen.Builder -> com.wizlabs.photofit.ui.screens.PresetBuilderScreen(repo, s.editId, s.copyFrom,
                    onSaved = { id -> nav.pop(); if (s.editId == null) nav.push(Screen.ExamDetail(id)) }, onBack = nav::pop)
                is Screen.Import -> com.wizlabs.photofit.ui.screens.ImportScreen(repo, s.code,
                    onAdded = { id -> nav.pop(); nav.push(Screen.ExamDetail(id)) }, onBack = nav::pop)
            }
        }
    }
    if (sizeSheet) com.wizlabs.photofit.ui.screens.SizeFixSheet(repo, open = nav::push, onDismiss = { sizeSheet = false }, onCompress = { nav.push(Screen.Compress) })
    shareExam?.let { com.wizlabs.photofit.ui.share.ShareCardSheet(it, onDismiss = { shareExam = null }) }
}

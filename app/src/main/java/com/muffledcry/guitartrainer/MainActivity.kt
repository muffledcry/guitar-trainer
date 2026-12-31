package com.muffledcry.guitartrainer

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.muffledcry.guitartrainer.audio.AndroidGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.GuitarTrainerDatabase
import com.muffledcry.guitartrainer.data.ProgressSnapshotMerger
import com.muffledcry.guitartrainer.data.RoomGuitarTrainerRepository
import com.muffledcry.guitartrainer.domain.RightHandStyle
import com.muffledcry.guitartrainer.ui.components.PracticeSheetPrinter
import com.muffledcry.guitartrainer.ui.screens.GuitarTrainerApp
import com.muffledcry.guitartrainer.ui.theme.GuitarTrainerTheme
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: GuitarTrainerViewModel by viewModels {
        val db = GuitarTrainerDatabase.getInstance(applicationContext)
        val repo = RoomGuitarTrainerRepository(
            db.lessonProgressDao(),
            db.practiceLogDao(),
            db.spacedRepetitionDao(),
            database = db,
            todaySessionDao = db.todaySessionDao(),
            personalSongCardDao = db.personalSongCardDao(),
        )
        val practicePreferences = applicationContext.getSharedPreferences("practice_preferences", MODE_PRIVATE)
        val initialStyle = RightHandStyle.entries.firstOrNull {
            it.name == practicePreferences.getString("right_hand_style", null)
        } ?: RightHandStyle.PICK
        val initialHighContrast = practicePreferences.getBoolean("high_contrast_enabled", false)
        GuitarTrainerViewModel.Factory(repo, AndroidGuitarAudioPlayer(),
            initialRightHandStyle = initialStyle,
            persistRightHandStyle = { style ->
                practicePreferences.edit().putString("right_hand_style", style.name).apply()
            },
            initialHighContrast = initialHighContrast,
            persistHighContrast = { enabled ->
                practicePreferences.edit().putBoolean("high_contrast_enabled", enabled).apply()
            },
        )
    }

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val json = viewModel.exportProgressJson()
            withContext(Dispatchers.IO) {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        val limit = ProgressSnapshotMerger.MAX_SNAPSHOT_BYTES
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            require(bytes.size() + count <= limit) { "Backup file exceeds the 2 MiB import limit." }
                            bytes.write(buffer, 0, count)
                        }
                        bytes.toByteArray().toString(Charsets.UTF_8)
                    }
                }
                if (!json.isNullOrBlank()) {
                    viewModel.importProgressJson(json)
                } else {
                    viewModel.reportSheetImportError("Backup file was empty.")
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                viewModel.reportSheetImportError(error.message ?: "Backup could not be read.")
            }
        }
    }

    private val importSheetLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            try {
                val content = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        val limit = 4 * 1024 * 1024
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            require(bytes.size() + count <= limit) { "Score exceeds the 4 MiB import limit." }
                            bytes.write(buffer, 0, count)
                        }
                        val raw = bytes.toByteArray()
                        require(!(raw.size >= 2 && raw[0] == 0x50.toByte() && raw[1] == 0x4b.toByte())) {
                            "Compressed MusicXML is not supported. Export uncompressed .musicxml first."
                        }
                        raw.toString(Charsets.UTF_8)
                    }
                }
                if (!content.isNullOrBlank()) {
                    val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Imported Sheet"
                    viewModel.importSheetMusicAsync(content, name)
                } else viewModel.reportSheetImportError("No score text could be read.")
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                viewModel.reportSheetImportError(error.message ?: "The score could not be read.")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }

        val foldingFlow = WindowInfoTracker.getOrCreate(this)
            .windowLayoutInfo(this)
            .map { info -> info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull() }

        setContent {
            val foldingFeature by foldingFlow.collectAsState(initial = null)
            val uiState by viewModel.uiState.collectAsState()
            GuitarTrainerTheme(highContrast = uiState.highContrastEnabled) {
                GuitarTrainerApp(
                    viewModel = viewModel,
                    foldingFeature = foldingFeature,
                    onPrintPracticeSheet = { title, subtitle, lines ->
                        PracticeSheetPrinter.printPracticeSheet(
                            activity = this@MainActivity,
                            title = title,
                            subtitle = subtitle,
                            lines = lines,
                        )
                    },
                    onExportProgress = { exportLauncher.launch("guitar_trainer_progress.json") },
                    onImportProgress = { importLauncher.launch(arrayOf("application/json")) },
                    onImportSheetFile = {
                        importSheetLauncher.launch(arrayOf("text/*", "application/xml", "application/vnd.recordare.musicxml+xml", "*/*"))
                    },
                    onOpenNewWindow = {
                        val intent = Intent(this@MainActivity, MainActivity::class.java).apply {
                            addFlags(
                                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                            )
                        }
                        startActivity(intent)
                    },
                )
            }
        }
    }

    override fun onStop() {
        // Distinguish temporary configuration changes (rotation, resize, fold) from real backgrounding.
        if (!isChangingConfigurations) {
            viewModel.onHostStop()
        }
        super.onStop()
    }

    override fun onProvideKeyboardShortcuts(
        data: MutableList<KeyboardShortcutGroup>?,
        menu: Menu?,
        deviceId: Int,
    ) {
        val group = KeyboardShortcutGroup(
            "Guitar Trainer",
            listOf(
                KeyboardShortcutInfo("Randomize Key & Position", KeyEvent.KEYCODE_R, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Play / Stop Audio", KeyEvent.KEYCODE_P, KeyEvent.META_CTRL_ON),
                KeyboardShortcutInfo("Keyboard Shortcuts", KeyEvent.KEYCODE_F1, 0),
                KeyboardShortcutInfo("Dismiss / Stop", KeyEvent.KEYCODE_ESCAPE, 0),
            )
        )
        data?.add(group)
    }
}

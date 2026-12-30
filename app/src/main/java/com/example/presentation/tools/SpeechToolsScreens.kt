package com.example.presentation.tools

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraEmptyState
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SignalEmerald
import java.util.Locale

@Composable
fun TextToSpeechScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("Welcome to NEXORA, your digital universe.") }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var ttsReady by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Initializing voice engine…") }
    var ttsRef by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale.getDefault())
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.US
                }
                ttsReady = true
                statusText = "Voice engine ready"
            } else {
                ttsReady = false
                statusText = "Voice engine unavailable on this device"
            }
        }
        ttsRef = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Text to Speech", subtitle = "Natural offline voice synthesis", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NeonStatusBadge(
                label = statusText,
                color = if (ttsReady) SignalEmerald else AlertCoral,
                icon = Icons.Rounded.GraphicEq
            )

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Enter text to speak") },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("tts_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(
                    onClick = { textInput = "Stay focused, stay curious, and keep building." },
                    label = { Text("Quote") }
                )
                SuggestionChip(
                    onClick = { textInput = "Reminder: review your pinned notes before tonight." },
                    label = { Text("Reminder") }
                )
            }

            NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Speed: ${"%.1f".format(speechRate)}x", style = MaterialTheme.typography.titleSmall)
                Slider(value = speechRate, onValueChange = { speechRate = it }, valueRange = 0.5f..2.0f)
                Spacer(Modifier.height(6.dp))
                Text("Pitch: ${"%.1f".format(pitch)}x", style = MaterialTheme.typography.titleSmall)
                Slider(value = pitch, onValueChange = { pitch = it }, valueRange = 0.5f..2.0f)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { ttsRef?.stop() },
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Stop")
                }
                NexoraGradientButton(
                    text = "Speak",
                    icon = Icons.Rounded.GraphicEq,
                    enabled = ttsReady && textInput.isNotBlank(),
                    onClick = {
                        ttsRef?.setSpeechRate(speechRate)
                        ttsRef?.setPitch(pitch)
                        ttsRef?.speak(textInput, TextToSpeech.QUEUE_FLUSH, null, "nexora_tts_utt")
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "tts_speak_button"
                )
            }
        }
    }
}

@Composable
fun SpeechToTextScreen(
    onSaveToNote: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var listening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Tap Start Listening to dictate") }

    val recognizerAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    val speechRecognizer = remember {
        if (recognizerAvailable) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                statusMessage = "Listening… speak clearly"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                statusMessage = "Processing audio…"
            }
            override fun onError(error: Int) {
                listening = false
                statusMessage = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Try again."
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                    else -> "Recognition paused. Tap to retry."
                }
            }
            override fun onResults(results: Bundle?) {
                listening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull().orEmpty()
                if (top.isNotBlank()) {
                    transcript = if (transcript.isBlank()) top else "$transcript $top"
                    statusMessage = "Captured successfully"
                } else {
                    statusMessage = "Nothing recognized"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    statusMessage = "Hearing: \"$partial\""
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Speech to Text", subtitle = "On-device live dictation", onBack = onBack)

        if (!hasMicPermission) {
            NexoraEmptyState(
                icon = Icons.Rounded.Mic,
                title = "Microphone Permission Needed",
                description = "Grant microphone access to transcribe your voice directly into text or notes.",
                actionText = "Allow Microphone",
                onAction = { permLauncher.launch(Manifest.permission.RECORD_AUDIO) }
            )
        } else if (!recognizerAvailable) {
            NexoraEmptyState(
                icon = Icons.Rounded.MicOff,
                title = "Speech Service Unavailable",
                description = "This device does not currently provide an Android speech recognition engine."
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NeonStatusBadge(
                    label = statusMessage,
                    color = if (listening) NeonMagenta else ElectricCyan,
                    icon = if (listening) Icons.Rounded.Mic else Icons.Rounded.GraphicEq
                )

                NexoraGlassCard(
                    borderColor = if (listening) NeonMagenta.copy(alpha = 0.6f) else CosmicViolet.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = transcript,
                        onValueChange = { transcript = it },
                        placeholder = { Text("Your transcribed speech will appear here…") },
                        minLines = 6,
                        maxLines = 12,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("stt_transcript")
                    )
                }

                NexoraGradientButton(
                    text = if (listening) "Stop Listening" else "Start Listening",
                    icon = if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    onClick = {
                        if (listening) {
                            speechRecognizer?.stopListening()
                            listening = false
                        } else {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            }
                            runCatching {
                                speechRecognizer?.startListening(intent)
                                listening = true
                            }.onFailure {
                                listening = false
                                statusMessage = "Could not start recognizer."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "stt_toggle_button"
                )

                if (transcript.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Transcript", transcript))
                                Toast.makeText(context, "Copied transcript", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                        Button(
                            onClick = {
                                onSaveToNote(transcript)
                                Toast.makeText(context, "Saved to Notes!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Note")
                        }
                    }
                }
            }
        }
    }
}

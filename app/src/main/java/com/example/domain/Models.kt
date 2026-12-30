package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonIndigo
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PulseAmber
import com.example.ui.theme.SignalEmerald

enum class ToolType(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String
) {
    CALCULATOR("calculator", "Calculator", "Fast daily arithmetic", "Math", Icons.Rounded.Calculate, ElectricCyan, "tool/calculator"),
    SCIENTIFIC_CALC("sci_calculator", "Scientific Calc", "Trig, logs & powers", "Math", Icons.Rounded.Functions, NeonIndigo, "tool/sci_calculator"),
    QR_GENERATOR("qr_generator", "QR Generator", "Create shareable codes", "Utility", Icons.Rounded.QrCode2, CosmicViolet, "tool/qr_generator"),
    QR_SCANNER("qr_scanner", "QR Scanner", "Live camera decoding", "Utility", Icons.Rounded.QrCodeScanner, ElectricBlue, "tool/qr_scanner"),
    NOTES("notes", "Notes", "Pin, search & organize", "Productivity", Icons.Rounded.EditNote, SignalEmerald, "tool/notes"),
    TODO("todo", "To-Do List", "Priorities & tracking", "Productivity", Icons.AutoMirrored.Rounded.FormatListBulleted, PulseAmber, "tool/todo"),
    STOPWATCH("stopwatch", "Stopwatch", "Lap times & precision", "Time", Icons.Rounded.Timer, ElectricCyan, "tool/stopwatch"),
    TIMER("timer", "Timer", "Countdown with alerts", "Time", Icons.Rounded.HourglassTop, NeonMagenta, "tool/timer"),
    UNIT_CONVERTER("unit_converter", "Unit Converter", "8 real unit categories", "Math", Icons.Rounded.SwapHoriz, ElectricBlue, "tool/unit_converter"),
    PASSWORD_GEN("password_gen", "Password Gen", "Crypto-strong keys", "Security", Icons.Rounded.Password, SignalEmerald, "tool/password_gen"),
    TEXT_TO_SPEECH("tts", "Text to Speech", "Natural voice playback", "Voice", Icons.Rounded.GraphicEq, CosmicViolet, "tool/tts"),
    SPEECH_TO_TEXT("stt", "Speech to Text", "Live mic dictation", "Voice", Icons.Rounded.Mic, NeonMagenta, "tool/stt"),
    WORD_COUNTER("word_counter", "Word Counter", "Stats & reading time", "Text", Icons.Rounded.TextFields, PulseAmber, "tool/word_counter"),
    AGE_CALCULATOR("age_calculator", "Age Calculator", "Exact age & countdown", "Math", Icons.Rounded.CalendarMonth, NeonIndigo, "tool/age_calculator"),
    PERCENTAGE_CALC("percentage_calc", "Percentage", "Discounts & deltas", "Math", Icons.Rounded.Percent, ElectricCyan, "tool/percentage_calc");

    companion object {
        fun fromId(id: String): ToolType? = entries.firstOrNull { it.id == id }
    }
}

enum class DiscoverCategory(val label: String) {
    ALL("All"),
    TECHNOLOGY("Technology"),
    EDUCATION("Education"),
    SCIENCE("Science"),
    ENTERTAINMENT("Entertainment"),
    GAMING("Gaming"),
    PRODUCTIVITY("Productivity"),
    INTERESTING_FACTS("Interesting Facts"),
    TRENDING("Trending Topics")
}

data class DiscoverItem(
    val id: String,
    val title: String,
    val summary: String,
    val details: String,
    val category: DiscoverCategory,
    val readMinutes: Int,
    val tag: String,
    val accent: Color,
    val aiPrompt: String
)

data class MotivationalQuote(
    val text: String,
    val author: String
)

object NexoraCatalog {
    val quotes = listOf(
        MotivationalQuote("The future belongs to those who build it with curiosity and discipline.", "NEXORA Daily"),
        MotivationalQuote("Small, focused steps compound into extraordinary breakthroughs.", "NEXORA Daily"),
        MotivationalQuote("Simplicity is the highest form of sophistication in engineering and life.", "Leonardo da Vinci"),
        MotivationalQuote("Clarity precedes mastery. Write your ideas down, then execute.", "NEXORA Daily"),
        MotivationalQuote("Every expert was once a beginner who refused to stop experimenting.", "NEXORA Daily"),
        MotivationalQuote("Protect your attention — it is the fuel behind deep creative work.", "NEXORA Daily"),
        MotivationalQuote("Design with empathy, build with precision, ship with purpose.", "NEXORA Daily")
    )

    fun quoteForToday(): MotivationalQuote {
        val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        return quotes[day % quotes.size]
    }

    val discoverItems = listOf(
        DiscoverItem(
            id = "tech_edge_ai",
            title = "On-Device Intelligence Reshapes Mobile Apps",
            summary = "Hybrid architectures pair local speed with cloud reasoning for private, responsive tools.",
            details = "Modern mobile apps increasingly combine deterministic local compute—like fast offline databases, camera decoding, and sensor fusion—with attested cloud models for reasoning and drafting. The result is instant response for everyday tasks with seamless depth whenever you connect.",
            category = DiscoverCategory.TECHNOLOGY,
            readMinutes = 4,
            tag = "AI & Mobile",
            accent = ElectricCyan,
            aiPrompt = "Explain how hybrid on-device and cloud AI architectures work in modern Android apps."
        ),
        DiscoverItem(
            id = "tech_solid_state",
            title = "Solid-State Batteries Enter Next Testing Phase",
            summary = "Higher energy density and rapid charging promise major leaps for wearables and EVs.",
            details = "By replacing liquid electrolytes with ceramic or polymer solids, next-generation batteries improve thermal stability and reduce degradation over thousands of charge cycles. Researchers are currently optimizing manufacturing yield at scale.",
            category = DiscoverCategory.TECHNOLOGY,
            readMinutes = 5,
            tag = "Hardware",
            accent = ElectricBlue,
            aiPrompt = "Compare solid-state batteries with lithium-ion batteries in simple bullet points."
        ),
        DiscoverItem(
            id = "edu_active_recall",
            title = "Active Recall Beats Passive Re-Reading",
            summary = "Testing yourself early strengthens memory pathways far more efficiently than highlighting.",
            details = "Cognitive science shows that retrieving information from memory forces the brain to reconstruct concepts, which dramatically improves long-term retention. Pair spaced repetition intervals with brief self-quizzes for the fastest gains.",
            category = DiscoverCategory.EDUCATION,
            readMinutes = 3,
            tag = "Learning Science",
            accent = SignalEmerald,
            aiPrompt = "Create a 5-day active recall study plan for learning a new programming language."
        ),
        DiscoverItem(
            id = "edu_feynman",
            title = "The Feynman Technique for Hard Subjects",
            summary = "Explain complex ideas in plain language to instantly reveal hidden knowledge gaps.",
            details = "Choose a topic, teach it out loud as if speaking to a curious student, and note every moment you hesitate or reach for jargon. Return to the source material, simplify again, and turn the result into a concise note.",
            category = DiscoverCategory.EDUCATION,
            readMinutes = 3,
            tag = "Study Method",
            accent = CosmicViolet,
            aiPrompt = "Help me learn recursion using the Feynman Technique."
        ),
        DiscoverItem(
            id = "sci_jwst",
            title = "Deep-Space Infrared Mapping Reveals Early Galaxies",
            summary = "Telescopes peer billions of years back to watch the first cosmic nurseries ignite.",
            details = "As the universe expands, ultraviolet and visible light from ancient stars stretches into infrared wavelengths. Modern infrared arrays filter thermal noise so astronomers can analyze exoplanet atmospheres and distant galaxy evolution.",
            category = DiscoverCategory.SCIENCE,
            readMinutes = 5,
            tag = "Astrophysics",
            accent = NeonIndigo,
            aiPrompt = "Summarize the most exciting exoplanet discoveries made by infrared space telescopes."
        ),
        DiscoverItem(
            id = "sci_crispr",
            title = "Precision Gene Editing Moves Toward Targeted Therapies",
            summary = "Base editing enables single-letter DNA corrections with fewer unintended cuts.",
            details = "Unlike first-generation molecular scissors that snip both strands of DNA, base and prime editors chemically convert or rewrite specific sequences. Ongoing clinical trials focus on inherited blood and metabolic disorders.",
            category = DiscoverCategory.SCIENCE,
            readMinutes = 4,
            tag = "Biotech",
            accent = NeonMagenta,
            aiPrompt = "Explain the difference between CRISPR-Cas9 and base editing simply."
        ),
        DiscoverItem(
            id = "ent_spatial_audio",
            title = "Spatial Audio Changes How We Experience Sound",
            summary = "Object-based mixing places instruments and dialogue in a 3D hemisphere around listeners.",
            details = "Instead of binding audio strictly to left and right stereo channels, spatial mixes track sound coordinates dynamically. Head-tracking sensors subtly shift the stage as you move, deepening immersion for films and concerts.",
            category = DiscoverCategory.ENTERTAINMENT,
            readMinutes = 3,
            tag = "Audio Tech",
            accent = NeonMagenta,
            aiPrompt = "How does spatial audio differ from traditional stereo and surround sound?"
        ),
        DiscoverItem(
            id = "game_ray_tracing",
            title = "Real-Time Ray Tracing Hits Handheld Devices",
            summary = "Hardware-accelerated lighting brings realistic reflections to mobile worlds.",
            details = "Mobile GPUs now integrate dedicated intersection units and AI upscalers to trace light bounces while staying within tight thermal budgets. Developers combine baked global illumination with selective ray-traced reflections for crisp 60fps visuals.",
            category = DiscoverCategory.GAMING,
            readMinutes = 4,
            tag = "Graphics",
            accent = ElectricCyan,
            aiPrompt = "Explain how ray tracing and upscaling work together in modern games."
        ),
        DiscoverItem(
            id = "prod_time_blocking",
            title = "Time Blocking for Deep, Uninterrupted Focus",
            summary = "Assigning every priority a calendar slot eliminates constant context switching.",
            details = "Instead of staring at a sprawling to-do list, cluster similar shallow tasks into a single batch and protect two 60–90 minute deep-work blocks every morning. Pair each block with NEXORA's built-in Timer for crisp momentum.",
            category = DiscoverCategory.PRODUCTIVITY,
            readMinutes = 3,
            tag = "Focus",
            accent = PulseAmber,
            aiPrompt = "Design a balanced daily time-blocked schedule for a student or developer."
        ),
        DiscoverItem(
            id = "fact_octopuses",
            title = "Octopuses Have Three Hearts and Blue Blood",
            summary = "Copper-rich hemocyanin carries oxygen efficiently in icy deep-ocean waters.",
            details = "Two branchial hearts pump blood through the gills while a central systemic heart circulates it through the body. Because copper binds oxygen well in low-oxygen cold environments, octopus blood glows distinctly blue.",
            category = DiscoverCategory.INTERESTING_FACTS,
            readMinutes = 2,
            tag = "Biology Fact",
            accent = SignalEmerald,
            aiPrompt = "Share 5 astonishing deep-sea marine biology facts."
        ),
        DiscoverItem(
            id = "fact_venus_day",
            title = "A Day on Venus Lasts Longer Than Its Year",
            summary = "Slow retrograde rotation creates one of the solar system's strangest clocks.",
            details = "Venus takes roughly 243 Earth days to rotate once on its axis—spinning backward compared to most planets—while completing an orbit around the Sun in just 225 Earth days.",
            category = DiscoverCategory.INTERESTING_FACTS,
            readMinutes = 2,
            tag = "Space Fact",
            accent = ElectricBlue,
            aiPrompt = "Tell me 5 mind-bending facts about planetary orbits in our solar system."
        ),
        DiscoverItem(
            id = "trend_minimal_tech",
            title = "Calm Computing & Digital Minimalism Gain Momentum",
            summary = "Users are trading cluttered notification feeds for unified, intentional workspaces.",
            details = "The trending shift in personal software emphasizes unified hubs, dark glass aesthetics that reduce eye strain, offline-first reliability, and quiet notification budgets that respect human focus.",
            category = DiscoverCategory.TRENDING,
            readMinutes = 4,
            tag = "Trending",
            accent = CosmicViolet,
            aiPrompt = "Give me practical tips to simplify my digital workspace and reduce screen fatigue."
        )
    )

    val quickAiIcon: ImageVector = Icons.Rounded.AutoAwesome
}

package com.inkwell.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
enum class Language(val label: String) {
    System("System"),
    English("English"),
    Khmer("ខ្មែរ")
}

/**
 * Every user-facing string in the app passes through [tr]: the English text is
 * the key, and [KH] holds the Khmer wording. Keeping the pair together means a
 * screen reads naturally in the code and a translator only has to fill in one
 * file — no string ids to hunt down, and no way to reference a missing key.
 *
 * Language is picked from the Setting, falling back to the device language.
 */
object Lang {
    /**
     * Set from the notebook options before the UI is composed. Backed by a
     * snapshot state so every screen that called [t] redraws when it changes.
     */
    var mode: Language by mutableStateOf(Language.System)

    fun khmer(): Boolean = when (mode) {
        Language.English -> false
        Language.Khmer -> true
        Language.System -> Locale.getDefault().language == "km"
    }

    /** Numbers in Khmer still read better with Western digits. */
    fun t(en: String): String = if (khmer()) KH[en] ?: en else en

    val translated: Int get() = KH.size

    private val KH: Map<String, String> = mapOf(
        // ---- library
        "Books" to "សៀវភៅ",
        "New book" to "សៀវភៅថ្មី",
        "Untitled book" to "សៀវភៅគ្មានឈ្មោះ",
        "Untitled chapter" to "ជំពូកគ្មានឈ្មោះ",
        "Start a book" to "ចាប់ផ្ដើមសៀវភៅ",
        "Every story starts with one chapter." to "រឿងរ៉ាវទាំងអស់ចាប់ផ្ដើមពីជំពូកមួយ។",
        "Title" to "ចំណងជើង",
        "Author" to "អ្នកនិពន្ធ",
        "Optional" to "មិនចាំបាច់",
        "Create" to "បង្កើត",
        "Cancel" to "បោះបង់",
        "Save" to "រក្សាទុក",
        "Done" to "រួចរាល់",
        "Delete" to "លុប",
        "Rename" to "ប្ដូរឈ្មោះ",
        "Open" to "បើក",

        // ---- book
        "Chapters" to "ជំពូក",
        "New chapter" to "ជំពូកថ្មី",
        "words" to "ពាក្យ",
        "chapter" to "ជំពូក",
        "chapters" to "ជំពូក",
        "Move up" to "ផ្លាស់ឡើងលើ",
        "Move down" to "ផ្លាស់ចុះក្រោម",
        "Book options" to "ជម្រើសសៀវភៅ",
        "Set a word goal" to "កំណត់គោលដៅពាក្យ",
        "Goal" to "គោលដៅ",
        "No goal" to "គ្មានគោលដៅ",
        "Delete book" to "លុបសៀវភៅ",
        "Delete this book and all its chapters?" to "លុបសៀវភៅនេះ និងជំពូកទាំងអស់របស់វា?",
        "This cannot be undone." to "មិនអាចត្រឡប់វិញបានទេ។",

        // ---- writing
        "Write" to "សរសេរ",
        "Chapter title" to "ចំណងជើងជំពូក",
        "Start writing…" to "ចាប់ផ្ដើមសរសេរ…",
        "Focus mode" to "របៀបផ្ដោតអារម្មណ៍",
        "Leave focus" to "ចាកចេញពីការផ្ដោត",
        "Saved" to "បានរក្សាទុក",
        "Saving…" to "កំពុងរក្សាទុក…",
        "Back" to "ត្រឡប់",
        "Read time" to "ពេលអាន",
        "min" to "នាទី",

        // ---- history and export
        "History" to "ប្រវត្តិ",
        "Snapshots" to "ច្បាប់ចម្លង",
        "Take a snapshot" to "ថតច្បាប់ចម្លង",
        "No snapshots yet." to "មិនមានច្បាប់ចម្លងទេ។",
        "Restore this version" to "ស្ដារកំណែនេះ",
        "Restore" to "ស្ដារ",
        "Restoring replaces the chapter text. A snapshot of the current text is kept first." to
            "ការស្ដារនឹងជំនួសអត្ថបទជំពូក។ ច្បាប់ចម្លងនៃអត្ថបទបច្ចុប្បន្នត្រូវបានរក្សាទុកជាមុន។",
        "Export" to "នាំចេញ",
        "Export book" to "នាំចេញសៀវភៅ",
        "Export chapter" to "នាំចេញជំពូក",
        "Plain text" to "អត្ថបទធម្មតា",
        "Markdown" to "ម៉ាកដាវន៍",
        "Exported" to "បាននាំចេញ",
        "Couldn’t export" to "មិនអាចនាំចេញបានទេ",

        // ---- settings
        "Settings" to "ការកំណត់",
        "Language" to "ភាសា",
        "Appearance" to "រូបរាង",
        "System" to "តាមឧបករណ៍",
        "Light" to "ភ្លឺ",
        "Dark" to "ងងឹត",
        "English" to "អង់គ្លេស",
        "Khmer" to "ខ្មែរ",
        "Daily goal" to "គោលដៅប្រចាំថ្ងៃ",
        "About" to "អំពី",
        "Overview" to "ទូទៅ",
        "Writing" to "ការសរសេរ",
        "Text size" to "ទំហំអក្សរ",
        "Line spacing" to "ចន្លោះបន្ទាត់",
        "Auto-snapshot" to "ថតចម្លងស្វ័យប្រវត្តិ",
        "Keep the screen awake" to "រក្សាអេក្រង់ឱ្យភ្លឺ",
        "Hide the toolbar while typing" to "លាក់របារឧបករណ៍ពេលសរសេរ",
        "Theme" to "ផ្ទៃមុខ",
        "Reduce motion" to "បន្ថយចលនា",
        "Your words" to "ពាក្យរបស់អ្នក",
        "Back up everything" to "បម្រុងទុកទាំងអស់",
        "Restore from a backup" to "ស្តារពីឯកសារបម្រុង",
        "Clear snapshots" to "លុបចម្លងចាស់",
        "Delete every book" to "លុបសៀវភៅទាំងអស់",
        "What's new" to "អ្វីថ្មី",
        "Privacy" to "ឯកជនភាព",
        "Licences" to "អាជ្ញាបណ្ណ",
        "Share Inkwell" to "ចែករំលែក Inkwell",
        "Open source" to "កូដបើកចំហ",
        "Small" to "តូច",
        "Default" to "ធម្មតា",
        "Large" to "ធំ",
        "Larger" to "ធំបំផុត",
        "Tight" to "ណែន",
        "Normal" to "ធម្មតា",
        "Airy" to "រលាស់",
        "Off" to "បិទ",
        "System" to "តាមប្រព័ន្ធ",
        "Always" to "ជានិច្ច",
        "Reduced" to "បន្ថយ",
        "Bible" to "ព្រះគម្ពីរ",
        "Relations" to "ទំនាក់ទំនង",
        "Add relation" to "បន្ថែមទំនាក់ទំនង",
        "From" to "ពី",
        "To" to "ទៅ",
        "Kind" to "ប្រភេទ",
        "parent of" to "ឪពុកម្តាយនៃ",
        "sibling of" to "បងប្អូននៃ",
        "married to" to "រៀបការជាមួយ",
        "lover of" to "ស្នេហានៃ",
        "friend of" to "មិត្តនៃ",
        "rival of" to "គូប្រកួតនៃ",
        "mentor of" to "គ្រូនៃ",
        "related to" to "ទាក់ទងនឹង",
        "Timeline" to "កាលប្បវត្តិ",
        "Plot" to "ដំណើររឿង",
        "Map" to "ផែនទី",
        "Extras" to "តួរង",
        "Props" to "វត្ថុ",
        "Themes" to "ប្រធានបទ",
        "Events" to "ព្រឹត្តិការណ៍",
        "Add event" to "បន្ថែមព្រឹត្តិការណ៍",
        "New prop" to "វត្ថុថ្មី",
        "New theme" to "ប្រធានបទថ្មី",
        "When" to "ពេលណា",
        "Statement" to "សេចក្តីថ្លែង",
        "Chapter" to "ជំពូក",
        "Extra" to "តួរង",
        "Plot arc" to "ខ្សែដំណើររឿង",
        "Drag a pin to place it." to "អូសម្គាល់ដើម្បីដាក់ទីតាំង។",
        "Synopsis" to "សេចក្តីសង្ខេប",
        "What is this book about?" to "តើសៀវភៅនេះនិយាយអំពីអ្វី?",
        "Continue writing" to "បន្តសរសេរ",
        "Read time" to "ពេលអាន",
        "min" to "នាទី",
        "Label" to "ស្លាក",
        "None" to "គ្មាន",
        "Outline" to "គ្រោង",
        "Characters" to "តួអង្គ",
        "Places" to "ទីកន្លែង",
        "New character" to "តួអង្គថ្មី",
        "New place" to "ទីកន្លែងថ្មី",
        "Character" to "តួអង្គ",
        "Place" to "ទីកន្លែង",
        "Name" to "ឈ្មោះ",
        "Role" to "តួនាទី",
        "One line" to "មួយបន្ទាត់",
        "No characters yet." to "មិនមានតួអង្គទេ។",
        "What happens in this chapter?" to "មានអ្វីកើតឡើងក្នុងជំពូកនេះ?",
        "Find & replace" to "ស្វែងរក និងជំនួស",
        "Find" to "ស្វែងរក",
        "Replace with" to "ជំនួសដោយ",
        "Replace all" to "ជំនួសទាំងអស់",
        "Match case" to "ប្រកាន់អក្សរធំតូច",
        "replaced" to "បានជំនួស",
        "done" to "រួចរាល់",
        "Draft" to "សេចក្ដីព្រាង",
        "Revised" to "កែសម្រួល",
        "Done" to "រួចរាល់",
        "Offline. No account. Your words stay on this device." to
            "ដំណើរការក្រៅបណ្ដាញ។ គ្មានគណនី។ ពាក្យរបស់អ្នកនៅលើឧបករណ៍នេះ។"
    )
}

/** Shorthand at the call sites: `tr("Notes")`. */
fun tr(en: String): String = Lang.t(en)

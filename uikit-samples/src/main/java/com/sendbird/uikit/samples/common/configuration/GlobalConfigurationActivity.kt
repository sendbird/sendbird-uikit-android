package com.sendbird.uikit.samples.common.configuration

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.widget.addTextChangedListener
import com.google.android.material.tabs.TabLayout
import com.sendbird.uikit.SendbirdUIKit
import com.sendbird.uikit.model.DialogListItem
import com.sendbird.uikit.modules.components.StateHeaderComponent
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.extensions.getDrawable
import com.sendbird.uikit.samples.common.extensions.setInsetMargin
import com.sendbird.uikit.samples.databinding.ActivityGlobalConfigurationBinding
import com.sendbird.uikit.samples.utils.toDp
import com.sendbird.uikit.utils.DialogUtils

/** A draft editor: opening or changing a control does not mutate UIKit until Save is selected. */
class GlobalConfigurationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGlobalConfigurationBinding
    private lateinit var saved: Map<String, String>
    private lateinit var draft: MutableMap<String, String>
    private lateinit var savedOverrides: Map<String, String>
    private var resetPending = false
    private var category: ConfigCategory? = null
    private var section = ConfigSection.GENERAL
    private var query = ""
    private var rebuildingTabs = false
    private val dark get() = SendbirdUIKit.isDarkMode()
    private val primaryTextColor get() = color(if (dark) R.color.ondark_text_high_emphasis else R.color.onlight_text_high_emphasis)
    private val secondary get() = color(if (dark) R.color.ondark_text_mid_emphasis else R.color.onlight_text_mid_emphasis)
    private val accent get() = color(if (dark) R.color.primary_light else R.color.primary_main)
    private val background get() = color(if (dark) R.color.background_600 else R.color.background_50)
    private val divider get() = color(if (dark) R.color.background_400 else R.color.background_100)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(SendbirdUIKit.getDefaultThemeMode().resId)
        binding = ActivityGlobalConfigurationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.setInsetMargin(window)
        binding.root.setBackgroundColor(background)
        savedOverrides = readState(savedInstanceState, "savedOverrides") ?: GlobalConfigStore.load()
        resetPending = savedInstanceState?.getBoolean("resetPending") ?: false
        saved = GlobalConfigOptions.snapshot() + readState(savedInstanceState, "saved").orEmpty()
        draft = (saved + readState(savedInstanceState, "draft").orEmpty()).toMutableMap()
        category = ConfigCategory.values().find { it.name == savedInstanceState?.getString("category") }
        section = ConfigSection.values().find { it.name == savedInstanceState?.getString("section") } ?: ConfigSection.GENERAL
        query = savedInstanceState?.getString("query").orEmpty()
        binding.search.setText(query)
        binding.search.setTextColor(primaryTextColor)
        binding.search.setHintTextColor(secondary)
        binding.search.background = rounded(divider)
        binding.search.addTextChangedListener {
            query = it?.toString().orEmpty()
            renderContent()
        }
        binding.tabs.setTabTextColors(secondary, accent)
        binding.tabs.setSelectedTabIndicatorColor(accent)
        binding.tabs.setBackgroundColor(background)
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (!rebuildingTabs) {
                    section = tab.tag as ConfigSection
                    renderContent()
                    binding.scroll.scrollTo(0, 0)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        binding.footerDivider.setBackgroundColor(divider)
        binding.reset.setTextColor(accent)
        binding.reset.setOnClickListener { confirmReset() }
        binding.changeSummary.setTextColor(secondary)
        binding.discard.setTextColor(accent)
        binding.discard.setOnClickListener {
            draft = saved.toMutableMap()
            resetPending = false
            renderContent()
        }
        binding.save.setOnClickListener { saveChanges() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = navigateBack()
        })
        renderPage()
    }

    private fun renderPage() {
        binding.header.removeAllViews()
        val header = StateHeaderComponent()
        header.params.title = getString(category?.title ?: R.string.config_title)
        header.params.leftButtonIcon = getDrawable(R.drawable.icon_arrow_left, 0)
        header.params.leftButtonIconTint = ColorStateList.valueOf(accent)
        header.params.setUseRightButton(false)
        binding.header.addView(header.onCreateView(this, layoutInflater, binding.header, null))
        header.setOnLeftButtonClickListener { navigateBack() }
        binding.search.visibility = if (category == null) View.VISIBLE else View.GONE
        rebuildingTabs = true
        binding.tabs.removeAllTabs()
        val sections = GlobalConfigOptions.all.filter { it.category == category }.map { it.section }.distinct()
        if (section !in sections) section = sections.firstOrNull() ?: ConfigSection.GENERAL
        binding.tabs.visibility = if (sections.size > 1) View.VISIBLE else View.GONE
        sections.forEach { item ->
            binding.tabs.addTab(binding.tabs.newTab().setText(item.title).setTag(item), item == section)
        }
        rebuildingTabs = false
        renderContent()
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle(R.string.config_reset_title)
            .setMessage(R.string.config_reset_description)
            .setPositiveButton(R.string.config_reset_confirm) { _, _ ->
                resetPending = true
                draft = GlobalConfigOptions.defaults().toMutableMap()
                renderContent()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun renderContent() {
        binding.content.removeAllViews()
        if (category == null && query.isBlank()) {
            ConfigCategory.values().forEach(::addCategory)
            addNote(getString(R.string.config_note))
        } else {
            val options = GlobalConfigOptions.all.filter { option ->
                if (category == null) {
                    listOf(getString(option.title), getString(option.description), option.key, getString(option.category.title))
                        .any { it.contains(query.trim(), ignoreCase = true) }
                } else option.category == category && option.section == section
            }
            var previousGroup: Pair<ConfigCategory, ConfigSection>? = null
            options.forEach { option ->
                val group = option.category to option.section
                if (group != previousGroup) {
                    addNote(if (category == null) "${getString(option.category.title)} · ${getString(option.section.title)}" else getString(option.section.title))
                    previousGroup = group
                }
                addOption(option)
            }
            if (options.isEmpty()) addNote(getString(R.string.config_empty))
            if (category == ConfigCategory.GROUP && section == ConfigSection.MESSAGES) addNote(getString(R.string.config_supergroup_note))
        }
        updateTabIndicators()
        updateFooter()
    }

    private fun addCategory(item: ConfigCategory) {
        val row = row()
        val icon = ImageView(this).apply {
            setImageDrawable(getDrawable(item.icon, R.color.ondark_text_high_emphasis))
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(accent) }
            setPadding(5.toDp(), 5.toDp(), 5.toDp(), 5.toDp())
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        row.addView(icon, LinearLayout.LayoutParams(28.toDp(), 28.toDp()).apply { marginEnd = 16.toDp() })
        row.addView(labels(getString(item.title), getString(item.description)), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val changedCount = GlobalConfigOptions.all.count { it.category == item && differsFromSdkDefault(it) }
        if (changedCount > 0) {
            row.addView(changeBadge(changedCount.toString()).apply {
                contentDescription = resources.getQuantityString(R.plurals.config_default_differences, changedCount, changedCount)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginStart = 8.toDp()
                marginEnd = 8.toDp()
            })
        }
        row.addView(ImageView(this).apply {
            setImageDrawable(getDrawable(R.drawable.icon_chevron_right, if (dark) R.color.ondark_text_low_emphasis else R.color.onlight_text_low_emphasis))
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(20.toDp(), 20.toDp()))
        row.setOnClickListener {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(binding.search.windowToken, 0)
            binding.search.clearFocus()
            category = item
            renderPage()
            binding.scroll.scrollTo(0, 0)
        }
        addDivider()
    }

    private fun addOption(option: ConfigOption) {
        val enabled = option.isEnabled(draft)
        val value = draft.getValue(option.key)
        val title = getString(option.title)
        val changed = differsFromSdkDefault(option)
        val description = if (enabled) option.description else when (option.dependency) {
            ConfigDependency.THREAD -> R.string.config_disabled_thread
            ConfigDependency.TYPING -> R.string.config_disabled_typing
            ConfigDependency.SUGGESTED -> R.string.config_disabled_suggested
            ConfigDependency.NONE -> option.description
        }
        val row = row().apply { alpha = if (enabled) 1f else 0.38f }
        val copy = labels(title, getString(description), changed)
        row.addView(copy, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val accessibleTitle = if (changed) getString(R.string.config_changed, title) else title
        when (option.kind) {
            ConfigKind.BOOLEAN -> {
                val control = SwitchCompat(this).apply {
                    isChecked = value.toBoolean()
                    isEnabled = enabled
                    contentDescription = accessibleTitle
                    minimumHeight = 48.toDp()
                    thumbTintList = AppCompatResources.getColorStateList(context, if (dark) R.color.sb_switch_thumb_dark else R.color.sb_switch_thumb_light)
                    trackTintList = AppCompatResources.getColorStateList(context, if (dark) R.color.sb_switch_track_dark else R.color.sb_switch_track_light)
                    setOnCheckedChangeListener { _, checked -> edit(option, checked.toString()) }
                }
                row.addView(control)
                if (enabled) row.setOnClickListener { control.toggle() }
            }
            ConfigKind.SINGLE_SELECT -> {
                // A value added to the SDK enum after this list was written has no choice; show it raw.
                val selectedTitle = option.choices.firstOrNull { it.value == value }?.let { getString(it.title) } ?: value
                row.addView(text("$selectedTitle ›", 14, accent).apply {
                    setPadding(8.toDp(), 0, 0, 0)
                    maxWidth = 120.toDp()
                    gravity = Gravity.END
                })
                row.contentDescription = "$accessibleTitle, $selectedTitle, ${getString(description)}"
                row.isEnabled = enabled
                if (enabled) row.setOnClickListener {
                    DialogUtils.showListBottomDialog(this, option.choices.map { choice ->
                        DialogListItem(choice.title, if (choice.value == value) R.drawable.icon_done else 0)
                    }.toTypedArray()) { _, position, _ -> edit(option, option.choices[position].value) }
                }
            }
            ConfigKind.MULTI_SELECT -> {
                val choices = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                copy.addView(choices)
                option.choices.forEach { choice ->
                    choices.addView(AppCompatCheckBox(this).apply {
                        setText(choice.title)
                        setTextColor(accent)
                        buttonTintList = ColorStateList.valueOf(accent)
                        isChecked = choice.value in value.split(",")
                        isEnabled = enabled
                        minHeight = 48.toDp()
                        contentDescription = "$accessibleTitle, ${getString(choice.title)}"
                        setOnCheckedChangeListener { _, checked ->
                            val values = value.split(",").filter { it.isNotEmpty() }.toMutableSet()
                            if (checked) values.add(choice.value) else values.remove(choice.value)
                            edit(option, values.sorted().joinToString(","))
                        }
                    })
                }
            }
        }
        addDivider()
    }

    private fun edit(option: ConfigOption, value: String) {
        val scrollY = binding.scroll.scrollY
        draft[option.key] = value
        renderContent()
        binding.scroll.post { binding.scroll.scrollTo(0, scrollY) }
    }

    private fun differsFromSdkDefault(option: ConfigOption) = draft[option.key] != option.sdkDefaultValue

    private fun changeBadge(label: String) = text(label, 12, accent).apply {
        background = rounded(ColorUtils.setAlphaComponent(accent, if (dark) 40 else 24))
        setPadding(8.toDp(), 3.toDp(), 8.toDp(), 3.toDp())
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private fun updateTabIndicators() {
        for (index in 0 until binding.tabs.tabCount) {
            val tab = binding.tabs.getTabAt(index) ?: continue
            val tabSection = tab.tag as ConfigSection
            val count = GlobalConfigOptions.all.count { it.category == category && it.section == tabSection && differsFromSdkDefault(it) }
            val title = getString(tabSection.title)
            tab.text = if (count > 0) getString(R.string.config_tab_changes, title, count) else title
            tab.contentDescription = if (count > 0) {
                getString(R.string.config_category_changes, title, resources.getQuantityString(R.plurals.config_default_differences, count, count))
            } else title
        }
    }

    private fun changedCount(): Int = GlobalConfigOptions.all.count {
        draft[it.key] != saved[it.key] || (resetPending && it.key in savedOverrides)
    }

    private fun updateFooter() {
        val count = changedCount()
        binding.changeSummary.text = if (count == 0) getString(R.string.config_unchanged) else resources.getQuantityString(R.plurals.config_changes, count, count)
        binding.discard.visibility = if (count == 0) View.INVISIBLE else View.VISIBLE
        binding.save.isEnabled = count > 0
        binding.save.backgroundTintList = ColorStateList.valueOf(if (count > 0) accent else divider)
        binding.save.setTextColor(if (count > 0) color(if (dark) R.color.background_600 else R.color.background_50) else secondary)
    }

    private fun saveChanges() {
        GlobalConfigStore.save(saved, draft, resetPending)
        savedOverrides = GlobalConfigStore.load()
        resetPending = false
        saved = GlobalConfigOptions.snapshot()
        draft = saved.toMutableMap()
        renderContent()
        Toast.makeText(this, R.string.config_saved, Toast.LENGTH_SHORT).show()
    }

    private fun navigateBack() {
        if (category != null) {
            category = null
            renderPage()
            binding.scroll.scrollTo(0, 0)
        } else if (changedCount() > 0) {
            AlertDialog.Builder(this)
                .setTitle(R.string.config_unsaved_title)
                .setMessage(R.string.config_unsaved_description)
                .setPositiveButton(R.string.config_save_leave) { _, _ -> saveChanges(); finish() }
                .setNegativeButton(R.string.config_discard_leave) { _, _ -> finish() }
                .setNeutralButton(R.string.config_keep_editing, null)
                .show()
        } else finish()
    }

    private fun row(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = 56.toDp()
        setPadding(16.toDp(), 12.toDp(), 16.toDp(), 12.toDp())
        val backgroundAttr = android.util.TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackground, backgroundAttr, true)
        setBackgroundResource(backgroundAttr.resourceId)
        binding.content.addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun labels(title: String, description: String, showDefaultDifference: Boolean = false) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(title, 16, primaryTextColor).apply {
            if (showDefaultDifference) {
                text = SpannableString("$title  •").apply {
                    setSpan(ForegroundColorSpan(accent), title.length, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                contentDescription = getString(R.string.config_changed, title)
            }
        })
        addView(text(description, 12, secondary).apply { setPadding(0, 4.toDp(), 0, 0) })
    }

    private fun text(value: String, size: Int, tint: Int) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(tint)
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }

    private fun addNote(value: String) {
        binding.content.addView(text(value, 12, secondary).apply { setPadding(16.toDp(), 16.toDp(), 16.toDp(), 8.toDp()) })
    }

    private fun addDivider() {
        binding.content.addView(View(this).apply { setBackgroundColor(divider) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1.toDp()).apply {
            marginStart = 16.toDp()
            marginEnd = 16.toDp()
        })
    }

    private fun rounded(tint: Int) = GradientDrawable().apply { cornerRadius = 4.toDp().toFloat(); setColor(tint) }
    private fun color(resource: Int) = ContextCompat.getColor(this, resource)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        listOf("saved" to saved, "draft" to draft, "savedOverrides" to savedOverrides).forEach { (key, values) ->
            outState.putBundle(key, Bundle().apply { values.forEach { (name, value) -> putString(name, value) } })
        }
        outState.putBoolean("resetPending", resetPending)
        outState.putString("category", category?.name)
        outState.putString("section", section.name)
        outState.putString("query", query)
    }

    private fun readState(state: Bundle?, key: String): Map<String, String>? = state?.getBundle(key)?.let { values ->
        GlobalConfigOptions.all.mapNotNull { option ->
            values.getString(option.key)?.takeIf(option::accepts)?.let { option.key to it }
        }.toMap()
    }
}

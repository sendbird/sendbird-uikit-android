package com.sendbird.uikit.samples.common.configuration

import androidx.annotation.StringRes
import com.sendbird.uikit.consts.ReplyType
import com.sendbird.uikit.consts.SuggestedRepliesDirection
import com.sendbird.uikit.consts.SuggestedRepliesFor
import com.sendbird.uikit.consts.ThreadReplySelectType
import com.sendbird.uikit.consts.TypingIndicatorType
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.R

internal enum class ConfigCategory(@StringRes val title: Int, @StringRes val description: Int, val icon: Int) {
    COMMON(R.string.config_category_common, R.string.config_category_common_description, R.drawable.icon_user),
    LIST(R.string.config_category_list, R.string.config_category_list_description, R.drawable.icon_channels),
    GROUP(R.string.config_category_group, R.string.config_category_group_description, R.drawable.icon_chat),
    SETTINGS(R.string.config_category_settings, R.string.config_category_settings_description, R.drawable.icon_search),
    OPEN(R.string.config_category_open, R.string.config_category_open_description, R.drawable.icon_channels)
}

internal enum class ConfigSection(@StringRes val title: Int) {
    GENERAL(R.string.config_section_general), MESSAGES(R.string.config_section_messages),
    REPLIES(R.string.config_section_replies), INPUT(R.string.config_section_input)
}

internal enum class ConfigKind { BOOLEAN, SINGLE_SELECT, MULTI_SELECT }
internal enum class ConfigDependency { NONE, THREAD, TYPING, SUGGESTED }
internal data class ConfigChoice(val value: String, @StringRes val title: Int)

internal data class ConfigOption(
    val key: String,
    /** Comparison baseline for non-default indicators, independent of the sample preset. */
    val sdkDefaultValue: String,
    val sampleDefaultValue: String? = null,
    val category: ConfigCategory,
    val section: ConfigSection,
    @StringRes val title: Int,
    @StringRes val description: Int,
    val kind: ConfigKind,
    val choices: List<ConfigChoice>,
    val dependency: ConfigDependency,
    val read: () -> String,
    val write: (String) -> Unit
) {
    val resetValue: String get() = sampleDefaultValue ?: sdkDefaultValue

    fun accepts(value: String): Boolean = when (kind) {
        ConfigKind.BOOLEAN -> value == "true" || value == "false"
        ConfigKind.SINGLE_SELECT -> choices.any { it.value == value }
        ConfigKind.MULTI_SELECT -> value.isEmpty() || value.split(",").let { values ->
            values.distinct().size == values.size && values.all { item -> choices.any { it.value == item } }
        }
    }

    fun isEnabled(values: Map<String, String>): Boolean = when (dependency) {
        ConfigDependency.NONE -> true
        ConfigDependency.THREAD -> values["group.replyType"] == "THREAD"
        ConfigDependency.TYPING -> values["group.enableTypingIndicator"] == "true"
        ConfigDependency.SUGGESTED -> values["group.enableSuggestedReplies"] == "true"
    }
}

/** Only publicly writable configuration properties are exposed; supergroup reactions have no public setter. */
internal object GlobalConfigOptions {
    val all: List<ConfigOption> = listOf(
        ConfigOption(
            key = "common.enableUsingDefaultUserProfile", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.COMMON, section = ConfigSection.GENERAL,
            title = R.string.config_common_enableUsingDefaultUserProfile, description = R.string.config_common_enableUsingDefaultUserProfile_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { (UIKitConfig.common.enableUsingDefaultUserProfile == true).toString() }, write = { UIKitConfig.common.enableUsingDefaultUserProfile = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "list.enableTypingIndicator", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.LIST, section = ConfigSection.GENERAL,
            title = R.string.config_list_enableTypingIndicator, description = R.string.config_list_enableTypingIndicator_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelListConfig.enableTypingIndicator.toString() }, write = { UIKitConfig.groupChannelListConfig.enableTypingIndicator = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "list.enableMessageReceiptStatus", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.LIST, section = ConfigSection.GENERAL,
            title = R.string.config_list_enableMessageReceiptStatus, description = R.string.config_list_enableMessageReceiptStatus_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelListConfig.enableMessageReceiptStatus.toString() }, write = { UIKitConfig.groupChannelListConfig.enableMessageReceiptStatus = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableMention", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableMention, description = R.string.config_group_enableMention_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableMention.toString() }, write = { UIKitConfig.groupChannelConfig.enableMention = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableReactions", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableReactions, description = R.string.config_group_enableReactions_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableReactions.toString() }, write = { UIKitConfig.groupChannelConfig.enableReactions = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableOgTag", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableOgTag, description = R.string.config_group_enableOgTag_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableOgTag.toString() }, write = { UIKitConfig.groupChannelConfig.enableOgTag = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableTypingIndicator", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableTypingIndicator, description = R.string.config_group_enableTypingIndicator_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableTypingIndicator.toString() }, write = { UIKitConfig.groupChannelConfig.enableTypingIndicator = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.typingIndicatorTypes", sdkDefaultValue = "TEXT", sampleDefaultValue = "BUBBLE,TEXT", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_typingIndicatorTypes, description = R.string.config_group_typingIndicatorTypes_description,
            kind = ConfigKind.MULTI_SELECT, choices = listOf(ConfigChoice("TEXT", R.string.config_text), ConfigChoice("BUBBLE", R.string.config_bubble)), dependency = ConfigDependency.TYPING,
            read = { UIKitConfig.groupChannelConfig.typingIndicatorTypes.map { it.name }.sorted().joinToString(",") }, write = { UIKitConfig.groupChannelConfig.typingIndicatorTypes = it.split(",").filter { name -> name.isNotEmpty() }.map { name -> TypingIndicatorType.valueOf(name) }.toSet() }
        ),
        ConfigOption(
            key = "group.enableVoiceMessage", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableVoiceMessage, description = R.string.config_group_enableVoiceMessage_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableVoiceMessage.toString() }, write = { UIKitConfig.groupChannelConfig.enableVoiceMessage = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableMultipleFilesMessage", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableMultipleFilesMessage, description = R.string.config_group_enableMultipleFilesMessage_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableMultipleFilesMessage.toString() }, write = { UIKitConfig.groupChannelConfig.enableMultipleFilesMessage = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableMarkdownForUserMessage", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableMarkdownForUserMessage, description = R.string.config_group_enableMarkdownForUserMessage_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableMarkdownForUserMessage.toString() }, write = { UIKitConfig.groupChannelConfig.enableMarkdownForUserMessage = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableMarkAsUnread", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableMarkAsUnread, description = R.string.config_group_enableMarkAsUnread_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableMarkAsUnread.toString() }, write = { UIKitConfig.groupChannelConfig.enableMarkAsUnread = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableAutoscrollMessageOverflowToTop", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.MESSAGES,
            title = R.string.config_group_enableAutoscrollMessageOverflowToTop, description = R.string.config_group_enableAutoscrollMessageOverflowToTop_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableAutoscrollMessageOverflowToTop.toString() }, write = { UIKitConfig.groupChannelConfig.enableAutoscrollMessageOverflowToTop = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.replyType", sdkDefaultValue = "QUOTE_REPLY", sampleDefaultValue = "THREAD", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_replyType, description = R.string.config_group_replyType_description,
            kind = ConfigKind.SINGLE_SELECT, choices = listOf(ConfigChoice("NONE", R.string.config_choice_none), ConfigChoice("QUOTE_REPLY", R.string.config_choice_quote_reply), ConfigChoice("THREAD", R.string.config_choice_thread)), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.replyType.name }, write = { UIKitConfig.groupChannelConfig.replyType = ReplyType.valueOf(it) }
        ),
        ConfigOption(
            key = "group.threadReplySelectType", sdkDefaultValue = "THREAD", sampleDefaultValue = "THREAD", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_threadReplySelectType, description = R.string.config_group_threadReplySelectType_description,
            kind = ConfigKind.SINGLE_SELECT, choices = listOf(ConfigChoice("PARENT", R.string.config_choice_parent), ConfigChoice("THREAD", R.string.config_choice_thread)), dependency = ConfigDependency.THREAD,
            read = { UIKitConfig.groupChannelConfig.threadReplySelectType.name }, write = { UIKitConfig.groupChannelConfig.threadReplySelectType = ThreadReplySelectType.valueOf(it) }
        ),
        ConfigOption(
            key = "group.enableSuggestedReplies", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_enableSuggestedReplies, description = R.string.config_group_enableSuggestedReplies_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableSuggestedReplies.toString() }, write = { UIKitConfig.groupChannelConfig.enableSuggestedReplies = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.suggestedRepliesFor", sdkDefaultValue = "LAST_MESSAGE_ONLY", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_suggestedRepliesFor, description = R.string.config_group_suggestedRepliesFor_description,
            kind = ConfigKind.SINGLE_SELECT, choices = listOf(ConfigChoice("LAST_MESSAGE_ONLY", R.string.config_choice_last_message_only), ConfigChoice("ALL_MESSAGES", R.string.config_choice_all_messages)), dependency = ConfigDependency.SUGGESTED,
            read = { UIKitConfig.groupChannelConfig.suggestedRepliesFor.name }, write = { UIKitConfig.groupChannelConfig.suggestedRepliesFor = SuggestedRepliesFor.valueOf(it) }
        ),
        ConfigOption(
            key = "group.suggestedRepliesDirection", sdkDefaultValue = "VERTICAL", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_suggestedRepliesDirection, description = R.string.config_group_suggestedRepliesDirection_description,
            kind = ConfigKind.SINGLE_SELECT, choices = listOf(ConfigChoice("VERTICAL", R.string.config_choice_vertical), ConfigChoice("HORIZONTAL", R.string.config_choice_horizontal)), dependency = ConfigDependency.SUGGESTED,
            read = { UIKitConfig.groupChannelConfig.suggestedRepliesDirection.name }, write = { UIKitConfig.groupChannelConfig.suggestedRepliesDirection = SuggestedRepliesDirection.valueOf(it) }
        ),
        ConfigOption(
            key = "group.enableFormTypeMessage", sdkDefaultValue = "false", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_enableFormTypeMessage, description = R.string.config_group_enableFormTypeMessage_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableFormTypeMessage.toString() }, write = { UIKitConfig.groupChannelConfig.enableFormTypeMessage = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.enableFeedback", sdkDefaultValue = "false", sampleDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.REPLIES,
            title = R.string.config_group_enableFeedback, description = R.string.config_group_enableFeedback_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.enableFeedback.toString() }, write = { UIKitConfig.groupChannelConfig.enableFeedback = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "settings.enableMessageSearch", sdkDefaultValue = "false", category = ConfigCategory.SETTINGS, section = ConfigSection.GENERAL,
            title = R.string.config_settings_enableMessageSearch, description = R.string.config_settings_enableMessageSearch_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelSettingConfig.enableMessageSearch.toString() }, write = { UIKitConfig.groupChannelSettingConfig.enableMessageSearch = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.input.enableDocument", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.INPUT,
            title = R.string.config_group_input_enableDocument, description = R.string.config_group_input_enableDocument_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.input.enableDocument.toString() }, write = { UIKitConfig.groupChannelConfig.input.enableDocument = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.input.camera.enablePhoto", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.INPUT,
            title = R.string.config_group_input_camera_enablePhoto, description = R.string.config_group_input_camera_enablePhoto_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.input.camera.enablePhoto.toString() }, write = { UIKitConfig.groupChannelConfig.input.camera.enablePhoto = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.input.camera.enableVideo", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.INPUT,
            title = R.string.config_group_input_camera_enableVideo, description = R.string.config_group_input_camera_enableVideo_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.input.camera.enableVideo.toString() }, write = { UIKitConfig.groupChannelConfig.input.camera.enableVideo = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.input.gallery.enablePhoto", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.INPUT,
            title = R.string.config_group_input_gallery_enablePhoto, description = R.string.config_group_input_gallery_enablePhoto_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.input.gallery.enablePhoto.toString() }, write = { UIKitConfig.groupChannelConfig.input.gallery.enablePhoto = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "group.input.gallery.enableVideo", sdkDefaultValue = "true", category = ConfigCategory.GROUP, section = ConfigSection.INPUT,
            title = R.string.config_group_input_gallery_enableVideo, description = R.string.config_group_input_gallery_enableVideo_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.groupChannelConfig.input.gallery.enableVideo.toString() }, write = { UIKitConfig.groupChannelConfig.input.gallery.enableVideo = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.enableOgTag", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.MESSAGES,
            title = R.string.config_open_enableOgTag, description = R.string.config_open_enableOgTag_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.enableOgTag.toString() }, write = { UIKitConfig.openChannelConfig.enableOgTag = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.input.enableDocument", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.INPUT,
            title = R.string.config_open_input_enableDocument, description = R.string.config_open_input_enableDocument_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.input.enableDocument.toString() }, write = { UIKitConfig.openChannelConfig.input.enableDocument = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.input.camera.enablePhoto", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.INPUT,
            title = R.string.config_open_input_camera_enablePhoto, description = R.string.config_open_input_camera_enablePhoto_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.input.camera.enablePhoto.toString() }, write = { UIKitConfig.openChannelConfig.input.camera.enablePhoto = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.input.camera.enableVideo", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.INPUT,
            title = R.string.config_open_input_camera_enableVideo, description = R.string.config_open_input_camera_enableVideo_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.input.camera.enableVideo.toString() }, write = { UIKitConfig.openChannelConfig.input.camera.enableVideo = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.input.gallery.enablePhoto", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.INPUT,
            title = R.string.config_open_input_gallery_enablePhoto, description = R.string.config_open_input_gallery_enablePhoto_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.input.gallery.enablePhoto.toString() }, write = { UIKitConfig.openChannelConfig.input.gallery.enablePhoto = it.toBooleanStrict() }
        ),
        ConfigOption(
            key = "open.input.gallery.enableVideo", sdkDefaultValue = "true", category = ConfigCategory.OPEN, section = ConfigSection.INPUT,
            title = R.string.config_open_input_gallery_enableVideo, description = R.string.config_open_input_gallery_enableVideo_description,
            kind = ConfigKind.BOOLEAN, choices = emptyList(), dependency = ConfigDependency.NONE,
            read = { UIKitConfig.openChannelConfig.input.gallery.enableVideo.toString() }, write = { UIKitConfig.openChannelConfig.input.gallery.enableVideo = it.toBooleanStrict() }
        )
    )

    /** Apply only the explicit sample preset at startup; other options can follow Dashboard. */
    fun applySampleDefaults() {
        all.forEach { option -> option.sampleDefaultValue?.let(option.write) }
    }

    /** Concrete values used for manual Reset during this process. */
    fun defaults(): Map<String, String> = all.associate { it.key to it.resetValue }

    fun snapshot(): Map<String, String> = all.associate { it.key to it.read() }
}

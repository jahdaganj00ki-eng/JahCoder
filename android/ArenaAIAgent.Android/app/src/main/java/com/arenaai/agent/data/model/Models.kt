package com.arenaai.agent.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class BuildBucket { @SerialName("stable") STABLE, @SerialName("canary") CANARY, @SerialName("staging") STAGING }

@Serializable
data class User(
    val id: String = "",
    val supabaseUserId: String = "",
    val email: String = "",
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val touConsent: Boolean = false,
    val buildBucket: BuildBucket = BuildBucket.STABLE,
)

@Serializable
data class UserEnvelope(val user: User? = null)

@Serializable
enum class RunStatus { @SerialName("idle") IDLE, @SerialName("running") RUNNING, @SerialName("failed") FAILED, @SerialName("done") DONE }

@Serializable
data class Chat(
    val id: String = "",
    val title: String = "",
    val archived: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val runStatus: RunStatus = RunStatus.IDLE,
    val cost: String? = null,
)

@Serializable
data class HistoryItem(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val archived: Boolean = false,
    val cursor: String? = null,
)

@Serializable
data class NotificationItem(
    val id: String = "",
    val category: String = "",
    val channel: String = "",
    val read: Boolean = false,
    val seen: Boolean = false,
    val dismissed: Boolean = false,
)

@Serializable
data class NotificationSettings(val category: String = "", val channel: String = "")

@Serializable
data class BugReportRequest(val category: String = "", val description: String = "")

@Serializable
data class DesktopFeedbackRequest(val description: String = "")
package com.arenaai.agent.data.remote

import com.arenaai.agent.data.model.BugReportRequest
import com.arenaai.agent.data.model.DesktopFeedbackRequest
import com.arenaai.agent.data.model.NotificationSettings
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/// Contract-Client (Basis https://arena.ai, same-origin /api/*). SPEC §2.
/// Keine Custom-Signierung (SPEC §3.1). Session-Cookie via CookieJar (SPEC §3.3).
interface ArenaApi {

    // Next.js Route-Handler (SPEC §2.2)
    @GET("/api/me") suspend fun getMe(): Response<ResponseBody>
    @POST("/api/bug-reports") suspend fun postBugReport(@Body body: BugReportRequest): Response<ResponseBody>
    @POST("/api/bug-reports/desktop") suspend fun postDesktopFeedback(@Body body: DesktopFeedbackRequest): Response<ResponseBody>

    // History (SPEC §2.3)
    @GET("/api/history/unified") suspend fun historyUnified(@Query("cursor") cursor: String?, @Query("limit") limit: Int?): Response<ResponseBody>
    @GET("/api/history/search") suspend fun historySearch(@Query("q") q: String, @Query("includeArchived") includeArchived: Boolean?): Response<ResponseBody>
    @PATCH("/api/history/{type}/{id}") suspend fun historyPatch(@Path("type") type: String, @Path("id") id: String, @Body body: ResponseBody): Response<ResponseBody>

    // Chat (SPEC §2.3)
    @DELETE("/api/chat/{id}") suspend fun chatDelete(@Path("id") id: String): Response<ResponseBody>
    @POST("/api/chat/{id}/archive") suspend fun chatArchive(@Path("id") id: String): Response<ResponseBody>
    @POST("/api/chat/{id}/unarchive") suspend fun chatUnarchive(@Path("id") id: String): Response<ResponseBody>
    @GET("/api/chat/{id}/cost") suspend fun chatCost(@Path("id") id: String, @Query("includeSession") includeSession: Boolean?): Response<ResponseBody>
    @GET("/api/chat/{id}/run-status") suspend fun chatRunStatus(@Path("id") id: String): Response<ResponseBody>
    // TODO(M5): Endpunkt "Chat erstellen / Prompt senden / Run starten / Token-Stream" fehlt (R6). Nicht erfinden.

    // Evaluation (SPEC §2.3)
    @GET("/api/evaluation/{id}/cost") suspend fun evaluationCost(@Path("id") id: String): Response<ResponseBody>

    // Notifications (SPEC §2.3 / §6)
    @GET("/api/notifications/inbox") suspend fun notificationsInbox(): Response<ResponseBody>
    @POST("/api/notifications/inbox/seen") suspend fun notificationsSeen(@Body body: Map<String, Any>): Response<ResponseBody>
    @POST("/api/notifications/inbox/read") suspend fun notificationsRead(@Body body: Map<String, Any>): Response<ResponseBody>
    @POST("/api/notifications/inbox/dismiss") suspend fun notificationsDismiss(@Body body: Map<String, Any>): Response<ResponseBody>
    @POST("/api/notifications/inbox/clear") suspend fun notificationsClear(): Response<ResponseBody>
    @GET("/api/notifications/settings") suspend fun notificationsSettings(): Response<ResponseBody>
    @PUT("/api/notifications/settings") suspend fun notificationsSettingsPut(@Body body: NotificationSettings): Response<ResponseBody>

    // Me (SPEC §2.3)
    @POST("/api/me/update-tou-consent") suspend fun meUpdateTouConsent(): Response<ResponseBody>
    @POST("/api/me/api-invite-modal/claim") suspend fun meClaimApiInvite(): Response<ResponseBody>
}
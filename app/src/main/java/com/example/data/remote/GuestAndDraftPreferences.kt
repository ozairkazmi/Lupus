package com.example.data.remote

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.repository.GuestSessionInfo
import com.example.data.repository.OrbitNote
import com.example.data.repository.PostDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.orbitSessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "orbit_session_workspace_prefs")

class OrbitLocalWorkspacePreferences(context: Context) {
    private val appContext = context.applicationContext

    private val guestActiveKey = booleanPreferencesKey("guest_active")
    private val guestIdKey = stringPreferencesKey("guest_user_id")
    private val guestDisplayNameKey = stringPreferencesKey("guest_display_name")
    private val guestUsernameKey = stringPreferencesKey("guest_username")
    private val draftsJsonKey = stringPreferencesKey("post_drafts_json")
    private val notesJsonKey = stringPreferencesKey("orbit_notes_json")

    val guestSession: Flow<GuestSessionInfo> = appContext.orbitSessionDataStore.data.map { prefs ->
        GuestSessionInfo(
            active = prefs[guestActiveKey] ?: false,
            userId = prefs[guestIdKey] ?: "guest_local",
            displayName = prefs[guestDisplayNameKey] ?: "Orbit Guest",
            username = prefs[guestUsernameKey] ?: "orbit_guest"
        )
    }

    val drafts: Flow<List<PostDraft>> = appContext.orbitSessionDataStore.data.map { prefs ->
        parseDrafts(prefs[draftsJsonKey])
    }

    val notes: Flow<List<OrbitNote>> = appContext.orbitSessionDataStore.data.map { prefs ->
        parseNotes(prefs[notesJsonKey])
    }

    suspend fun startGuestSession(displayNameInput: String): GuestSessionInfo {
        val cleanName = displayNameInput.trim().take(50).ifEmpty { "Orbit Guest" }
        val cleanHandle = cleanName.lowercase()
            .replace(Regex("[^a-z0-9_]"), "")
            .take(18)
            .let { if (it.length >= 3) "${it}_guest" else "orbit_guest" }
            .take(30)
        val info = GuestSessionInfo(
            active = true,
            userId = "guest_local",
            displayName = cleanName,
            username = cleanHandle
        )
        appContext.orbitSessionDataStore.edit { prefs ->
            prefs[guestActiveKey] = true
            prefs[guestIdKey] = info.userId
            prefs[guestDisplayNameKey] = info.displayName
            prefs[guestUsernameKey] = info.username
        }
        return info
    }

    suspend fun endGuestSession() {
        appContext.orbitSessionDataStore.edit { prefs ->
            prefs[guestActiveKey] = false
        }
    }

    suspend fun updateGuestIdentity(displayName: String, username: String) {
        appContext.orbitSessionDataStore.edit { prefs ->
            prefs[guestDisplayNameKey] = displayName
            prefs[guestUsernameKey] = username
        }
    }

    suspend fun saveDraft(postType: String, text: String, pollQuestion: String, pollOptions: List<String>) {
        if (text.isBlank() && pollQuestion.isBlank()) return
        appContext.orbitSessionDataStore.edit { prefs ->
            val list = parseDrafts(prefs[draftsJsonKey]).toMutableList()
            list.add(
                0,
                PostDraft(
                    id = UUID.randomUUID().toString().take(12),
                    postType = postType,
                    text = text.trim().take(1000),
                    pollQuestion = pollQuestion.trim().take(200),
                    pollOptions = pollOptions.filter { it.isNotBlank() }.take(6),
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            prefs[draftsJsonKey] = serializeDrafts(list.take(15))
        }
    }

    suspend fun deleteDraft(draftId: String) {
        appContext.orbitSessionDataStore.edit { prefs ->
            val filtered = parseDrafts(prefs[draftsJsonKey]).filterNot { it.id == draftId }
            prefs[draftsJsonKey] = serializeDrafts(filtered)
        }
    }

    suspend fun saveNote(title: String, content: String, tag: String, existingId: String? = null) {
        val cleanContent = content.trim().take(1000)
        val cleanTitle = title.trim().take(80).ifEmpty { cleanContent.lineSequence().firstOrNull()?.take(40) ?: "Quick Note" }
        if (cleanContent.isEmpty() && cleanTitle.isEmpty()) return
        appContext.orbitSessionDataStore.edit { prefs ->
            val list = parseNotes(prefs[notesJsonKey]).toMutableList()
            val idx = if (existingId != null) list.indexOfFirst { it.id == existingId } else -1
            if (idx >= 0) {
                val old = list[idx]
                list[idx] = old.copy(
                    title = cleanTitle,
                    content = cleanContent,
                    tag = tag.ifBlank { "Idea" },
                    updatedAtMs = System.currentTimeMillis()
                )
            } else {
                list.add(
                    0,
                    OrbitNote(
                        id = UUID.randomUUID().toString().take(12),
                        title = cleanTitle,
                        content = cleanContent,
                        tag = tag.ifBlank { "Idea" },
                        pinned = false,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
            }
            prefs[notesJsonKey] = serializeNotes(list.take(40))
        }
    }

    suspend fun togglePinNote(noteId: String) {
        appContext.orbitSessionDataStore.edit { prefs ->
            val updated = parseNotes(prefs[notesJsonKey]).map {
                if (it.id == noteId) it.copy(pinned = !it.pinned) else it
            }.sortedWith(compareByDescending<OrbitNote> { it.pinned }.thenByDescending { it.updatedAtMs })
            prefs[notesJsonKey] = serializeNotes(updated)
        }
    }

    suspend fun deleteNote(noteId: String) {
        appContext.orbitSessionDataStore.edit { prefs ->
            val filtered = parseNotes(prefs[notesJsonKey]).filterNot { it.id == noteId }
            prefs[notesJsonKey] = serializeNotes(filtered)
        }
    }

    private fun parseDrafts(raw: String?): List<PostDraft> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val optsArr = obj.optJSONArray("pollOptions")
                    val opts = buildList {
                        if (optsArr != null) {
                            for (j in 0 until optsArr.length()) add(optsArr.optString(j))
                        }
                    }
                    add(
                        PostDraft(
                            id = obj.optString("id"),
                            postType = obj.optString("postType", "text"),
                            text = obj.optString("text"),
                            pollQuestion = obj.optString("pollQuestion"),
                            pollOptions = opts,
                            updatedAtMs = obj.optLong("updatedAtMs")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeDrafts(drafts: List<PostDraft>): String {
        val arr = JSONArray()
        drafts.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("postType", d.postType)
                put("text", d.text)
                put("pollQuestion", d.pollQuestion)
                put("pollOptions", JSONArray(d.pollOptions))
                put("updatedAtMs", d.updatedAtMs)
            })
        }
        return arr.toString()
    }

    private fun parseNotes(raw: String?): List<OrbitNote> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        OrbitNote(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            content = obj.optString("content"),
                            tag = obj.optString("tag", "Idea"),
                            pinned = obj.optBoolean("pinned", false),
                            updatedAtMs = obj.optLong("updatedAtMs")
                        )
                    )
                }
            }.sortedWith(compareByDescending<OrbitNote> { it.pinned }.thenByDescending { it.updatedAtMs })
        }.getOrDefault(emptyList())
    }

    private fun serializeNotes(notes: List<OrbitNote>): String {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("content", n.content)
                put("tag", n.tag)
                put("pinned", n.pinned)
                put("updatedAtMs", n.updatedAtMs)
            })
        }
        return arr.toString()
    }
}

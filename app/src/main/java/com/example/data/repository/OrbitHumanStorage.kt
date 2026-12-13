package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.ui.showcase.ShowcaseInboxItem
import com.example.ui.showcase.ShowcasePost
import com.example.ui.showcase.ShowcaseProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object OrbitDataSanitizer {
    private const val TAG = "OrbitDataSanitizer"

    private val BANNED_BOT_HANDLES = setOf(
        "tech_pioneer",
        "elena_creative",
        "mayalin",
        "kaivance",
        "norahayes",
        "sorensato",
        "parallelworlds",
        "ai_bot",
        "orbit_bot",
        "guest_bot"
    )

    /**
     * Inspects the database and disk files, creates a secure backup, and purges
     * all AI-generated, bot, dummy, and demo records while preserving authentic human records.
     */
    fun performDatabaseCleanupAndBackup(context: Context) {
        try {
            val workspaceFile = File(context.filesDir, "orbit_guest_workspace.json")
            if (workspaceFile.exists()) {
                val backupFile = File(context.filesDir, "orbit_guest_workspace.json.bak")
                workspaceFile.copyTo(backupFile, overwrite = true)
                Log.i(TAG, "Database backup created at ${backupFile.absolutePath}")

                val content = workspaceFile.readText()
                if (content.isNotBlank()) {
                    val root = JSONObject(content)
                    var modified = false

                    // Clean posts array: remove dummy/bot posts
                    if (root.has("posts")) {
                        val postsArr = root.getJSONArray("posts")
                        val cleanPosts = JSONArray()
                        for (i in 0 until postsArr.length()) {
                            val p = postsArr.getJSONObject(i)
                            val authorUsername = p.optString("authorUsername", "").lowercase()
                            val text = p.optString("text", "")
                            val isBot = authorUsername in BANNED_BOT_HANDLES ||
                                text.contains("#AI", ignoreCase = true) ||
                                p.optString("id", "").startsWith("post_guest_welcome")
                            if (!isBot) {
                                cleanPosts.put(p)
                            } else {
                                modified = true
                            }
                        }
                        root.put("posts", cleanPosts)
                    }

                    // Clean notifications array: remove simulated bot notifications
                    if (root.has("notifications")) {
                        val notifArr = root.getJSONArray("notifications")
                        val cleanNotifs = JSONArray()
                        for (i in 0 until notifArr.length()) {
                            val n = notifArr.getJSONObject(i)
                            val actor = n.optString("actorUsername", "").lowercase()
                            if (actor !in BANNED_BOT_HANDLES) {
                                cleanNotifs.put(n)
                            } else {
                                modified = true
                            }
                        }
                        root.put("notifications", cleanNotifs)
                    }

                    // Clean profile if it belonged to a placeholder bot
                    if (root.has("profile")) {
                        val prof = root.getJSONObject("profile")
                        val uname = prof.optString("username", "").lowercase()
                        if (uname in BANNED_BOT_HANDLES) {
                            root.remove("profile")
                            modified = true
                        }
                    }

                    if (modified) {
                        workspaceFile.writeText(root.toString(2))
                        Log.i(TAG, "Artificial demo records purged from orbit_guest_workspace.json")
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Database sanitizer encountered non-fatal error: ${e.message}")
        }
    }
}

class OrbitHumanStorage(context: Context) {
    private val appContext = context.applicationContext
    private val accountsFile = File(appContext.filesDir, "orbit_human_accounts.json")
    private val sessionPrefs = appContext.getSharedPreferences("orbit_human_session", Context.MODE_PRIVATE)

    data class StoredHumanState(
        val profile: ShowcaseProfile,
        val posts: List<ShowcasePost>,
        val inbox: List<ShowcaseInboxItem>,
        val photoUris: List<String>,
        val joinedCommunityIds: Set<String>
    )

    fun getLastLoggedInUsername(): String? {
        return sessionPrefs.getString("active_username", null)
    }

    fun setLastLoggedInUsername(username: String) {
        sessionPrefs.edit().putString("active_username", username).apply()
    }

    fun clearSession() {
        sessionPrefs.edit().remove("active_username").apply()
    }

    fun loadAccount(username: String): StoredHumanState? {
        val root = loadAllAccountsJson()
        val userObj = root.optJSONObject(username.trim().lowercase()) ?: return null

        val profObj = userObj.optJSONObject("profile") ?: return null
        val profile = ShowcaseProfile(
            displayName = profObj.optString("displayName", "Human Creator"),
            username = profObj.optString("username", username),
            bio = profObj.optString("bio", ""),
            postsCount = profObj.optInt("postsCount", 0),
            followersLabel = profObj.optString("followersLabel", "0"),
            followingCount = profObj.optInt("followingCount", 0),
            isVerified = profObj.optBoolean("isVerified", false),
            interests = jsonArrayToStringList(profObj.optJSONArray("interests"))
        )

        val postsList = mutableListOf<ShowcasePost>()
        val postsArr = userObj.optJSONArray("posts")
        if (postsArr != null) {
            for (i in 0 until postsArr.length()) {
                val p = postsArr.getJSONObject(i)
                val commentsList = mutableListOf<Pair<String, String>>()
                val commentsArr = p.optJSONArray("sampleComments")
                if (commentsArr != null) {
                    for (j in 0 until commentsArr.length()) {
                        val c = commentsArr.optJSONObject(j)
                        if (c != null) {
                            commentsList.add(c.optString("user", "member") to c.optString("text", ""))
                        }
                    }
                }
                postsList.add(
                    ShowcasePost(
                        id = p.optString("id", "p_$i"),
                        authorName = p.optString("authorName", profile.displayName),
                        username = p.optString("username", profile.username),
                        isVerified = p.optBoolean("isVerified", false),
                        timestamp = p.optString("timestamp", "Recent"),
                        caption = p.optString("caption", ""),
                        imageRes = if (p.has("imageRes") && p.optInt("imageRes", 0) != 0) p.optInt("imageRes") else null,
                        imageUri = p.optString("imageUri").takeIf { it.isNotBlank() },
                        worldTag = p.optString("worldTag").takeIf { it.isNotBlank() },
                        likes = p.optInt("likes", 0),
                        comments = p.optInt("comments", commentsList.size),
                        isLiked = p.optBoolean("isLiked", false),
                        isBookmarked = p.optBoolean("isBookmarked", false),
                        sampleComments = commentsList,
                        pollOptions = jsonArrayToStringList(p.optJSONArray("pollOptions"))
                    )
                )
            }
        }

        val inboxList = mutableListOf<ShowcaseInboxItem>()
        val inboxArr = userObj.optJSONArray("inbox")
        if (inboxArr != null) {
            for (i in 0 until inboxArr.length()) {
                val m = inboxArr.getJSONObject(i)
                inboxList.add(
                    ShowcaseInboxItem(
                        id = m.optString("id", "m_$i"),
                        name = m.optString("name", "Creator"),
                        handle = m.optString("handle", "@user"),
                        preview = m.optString("preview", ""),
                        timestamp = m.optString("timestamp", "Now"),
                        unreadCount = m.optInt("unreadCount", 0),
                        isNotification = m.optBoolean("isNotification", false)
                    )
                )
            }
        }

        val photoUris = jsonArrayToStringList(userObj.optJSONArray("photoUris"))
        val joinedCommunities = jsonArrayToStringList(userObj.optJSONArray("joinedCommunityIds")).toSet()

        return StoredHumanState(
            profile = profile,
            posts = postsList,
            inbox = inboxList,
            photoUris = photoUris,
            joinedCommunityIds = joinedCommunities
        )
    }

    fun saveAccount(
        profile: ShowcaseProfile,
        posts: List<ShowcasePost>,
        inbox: List<ShowcaseInboxItem>,
        photoUris: List<String>,
        joinedCommunityIds: Set<String> = emptySet()
    ) {
        val root = loadAllAccountsJson()
        val userKey = profile.username.trim().lowercase()
        if (userKey.isEmpty()) return

        val userObj = JSONObject()
        val profObj = JSONObject().apply {
            put("displayName", profile.displayName)
            put("username", profile.username)
            put("bio", profile.bio)
            put("postsCount", posts.size)
            put("followersLabel", profile.followersLabel)
            put("followingCount", profile.followingCount)
            put("isVerified", profile.isVerified)
            put("interests", JSONArray(profile.interests))
        }
        userObj.put("profile", profObj)

        val postsArr = JSONArray()
        posts.forEach { p ->
            postsArr.put(JSONObject().apply {
                put("id", p.id)
                put("authorName", p.authorName)
                put("username", p.username)
                put("isVerified", p.isVerified)
                put("timestamp", p.timestamp)
                put("caption", p.caption)
                if (p.imageRes != null) put("imageRes", p.imageRes)
                if (p.imageUri != null) put("imageUri", p.imageUri)
                if (p.worldTag != null) put("worldTag", p.worldTag)
                put("likes", p.likes)
                put("comments", p.comments)
                put("isLiked", p.isLiked)
                put("isBookmarked", p.isBookmarked)
                put("sampleComments", JSONArray().apply {
                    p.sampleComments.forEach { (u, t) ->
                        put(JSONObject().apply {
                            put("user", u)
                            put("text", t)
                        })
                    }
                })
                if (p.pollOptions.isNotEmpty()) {
                    put("pollOptions", JSONArray(p.pollOptions))
                }
            })
        }
        userObj.put("posts", postsArr)

        val inboxArr = JSONArray()
        inbox.forEach { m ->
            inboxArr.put(JSONObject().apply {
                put("id", m.id)
                put("name", m.name)
                put("handle", m.handle)
                put("preview", m.preview)
                put("timestamp", m.timestamp)
                put("unreadCount", m.unreadCount)
                put("isNotification", m.isNotification)
            })
        }
        userObj.put("inbox", inboxArr)
        userObj.put("photoUris", JSONArray(photoUris))
        userObj.put("joinedCommunityIds", JSONArray(joinedCommunityIds.toList()))

        root.put(userKey, userObj)
        saveAllAccountsJson(root)
        setLastLoggedInUsername(userKey)
    }

    fun findUserByDisplayNameOrHandle(input: String): StoredHumanState? {
        val clean = input.trim().lowercase().removePrefix("@")
        val direct = loadAccount(clean)
        if (direct != null) return direct

        val root = loadAllAccountsJson()
        val keys = root.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val userObj = root.optJSONObject(key)
            val prof = userObj?.optJSONObject("profile")
            val dName = prof?.optString("displayName", "")?.lowercase()
            if (dName == clean || key == clean) {
                return loadAccount(key)
            }
        }
        return null
    }

    private fun loadAllAccountsJson(): JSONObject {
        return try {
            if (accountsFile.exists()) {
                val txt = accountsFile.readText()
                if (txt.isNotBlank()) JSONObject(txt) else JSONObject()
            } else {
                JSONObject()
            }
        } catch (e: Exception) {
            JSONObject()
        }
    }

    private fun saveAllAccountsJson(root: JSONObject) {
        try {
            accountsFile.writeText(root.toString(2))
        } catch (e: Exception) {
            Log.e("OrbitHumanStorage", "Failed to save accounts: ${e.message}")
        }
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optString(i)
            if (item.isNotEmpty()) list.add(item)
        }
        return list
    }
}

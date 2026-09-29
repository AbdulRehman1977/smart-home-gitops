package com.example.smarthomegitops.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.util.Base64
import org.json.JSONObject


data class PullRequestComment(
    val pullRequestNumber: Int,
    val body: String
)

class GitHubRepository(
    private val api: GitHubApi,
    private val token: String
) {
    //here
    suspend fun getOpenPullRequestComments(
        owner: String,
        repository: String
    ): List<PullRequestComment> {
        val authorization = "Bearer $token"

        return api.getOpenPullRequests(
            authorization = authorization,
            owner = owner,
            repo = repository
        ).flatMap { pullRequest ->
            api.getPullRequestComments(
                authorization = authorization,
                owner = owner,
                repo = repository,
                pullRequestNumber = pullRequest.number
            ) .mapNotNull { comment ->
                comment.body?.let { body ->
                    PullRequestComment(pullRequest.number, body)
                }
            }
        }
    }


    suspend fun closePullRequest(
        owner: String,
        repository: String,
        pullRequestNumber: Int
    ) {
        api.closePullRequest(
            authorization = "Bearer $token",
            owner = owner,
            repo = repository,
            pullRequestNumber = pullRequestNumber,
            request = PullRequestStateRequest(state = "closed")
        )
    }

    private fun updatedHouseConfig(encodedContent: String): String {
        val decoded = String(Base64.decode(encodedContent, Base64.DEFAULT), Charsets.UTF_8)
        val json = JSONObject(decoded)

        json.put("target_temperature", 17.0)
        json.put("last_updated_by", "Android-Operator")

        return Base64.encodeToString(
            json.toString().toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
    }

    suspend fun updateHouseConfigForMerge(
        owner: String,
        repository: String
    ) {
        val currentFile = api.getHouseConfig(
            authorization = "Bearer $token",
            owner = owner,
            repo = repository
        )
        val newContent = updatedHouseConfig(currentFile.content)
        api.updateHouseConfig(
            authorization = "Bearer $token",
            owner = owner,
            repo = repository,
            request = UpdateFileRequest(
                message = "Force Merge: update house configuration",
                content = newContent,
                sha = currentFile.sha,
                branch = "main"
            )
        ).use { }
    }

    companion object {
        fun create(token: String): GitHubRepository {
            val api = Retrofit.Builder()
                .baseUrl("https://api.github.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GitHubApi::class.java)
//here
            return GitHubRepository(api, token)
        }
    }
}
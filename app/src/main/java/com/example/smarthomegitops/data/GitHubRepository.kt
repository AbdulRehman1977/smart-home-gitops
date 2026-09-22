package com.example.smarthomegitops.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GitHubRepository(
    private val api: GitHubApi,
    private val token: String
) {
    suspend fun getOpenPullRequestComments(
        owner: String,
        repository: String
    ): List<String> {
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
            ).mapNotNull { comment -> comment.body }
        }
    }
    companion object {
        fun create(token: String): GitHubRepository {
            val api = Retrofit.Builder()
                .baseUrl("https://api.github.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GitHubApi::class.java)

            return GitHubRepository(api, token)
        }
    }
}
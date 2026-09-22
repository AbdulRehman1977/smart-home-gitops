package com.example.smarthomegitops.data
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

data class GitHubPullRequest(
    val number: Int
)

data class GitHubComment(
    val body: String?
)

interface GitHubApi {

    @GET("repos/{owner}/{repo}/pulls")
    suspend fun getOpenPullRequests(
        @Header("Authorization") authorization: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("state") state: String = "open"
    ): List<GitHubPullRequest>

    @GET("repos/{owner}/{repo}/issues/{pullRequestNumber}/comments")
    suspend fun getPullRequestComments(
        @Header("Authorization") authorization: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("pullRequestNumber") pullRequestNumber: Int
    ): List<GitHubComment>
}
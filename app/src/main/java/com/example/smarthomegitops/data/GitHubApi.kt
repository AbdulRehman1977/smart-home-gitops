package com.example.smarthomegitops.data
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PATCH
import retrofit2.http.Body
import retrofit2.http.PUT
import okhttp3.ResponseBody
data class GitHubPullRequest(
    val number: Int
)

data class GitHubComment(
    val body: String?
)

data class PullRequestStateRequest(
    val state: String
)

data class GitHubFileContent(
    val content: String,
    val sha: String
)

data class UpdateFileRequest(
    val message: String,
    val content: String,
    val sha: String,
    val branch: String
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

    @PATCH("repos/{owner}/{repo}/pulls/{pullRequestNumber}")
    suspend fun closePullRequest(
        @Header("Authorization") authorization: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("pullRequestNumber") pullRequestNumber: Int,
        @Body request: PullRequestStateRequest
    ): GitHubPullRequest

    @GET("repos/{owner}/{repo}/contents/house_config.json")
    suspend fun getHouseConfig(
        @Header("Authorization") authorization: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("ref") branch: String = "main"
    ): GitHubFileContent

    @PUT("repos/{owner}/{repo}/contents/house_config.json")
    suspend fun updateHouseConfig(
        @Header("Authorization") authorization: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Body request: UpdateFileRequest
    ): ResponseBody
}
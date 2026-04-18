package com.lievito.app.feature_posts.domain.model

fun createUser(
    userId: String = "user-1",
    username: String = "testuser",
    displayName: String = "Test User",
    profilePicture: String = "https://example.com/pic.jpg"
) = User(
    userId = userId,
    username = username,
    displayName = displayName,
    profilePicture = profilePicture
)

fun createPost(
    id: String = "post-1",
    title: String = "Test Post",
    content: String = "This is a test post content",
    createdAt: String = "2023-10-27T10:00:00Z",
    updatedAt: String = "2023-10-27T10:00:00Z",
    author: User = createUser(),
    commentsCount: Int = 0,
    likesCount: Int = 0,
    images: List<String> = emptyList(),
    isLikedByMe: Boolean = false
) = Post(
    id = id,
    title = title,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    author = author,
    commentsCount = commentsCount,
    likesCount = likesCount,
    images = images,
    isLikedByMe = isLikedByMe
)

fun createComment(
    id: String = "comment-1",
    content: String = "Test Comment",
    createdAt: String = "2023-10-27T10:05:00Z",
    updatedAt: String = "2023-10-27T10:05:00Z",
    author: User = createUser(),
    repliesCount: Int = 0,
    likes: Int = 0,
    parentId: String? = null,
    postId: String = "post-1",
    isLikedByMe: Boolean = false
) = Comment(
    id = id,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    author = author,
    repliesCount = repliesCount,
    likes = likes,
    parentId = parentId,
    postId = postId,
    isLikedByMe = isLikedByMe
)

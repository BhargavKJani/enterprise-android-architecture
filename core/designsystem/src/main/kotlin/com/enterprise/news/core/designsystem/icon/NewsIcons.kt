package com.enterprise.news.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector

/** Single place that maps app concepts to icons, so swapping an icon never touches feature code. */
object NewsIcons {
    val Feed: ImageVector = Icons.Filled.Home
    val FeedOutlined: ImageVector = Icons.Outlined.Home
    val Bookmark: ImageVector = Icons.Filled.Bookmark
    val BookmarkBorder: ImageVector = Icons.Outlined.BookmarkBorder
    val Back: ImageVector = Icons.AutoMirrored.Filled.ArrowBack
    val Offline: ImageVector = Icons.Filled.CloudOff
    val OpenInNew: ImageVector = Icons.AutoMirrored.Filled.OpenInNew
}

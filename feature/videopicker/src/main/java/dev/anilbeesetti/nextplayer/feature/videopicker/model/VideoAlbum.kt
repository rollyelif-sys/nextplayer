package dev.anilbeesetti.nextplayer.feature.videopicker.model

import androidx.compose.runtime.Immutable
import dev.anilbeesetti.nextplayer.core.common.extensions.prettyName
import dev.anilbeesetti.nextplayer.core.model.Video
import java.io.File

const val ALL_VIDEOS_ALBUM_ID = "__ALL_VIDEOS__"
const val CAMERA_ALBUM_ID = "__CAMERA__"
const val SCREEN_RECORDER_ALBUM_ID = "__SCREEN_RECORDER__"

@Immutable
data class VideoAlbum(
    val id: String,
    val name: String,
    val videoCount: Int,
    val coverUri: String,
    val latestModified: Long,
    val isCommon: Boolean = false,
)

@Immutable
data class AlbumGalleryData(
    val commonAlbums: List<VideoAlbum> = emptyList(),
    val moreAlbums: List<VideoAlbum> = emptyList(),
) {
    val isEmpty: Boolean
        get() = commonAlbums.isEmpty() && moreAlbums.isEmpty()
}

private val CAMERA_FOLDER_PATTERNS = listOf(
    "/dcim/camera",
    "/dcim/100andro",
    "/dcim/100media",
    "/dcim/opencamera",
)

private val SCREEN_RECORDER_KEYWORDS = listOf(
    "screenrecorder",
    "screen_recorder",
    "screenrecordings",
    "screen_recordings",
    "screenrecord",
    "screen_record",
    "screenrecords",
    "screen_records",
    "录屏",
)

fun isCameraFolderPath(path: String): Boolean {
    val normalized = path.replace('\\', '/').trimEnd('/').lowercase()
    return CAMERA_FOLDER_PATTERNS.any { pattern ->
        normalized.endsWith(pattern) || normalized.contains("$pattern/")
    }
}

fun isScreenRecorderFolderPath(path: String): Boolean {
    val normalized = path.replace('\\', '/').trimEnd('/').lowercase()
    val folderName = normalized.substringAfterLast('/')
    return SCREEN_RECORDER_KEYWORDS.any { keyword ->
        folderName.contains(keyword) || normalized.contains("/$keyword/")
    }
}

fun buildAlbumGallery(
    videos: List<Video>,
    allVideosTitle: String = "全部视频",
    cameraTitle: String = "相机",
    screenRecorderTitle: String = "录屏",
): AlbumGalleryData {
    if (videos.isEmpty()) return AlbumGalleryData()

    val commonAlbums = mutableListOf<VideoAlbum>()

    // 1. 全部视频
    val latestAllVideo = videos.latestVideo()
    if (latestAllVideo != null) {
        commonAlbums += VideoAlbum(
            id = ALL_VIDEOS_ALBUM_ID,
            name = allVideosTitle,
            videoCount = videos.size,
            coverUri = latestAllVideo.uriString,
            latestModified = latestAllVideo.latestTimestamp(),
            isCommon = true,
        )
    }

    // 2. 相机
    val cameraVideos = videos.filter { isCameraFolderPath(it.parentPath) }
    val latestCameraVideo = cameraVideos.latestVideo()
    if (latestCameraVideo != null) {
        commonAlbums += VideoAlbum(
            id = CAMERA_ALBUM_ID,
            name = cameraTitle,
            videoCount = cameraVideos.size,
            coverUri = latestCameraVideo.uriString,
            latestModified = latestCameraVideo.latestTimestamp(),
            isCommon = true,
        )
    }

    // 3. 录屏
    val screenRecorderVideos = videos.filter {
        !isCameraFolderPath(it.parentPath) && isScreenRecorderFolderPath(it.parentPath)
    }
    val latestScreenRecorderVideo = screenRecorderVideos.latestVideo()
    if (latestScreenRecorderVideo != null) {
        commonAlbums += VideoAlbum(
            id = SCREEN_RECORDER_ALBUM_ID,
            name = screenRecorderTitle,
            videoCount = screenRecorderVideos.size,
            coverUri = latestScreenRecorderVideo.uriString,
            latestModified = latestScreenRecorderVideo.latestTimestamp(),
            isCommon = true,
        )
    }

    // 4. 更多相册：其余所有包含视频的文件夹，按最近更新时间倒序排列
    val remainingVideos = videos.filter { video ->
        !isCameraFolderPath(video.parentPath) && !isScreenRecorderFolderPath(video.parentPath)
    }

    val moreAlbums = remainingVideos
        .groupBy { it.parentPath }
        .mapNotNull { (parentPath, folderVideos) ->
            val latestVideo = folderVideos.latestVideo() ?: return@mapNotNull null
            val displayName = if (parentPath.isBlank()) {
                "其他视频"
            } else {
                File(parentPath).prettyName
            }
            VideoAlbum(
                id = parentPath,
                name = displayName,
                videoCount = folderVideos.size,
                coverUri = latestVideo.uriString,
                latestModified = latestVideo.latestTimestamp(),
                isCommon = false,
            )
        }
        .sortedWith(
            compareByDescending<VideoAlbum> { it.latestModified }
                .thenByDescending { it.videoCount },
        )

    return AlbumGalleryData(
        commonAlbums = commonAlbums,
        moreAlbums = moreAlbums,
    )
}

fun filterVideosForAlbum(videos: List<Video>, albumId: String): List<Video> = when (albumId) {
    ALL_VIDEOS_ALBUM_ID -> videos
    CAMERA_ALBUM_ID -> videos.filter { isCameraFolderPath(it.parentPath) }
    SCREEN_RECORDER_ALBUM_ID -> videos.filter {
        !isCameraFolderPath(it.parentPath) && isScreenRecorderFolderPath(it.parentPath)
    }
    else -> videos.filter { it.parentPath == albumId }
}

fun resolveAlbumDisplayName(
    albumId: String?,
    explicitName: String? = null,
    allVideosTitle: String = "全部视频",
    cameraTitle: String = "相机",
    screenRecorderTitle: String = "录屏",
): String? {
    if (albumId == null) return null
    if (!explicitName.isNullOrBlank()) return explicitName
    return when (albumId) {
        ALL_VIDEOS_ALBUM_ID -> allVideosTitle
        CAMERA_ALBUM_ID -> cameraTitle
        SCREEN_RECORDER_ALBUM_ID -> screenRecorderTitle
        else -> File(albumId).prettyName
    }
}

private fun List<Video>.latestVideo(): Video? = maxByOrNull { it.latestTimestamp() }

private fun Video.latestTimestamp(): Long = maxOf(dateModified, dateAdded)

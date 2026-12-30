package com.error.your_flow.data

data class InvidiousSearchItem(
    val title: String?=null,
    val videoId: String?=null,
    val author: String?=null,
    val videoThumbnails: List<InvidiousThumbnail>? = emptyList()
)
data class InvidiousThumbnail(
    val quality: String?=null,
    val url: String?=null
)
data class InvidiousVideoResponse(
    val title: String?= null,
    val author: String?=null,
    val lengthSeconds: Long = 0L,
    val adaptiveFormats: List<InvidiousFormat>? = emptyList(),
    val formatStreams: List<InvidiousFormat>? = emptyList()
)
data class InvidiousFormat(
    val url: String? = null,
    val type: String? = null,
    val bitrate: Long? = null,
    val container: String? = null,
    val encoding: String? = null
)

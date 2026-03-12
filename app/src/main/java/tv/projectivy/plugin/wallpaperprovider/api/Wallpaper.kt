package tv.projectivy.plugin.wallpaperprovider.api

import android.os.Parcel
import android.os.Parcelable

/**
 * Wallpaper data class for Projectivy plugin API.
 * Package must match AIDL declaration.
 */
data class Wallpaper(
    val uri: String,
    val type: Int = WallpaperType.IMAGE,
    val displayMode: Int = WallpaperDisplayMode.CROP,
    val title: String? = null,
    val source: String? = null,
    val author: String? = null,
    val actionUri: String? = null
) : Parcelable {

    constructor(parcel: Parcel) : this(
        uri = parcel.readString() ?: "",
        type = parcel.readInt(),
        displayMode = parcel.readInt(),
        title = parcel.readString(),
        source = parcel.readString(),
        author = parcel.readString(),
        actionUri = parcel.readString()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(uri)
        parcel.writeInt(type)
        parcel.writeInt(displayMode)
        parcel.writeString(title)
        parcel.writeString(source)
        parcel.writeString(author)
        parcel.writeString(actionUri)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Wallpaper> {
        override fun createFromParcel(parcel: Parcel): Wallpaper = Wallpaper(parcel)
        override fun newArray(size: Int): Array<Wallpaper?> = arrayOfNulls(size)
    }
}

object WallpaperType {
    const val IMAGE = 0
    const val DRAWABLE = 1
    const val ANIMATED_DRAWABLE = 2
    const val LOTTIE = 3
    const val VIDEO = 4
    const val COLOR = 5
}

object WallpaperDisplayMode {
    const val DEFAULT = 0
    const val CROP = 1
    const val STRETCH = 2
    const val BLUR = 3
    const val FIT_CENTER = 4
}

package tv.projectivy.plugin.wallpaperprovider.api

import android.os.Parcel
import android.os.Parcelable

/**
 * Event sealed class hierarchy for Projectivy plugin API.
 * Package must match AIDL declaration.
 */
sealed class Event : Parcelable {

    data object TimeElapsed : Event() {
        override fun writeToParcel(parcel: Parcel, flags: Int) {
            parcel.writeInt(TYPE_TIME_ELAPSED)
        }

        override fun describeContents(): Int = 0
    }

    data class NowPlayingChanged(
        val isPlaying: Boolean,
        val title: String?,
        val artist: String?,
        val album: String?,
        val iconUri: String?
    ) : Event() {
        constructor(parcel: Parcel) : this(
            isPlaying = parcel.readByte() != 0.toByte(),
            title = parcel.readString(),
            artist = parcel.readString(),
            album = parcel.readString(),
            iconUri = parcel.readString()
        )

        override fun writeToParcel(parcel: Parcel, flags: Int) {
            parcel.writeInt(TYPE_NOW_PLAYING_CHANGED)
            parcel.writeByte(if (isPlaying) 1 else 0)
            parcel.writeString(title)
            parcel.writeString(artist)
            parcel.writeString(album)
            parcel.writeString(iconUri)
        }

        override fun describeContents(): Int = 0
    }

    data class CardFocused(
        val lightColor: Int,
        val darkColor: Int,
        val title: String?,
        val packageName: String?
    ) : Event() {
        constructor(parcel: Parcel) : this(
            lightColor = parcel.readInt(),
            darkColor = parcel.readInt(),
            title = parcel.readString(),
            packageName = parcel.readString()
        )

        override fun writeToParcel(parcel: Parcel, flags: Int) {
            parcel.writeInt(TYPE_CARD_FOCUSED)
            parcel.writeInt(lightColor)
            parcel.writeInt(darkColor)
            parcel.writeString(title)
            parcel.writeString(packageName)
        }

        override fun describeContents(): Int = 0
    }

    data class ProgramCardFocused(
        val title: String?,
        val type: String?,
        val iconUri: String?,
        val iconAspectRatio: Float
    ) : Event() {
        constructor(parcel: Parcel) : this(
            title = parcel.readString(),
            type = parcel.readString(),
            iconUri = parcel.readString(),
            iconAspectRatio = parcel.readFloat()
        )

        override fun writeToParcel(parcel: Parcel, flags: Int) {
            parcel.writeInt(TYPE_PROGRAM_CARD_FOCUSED)
            parcel.writeString(title)
            parcel.writeString(type)
            parcel.writeString(iconUri)
            parcel.writeFloat(iconAspectRatio)
        }

        override fun describeContents(): Int = 0
    }

    data class LauncherIdleModeChanged(
        val isIdle: Boolean
    ) : Event() {
        constructor(parcel: Parcel) : this(
            isIdle = parcel.readByte() != 0.toByte()
        )

        override fun writeToParcel(parcel: Parcel, flags: Int) {
            parcel.writeInt(TYPE_LAUNCHER_IDLE_MODE_CHANGED)
            parcel.writeByte(if (isIdle) 1 else 0)
        }

        override fun describeContents(): Int = 0
    }

    companion object CREATOR : Parcelable.Creator<Event> {
        private const val TYPE_TIME_ELAPSED = 1
        private const val TYPE_NOW_PLAYING_CHANGED = 2
        private const val TYPE_CARD_FOCUSED = 4
        private const val TYPE_PROGRAM_CARD_FOCUSED = 8
        private const val TYPE_LAUNCHER_IDLE_MODE_CHANGED = 16

        override fun createFromParcel(parcel: Parcel): Event {
            return when (parcel.readInt()) {
                TYPE_TIME_ELAPSED -> TimeElapsed
                TYPE_NOW_PLAYING_CHANGED -> NowPlayingChanged(parcel)
                TYPE_CARD_FOCUSED -> CardFocused(parcel)
                TYPE_PROGRAM_CARD_FOCUSED -> ProgramCardFocused(parcel)
                TYPE_LAUNCHER_IDLE_MODE_CHANGED -> LauncherIdleModeChanged(parcel)
                else -> TimeElapsed
            }
        }

        override fun newArray(size: Int): Array<Event?> = arrayOfNulls(size)
    }
}

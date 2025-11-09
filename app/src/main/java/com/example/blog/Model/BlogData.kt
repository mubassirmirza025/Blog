package com.example.blog.Model

import android.os.Parcel
import android.os.Parcelable

data class BlogData(
    var heading: String? = "null",
    val profileName: String? = "null",
    val date: String? = "null",
    val userId: String? = "null",
    var post: String? = "null",
    var likeCount: Int = 0,
//    val profileImage:String? = "null",
    var isSaved: Boolean = false,
    var postId: String = "null",
    var likedBy: MutableList<String>? = null,
): Parcelable {
  constructor(parcel: Parcel?): this(
      parcel?.readString(),
      parcel?.readString(),
      parcel?.readString(),
      parcel?.readString(),
      parcel?.readString(),
      parcel?.readInt() ?: 0,
//      parcel?.readString(),
      parcel?.readByte() != 0.toByte(),
      parcel?.readString() ?:"null",
  )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(heading)
        parcel.writeString(profileName)
        parcel.writeString(date)
        parcel.writeString(userId)
        parcel.writeString(post)
        parcel.writeInt(likeCount)
//        parcel.writeString(profileImage),
        parcel.writeByte(if (isSaved) 1 else 0)
        parcel.writeString(postId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<BlogData>{
        override fun createFromParcel(source: Parcel?): BlogData {
            return BlogData(source)
        }

        override fun newArray(size: Int): Array<out BlogData?>? {
            return arrayOfNulls(size)
        }

    }
}



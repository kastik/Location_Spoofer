package com.kastik.locationspoofer.datastore.serializer

import androidx.datastore.core.Serializer
import com.kastik.locationspoofer.datastore.proto.SavedPlacesProto
import java.io.InputStream
import java.io.OutputStream

object SavedPlacesSerializer : Serializer<SavedPlacesProto> {
    override val defaultValue: SavedPlacesProto = SavedPlacesProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): SavedPlacesProto {
        return try {
            SavedPlacesProto.parseFrom(input)
        }catch (_: Exception){
            SavedPlacesProto.getDefaultInstance()
        }
    }

    override suspend fun writeTo(
        t: SavedPlacesProto,
        output: OutputStream
    ) {
        t.writeTo(output)
    }

}

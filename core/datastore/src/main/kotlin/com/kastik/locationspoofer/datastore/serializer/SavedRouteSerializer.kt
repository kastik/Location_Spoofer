package com.kastik.locationspoofer.datastore.serializer

import androidx.datastore.core.Serializer
import com.kastik.locationspoofer.datastore.proto.SavedRoutesProto
import java.io.InputStream
import java.io.OutputStream

object SavedRouteSerializer : Serializer<SavedRoutesProto> {
    override val defaultValue: SavedRoutesProto = SavedRoutesProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): SavedRoutesProto {
        return try {
            SavedRoutesProto.parseFrom(input)
        }catch (_ : Exception){
            SavedRoutesProto.getDefaultInstance()
        }
    }

    override suspend fun writeTo(
        t: SavedRoutesProto,
        output: OutputStream
    ) {
        t.writeTo(output)
    }

}

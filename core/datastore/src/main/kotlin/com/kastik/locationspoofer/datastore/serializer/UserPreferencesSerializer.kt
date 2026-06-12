package com.kastik.locationspoofer.datastore.serializer

import androidx.datastore.core.Serializer
import com.kastik.locationspoofer.datastore.proto.UserPreferencesProto
import java.io.InputStream
import java.io.OutputStream

object UserPreferencesSerializer : Serializer<UserPreferencesProto> {
    override val defaultValue: UserPreferencesProto = UserPreferencesProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): UserPreferencesProto {
        return try {
            UserPreferencesProto.parseFrom(input)
        }catch (_ : Exception){
            UserPreferencesProto.getDefaultInstance()
        }
    }

    override suspend fun writeTo(
        t: UserPreferencesProto,
        output: OutputStream
    ) {
        t.writeTo(output)
    }

}

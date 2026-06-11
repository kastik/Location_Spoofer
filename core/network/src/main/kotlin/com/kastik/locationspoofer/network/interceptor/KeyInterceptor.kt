package com.kastik.locationspoofer.network.interceptor

import com.kastik.locationspoofer.network.BuildConfig
import io.grpc.CallOptions
import io.grpc.Channel
import io.grpc.ClientCall
import io.grpc.ClientInterceptor
import io.grpc.ForwardingClientCall
import io.grpc.Metadata
import io.grpc.MethodDescriptor
import javax.inject.Inject

class KeyInterceptor @Inject constructor(

): ClientInterceptor {

    private val apiKeyHeader = Metadata.Key.of(
        "x-goog-api-key",
        Metadata.ASCII_STRING_MARSHALLER
    )

    private val mapsApiKey = BuildConfig.MAPS_API_KEY

    override fun <ReqT, RespT> interceptCall(
        method: MethodDescriptor<ReqT, RespT>, callOptions: CallOptions, next: Channel
    ): ClientCall<ReqT, RespT> {
        val call = next.newCall(method, callOptions)
        return object : ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(call) {
            override fun start(responseListener: Listener<RespT>, headers: Metadata) {
                headers.put(apiKeyHeader, mapsApiKey)
                super.start(responseListener, headers)
            }
        }
    }
}
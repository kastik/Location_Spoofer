package com.kastik.locationspoofer.network.interceptor

import io.grpc.CallOptions
import io.grpc.Channel
import io.grpc.ClientCall
import io.grpc.ClientInterceptor
import io.grpc.ForwardingClientCall
import io.grpc.Metadata
import io.grpc.MethodDescriptor
import javax.inject.Inject


class FieldMaskInterceptor @Inject constructor(

): ClientInterceptor {

    private val fieldMaskHeader = Metadata.Key.of(
        "x-goog-fieldmask",
        Metadata.ASCII_STRING_MARSHALLER
    )

    override fun <ReqT, RespT> interceptCall(
        method: MethodDescriptor<ReqT, RespT>, callOptions: CallOptions, next: Channel
    ): ClientCall<ReqT, RespT> {
        val call = next.newCall(method, callOptions)
        return object : ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(call) {
            override fun start(responseListener: Listener<RespT>, headers: Metadata) {
                headers.put(fieldMaskHeader, "*") //TODO
                super.start(responseListener, headers)
            }
        }
    }
}
package com.kastik.locationspoofer.network.interceptor

import android.util.Log
import io.grpc.CallOptions
import io.grpc.Channel
import io.grpc.ClientCall
import io.grpc.ClientInterceptor
import io.grpc.ForwardingClientCall
import io.grpc.ForwardingClientCallListener
import io.grpc.Metadata
import io.grpc.MethodDescriptor
import javax.inject.Inject

class LoggingInterceptor @Inject constructor(

) : ClientInterceptor {
    override fun <ReqT, RespT> interceptCall(
        method: MethodDescriptor<ReqT, RespT>, callOptions: CallOptions, next: Channel
    ): ClientCall<ReqT, RespT> {
        val call = next.newCall(method, callOptions)

        return object : ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(call) {

            override fun start(responseListener: Listener<RespT>, headers: Metadata) {
                val loggingListener =
                    object : ForwardingClientCallListener.SimpleForwardingClientCallListener<RespT>(
                        responseListener
                    ) {
                        override fun onMessage(message: RespT) {
                            Log.d("MyLog", "\ngRPC Response: \n$message")
                            super.onMessage(message)
                        }
                    }
                super.start(loggingListener, headers)
            }
        }
    }
}

plugins {
    alias(libs.plugins.kastik.library.jvm)
    alias(libs.plugins.protobuf)
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.1"
    }

    plugins {
        maybeCreate("grpc").apply {
            artifact = "io.grpc:protoc-gen-grpc-java:1.60.0"
        }
        maybeCreate("grpckt").apply {
            artifact = "io.grpc:protoc-gen-grpc-kotlin:1.4.1:jdk8@jar"
        }
    }

    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                named("java") {
                    option("lite")
                }
            }
            task.plugins {
                create("grpc") {
                    option("lite")
                }
                create("grpckt") {
                    option("lite")
                }
            }
        }
    }
}

dependencies {
    api(libs.grpc.kotlin.stub)
    api(libs.grpc.protobuf.lite)
    api(libs.google.protobuf.kotlin.lite)

    protobuf(libs.proto.google.common.protos)
    protobuf(libs.grpc.google.maps.places.v1)
    protobuf(libs.grpc.google.maps.routing.v2)

    implementation(libs.kotlinx.coroutines.core)
}
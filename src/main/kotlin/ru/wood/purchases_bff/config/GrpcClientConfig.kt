package ru.wood.purchases_bff.config

import io.grpc.Channel
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import jakarta.annotation.PreDestroy
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.wood.purchases.proto.PurchaseServiceGrpcKt.PurchaseServiceCoroutineStub
import java.util.concurrent.TimeUnit

@Configuration
class GrpcClientConfig(
    private val properties: GrpcClientProperties,
) {

    private lateinit var channel: ManagedChannel

    @Bean
    fun purchaseServiceChannel(): Channel {
        val builder = ManagedChannelBuilder.forAddress(properties.host, properties.port)
            .usePlaintext()
            .keepAliveTime(30, TimeUnit.SECONDS)
            .keepAliveTimeout(10, TimeUnit.SECONDS)
            .keepAliveWithoutCalls(true)

        channel = builder.build()
        return channel
    }

    @Bean
    fun purchaseServiceStub(channel: Channel): PurchaseServiceCoroutineStub {
        return PurchaseServiceCoroutineStub(channel)
            .withDeadlineAfter(2L, TimeUnit.SECONDS)
    }

    @PreDestroy
    fun shutdown() {
        channel.shutdown()
    }
}

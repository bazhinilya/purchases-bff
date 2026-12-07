package ru.wood.purchases_bff.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "grpc.purchase-service")
data class GrpcClientProperties(
    var host: String = "localhost",
    var port: Int = 9090,
)

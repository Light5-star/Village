package village.xuhh.`fun`.model

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val id: Long? = null,
    val userId: Long? = null,
    val productId: Long? = null,
    val quantity: Int? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val productName: String? = null,
    val productImage: String? = null,
    val productPrice: Double? = null,
    val productStock: Int? = null,
    val productUnit: String? = null,
    val totalPrice: Double? = null,
    val selected: Boolean? = false
)

@Serializable
data class Order(
    val id: Long? = null,
    val orderNo: String? = null,
    val userId: Long? = null,
    val totalAmount: Double? = null,
    val discountAmount: Double? = null,
    val actualAmount: Double? = null,
    val paymentMethod: String? = null,
    val paymentStatus: Int? = null,
    val orderStatus: Int? = null,
    val deliveryAddress: String? = null,
    val deliveryName: String? = null,
    val deliveryPhone: String? = null,
    val remark: String? = null,
    val paymentTime: String? = null,
    val deliveryTime: String? = null,
    val receivedTime: String? = null,
    val cancelledTime: String? = null,
    val cancelReason: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val orderItems: List<OrderItem>? = null,
    val statusDesc: String? = null,
    val paymentStatusDesc: String? = null
)

@Serializable
data class OrderItem(
    val id: Long? = null,
    val orderId: Long? = null,
    val productId: Long? = null,
    val productName: String? = null,
    val productImage: String? = null,
    val productPrice: Double? = null,
    val quantity: Int? = null,
    val totalPrice: Double? = null,
    val productOrigin: String? = null,
    val createdAt: String? = null
)

@Serializable
data class Address(
    val id: Long? = null,
    val userId: Long? = null,
    val receiverName: String? = null,
    val receiverPhone: String? = null,
    val province: String? = null,
    val city: String? = null,
    val district: String? = null,
    val detailAddress: String? = null,
    val postalCode: String? = null,
    val isDefault: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class CreateOrderFromCartRequest(
    val productIds: List<Long>,
    val deliveryAddress: String,
    val deliveryName: String,
    val deliveryPhone: String,
    val paymentMethod: String,
    val totalAmount: Double,
    val actualAmount: Double,
    val discountAmount: Double? = null,
    val remark: String? = null
)

@Serializable
data class PaymentRequest(
    val orderNo: String,
    val paymentMethod: String
)

@Serializable
data class OrderStatistics(
    val totalOrders: Int? = null,
    val pendingPayment: Int? = null,
    val pendingDelivery: Int? = null,
    val pendingReceive: Int? = null,
    val completed: Int? = null,
    val cancelled: Int? = null
)

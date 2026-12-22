package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OrderRepository(
    private val orderDao: OrderDao,
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val allOrders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()

    private val _bizInfo = MutableStateFlow(loadBizInfo())
    val bizInfo: StateFlow<BizInfo> = _bizInfo.asStateFlow()

    private val _nextSeq = MutableStateFlow(prefs.getInt(KEY_ORDER_SEQ, DEFAULT_START_SEQ))
    val nextSeq: StateFlow<Int> = _nextSeq.asStateFlow()

    private fun loadBizInfo(): BizInfo {
        val phone = prefs.getString(KEY_BIZ_PHONE, BizInfo.DEFAULT_PHONE) ?: BizInfo.DEFAULT_PHONE
        val address = prefs.getString(KEY_BIZ_ADDRESS, BizInfo.DEFAULT_ADDRESS) ?: BizInfo.DEFAULT_ADDRESS
        return BizInfo(phone = phone, address = address)
    }

    fun updateBizInfo(phone: String, address: String) {
        val updated = BizInfo(phone = phone, address = address)
        prefs.edit()
            .putString(KEY_BIZ_PHONE, phone)
            .putString(KEY_BIZ_ADDRESS, address)
            .apply()
        _bizInfo.value = updated
    }

    fun getNextOrderNo(): String = "AF-${_nextSeq.value}"

    suspend fun saveNewOrder(order: OrderEntity) {
        orderDao.upsertOrder(order)
        val incremented = _nextSeq.value + 1
        prefs.edit().putInt(KEY_ORDER_SEQ, incremented).apply()
        _nextSeq.value = incremented
    }

    suspend fun updateExistingOrder(order: OrderEntity) {
        orderDao.upsertOrder(order)
    }

    suspend fun deleteOrder(id: String) {
        orderDao.deleteOrderById(id)
    }

    companion object {
        private const val PREFS_NAME = "anvi_fresh_prefs_v1"
        private const val KEY_ORDER_SEQ = "order_seq"
        private const val KEY_BIZ_PHONE = "biz_phone"
        private const val KEY_BIZ_ADDRESS = "biz_address"
        private const val DEFAULT_START_SEQ = 1001
    }
}

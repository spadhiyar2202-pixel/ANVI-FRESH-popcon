package com.example.domain

import com.example.data.OrderEntity
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

object AnviConstants {
    const val FLAVOR_SALTED = "ક્લાસિક સોલ્ટેડ પોપકોર્ન"
    const val FLAVOR_BUTTER = "બટર મસાલા પોપકોર્ન"
    const val FLAVOR_CHEESE = "ચીઝ પોપકોર્ન"
    const val FLAVOR_CARAMEL = "કેરેમલ પોપકોર્ન"
    const val FLAVOR_LUMPSUM = "ઉચક મજૂરી"

    val FLAVORS = listOf(
        FLAVOR_SALTED,
        FLAVOR_BUTTER,
        FLAVOR_CHEESE,
        FLAVOR_CARAMEL,
        FLAVOR_LUMPSUM,
    )

    val TIME_SLOTS = listOf("સવારે", "બપોરે", "સાંજે")

    val EVENT_TYPES = listOf(
        "લગ્ન પ્રસંગ",
        "બર્થ ડે પાર્ટી",
        "દાંડિયા રાસ",
    )

    const val WORKER_RATE = 200
    const val MACHINE_RATE = 500
    const val DEFAULT_VEHICLE_COST = 200
    const val DEFAULT_MATERIAL_RATE = 10.0
    const val DEFAULT_LUMPSUM_RATE = 4.0
    const val DEFAULT_GUESTS = 500
}

data class MaterialItem(
    val name: String,
    val rateLabel: String,
    val qtyLabel: String,
    val cost: Int,
)

data class MaterialBreakdown(
    val items: List<MaterialItem>,
    val totalCost: Int,
)

data class OrderStats(
    val guests: Int,
    val rate: Double,
    val advance: Int,
    val balance: Int,
    val isLumpsum: Boolean,
    val workers: Int,
    val workerCost: Int,
    val machines: Int,
    val machineCost: Int,
    val vehicleCost: Int,
    val opsCost: Int,
    val materialBreakdown: MaterialBreakdown,
    val matCost: Int,
    val revenue: Int,
    val lumpsumNet: Int,
    val profit: Int,
)

data class MonthlyMachineReport(
    val monthKey: String,
    val orderCount: Int,
    val machineCount: Int,
    val machineRent: Int,
)

data class DashboardSummary(
    val totalRevenue: Int = 0,
    val totalMaterialCost: Int = 0,
    val totalOpsCost: Int = 0,
    val totalNetProfit: Int = 0,
    val totalMachineRent: Int = 0,
    val monthlyReports: List<MonthlyMachineReport> = emptyList(),
)

object OrderCalculator {

    private fun roundTo(value: Double, decimals: Int): Double {
        var factor = 1.0
        repeat(decimals) { factor *= 10.0 }
        return (value * factor).roundToInt() / factor
    }

    private fun formatQty(value: Double, maxDecimals: Int): String {
        val pattern = "0." + "#".repeat(maxDecimals)
        return DecimalFormat(pattern).apply {
            decimalFormatSymbols = java.text.DecimalFormatSymbols(Locale.US)
        }.format(value)
    }

    fun calculateMaterials(guests: Int): MaterialBreakdown {
        val safeGuests = max(0, guests)
        val cornKg = roundTo(safeGuests * 0.02, 2)
        val oilKg = roundTo(safeGuests * 0.006, 2)
        val boxPc = safeGuests
        val haldarKg = roundTo(safeGuests * 0.0005, 3)
        val saltKg = roundTo(safeGuests * 0.001, 3)

        val items = listOf(
            MaterialItem(
                name = "મકાઈ",
                rateLabel = "₹100/kg",
                qtyLabel = "${formatQty(cornKg, 2)} kg",
                cost = (cornKg * 100.0).roundToInt(),
            ),
            MaterialItem(
                name = "તેલ",
                rateLabel = "₹200/kg",
                qtyLabel = "${formatQty(oilKg, 2)} kg",
                cost = (oilKg * 200.0).roundToInt(),
            ),
            MaterialItem(
                name = "બોક્સ",
                rateLabel = "₹2/pc",
                qtyLabel = "$boxPc નંગ",
                cost = boxPc * 2,
            ),
            MaterialItem(
                name = "હળદર",
                rateLabel = "₹300/kg",
                qtyLabel = "${formatQty(haldarKg, 3)} kg",
                cost = (haldarKg * 300.0).roundToInt(),
            ),
            MaterialItem(
                name = "મીઠું",
                rateLabel = "₹20/kg",
                qtyLabel = "${formatQty(saltKg, 3)} kg",
                cost = (saltKg * 20.0).roundToInt(),
            ),
        )
        return MaterialBreakdown(items = items, totalCost = items.sumOf { it.cost })
    }

    fun calculateStats(
        guests: Int,
        rate: Double,
        advance: Int,
        flavor: String,
        workers: Int,
        machines: Int,
        vehicleCost: Int,
    ): OrderStats {
        val safeGuests = max(0, guests)
        val safeRate = max(0.0, rate)
        val safeAdvance = max(0, advance)
        val safeWorkers = max(0, workers)
        val safeMachines = max(0, machines)
        val safeVehicle = max(0, vehicleCost)

        val workerCost = safeWorkers * AnviConstants.WORKER_RATE
        val machineCost = safeMachines * AnviConstants.MACHINE_RATE
        val opsCost = workerCost + machineCost + safeVehicle

        val breakdown = calculateMaterials(safeGuests)
        val isLumpsum = flavor == AnviConstants.FLAVOR_LUMPSUM
        val matCost = if (isLumpsum) 0 else breakdown.totalCost

        val revenue = (safeGuests * safeRate).roundToInt()
        val balance = max(0, revenue - safeAdvance)
        val lumpsumNet = revenue - opsCost
        val profit = if (isLumpsum) revenue - opsCost else revenue - matCost - opsCost

        return OrderStats(
            guests = safeGuests,
            rate = safeRate,
            advance = safeAdvance,
            balance = balance,
            isLumpsum = isLumpsum,
            workers = safeWorkers,
            workerCost = workerCost,
            machines = safeMachines,
            machineCost = machineCost,
            vehicleCost = safeVehicle,
            opsCost = opsCost,
            materialBreakdown = breakdown,
            matCost = matCost,
            revenue = revenue,
            lumpsumNet = lumpsumNet,
            profit = profit,
        )
    }

    fun summarizeOrders(orders: List<OrderEntity>): DashboardSummary {
        if (orders.isEmpty()) return DashboardSummary()

        var rev = 0
        var mat = 0
        var ops = 0
        var net = 0
        var machTotal = 0
        val monthMap = mutableMapOf<String, Triple<Int, Int, Int>>() // count, machines, rent

        for (o in orders) {
            rev += o.revenue
            mat += o.matCost
            ops += o.opsCost
            net += o.profit
            machTotal += o.machineCost

            val key = if (o.dateIso.length >= 7) o.dateIso.substring(0, 7) else "અન્ય"
            val prev = monthMap[key] ?: Triple(0, 0, 0)
            monthMap[key] = Triple(prev.first + 1, prev.second + o.machines, prev.third + o.machineCost)
        }

        val reports = monthMap.entries
            .sortedByDescending { it.key }
            .map { (k, v) ->
                MonthlyMachineReport(
                    monthKey = k,
                    orderCount = v.first,
                    machineCount = v.second,
                    machineRent = v.third,
                )
            }

        return DashboardSummary(
            totalRevenue = rev,
            totalMaterialCost = mat,
            totalOpsCost = ops,
            totalNetProfit = net,
            totalMachineRent = machTotal,
            monthlyReports = reports,
        )
    }
}

object FormatUtils {
    private val indianFormat: NumberFormat by lazy {
        NumberFormat.getIntegerInstance(Locale("en", "IN"))
    }

    fun formatInr(amount: Int): String {
        val absVal = indianFormat.format(abs(amount))
        return if (amount < 0) "-₹ $absVal" else "₹ $absVal"
    }

    fun formatRate(rate: Double): String {
        return if (rate % 1.0 == 0.0) {
            rate.toInt().toString()
        } else {
            DecimalFormat("0.##").apply {
                decimalFormatSymbols = java.text.DecimalFormatSymbols(Locale.US)
            }.format(rate)
        }
    }

    fun formatDateDisplay(iso: String): String {
        val parts = iso.split("-")
        return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso.ifBlank { "--" }
    }

    fun todayIso(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun millisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun isoToMillis(iso: String): Long? {
        val parts = iso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(y, m - 1, d)
        return cal.timeInMillis
    }
}

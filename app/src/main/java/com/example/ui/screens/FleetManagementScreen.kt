package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class FleetTab(val label: BiText, val icon: ImageVector) {
    REGISTRY(BiText("Vehicles", "ລົດ"), Icons.Filled.DirectionsCar),
    TRIPS(BiText("Reservations", "ຈອງລົດ"), Icons.Filled.EventAvailable),
    DISPATCH(BiText("Dispatch", "ຈັດສົ່ງຄົນຂັບ"), Icons.Filled.Badge),
    GPS(BiText("GPS Track", "ຕິດຕາມ GPS"), Icons.Filled.GpsFixed),
    MAINTENANCE(BiText("Service", "ສ້ອມແປງ"), Icons.Filled.Build),
    FUEL(BiText("Fuel", "ນ້ຳມັນ"), Icons.Filled.LocalGasStation)
}

private data class FleetCalDay(
    val dateValue: String,
    val dayShort: String,
    val dayNum: String
)

private val FLEET_CAL_DAYS = listOf(
    FleetCalDay("2026-12-07", "MON", "07"),
    FleetCalDay("2026-12-08", "TUE", "08"),
    FleetCalDay("2026-12-09", "WED", "09"),
    FleetCalDay("2026-12-10", "THU", "10"),
    FleetCalDay("2026-12-11", "FRI", "11")
)

private val FLEET_DEPTS = listOf("EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT")
private val FLEET_START_HOURS = listOf(8, 9, 10, 11, 13, 14, 15)

/**
 * Module 08 — Fleet & Transportation Management Hub.
 * Features Official Vehicle Reservation Calendar with overlap lock,
 * Driver Dispatch & Roster Control, Vientiane GPS Tracking Overview,
 * Maintenance Work Order Logs, Vehicle Registry, and Fuel Voucher Analytics.
 */
@Composable
fun FleetWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(FleetTab.REGISTRY) }
    var vehicleStatusFilter by remember { mutableStateOf("All") }
    var selectedTripDate by remember { mutableStateOf("All") }
    var selectedVehicleId by remember(state.vehicles) {
        mutableStateOf(state.vehicles.firstOrNull { it.status == "Available" }?.id ?: state.vehicles.firstOrNull()?.id ?: "v-1")
    }
    var showBookTripForm by remember { mutableStateOf(false) }
    var showFuelForm by remember { mutableStateOf(false) }
    var showMaintForm by remember { mutableStateOf(false) }
    var maintStatusFilter by remember { mutableStateOf("All") }
    var driverDutyFilter by remember { mutableStateOf("All") }
    var gpsStatusFilter by remember { mutableStateOf("All") }
    var selectedGpsUnitId by remember(state.fleetGpsUnits) {
        mutableStateOf(state.fleetGpsUnits.firstOrNull()?.id)
    }

    BackHandler(enabled = activeTab != FleetTab.REGISTRY) {
        activeTab = FleetTab.REGISTRY
    }

    val availableCount = remember(state.vehicles) { state.vehicles.count { it.status == "Available" } }
    val onTripCount = remember(state.vehicles) { state.vehicles.count { it.status == "On Trip" } }
    val availableDriversCount = remember(state.fleetDrivers) { state.fleetDrivers.count { it.status == "Available" } }
    val totalFuelMlak = remember(state.fuelLogs) { state.fuelLogs.sumOf { it.costMlak } }
    val totalFuelLiters = remember(state.fuelLogs) { state.fuelLogs.sumOf { it.liters } }
    val openServiceCount = remember(state.maintenanceRecords) {
        state.maintenanceRecords.count { it.status != "Completed" }
    }

    val filteredVehicles = remember(state.vehicles, vehicleStatusFilter) {
        state.vehicles.filter { vehicleStatusFilter == "All" || it.status == vehicleStatusFilter }
    }
    val filteredTrips = remember(state.fleetTrips, selectedTripDate) {
        state.fleetTrips.filter { selectedTripDate == "All" || it.dateLabel == selectedTripDate }
    }
    val filteredMaint = remember(state.maintenanceRecords, maintStatusFilter) {
        state.maintenanceRecords.filter { maintStatusFilter == "All" || it.status == maintStatusFilter }
    }
    val activeDispatchQueue = remember(state.fleetTrips) {
        state.fleetTrips.filter { it.status != "Completed" }
    }
    val filteredDrivers = remember(state.fleetDrivers, driverDutyFilter) {
        state.fleetDrivers.filter { driverDutyFilter == "All" || it.status == driverDutyFilter }
    }
    val filteredGpsUnits = remember(state.fleetGpsUnits, gpsStatusFilter) {
        state.fleetGpsUnits.filter { gpsStatusFilter == "All" || it.geofenceStatus == gpsStatusFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy Fleet & Transportation Command Header
        item {
            FleetCommandHeaderCard(
                lang = lang,
                availableCount = availableCount,
                totalVehicles = state.vehicles.size,
                onTripCount = onTripCount,
                availableDriversCount = availableDriversCount,
                totalDrivers = state.fleetDrivers.size,
                openServiceCount = openServiceCount,
                onBookVehicleClick = {
                    activeTab = FleetTab.TRIPS
                    showBookTripForm = true
                },
                onOpenGpsClick = {
                    activeTab = FleetTab.GPS
                },
                onExportPdf = {
                    vm.triggerReportExport("LHSE Fleet Dispatch, GPS Telemetry & Maintenance Ledger", "PDF")
                }
            )
        }

        // 2. Scrollable 6-Tab Sovereign Navy Navigation Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FleetTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) SovereignGold.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("fleet_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) SovereignGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            // =====================================================================
            // TAB 1: VEHICLE REGISTRY
            // =====================================================================
            FleetTab.REGISTRY -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ທະບຽນຍານພາຫະນະ LHSE (${filteredVehicles.size})" else "LHSE Fleet Registry (${filteredVehicles.size})",
                            subtitle = if (lang == AppLanguage.LO) "ສະຖານະພ້ອມໃຊ້, ຄົນຂັບ, ນ້ຳມັນ ແລະ ປະກັນໄພ" else "Status, driver assignment, odometer, fuel & insurance"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Available", "On Trip", "Maintenance").forEach { st ->
                                FilterChip(
                                    selected = vehicleStatusFilter == st,
                                    onClick = { vehicleStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("fleet_status_chip_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredVehicles, key = { it.id }) { vehicle ->
                    VehicleRegistryCard(
                        vehicle = vehicle,
                        lang = lang,
                        onBookClick = {
                            selectedVehicleId = vehicle.id
                            activeTab = FleetTab.TRIPS
                            showBookTripForm = true
                        },
                        onFuelClick = {
                            selectedVehicleId = vehicle.id
                            activeTab = FleetTab.FUEL
                            showFuelForm = true
                        },
                        onServiceClick = {
                            selectedVehicleId = vehicle.id
                            activeTab = FleetTab.MAINTENANCE
                            showMaintForm = true
                        }
                    )
                }
            }

            // =====================================================================
            // TAB 2: TRIP BOOKING CALENDAR
            // =====================================================================
            FleetTab.TRIPS -> {
                item {
                    FleetCalendarStrip(
                        selectedDate = selectedTripDate,
                        trips = state.fleetTrips,
                        lang = lang,
                        onSelectDate = { selectedTripDate = it }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຕາຕະລາງຈອງລົດ ແລະ ການປ່ອຍລົດ (${filteredTrips.size})" else "Trip Dispatch Calendar (${filteredTrips.size})",
                        subtitle = if (lang == AppLanguage.LO) "ກວດສອບເວລາຊ້ຳຊ້ອນອັດຕະໂນມັດ" else "Overlap-checked bookings & driver dispatch",
                        actionLabel = if (showBookTripForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ຈອງລົດ" else "+ Book Trip"),
                        onActionClick = { showBookTripForm = !showBookTripForm },
                        actionTag = "fleet_toggle_trip_form"
                    )
                }

                item {
                    AnimatedVisibility(visible = showBookTripForm) {
                        BookTripFormCard(
                            vehicles = state.vehicles,
                            selectedVehicleId = selectedVehicleId,
                            initialDate = if (selectedTripDate == "All") "2026-12-08" else selectedTripDate,
                            lang = lang,
                            onCancel = { showBookTripForm = false },
                            onSubmit = { vehicle, dept, dest, date, startH, endH, km ->
                                vm.bookFleetTrip(vehicle, dept, dest, date, startH, endH, km)
                                showBookTripForm = false
                            }
                        )
                    }
                }

                if (filteredTrips.isEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = EmeraldOperational, modifier = Modifier.size(30.dp))
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ມີລາຍການເດີນທາງໃນວັນທີເລືອກ" else "No trips scheduled for the selected date",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                } else {
                    items(filteredTrips, key = { it.id }) { trip ->
                        FleetTripCard(
                            trip = trip,
                            lang = lang,
                            onAdvanceStatus = { vm.advanceFleetTripStatus(trip) }
                        )
                    }
                }
            }

            // =====================================================================
            // TAB 3: FUEL MANAGEMENT LOGS
            // =====================================================================
            FleetTab.FUEL -> {
                item {
                    FuelAnalyticsCanvasCard(
                        vehicles = state.vehicles,
                        fuelLogs = state.fuelLogs,
                        totalFuelMlak = totalFuelMlak,
                        totalFuelLiters = totalFuelLiters,
                        lang = lang,
                        onToggleLogForm = { showFuelForm = !showFuelForm }
                    )
                }

                item {
                    AnimatedVisibility(visible = showFuelForm) {
                        LogFuelFormCard(
                            vehicles = state.vehicles,
                            initialVehicleId = selectedVehicleId,
                            lang = lang,
                            onCancel = { showFuelForm = false },
                            onSubmit = { vehicle, liters, cost, odo, station ->
                                vm.logFuelEntry(vehicle, liters, cost, odo, station)
                                showFuelForm = false
                            }
                        )
                    }
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ໃບບິນ ແລະ ບັນທຶກນ້ຳມັນ (${state.fuelLogs.size})" else "Fuel Voucher Ledger (${state.fuelLogs.size})",
                        subtitle = if (lang == AppLanguage.LO) "ກວດສອບລິດ, ມູນຄ່າ ແລະ ເລກກິໂລແມັດ" else "Audited refills linked to PRC-FLT fuel budget"
                    )
                }

                items(state.fuelLogs, key = { it.id }) { log ->
                    FuelLogCard(log = log, lang = lang)
                }
            }

            // =====================================================================
            // TAB 4: MAINTENANCE SCHEDULE TRACKING
            // =====================================================================
            FleetTab.MAINTENANCE -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຕາຕະລາງບຳລຸງຮັກສາ & ສ້ອມແປງ (${filteredMaint.size})" else "Maintenance & Service Tracker (${filteredMaint.size})",
                        subtitle = if (lang == AppLanguage.LO) "ໃບສັ່ງສ້ອມ, ອູ່ບໍລິການ ແລະ ຮອບປ່ຽນນ້ຳມັນເຄື່ອງ" else "Preventive schedules, workshops & fleet return-to-duty",
                        actionLabel = if (showMaintForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ນັດສ້ອມ" else "+ Schedule"),
                        onActionClick = { showMaintForm = !showMaintForm },
                        actionTag = "fleet_toggle_maint_form"
                    )
                }

                item {
                    AnimatedVisibility(visible = showMaintForm) {
                        ScheduleMaintenanceFormCard(
                            vehicles = state.vehicles,
                            initialVehicleId = selectedVehicleId,
                            lang = lang,
                            onCancel = { showMaintForm = false },
                            onSubmit = { vehicle, serviceType, date, dueKm, cost, workshop, notes ->
                                vm.scheduleMaintenance(vehicle, serviceType, date, dueKm, cost, workshop, notes)
                                showMaintForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "In Service", "Scheduled", "Completed").forEach { st ->
                            FilterChip(
                                selected = maintStatusFilter == st,
                                onClick = { maintStatusFilter = st },
                                label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("maint_filter_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredMaint, key = { it.id }) { record ->
                    MaintenanceRecordCard(
                        record = record,
                        lang = lang,
                        onAdvanceStatus = { vm.advanceMaintenanceStatus(record) }
                    )
                }
            }

            // =====================================================================
            // TAB 5: DRIVER DISPATCH & CHAUFFEUR ROSTER
            // =====================================================================
            FleetTab.DISPATCH -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຄິວຈັດສົ່ງຄົນຂັບ (${activeDispatchQueue.size})" else "Active Driver Dispatch Queue (${activeDispatchQueue.size})",
                        subtitle = if (lang == AppLanguage.LO) "ມອບໝາຍ ຫຼື ປ່ຽນຄົນຂັບສຳລັບການເດີນທາງທາງການ" else "Assign or reassign official drivers to scheduled and active trips"
                    )
                }

                if (activeDispatchQueue.isEmpty()) {
                    item {
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.LO) "ບໍ່ມີຄິວລໍຖ້າຈັດສົ່ງຄົນຂັບ" else "No active trips pending driver dispatch.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(activeDispatchQueue, key = { "disp_${it.id}" }) { trip ->
                        DispatchQueueCard(
                            trip = trip,
                            drivers = state.fleetDrivers,
                            lang = lang,
                            onAssignDriver = { chosenDriver ->
                                vm.assignDriverToTrip(trip, chosenDriver)
                            }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ບັນຊີຄົນຂັບທາງການ LHSE (${filteredDrivers.size})" else "LHSE Official Driver Roster (${filteredDrivers.size})",
                            subtitle = if (lang == AppLanguage.LO) "ສະຖານະປະຈຳການ, ໃບຂັບຂີ່ ແລະ ລົດທີ່ຮັບຜິດຊອບ" else "Duty status, license class & expiry, and assigned vehicle"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Available", "On Duty", "Off Duty").forEach { st ->
                                FilterChip(
                                    selected = driverDutyFilter == st,
                                    onClick = { driverDutyFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("driver_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredDrivers, key = { it.id }) { driver ->
                    FleetDriverRosterCard(
                        driver = driver,
                        lang = lang,
                        onToggleDuty = { nextStatus ->
                            vm.updateDriverDutyStatus(driver, nextStatus)
                        }
                    )
                }
            }

            // =====================================================================
            // TAB 6: GPS TRACKING OVERVIEW & GEOFENCE TELEMETRY
            // =====================================================================
            FleetTab.GPS -> {
                item {
                    FleetGpsMapOverviewCard(
                        units = state.fleetGpsUnits,
                        selectedUnitId = selectedGpsUnitId,
                        lang = lang,
                        onSelectUnit = { selectedGpsUnitId = it.id },
                        onPingAll = { vm.pingFleetGpsTelemetry(null) }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ລາຍການຕິດຕາມພິກັດ GPS (${filteredGpsUnits.size})" else "Live Vehicle Telemetry (${filteredGpsUnits.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຄວາມໄວ, ທິດທາງ, ພິກັດ ແລະ ສະຖານະຂອບເຂດ (DEMO)" else "Speed, heading, coordinates & geofence compliance (DEMO)"
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Authorized Route", "Inside Vientiane HQ", "Geofence Alert").forEach { st ->
                                FilterChip(
                                    selected = gpsStatusFilter == st,
                                    onClick = { gpsStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("gps_filter_${st.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredGpsUnits, key = { it.id }) { unit ->
                    FleetGpsTelemetryCard(
                        unit = unit,
                        isSelected = unit.id == selectedGpsUnitId,
                        lang = lang,
                        onSelect = { selectedGpsUnitId = unit.id },
                        onPingUnit = { vm.pingFleetGpsTelemetry(unit) },
                        onClearGeofenceAlert = { vm.acknowledgeGpsGeofenceAlert(unit) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FleetCommandHeaderCard(
    lang: AppLanguage,
    availableCount: Int,
    totalVehicles: Int,
    onTripCount: Int,
    availableDriversCount: Int,
    totalDrivers: Int,
    openServiceCount: Int,
    onBookVehicleClick: () -> Unit,
    onOpenGpsClick: () -> Unit,
    onExportPdf: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SovereignNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF193C66))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ໂມດູນ 08 • ຍານພາຫະນະ ແລະ ຂົນສົ່ງ" else "MODULE 08 • FLEET & TRANSPORTATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈອງລົດ, ຈັດສົ່ງຄົນຂັບ, GPS & ບຳລຸງຮັກສາ" else "Fleet & Transportation Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmeraldOperational.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "$availableCount/$totalVehicles Ready",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF86EFAC),
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FleetKpiTile(
                    label = if (lang == AppLanguage.LO) "ພ້ອມໃຊ້" else "Available",
                    value = "$availableCount/$totalVehicles",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                FleetKpiTile(
                    label = if (lang == AppLanguage.LO) "ກຳລັງແລ່ນ" else "On Trip",
                    value = "$onTripCount",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
                FleetKpiTile(
                    label = if (lang == AppLanguage.LO) "ຄົນຂັບພ້ອມ" else "Drivers",
                    value = "$availableDriversCount/$totalDrivers",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                FleetKpiTile(
                    label = if (lang == AppLanguage.LO) "ສ້ອມແປງ" else "Service",
                    value = "$openServiceCount WO",
                    accent = Color(0xFFFCD34D),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBookVehicleClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("fleet_book_button")
                ) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈອງລົດ" else "Reserve",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenGpsClick,
                    border = BorderStroke(1.dp, EmeraldOperational.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF86EFAC)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fleet_open_gps_button")
                ) {
                    Icon(Icons.Filled.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("GPS")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fleet_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun FleetKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VehicleRegistryCard(
    vehicle: DemoVehicle,
    lang: AppLanguage,
    onBookClick: () -> Unit,
    onFuelClick: () -> Unit,
    onServiceClick: () -> Unit
) {
    val statusTone = when (vehicle.status) {
        "Available" -> EmeraldOperational
        "On Trip" -> SapphireInfo
        else -> AmberWarning
    }
    val serviceUrgent = vehicle.kmToService < 1200

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = vehicle.plate, toneColor = SovereignNavy)
                    StatusBadge(text = vehicle.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = vehicle.status, toneColor = statusTone)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(vehicle.model, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${vehicle.vehicleType} • ${vehicle.seats} seats • ${vehicle.fuelType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Driver, Odometer, Insurance strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ພະນັກງານຂັບລົດ" else "Driver",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(vehicle.driver, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${vehicle.mileageKm} km",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = "Ins: ${vehicle.insuranceExpiry}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Fuel Level + Next Service Interval
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ລະດັບນ້ຳມັນ" else "Fuel Tank",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${vehicle.fuelLevelPct}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (vehicle.fuelLevelPct < 30) CrimsonAlert else EmeraldOperational
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (vehicle.fuelLevelPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (vehicle.fuelLevelPct < 30) CrimsonAlert else EmeraldOperational,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (serviceUrgent) AmberWarning else SovereignNavy).copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, (if (serviceUrgent) AmberWarning else SovereignNavy).copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (lang == AppLanguage.LO) "ສ້ອມຄັ້ງຕໍ່ໄປ" else "Next Service",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${vehicle.kmToService} km",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (serviceUrgent) AmberWarning else SovereignNavy
                        )
                    }
                }
            }

            // Quick Action Row
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onBookClick,
                    enabled = vehicle.status != "Maintenance",
                    modifier = Modifier.weight(1.1f).heightIn(min = 48.dp).testTag("vehicle_book_${vehicle.id}"),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ຈອງ" else "Book", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onFuelClick,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("vehicle_fuel_${vehicle.id}"),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ນ້ຳມັນ" else "Fuel", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onServiceClick,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("vehicle_service_${vehicle.id}"),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.LO) "ສ້ອມ" else "Service", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun FleetCalendarStrip(
    selectedDate: String,
    trips: List<DemoFleetTripBooking>,
    lang: AppLanguage,
    onSelectDate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val allSelected = selectedDate == "All"
        Surface(
            onClick = { onSelectDate("All") },
            shape = RoundedCornerShape(14.dp),
            color = if (allSelected) SovereignNavy else MaterialTheme.colorScheme.surface,
            border = BorderStroke(if (allSelected) 1.5.dp else 1.dp, if (allSelected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .width(68.dp)
                .heightIn(min = 72.dp)
                .testTag("fleet_day_all")
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ທຸກວັນ" else "ALL",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (allSelected) SovereignGoldBright else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${trips.size} trips",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FLEET_CAL_DAYS.forEach { day ->
            val selected = selectedDate == day.dateValue
            val count = trips.count { it.dateLabel == day.dateValue }
            Surface(
                onClick = { onSelectDate(day.dateValue) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .width(68.dp)
                    .heightIn(min = 72.dp)
                    .testTag("fleet_day_${day.dateValue}")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = day.dayShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) SovereignGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = day.dayNum,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (count > 0) "$count trip" else "Open",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White.copy(alpha = 0.85f) else if (count > 0) SapphireInfo else EmeraldOperational
                    )
                }
            }
        }
    }
}

@Composable
private fun BookTripFormCard(
    vehicles: List<DemoVehicle>,
    selectedVehicleId: String,
    initialDate: String,
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (DemoVehicle, String, String, String, Int, Int, Int) -> Unit
) {
    var chosenId by remember(selectedVehicleId) { mutableStateOf(selectedVehicleId) }
    val activeVehicle = vehicles.firstOrNull { it.id == chosenId } ?: vehicles.first()
    var dept by remember { mutableStateOf("EXEC") }
    var destination by remember { mutableStateOf("") }
    var dateLabel by remember(initialDate) { mutableStateOf(initialDate) }
    var startHour by remember { mutableIntStateOf(9) }
    var duration by remember { mutableIntStateOf(2) }
    var estKmText by remember { mutableStateOf("35") }

    val endHour = (startHour + duration).coerceAtMost(18)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຈອງລົດ ແລະ ພະນັກງານຂັບລົດ" else "Book Vehicle & Driver Dispatch",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Close trip booking form")
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vehicles.forEach { v ->
                    FilterChip(
                        selected = v.id == activeVehicle.id,
                        onClick = { chosenId = v.id },
                        label = { Text("${v.plate.substringBefore(" (")} (${v.status})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text(if (lang == AppLanguage.LO) "ຈຸດໝາຍປາຍທາງ & ພາລະກິດ" else "Destination & Official Mission") },
                placeholder = { Text("e.g. Ministry of Energy & Mines HQ") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fleet_trip_dest_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FLEET_DEPTS.forEach { d ->
                    FilterChip(
                        selected = dept == d,
                        onClick = { dept = d },
                        label = { Text(d) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FLEET_CAL_DAYS.drop(1).forEach { day ->
                    FilterChip(
                        selected = dateLabel == day.dateValue,
                        onClick = { dateLabel = day.dateValue },
                        label = { Text("${day.dayShort} ${day.dayNum}") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(
                text = "${if (lang == AppLanguage.LO) "ຊ່ວງເວລາ" else "Schedule"}: %02d:00 – %02d:00".format(startHour, endHour),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = SovereignNavy
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FLEET_START_HOURS.forEach { hr ->
                    FilterChip(
                        selected = startHour == hr,
                        onClick = { startHour = hr },
                        label = { Text("%02d:00".format(hr), fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1.2f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 3, 4).forEach { hrs ->
                        FilterChip(
                            selected = duration == hrs,
                            onClick = { duration = hrs },
                            label = { Text("${hrs}h") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = estKmText,
                    onValueChange = { estKmText = it },
                    label = { Text("Est. km") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("fleet_trip_km_input")
                )
            }

            Button(
                onClick = {
                    val km = estKmText.trim().toIntOrNull() ?: 25
                    onSubmit(activeVehicle, dept, destination, dateLabel, startHour, endHour, km)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("fleet_trip_submit_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ຢືນຢັນຈອງລົດ" else "Confirm Vehicle Booking", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FleetTripCard(
    trip: DemoFleetTripBooking,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val tone = when (trip.status) {
        "Dispatched" -> SapphireInfo
        "Completed" -> EmeraldOperational
        "Cancelled" -> CrimsonAlert
        else -> SovereignGold
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = trip.tripCode, toneColor = SovereignNavy)
                    StatusBadge(text = trip.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = trip.status, toneColor = tone)
            }

            Text(trip.destination, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${trip.plate} • ${trip.vehicleModel} • Driver: ${trip.driver}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${trip.dateLabel} (${trip.timeSlot})",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavy
                )
                Text(
                    text = "${trip.estimatedKm} km • ${trip.requester}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (trip.status == "Scheduled" || trip.status == "Dispatched") {
                FilledTonalButton(
                    onClick = onAdvanceStatus,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("fleet_trip_advance_${trip.id}")
                ) {
                    Icon(
                        if (trip.status == "Scheduled") Icons.Filled.PlayArrow else Icons.Filled.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (trip.status == "Scheduled") {
                            if (lang == AppLanguage.LO) "ປ່ອຍລົດອອກເດີນທາງ" else "Dispatch Driver"
                        } else {
                            if (lang == AppLanguage.LO) "ປິດການເດີນທາງ (+${trip.estimatedKm} km)" else "Complete Trip (+${trip.estimatedKm} km)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FuelAnalyticsCanvasCard(
    vehicles: List<DemoVehicle>,
    fuelLogs: List<DemoFuelLog>,
    totalFuelMlak: Double,
    totalFuelLiters: Double,
    lang: AppLanguage,
    onToggleLogForm: () -> Unit
) {
    val spendByVehicle = remember(vehicles, fuelLogs) {
        vehicles.map { v ->
            v to fuelLogs.filter { it.vehicleId == v.id }.sumOf { it.costMlak }
        }
    }
    val maxSpend = (spendByVehicle.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(0.5)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ສະຫຼຸບການໃຊ້ນ້ຳມັນເດືອນທັນວາ" else "December Fuel Consumption",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${"%.1f".format(totalFuelLiters)} L • ${"%.2f".format(totalFuelMlak)}M LAK",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = MonoFontFamily,
                        color = SovereignGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onToggleLogForm,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("fleet_fuel_add_button")
                ) {
                    Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ບັນທຶກ" else "Log Fuel")
                }
            }

            spendByVehicle.forEach { (vehicle, spend) ->
                val frac = (spend / maxSpend).toFloat().coerceIn(0.04f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "${vehicle.plate.substringBefore(" (")} • ${vehicle.model}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${"%.2f".format(spend)}M LAK",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = SovereignNavy
                        )
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                        val r = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        drawRoundRect(color = Color(0xFFE2E8F0), size = size, cornerRadius = r)
                        if (spend > 0.0) {
                            drawRoundRect(
                                color = SovereignNavy,
                                topLeft = Offset.Zero,
                                size = Size(size.width * frac, size.height),
                                cornerRadius = r
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogFuelFormCard(
    vehicles: List<DemoVehicle>,
    initialVehicleId: String,
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (DemoVehicle, Double, Double, Int, String) -> Unit
) {
    var chosenId by remember(initialVehicleId) { mutableStateOf(initialVehicleId) }
    val activeVehicle = vehicles.firstOrNull { it.id == chosenId } ?: vehicles.first()
    var litersText by remember { mutableStateOf("55.0") }
    var costText by remember { mutableStateOf("1.24") }
    var odoText by remember(activeVehicle.id) { mutableStateOf("${activeVehicle.mileageKm + 40}") }
    var station by remember { mutableStateOf("PTT Lane Xang Avenue") }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lang == AppLanguage.LO) "ບັນທຶກໃບບິນເຕີມນ້ຳມັນ" else "Log Fuel Refill Voucher",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Close fuel form") }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vehicles.forEach { v ->
                    FilterChip(
                        selected = v.id == activeVehicle.id,
                        onClick = { chosenId = v.id },
                        label = { Text(v.plate.substringBefore(" (")) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { litersText = it },
                    label = { Text("Liters (L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("fuel_liters_input")
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Cost (M LAK)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("fuel_cost_input")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = { odoText = it },
                    label = { Text("Odometer (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("fuel_odo_input")
                )
                OutlinedTextField(
                    value = station,
                    onValueChange = { station = it },
                    label = { Text(if (lang == AppLanguage.LO) "ປ້ຳນ້ຳມັນ" else "Fuel Station") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f).testTag("fuel_station_input")
                )
            }

            Button(
                onClick = {
                    val l = litersText.trim().toDoubleOrNull() ?: 0.0
                    val c = costText.trim().toDoubleOrNull() ?: 0.0
                    val o = odoText.trim().toIntOrNull() ?: activeVehicle.mileageKm
                    onSubmit(activeVehicle, l, c, o, station)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("fuel_submit_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ບັນທຶກໃບບິນນ້ຳມັນ" else "Save Fuel Voucher", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FuelLogCard(
    log: DemoFuelLog,
    lang: AppLanguage
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = log.voucherCode, toneColor = SovereignNavy)
                    StatusBadge(text = log.fuelType, toneColor = SapphireInfo)
                }
                Text(log.dateLabel, style = MaterialTheme.typography.labelSmall, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${log.plate} • ${log.vehicleModel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(SovereignNavy.copy(alpha = 0.07f)).padding(8.dp)
                ) {
                    Text(if (lang == AppLanguage.LO) "ປະລິມານ" else "Volume", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${"%.1f".format(log.liters)} L", style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(SovereignGold.copy(alpha = 0.14f)).padding(8.dp)
                ) {
                    Text(if (lang == AppLanguage.LO) "ມູນຄ່າ" else "Total Cost", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${"%.2f".format(log.costMlak)}M", style = MaterialTheme.typography.labelLarge, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = SovereignNavy)
                }
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(EmeraldOperational.copy(alpha = 0.1f)).padding(8.dp)
                ) {
                    Text("Odometer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${log.odometerKm} km", style = MaterialTheme.typography.labelMedium, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, color = EmeraldOperational)
                }
            }

            Text(
                text = "${log.station} • ~${log.kipPerLiter} LAK/L • ${log.loggedBy}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScheduleMaintenanceFormCard(
    vehicles: List<DemoVehicle>,
    initialVehicleId: String,
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (DemoVehicle, String, String, Int, Double, String, String) -> Unit
) {
    var chosenId by remember(initialVehicleId) { mutableStateOf(initialVehicleId) }
    val activeVehicle = vehicles.firstOrNull { it.id == chosenId } ?: vehicles.first()
    var serviceType by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("2026-12-16") }
    var dueKmText by remember(activeVehicle.id) { mutableStateOf("${activeVehicle.nextServiceKm}") }
    var costText by remember { mutableStateOf("5.5") }
    var workshop by remember { mutableStateOf("Lao Toyota Service Vientiane") }
    var notes by remember { mutableStateOf("") }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lang == AppLanguage.LO) "ສ້າງໃບສັ່ງບຳລຸງຮັກສາລົດ" else "Schedule Maintenance Work Order",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SovereignNavy
                )
                IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Close maintenance form") }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vehicles.forEach { v ->
                    FilterChip(
                        selected = v.id == activeVehicle.id,
                        onClick = { chosenId = v.id },
                        label = { Text(v.plate.substringBefore(" (")) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = serviceType,
                onValueChange = { serviceType = it },
                label = { Text(if (lang == AppLanguage.LO) "ລາຍການສ້ອມແປງ" else "Service Type / Scope") },
                placeholder = { Text("e.g. 50,000 km Oil, Filters & Brake Check") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("maint_service_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dueKmText,
                    onValueChange = { dueKmText = it },
                    label = { Text("Due km") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Est. M LAK") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("maint_cost_input")
                )
            }

            OutlinedTextField(
                value = workshop,
                onValueChange = { workshop = it },
                label = { Text(if (lang == AppLanguage.LO) "ສູນບໍລິການ / ອູ່ສ້ອມ" else "Authorized Workshop") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("maint_workshop_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (lang == AppLanguage.LO) "ໝາຍເຫດ" else "Inspection Notes") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val dueKm = dueKmText.trim().toIntOrNull() ?: activeVehicle.nextServiceKm
                    val cost = costText.trim().toDoubleOrNull() ?: 0.0
                    onSubmit(activeVehicle, serviceType, dateText, dueKm, cost, workshop, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("maint_submit_button")
            ) {
                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.LO) "ອອກໃບສັ່ງສ້ອມແປງ" else "Issue Work Order", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MaintenanceRecordCard(
    record: DemoMaintenanceRecord,
    lang: AppLanguage,
    onAdvanceStatus: () -> Unit
) {
    val tone = when (record.status) {
        "In Service" -> AmberWarning
        "Completed" -> EmeraldOperational
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = record.workOrderCode, toneColor = SovereignNavy)
                    StatusBadge(text = record.plate.substringBefore(" ("), toneColor = SapphireInfo)
                }
                StatusBadge(text = record.status, toneColor = tone)
            }

            Text(record.serviceType, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = "${record.vehicleModel} • ${record.workshop}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "${record.scheduledDate} • Due ${record.dueOdometerKm} km",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = MonoFontFamily,
                    color = SovereignNavy
                )
                Text(
                    text = "${"%.1f".format(record.estimatedCostMlak)}M LAK",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SovereignGold
                )
            }

            Text(record.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (record.status == "Scheduled" || record.status == "In Service") {
                FilledTonalButton(
                    onClick = onAdvanceStatus,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("maint_advance_${record.id}")
                ) {
                    Icon(
                        if (record.status == "Scheduled") Icons.Filled.Build else Icons.Filled.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (record.status == "Scheduled") {
                            if (lang == AppLanguage.LO) "ນຳລົດເຂົ້າອູ່ສ້ອມ" else "Check Into Workshop"
                        } else {
                            if (lang == AppLanguage.LO) "ສ້ອມສຳເລັດ & ຄືນລົດ" else "Complete & Return to Fleet"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

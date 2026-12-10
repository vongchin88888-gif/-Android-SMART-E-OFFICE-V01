package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartOfficeUiState
import com.example.viewmodel.SmartOfficeViewModel

private enum class MeetingTab(
    val label: BiText,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    CALENDAR(BiText("Rooms", "ຫ້ອງປະຊຸມ"), Icons.Filled.MeetingRoom),
    VISITORS(BiText("Visitors", "ຜູ້ມາຢ້ຽມຢາມ"), Icons.Filled.Badge),
    HOT_DESKS(BiText("Hot-Desks", "ໂຕະເຮັດວຽກ"), Icons.Filled.Desk),
    CAFETERIA(BiText("Cafeteria", "ໂຮງອາຫານ"), Icons.Filled.Restaurant),
    EQUIPMENT(BiText("Equipment", "ອຸປະກອນ"), Icons.Filled.DevicesOther),
    BOOKINGS(BiText("Bookings", "ລາຍການຈອງ"), Icons.Filled.EventNote)
}

private data class CalendarDayOption(
    val dateValue: String,
    val dayShort: String,
    val dayNum: String,
    val monthShort: String
)

private val CALENDAR_DAYS = listOf(
    CalendarDayOption("2026-12-08", "TUE", "08", "Dec"),
    CalendarDayOption("2026-12-09", "WED", "09", "Dec"),
    CalendarDayOption("2026-12-10", "THU", "10", "Dec"),
    CalendarDayOption("2026-12-11", "FRI", "11", "Dec"),
    CalendarDayOption("2026-12-12", "SAT", "12", "Dec")
)

private val OFFICE_HOURS = (8..16).toList() // 08:00 through 16:00-17:00
private val MEETING_DEPTS = listOf("EXEC", "HR-ADM", "FIN-BDG", "PRC-FLT", "OPS-IT")
private val QUICK_ADDON_EQUIPMENT = listOf(
    "4K Laser Projector",
    "Logitech Rally Bar Kit",
    "Lao-EN Interpretation Set",
    "Wireless Mic Kit",
    "E-Sign Tablet Kiosk"
)
private val EQUIPMENT_TIME_SLOTS = listOf(
    "09:00 – 11:00",
    "11:00 – 12:00",
    "13:00 – 15:00",
    "15:00 – 17:00"
)

/**
 * Module 12 — Meeting Room & Resource Booking Screen (Wireframe #17).
 * Interactive multi-day availability calendar with hourly room slot matrix,
 * PostgreSQL GIST overlap lock enforcement (HTTP 409), QR Check-In tokens,
 * and shared office equipment reservation & return workflow.
 */
@Composable
fun MeetingRoomsWireframeScreen(
    state: SmartOfficeUiState,
    vm: SmartOfficeViewModel
) {
    val lang = state.language
    var activeTab by remember { mutableStateOf(MeetingTab.CALENDAR) }
    var selectedDate by remember { mutableStateOf(CALENDAR_DAYS.first().dateValue) }
    var showBookForm by remember { mutableStateOf(false) }
    var preselectedRoom by remember(state.meetingRooms) {
        mutableStateOf(state.meetingRooms.firstOrNull()?.name ?: "Boardroom Mekong (Floor 5)")
    }
    var preselectedStartHour by remember { mutableIntStateOf(11) }

    var equipmentCategoryFilter by remember { mutableStateOf("All") }
    var reserveDialogEquipment by remember { mutableStateOf<DemoEquipmentResource?>(null) }
    var bookingStatusFilter by remember { mutableStateOf("All") }

    // Visitor Registration, Hot-Desking & Cafeteria UI state
    var visitorStatusFilter by remember { mutableStateOf("All") }
    var showNewVisitorForm by remember { mutableStateOf(false) }

    var deskFloorFilter by remember { mutableStateOf("All") }
    var availableDesksOnly by remember { mutableStateOf(false) }

    var cafeteriaCatFilter by remember { mutableStateOf("All") }
    var orderingMenuItem by remember { mutableStateOf<DemoCafeteriaMenuItem?>(null) }

    BackHandler(enabled = activeTab != MeetingTab.CALENDAR) {
        activeTab = MeetingTab.CALENDAR
    }

    val activeMeetingsForDate = remember(state.meetings, selectedDate) {
        state.meetings.filter { it.dateLabel == selectedDate && it.status != "Cancelled" }
    }
    val visitorsOnSiteCount = remember(state.visitorPasses) {
        state.visitorPasses.count { it.status == "Checked In" }
    }
    val openDesksCount = remember(state.hotDesks) {
        state.hotDesks.count { it.status == "Available" }
    }
    val activeCafeOrdersCount = remember(state.cafeteriaOrders) {
        state.cafeteriaOrders.count { it.status != "Completed" }
    }
    val filteredVisitors = remember(state.visitorPasses, visitorStatusFilter) {
        state.visitorPasses.filter { visitorStatusFilter == "All" || it.status == visitorStatusFilter }
    }
    val filteredDesks = remember(state.hotDesks, deskFloorFilter, availableDesksOnly) {
        state.hotDesks.filter { d ->
            val floorOk = deskFloorFilter == "All" || d.floorZone == deskFloorFilter
            val availOk = !availableDesksOnly || d.status == "Available"
            floorOk && availOk
        }
    }
    val filteredMenu = remember(state.cafeteriaMenu, cafeteriaCatFilter) {
        state.cafeteriaMenu.filter { cafeteriaCatFilter == "All" || it.category == cafeteriaCatFilter }
    }

    val equipmentCategories = remember(state.equipmentResources) {
        listOf("All") + state.equipmentResources.map { it.category }.distinct()
    }
    val filteredEquipment = remember(state.equipmentResources, equipmentCategoryFilter) {
        state.equipmentResources.filter { equipmentCategoryFilter == "All" || it.category == equipmentCategoryFilter }
    }

    val filteredAllBookings = remember(state.meetings, bookingStatusFilter) {
        state.meetings.filter { m ->
            when (bookingStatusFilter) {
                "All" -> true
                "Pending" -> m.status.contains("Pending", ignoreCase = true)
                else -> m.status.equals(bookingStatusFilter, ignoreCase = true)
            }
        }
    }

    if (reserveDialogEquipment != null) {
        ReserveEquipmentDialog(
            resource = reserveDialogEquipment!!,
            rooms = state.meetingRooms.map { it.name },
            initialDate = selectedDate,
            lang = lang,
            onDismiss = { reserveDialogEquipment = null },
            onConfirm = { room, dept, date, slot, qty ->
                vm.reserveEquipment(reserveDialogEquipment!!, room, dept, date, slot, qty)
                reserveDialogEquipment = null
            }
        )
    }

    orderingMenuItem?.let { dish ->
        PlaceCafeteriaOrderDialog(
            item = dish,
            lang = lang,
            onDismiss = { orderingMenuItem = null },
            onConfirm = { qty, slot, target ->
                vm.placeCafeteriaOrder(dish, qty, slot, target)
                orderingMenuItem = null
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item { DemoDataBanner(lang = lang, role = state.currentRole) }

        // 1. Sovereign Navy Facilities & Workplace Command Vault Header
        item {
            MeetingCommandHeaderCard(
                lang = lang,
                roomCount = state.meetingRooms.size,
                visitorsOnSite = visitorsOnSiteCount,
                openDesks = openDesksCount,
                activeCafeOrders = activeCafeOrdersCount,
                onBookClick = {
                    activeTab = MeetingTab.CALENDAR
                    showBookForm = !showBookForm
                },
                onExportSchedule = {
                    vm.triggerReportExport("LHSE Facilities, Visitor & Workplace Report ($selectedDate)", "PDF")
                }
            )
        }

        // 2. Scrollable 6-Tab Sovereign Pill Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeetingTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("meeting_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label.get(lang),
                                tint = if (selected) SovereignGoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tab.label.get(lang),
                                style = MaterialTheme.typography.labelLarge,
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
            // TAB 1: AVAILABILITY CALENDAR & ROOM BOOKING
            // =====================================================================
            MeetingTab.CALENDAR -> {
                // Multi-day Calendar Date Strip
                item {
                    CalendarDateStrip(
                        selectedDate = selectedDate,
                        meetings = state.meetings,
                        onSelectDate = { selectedDate = it }
                    )
                }

                // Collapsible Book Room Form
                item {
                    AnimatedVisibility(visible = showBookForm) {
                        BookMeetingRoomFormCard(
                            rooms = state.meetingRooms,
                            initialRoom = preselectedRoom,
                            initialStartHour = preselectedStartHour,
                            dateLabel = selectedDate,
                            lang = lang,
                            onCancel = { showBookForm = false },
                            onSubmit = { room, title, dept, startH, endH, attendees, equip, catering ->
                                vm.bookMeetingRoom(
                                    roomName = room,
                                    title = title,
                                    departmentCode = dept,
                                    dateLabel = selectedDate,
                                    startHour = startH,
                                    endHour = endH,
                                    attendees = attendees,
                                    equipmentSelected = equip,
                                    cateringRequested = catering
                                )
                                showBookForm = false
                            }
                        )
                    }
                }

                // Visual Room Availability Matrix Header + Legend
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຕາຕະລາງຫ້ອງວ່າງ ($selectedDate)" else "Room Availability Grid ($selectedDate)",
                            subtitle = if (lang == AppLanguage.LO) "ແຕະຊ່ອງເວລາສີຂຽວເພື່ອຈອງຫ້ອງທັນທີ" else "Tap any open green hour slot to quick-book • GIST Lock"
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SlotLegendDot(color = EmeraldOperational, label = if (lang == AppLanguage.LO) "ວ່າງ" else "Open")
                            SlotLegendDot(color = SovereignNavy, label = if (lang == AppLanguage.LO) "ຈອງແລ້ວ" else "Booked")
                            SlotLegendDot(color = AmberWarning, label = if (lang == AppLanguage.LO) "ລໍຖ້າອະນຸມັດ" else "Pending")
                        }
                    }
                }

                // Room Availability Matrix Cards
                items(state.meetingRooms, key = { it.id }) { room ->
                    val roomBookings = activeMeetingsForDate.filter { it.roomName == room.name }
                    RoomAvailabilityCard(
                        room = room,
                        dayBookings = roomBookings,
                        lang = lang,
                        onTapOpenSlot = { hour ->
                            preselectedRoom = room.name
                            preselectedStartHour = hour
                            showBookForm = true
                        },
                        onQuickBookRoom = {
                            preselectedRoom = room.name
                            val firstFree = OFFICE_HOURS.firstOrNull { h ->
                                roomBookings.none { b -> h >= b.startHour && h < b.endHour }
                            } ?: 11
                            preselectedStartHour = firstFree
                            showBookForm = true
                        }
                    )
                }

                // Day Agenda Summary
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລາຍການປະຊຸມວັນທີ $selectedDate (${activeMeetingsForDate.size})" else "Agenda on $selectedDate (${activeMeetingsForDate.size})",
                        subtitle = if (lang == AppLanguage.LO) "QR Check-In ແລະ ອຸປະກອນປະກອບ" else "Active reservations with QR check-in & add-ons"
                    )
                }

                if (activeMeetingsForDate.isEmpty()) {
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
                                Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = EmeraldOperational, modifier = Modifier.size(30.dp))
                                Text(
                                    text = if (lang == AppLanguage.LO) "ທຸກຫ້ອງປະຊຸມວ່າງໃນວັນທີ $selectedDate" else "All meeting rooms are open on $selectedDate",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                } else {
                    items(activeMeetingsForDate, key = { it.id }) { booking ->
                        MeetingBookingCard(
                            booking = booking,
                            lang = lang,
                            onQrCheckIn = { vm.triggerQrMeetingCheckIn(booking) },
                            onCancelBooking = { vm.cancelMeetingBooking(booking) }
                        )
                    }
                }
            }

            // =====================================================================
            // TAB 2: EQUIPMENT CATALOG & RESERVATIONS
            // =====================================================================
            MeetingTab.EQUIPMENT -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ຄັງອຸປະກອນປະຊຸມສ່ວນກາງ (${filteredEquipment.size})" else "Shared Equipment Pool (${filteredEquipment.size})",
                            subtitle = if (lang == AppLanguage.LO) "ຈອງໂປຣເຈັກເຕີ, ຊຸດແປພາສາ ແລະ ລະບົບສຽງ" else "Reserve AV, conferencing & interpretation kits"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            equipmentCategories.forEach { cat ->
                                FilterChip(
                                    selected = equipmentCategoryFilter == cat,
                                    onClick = { equipmentCategoryFilter = cat },
                                    label = { Text(if (cat == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else cat) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("equip_cat_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }

                items(filteredEquipment, key = { it.id }) { resource ->
                    EquipmentResourceCard(
                        resource = resource,
                        lang = lang,
                        onReserveClick = { reserveDialogEquipment = resource }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລາຍການຈອງອຸປະກອນ (${state.equipmentReservations.size})" else "Equipment Reservations (${state.equipmentReservations.size})",
                        subtitle = if (lang == AppLanguage.LO) "ຕິດຕາມການເບີກໃຊ້ ແລະ ການສົ່ງຄືນອຸປະກອນ" else "Active check-outs & return confirmations"
                    )
                }

                items(state.equipmentReservations, key = { it.id }) { reservation ->
                    EquipmentReservationCard(
                        reservation = reservation,
                        lang = lang,
                        onMarkReturned = { vm.returnEquipmentReservation(reservation) }
                    )
                }
            }

            // =====================================================================
            // TAB 3: ALL BOOKINGS & QR CHECK-IN CONSOLE
            // =====================================================================
            MeetingTab.BOOKINGS -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.LO) "ການຈອງຫ້ອງປະຊຸມທັງໝົດ (${filteredAllBookings.size})" else "All Room Reservations (${filteredAllBookings.size})",
                            subtitle = if (lang == AppLanguage.LO) "ກວດສອບສະຖານະ, ລະຫັດ QR ແລະ ການຍົກເລີກ" else "QR check-in verification & slot management"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Approved", "Checked-In", "Pending", "Cancelled").forEach { st ->
                                FilterChip(
                                    selected = bookingStatusFilter == st,
                                    onClick = { bookingStatusFilter = st },
                                    label = { Text(if (st == "All" && lang == AppLanguage.LO) "ທັງໝົດ" else st) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("booking_status_chip_${st.lowercase()}")
                                )
                            }
                        }
                    }
                }

                items(filteredAllBookings, key = { it.id }) { booking ->
                    MeetingBookingCard(
                        booking = booking,
                        lang = lang,
                        onQrCheckIn = { vm.triggerQrMeetingCheckIn(booking) },
                        onCancelBooking = { vm.cancelMeetingBooking(booking) }
                    )
                }
            }
            // =====================================================================
            // TAB 2: VISITOR REGISTRATION & LOBBY QR PASSES
            // =====================================================================
            MeetingTab.VISITORS -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ລົງທະບຽນຜູ້ມາຢ້ຽມຢາມ (Visitor Desk)" else "HQ Visitor Registration & Lobby Passes",
                        subtitle = if (lang == AppLanguage.LO)
                            "ຢູ່ໃນຕຶກ $visitorsOnSiteCount ທ່ານ • ອອກບັດ QR ເຂົ້າ-ອອກພ້ອມແຈ້ງເຕືອນເຈົ້າພາບ"
                        else
                            "$visitorsOnSiteCount on-site now • Lobby QR pass & host notification",
                        actionLabel = if (showNewVisitorForm) (if (lang == AppLanguage.LO) "ປິດ" else "Close") else (if (lang == AppLanguage.LO) "+ ລົງທະບຽນ" else "+ Register"),
                        onActionClick = { showNewVisitorForm = !showNewVisitorForm },
                        actionTag = "visitor_toggle_form_btn"
                    )
                }

                item {
                    AnimatedVisibility(visible = showNewVisitorForm) {
                        NewVisitorRegistrationForm(
                            lang = lang,
                            onCancel = { showNewVisitorForm = false },
                            onSubmit = { name, org, dept, purpose, window, idSuffix ->
                                vm.registerVisitorPass(name, org, dept, purpose, window, idSuffix)
                                showNewVisitorForm = false
                            }
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Pre-Registered", "Checked In", "Checked Out").forEach { st ->
                            FilterChip(
                                selected = visitorStatusFilter == st,
                                onClick = { visitorStatusFilter = st },
                                label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("visitor_filter_${st.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                items(filteredVisitors, key = { it.id }) { pass ->
                    VisitorPassCard(
                        pass = pass,
                        lang = lang,
                        onUpdateStatus = { next -> vm.updateVisitorPassStatus(pass, next) }
                    )
                }
            }

            // =====================================================================
            // TAB 3: HOT-DESKING FLEX WORKSPACE
            // =====================================================================
            MeetingTab.HOT_DESKS -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຈອງໂຕະເຮັດວຽກແບບຍືດຫຍຸ່ນ (Hot-Desking)" else "Flex Workspace & Hot-Desking",
                        subtitle = if (lang == AppLanguage.LO)
                            "ໂຕະວ່າງ $openDesksCount ຈາກ ${state.hotDesks.size} • ຈອງ ແລະ ປ່ອຍໂຕະໄດ້ທັນທີ"
                        else
                            "$openDesksCount of ${state.hotDesks.size} desks open • Instant check-in & release"
                    )
                }

                item {
                    HotDeskOccupancySummaryCard(lang = lang, desks = state.hotDesks)
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = availableDesksOnly,
                            onClick = { availableDesksOnly = !availableDesksOnly },
                            label = { Text(if (lang == AppLanguage.LO) "ໂຕະວ່າງເທົ່ານັ້ນ" else "Available Only", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hotdesk_filter_available")
                        )
                        listOf(
                            "All",
                            "Floor 3 • Finance & Admin",
                            "Floor 4 • Operations & IT",
                            "Floor 5 • Executive Flex"
                        ).forEach { fl ->
                            FilterChip(
                                selected = deskFloorFilter == fl,
                                onClick = { deskFloorFilter = fl },
                                label = { Text(fl.substringBefore(" •"), style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                items(filteredDesks, key = { it.id }) { desk ->
                    HotDeskItemCard(
                        desk = desk,
                        lang = lang,
                        onToggleBook = { vm.toggleHotDeskBooking(desk) }
                    )
                }
            }

            // =====================================================================
            // TAB 4: SMART CAFETERIA ORDERING
            // =====================================================================
            MeetingTab.CAFETERIA -> {
                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ໂຮງອາຫານອັດສະລິຍະ LHSE (Cafeteria)" else "LHSE Smart Cafeteria Ordering",
                        subtitle = if (lang == AppLanguage.LO)
                            "ສັ່ງອາຫານລ່ວງໜ້າ ຫຼື ຈັດສົ່ງເຖິງຫ້ອງປະຊຸມ • ບໍ່ຕ້ອງລໍຄິວ"
                        else
                            "Pre-order Lao meals, coffee & executive boardroom catering"
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Lao Signatures", "Healthy Bowls", "Coffee & Tea", "Executive Catering").forEach { cat ->
                            FilterChip(
                                selected = cafeteriaCatFilter == cat,
                                onClick = { cafeteriaCatFilter = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("caf_cat_${cat.lowercase().replace(" ", "_").replace("&", "")}")
                            )
                        }
                    }
                }

                items(filteredMenu, key = { it.id }) { dish ->
                    CafeteriaMenuItemCard(
                        item = dish,
                        lang = lang,
                        onOrderClick = { orderingMenuItem = dish }
                    )
                }

                item {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.LO) "ຄິວລາຍການສັ່ງອາຫານ (${state.cafeteriaOrders.size})" else "Active Cafeteria Orders (${state.cafeteriaOrders.size})",
                        subtitle = if (lang == AppLanguage.LO) "ຕິດຕາມສະຖານະການກະກຽມ ແລະ ຮັບອາຫານ" else "Live pickup & room delivery tracker"
                    )
                }

                items(state.cafeteriaOrders, key = { it.id }) { ord ->
                    CafeteriaOrderQueueCard(
                        order = ord,
                        lang = lang,
                        onAdvanceOrder = { vm.completeCafeteriaOrder(ord) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MeetingCommandHeaderCard(
    lang: AppLanguage,
    roomCount: Int,
    visitorsOnSite: Int,
    openDesks: Int,
    activeCafeOrders: Int,
    onBookClick: () -> Unit,
    onExportSchedule: () -> Unit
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
                        text = if (lang == AppLanguage.LO) "ສະຖານທີ່ ແລະ ຫ້ອງການອັດສະລິຍະ LHSE" else "FACILITIES & WORKPLACE HUB",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == AppLanguage.LO) "ຫ້ອງປະຊຸມ, ຜູ້ຢ້ຽມຢາມ, ໂຕະ & ອາຫານ" else "Smart Rooms, Visitors & Workplace",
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
                        text = "GIST Lock",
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
                MeetingKpiTile(
                    label = if (lang == AppLanguage.LO) "ຫ້ອງປະຊຸມ" else "Rooms",
                    value = "$roomCount",
                    accent = Color.White,
                    modifier = Modifier.weight(1f)
                )
                MeetingKpiTile(
                    label = if (lang == AppLanguage.LO) "ຜູ້ຢ້ຽມຢາມ" else "Visitors",
                    value = "$visitorsOnSite",
                    accent = SovereignGoldBright,
                    modifier = Modifier.weight(1f)
                )
                MeetingKpiTile(
                    label = if (lang == AppLanguage.LO) "ໂຕະວ່າງ" else "Desks",
                    value = "$openDesks",
                    accent = Color(0xFF86EFAC),
                    modifier = Modifier.weight(1f)
                )
                MeetingKpiTile(
                    label = if (lang == AppLanguage.LO) "ອາຫານ" else "Orders",
                    value = "$activeCafeOrders",
                    accent = Color(0xFF93C5FD),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onBookClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = SovereignNavyDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("meeting_book_button")
                ) {
                    Icon(Icons.Filled.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈອງຫ້ອງປະຊຸມ" else "Book Room",
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onExportSchedule,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("meeting_export_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun MeetingKpiTile(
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
private fun CalendarDateStrip(
    selectedDate: String,
    meetings: List<DemoMeetingBooking>,
    onSelectDate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CALENDAR_DAYS.forEach { day ->
            val selected = day.dateValue == selectedDate
            val count = meetings.count { it.dateLabel == day.dateValue && it.status != "Cancelled" }
            Surface(
                onClick = { onSelectDate(day.dateValue) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) SovereignNavy else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) SovereignGold else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .width(72.dp)
                    .heightIn(min = 76.dp)
                    .testTag("calendar_day_${day.dateValue}")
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
                        text = if (count > 0) "$count mtg" else day.monthShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White.copy(alpha = 0.85f) else if (count > 0) EmeraldOperational else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotLegendDot(color: Color, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RoomAvailabilityCard(
    room: DemoMeetingRoom,
    dayBookings: List<DemoMeetingBooking>,
    lang: AppLanguage,
    onTapOpenSlot: (Int) -> Unit,
    onQuickBookRoom: () -> Unit
) {
    val openSlotCount = OFFICE_HOURS.count { h -> dayBookings.none { b -> h >= b.startHour && h < b.endHour } }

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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(room.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${room.floor} • ${room.capacity} ${if (lang == AppLanguage.LO) "ທີ່ນັ່ງ" else "seats"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(
                    text = "$openSlotCount/${OFFICE_HOURS.size} ${if (lang == AppLanguage.LO) "ຊມ.ວ່າງ" else "hrs free"}",
                    toneColor = if (openSlotCount > 0) EmeraldOperational else CrimsonAlert
                )
            }

            // Room Amenities Row
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (room.requiresExecApproval) {
                    StatusBadge(text = if (lang == AppLanguage.LO) "ຕ້ອງອະນຸມັດຜູ້ບໍລິຫານ" else "Exec Approval", toneColor = SovereignGold)
                }
                room.amenities.forEach { amenity ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = amenity,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Hourly Availability Timeline Grid (08:00 – 17:00)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OFFICE_HOURS.forEach { hour ->
                    val bookedBy = dayBookings.firstOrNull { hour >= it.startHour && hour < it.endHour }
                    val isPending = bookedBy?.status?.contains("Pending", ignoreCase = true) == true
                    val slotBg = when {
                        bookedBy == null -> EmeraldOperational.copy(alpha = 0.14f)
                        isPending -> AmberWarning.copy(alpha = 0.22f)
                        else -> SovereignNavy
                    }
                    val slotBorder = when {
                        bookedBy == null -> EmeraldOperational.copy(alpha = 0.5f)
                        isPending -> AmberWarning
                        else -> SovereignNavy
                    }
                    val slotTextColor = when {
                        bookedBy == null -> EmeraldOperational
                        isPending -> AmberWarning
                        else -> Color.White
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = slotBg,
                        border = BorderStroke(1.dp, slotBorder),
                        modifier = Modifier
                            .width(56.dp)
                            .heightIn(min = 48.dp)
                            .clickable(enabled = bookedBy == null) { onTapOpenSlot(hour) }
                            .testTag("room_slot_${room.id}_$hour")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "%02d:00".format(hour),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = slotTextColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when {
                                    bookedBy == null -> if (lang == AppLanguage.LO) "ວ່າງ" else "Open"
                                    isPending -> "Pend"
                                    else -> "Busy"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = slotTextColor.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    onClick = onQuickBookRoom,
                    enabled = openSlotCount > 0,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("room_quick_book_${room.id}")
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ຈອງຫ້ອງນີ້" else "Reserve This Room")
                }
            }
        }
    }
}

@Composable
private fun BookMeetingRoomFormCard(
    rooms: List<DemoMeetingRoom>,
    initialRoom: String,
    initialStartHour: Int,
    dateLabel: String,
    lang: AppLanguage,
    onCancel: () -> Unit,
    onSubmit: (String, String, String, Int, Int, Int, List<String>, Boolean) -> Unit
) {
    var selectedRoom by remember(initialRoom) { mutableStateOf(initialRoom) }
    var title by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("OPS-IT") }
    var startHour by remember(initialStartHour) { mutableIntStateOf(initialStartHour.coerceIn(8, 16)) }
    var durationHours by remember { mutableIntStateOf(1) }
    var attendeesText by remember { mutableStateOf("8") }
    var selectedAddons by remember { mutableStateOf<Set<String>>(emptySet()) }
    var cateringRequested by remember { mutableStateOf(false) }

    val endHour = (startHour + durationHours).coerceAtMost(18)
    val roomCap = rooms.firstOrNull { it.name == selectedRoom }?.capacity ?: 12

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈອງຫ້ອງປະຊຸມໃໝ່ ($dateLabel)" else "Reserve Meeting Room ($dateLabel)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SovereignNavy
                    )
                    Text(
                        text = "PostgreSQL GIST Overlap Check • Max $roomCap seats",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onCancel, modifier = Modifier.testTag("book_room_form_close")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close booking form")
                }
            }

            // Room selector
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rooms.forEach { r ->
                    FilterChip(
                        selected = selectedRoom == r.name,
                        onClick = { selectedRoom = r.name },
                        label = { Text("${r.name.substringBefore(" (")} (${r.capacity})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (lang == AppLanguage.LO) "ຫົວຂໍ້ການປະຊຸມ" else "Meeting Subject / Agenda") },
                placeholder = { Text("e.g. Monthly Subsidiary Performance Review") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("book_room_title_input")
            )

            // Department selector
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MEETING_DEPTS.forEach { d ->
                    FilterChip(
                        selected = department == d,
                        onClick = { department = d },
                        label = { Text(d) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Start hour selector
            Text(
                text = "${if (lang == AppLanguage.LO) "ເວລາເລີ່ມ" else "Start Time"} (%02d:00 – %02d:00)".format(startHour, endHour),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                color = SovereignNavy,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OFFICE_HOURS.forEach { hr ->
                    FilterChip(
                        selected = startHour == hr,
                        onClick = { startHour = hr },
                        label = { Text("%02d:00".format(hr), fontFamily = MonoFontFamily) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Duration & Attendees
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1.3f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1, 2, 3).forEach { hrs ->
                        FilterChip(
                            selected = durationHours == hrs,
                            onClick = { durationHours = hrs },
                            label = { Text("${hrs}h") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = attendeesText,
                    onValueChange = { attendeesText = it },
                    label = { Text(if (lang == AppLanguage.LO) "ຜູ້ເຂົ້າຮ່ວມ" else "Attendees") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("book_room_attendees_input")
                )
            }

            // Equipment Add-ons
            Text(
                text = if (lang == AppLanguage.LO) "ອຸປະກອນເສີມ (ເລືອກໄດ້ຫຼາຍຢ່າງ)" else "Add-On Equipment (Optional)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QUICK_ADDON_EQUIPMENT.forEach { eq ->
                    val chosen = eq in selectedAddons
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            selectedAddons = if (chosen) selectedAddons - eq else selectedAddons + eq
                        },
                        label = { Text(eq) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Catering Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.LO) "ຂໍບໍລິການອາຫານວ່າງ & ກາເຟ" else "Request Refreshments & Catering",
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = cateringRequested,
                    onCheckedChange = { cateringRequested = it },
                    modifier = Modifier.testTag("book_room_catering_switch")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
                }
                Button(
                    onClick = {
                        val parsedAttendees = attendeesText.trim().toIntOrNull() ?: 6
                        onSubmit(
                            selectedRoom,
                            title,
                            department,
                            startHour,
                            endHour,
                            parsedAttendees,
                            selectedAddons.toList(),
                            cateringRequested
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                    modifier = Modifier
                        .weight(1.5f)
                        .heightIn(min = 48.dp)
                        .testTag("book_room_submit_button")
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ຢືນຢັນການຈອງ" else "Confirm Booking")
                }
            }
        }
    }
}

@Composable
private fun MeetingBookingCard(
    booking: DemoMeetingBooking,
    lang: AppLanguage,
    onQrCheckIn: () -> Unit,
    onCancelBooking: () -> Unit
) {
    val statusTone = when {
        booking.status == "Cancelled" -> CrimsonAlert
        booking.qrCheckedIn || booking.status == "Checked-In" -> EmeraldOperational
        booking.status.contains("Pending", ignoreCase = true) -> AmberWarning
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = "${booking.dateLabel.takeLast(5)} • ${booking.timeSlot}", toneColor = SovereignNavy)
                    StatusBadge(text = booking.departmentCode, toneColor = SapphireInfo)
                }
                StatusBadge(text = booking.status, toneColor = statusTone)
            }

            Text(booking.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${booking.roomName} • ${booking.organizer} • ${booking.attendees} ${if (lang == AppLanguage.LO) "ຄົນ" else "attendees"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // QR token & equipment strip
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SovereignNavy.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = booking.qrToken,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = SovereignNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (booking.cateringRequested) {
                    StatusBadge(text = if (lang == AppLanguage.LO) "ມີອາຫານວ່າງ" else "Catering", toneColor = SovereignGold)
                }
                booking.equipmentReserved.forEach { eq ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = eq,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (booking.status != "Cancelled") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!booking.qrCheckedIn) {
                        FilledTonalButton(
                            onClick = onQrCheckIn,
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("meeting_qr_${booking.id}")
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.LO) "ສະແກນ QR Check-In" else "QR Check-In")
                        }
                    }
                    OutlinedButton(
                        onClick = onCancelBooking,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("meeting_cancel_${booking.id}")
                    ) {
                        Icon(Icons.Filled.EventBusy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Release")
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentResourceCard(
    resource: DemoEquipmentResource,
    lang: AppLanguage,
    onReserveClick: () -> Unit
) {
    val ratio = if (resource.totalUnits > 0) resource.availableUnits.toFloat() / resource.totalUnits.toFloat() else 0f
    val statusTone = when (resource.status) {
        "Available" -> EmeraldOperational
        "Low Stock" -> AmberWarning
        else -> CrimsonAlert
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = resource.code, toneColor = SovereignNavy)
                    StatusBadge(text = resource.category, toneColor = SapphireInfo)
                }
                StatusBadge(text = resource.status, toneColor = statusTone)
            }

            Text(resource.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${if (lang == AppLanguage.LO) "ຄັງເກັບ" else "Storage"}: ${resource.location}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (lang == AppLanguage.LO) "ຈຳນວນພ້ອມໃຊ້ງານ" else "Available Inventory",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${resource.availableUnits} / ${resource.totalUnits} ${if (lang == AppLanguage.LO) "ຊຸດ" else "units"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = statusTone
                    )
                }
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = statusTone,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Button(
                onClick = onReserveClick,
                enabled = resource.availableUnits > 0,
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("equip_reserve_${resource.id}")
            ) {
                Icon(Icons.Filled.DevicesOther, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (resource.availableUnits > 0) {
                        if (lang == AppLanguage.LO) "ຈອງອຸປະກອນນີ້" else "Reserve Equipment"
                    } else {
                        if (lang == AppLanguage.LO) "ຖືກຈອງໝົດແລ້ວ" else "All Units Checked Out"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EquipmentReservationCard(
    reservation: DemoEquipmentReservation,
    lang: AppLanguage,
    onMarkReturned: () -> Unit
) {
    val tone = when (reservation.status) {
        "Returned" -> EmeraldOperational
        "Checked Out" -> SovereignGold
        else -> SapphireInfo
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = reservation.reservationCode, toneColor = SovereignNavy)
                    StatusBadge(text = "x${reservation.quantity}", toneColor = SapphireInfo)
                }
                StatusBadge(text = reservation.status, toneColor = tone)
            }

            Text(reservation.equipmentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = "${reservation.linkedRoom} • ${reservation.dateLabel} (${reservation.timeSlot})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${if (lang == AppLanguage.LO) "ຜູ້ຈອງ" else "Booked by"}: ${reservation.bookedBy} (${reservation.departmentCode})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (reservation.status != "Returned") {
                OutlinedButton(
                    onClick = onMarkReturned,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("equip_return_${reservation.id}")
                ) {
                    Icon(Icons.Filled.AssignmentReturn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == AppLanguage.LO) "ຢືນຢັນສົ່ງຄືນອຸປະກອນ" else "Check-In / Mark Returned")
                }
            }
        }
    }
}

@Composable
private fun ReserveEquipmentDialog(
    resource: DemoEquipmentResource,
    rooms: List<String>,
    initialDate: String,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Int) -> Unit
) {
    var linkedRoom by remember { mutableStateOf(rooms.firstOrNull() ?: "Boardroom Mekong (Floor 5)") }
    var dept by remember { mutableStateOf("OPS-IT") }
    var date by remember { mutableStateOf(initialDate) }
    var slot by remember { mutableStateOf(EQUIPMENT_TIME_SLOTS.first()) }
    var qty by remember { mutableIntStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (lang == AppLanguage.LO) "ຈອງ ${resource.name}" else "Reserve ${resource.code}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${resource.name} (${resource.availableUnits} available)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (lang == AppLanguage.LO) "ຫ້ອງປະຊຸມປາຍທາງ" else "Delivery / Linked Room",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rooms.forEach { r ->
                        FilterChip(
                            selected = linkedRoom == r,
                            onClick = { linkedRoom = r },
                            label = { Text(r.substringBefore(" (")) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = if (lang == AppLanguage.LO) "ພະແນກ & ວັນທີ" else "Department & Date",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MEETING_DEPTS.forEach { d ->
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
                    CALENDAR_DAYS.forEach { day ->
                        FilterChip(
                            selected = date == day.dateValue,
                            onClick = { date = day.dateValue },
                            label = { Text("${day.dayNum} ${day.monthShort}") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = if (lang == AppLanguage.LO) "ຊ່ວງເວລາ" else "Time Slot",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EQUIPMENT_TIME_SLOTS.forEach { s ->
                        FilterChip(
                            selected = slot == s,
                            onClick = { slot = s },
                            label = { Text(s, fontFamily = MonoFontFamily) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (lang == AppLanguage.LO) "ຈຳນວນ:" else "Quantity:", style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalIconButton(
                            onClick = { if (qty > 1) qty-- },
                            enabled = qty > 1,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                        }
                        Text(
                            text = "$qty",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        FilledTonalIconButton(
                            onClick = { if (qty < resource.availableUnits) qty++ },
                            enabled = qty < resource.availableUnits,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(linkedRoom, dept, date, slot, qty) },
                colors = ButtonDefaults.buttonColors(containerColor = SovereignNavy),
                modifier = Modifier.heightIn(min = 48.dp).testTag("equip_reserve_confirm")
            ) {
                Text(if (lang == AppLanguage.LO) "ຢືນຢັນຈອງ" else "Confirm Reserve")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (lang == AppLanguage.LO) "ຍົກເລີກ" else "Cancel")
            }
        }
    )
}

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.personalfinancetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.personalfinancetracker.data.FinanceDbHelper
import com.example.personalfinancetracker.ui.theme.PersonalFinancetrackerTheme
import kotlinx.coroutines.launch



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PersonalFinancetrackerTheme {
                FinanceApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp() {
    val context = LocalContext.current
    val dbHelper = remember { FinanceDbHelper(context) }
    var selectedScreen by remember { mutableStateOf(0) }
    val menuItems = listOf(
        "Home", "Person", "Logistics", "Attendance", "Advance", "Expenses", "Expenses Report", "Salary Report", "Export"
    )
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerContent = {
            Column(modifier = Modifier.background(Color(0xFFE3F2FD))) {
                menuItems.forEachIndexed { index, title ->
                    NavigationDrawerItem(
                        label = { Text(title) },
                        selected = selectedScreen == index,
                        modifier = Modifier.background(Color(0xFFE3F2FD)),
                        onClick = {
                            selectedScreen = index
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            }
        },
        drawerState = drawerState
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(menuItems[selectedScreen]) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            when (selectedScreen) {
                0 -> HomeScreen(Modifier.padding(innerPadding))
                1 -> PersonTab(dbHelper, Modifier.padding(innerPadding))
                2 -> LogisticsTab(dbHelper, Modifier.padding(innerPadding))
                3 -> AttendanceTab(dbHelper, Modifier.padding(innerPadding))
                4 -> AdvanceTab(dbHelper, Modifier.padding(innerPadding))
                5 -> ExpensesTab(dbHelper, Modifier.padding(innerPadding))
                6 -> ExpensesReportTab(dbHelper, Modifier.padding(innerPadding))
                7 -> SalaryReportTab(dbHelper, Modifier.padding(innerPadding))
                8 -> ExportTab(dbHelper, Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val dropdownItems = listOf("Option 1", "Option 2", "Option 3")
    var selectedItem by remember { mutableStateOf<String?>(null) }
    Column(modifier = modifier.padding(16.dp)) {
        Text("Welcome to Personal Finance & Logistics Tracker!", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Usage Details:", style = MaterialTheme.typography.titleMedium)
        Text("- Use the menu to navigate between sections.")
        Text("- Add Persons and Logistics first; these will be available for selection in Attendance and Expenses.")
        Text("- Attendance and Expenses allow you to select names from dropdowns for easy entry.")
        Text("- Reports show summaries with names for clarity.")
        Spacer(modifier = Modifier.height(16.dp))
        Text("Tabs:")
        Text("- Person: Manage people and their daily salary.")
        Text("- Logistics: Manage materials and their quantities/amounts.")
        Text("- Attendance: Record attendance and advances for persons.")
        Text("- Expenses: Record expenses for materials.")
        Text("- Expenses Report: View total expenses by material.")
        Text("- Salary Report: View salary, attendance, advances, and net salary for each person.")
        Spacer(modifier = Modifier.height(24.dp))
        Text("Home", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Box {
            Button(onClick = { dropdownExpanded = true }) {
                Text(selectedItem ?: "Select Option")
            }
            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                dropdownItems.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            selectedItem = item
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PersonTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var persons by remember { mutableStateOf(dbHelper.getAllPersons()) }
    Column(modifier = modifier.padding(16.dp)) {
        Text("Add Person", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
        OutlinedTextField(value = salary, onValueChange = { salary = it }, label = { Text("Salary per day") })
        Button(onClick = {
            val s = salary.toDoubleOrNull() ?: 0.0
            if (name.isNotBlank() && s > 0) {
                dbHelper.insertPerson(name, s)
                persons = dbHelper.getAllPersons()
                name = ""
                salary = ""
            }
        }, modifier = Modifier.padding(top = 8.dp)) { Text("Add") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Persons", style = MaterialTheme.typography.titleMedium)
        persons.forEach {
            Text("${it.name} - Salary: ${it.salaryPerDay}")
        }
    }
}

@Composable
fun LogisticsTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var logistics by remember { mutableStateOf(dbHelper.getAllLogistics()) }
    Column(modifier = modifier.padding(16.dp)) {
        Text("Add Logistics", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
        OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") })
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
        Button(onClick = {
            val q = quantity.toIntOrNull() ?: 0
            val a = amount.toDoubleOrNull() ?: 0.0
            if (name.isNotBlank() && q > 0 && a > 0) {
                dbHelper.insertLogistics(name, q, a)
                logistics = dbHelper.getAllLogistics()
                name = ""
                quantity = ""
                amount = ""
            }
        }, modifier = Modifier.padding(top = 8.dp)) { Text("Add") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Logistics", style = MaterialTheme.typography.titleMedium)
        logistics.forEach {
            Text("${it.name} - Qty: ${it.quantity} - Amount: ${it.amount}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var persons by remember { mutableStateOf(dbHelper.getAllPersons()) }
    var selectedPersonIndex by remember { mutableStateOf(-1) }
    var numberOfDays by remember { mutableStateOf("") }
    var attendance by remember { mutableStateOf(dbHelper.getAllAttendance()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
    Column(modifier = modifier.padding(16.dp)) {
        Text("Add Attendance", style = MaterialTheme.typography.titleMedium)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.background(Color(0xFFE3F2FD))
        ) {
            OutlinedTextField(
                value = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].name else "",
                onValueChange = {},
                label = { Text("Person") },
                readOnly = true,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth(),
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                trailingIcon = {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(Icons.Filled.Menu, contentDescription = null)
                    }
                }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color(0xFFE3F2FD))
            ) {
                persons.forEachIndexed { index, person ->
                    DropdownMenuItem(
                        text = { Text(person.name) },
                        modifier = Modifier.background(Color(0xFFE3F2FD)),
                        onClick = {
                            selectedPersonIndex = index
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(value = numberOfDays, onValueChange = { numberOfDays = it }, label = { Text("Number of Days") })
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { showDatePicker = true }) { Text("Select Date") }
        Text("Selected Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(selectedDate)))
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        selectedDate = millis
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        Row(modifier = Modifier.padding(top = 8.dp)) {
            Button(onClick = {
                val pid = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].id else 0
                val nod = numberOfDays.toIntOrNull() ?: 0
                if (pid > 0 && nod > 0) {
                    dbHelper.insertAttendance(pid, nod, selectedDate)
                    attendance = dbHelper.getAllAttendance()
                    persons = dbHelper.getAllPersons()
                    selectedPersonIndex = -1
                    numberOfDays = ""
                }
            }) { Text("Add") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                val pid = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].id else 0
                val nod = numberOfDays.toIntOrNull() ?: 0
                if (pid > 0) {
                    dbHelper.updateAttendance(pid, nod, selectedDate)
                    attendance = dbHelper.getAllAttendance()
                    persons = dbHelper.getAllPersons()
                    selectedPersonIndex = -1
                    numberOfDays = ""
                }
            }) { Text("Update") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                val pid = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].id else 0
                val nod = numberOfDays.toIntOrNull() ?: 0
                if (pid > 0) {
                    dbHelper.incrementAttendance(pid, nod, selectedDate)
                    attendance = dbHelper.getAllAttendance()
                    persons = dbHelper.getAllPersons()
                    selectedPersonIndex = -1
                    numberOfDays = ""
                }
            }) { Text("Increment") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Attendance Records", style = MaterialTheme.typography.titleMedium)
        attendance.forEach {
            val personName = persons.find { p -> p.id == it.personId }?.name ?: "Unknown"
            Text("Person: $personName - Days: ${it.numberOfDays} - Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(it.date)))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvanceTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var persons by remember { mutableStateOf(dbHelper.getAllPersons()) }
    var selectedPersonIndex by remember { mutableStateOf(-1) }
    var amount by remember { mutableStateOf("") }
    var advances by remember { mutableStateOf(dbHelper.getAllAdvances()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
    Column(modifier = modifier.padding(16.dp)) {
        Text("Add Advance Payment", style = MaterialTheme.typography.titleMedium)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.background(Color(0xFFE3F2FD))
        ) {
            OutlinedTextField(
                value = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].name else "",
                onValueChange = {},
                label = { Text("Person") },
                readOnly = true,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth(),
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                trailingIcon = {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(Icons.Filled.Menu, contentDescription = null)
                    }
                }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color(0xFFE3F2FD))
            ) {
                persons.forEachIndexed { index, person ->
                    DropdownMenuItem(
                        text = { Text(person.name) },
                        modifier = Modifier.background(Color(0xFFE3F2FD)),
                        onClick = {
                            selectedPersonIndex = index
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Advance Amount") })
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { showDatePicker = true }) { Text("Select Date") }
        Text("Selected Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(selectedDate)))
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        selectedDate = millis
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        Button(onClick = {
            val pid = if (selectedPersonIndex >= 0 && persons.isNotEmpty()) persons[selectedPersonIndex].id else 0
            val amt = amount.toDoubleOrNull() ?: 0.0
            if (pid > 0 && amt > 0) {
                dbHelper.insertAdvance(pid, amt, selectedDate)
                advances = dbHelper.getAllAdvances()
                persons = dbHelper.getAllPersons()
                selectedPersonIndex = -1
                amount = ""
            }
        }, modifier = Modifier.padding(top = 8.dp)) { Text("Add Advance") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Advance Records", style = MaterialTheme.typography.titleMedium)
        advances.forEach {
            val personName = persons.find { p -> p.id == it.personId }?.name ?: "Unknown"
            Text("Person: $personName - Amount: ${it.amount} - Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(it.date)))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var logistics by remember { mutableStateOf(dbHelper.getAllLogistics()) }
    var selectedMaterialIndex by remember { mutableStateOf(-1) }
    var quantity by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf(dbHelper.getAllExpenses()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
    Column(modifier = modifier.padding(16.dp)) {
        Text("Add Expense", style = MaterialTheme.typography.titleMedium)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.background(Color(0xFFE3F2FD))
        ) {
            OutlinedTextField(
                value = if (selectedMaterialIndex >= 0 && logistics.isNotEmpty()) logistics[selectedMaterialIndex].name else "",
                onValueChange = {},
                label = { Text("Material") },
                readOnly = true,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth(),
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color(0xFFE3F2FD))
            ) {
                logistics.forEachIndexed { index, material ->
                    DropdownMenuItem(
                        text = { Text(material.name) },
                        modifier = Modifier.background(Color(0xFFE3F2FD)),
                        onClick = {
                            selectedMaterialIndex = index
                            expanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") })
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { showDatePicker = true }) { Text("Select Date") }
        Text("Selected Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(selectedDate)))
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        selectedDate = millis
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        Button(onClick = {
            val mid = if (selectedMaterialIndex >= 0 && logistics.isNotEmpty()) logistics[selectedMaterialIndex].id else 0
            val q = quantity.toIntOrNull() ?: 0
            val a = amount.toDoubleOrNull() ?: 0.0
            if (mid > 0 && q > 0 && a > 0) {
                dbHelper.insertExpense(mid, q, a, selectedDate)
                expenses = dbHelper.getAllExpenses()
                logistics = dbHelper.getAllLogistics()
                selectedMaterialIndex = -1
                quantity = ""
                amount = ""
            }
        }, modifier = Modifier.padding(top = 8.dp)) { Text("Add") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Expenses Records", style = MaterialTheme.typography.titleMedium)
        expenses.forEach {
            val materialName = logistics.find { m -> m.id == it.materialId }?.name ?: "Unknown"
            Text("Material: $materialName - Qty: ${it.quantity} - Amount: ${it.amount} - Date: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(it.date)))
        }
    }
}

@Composable
fun ExpensesReportTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    var startDate by remember { mutableStateOf(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000) } // default: 1 week ago
    var endDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val expenses = dbHelper.getAllExpenses().filter { it.date in startDate..endDate }
    val logistics = dbHelper.getAllLogistics()
    val grouped = expenses.groupBy { it.materialId }
    Column(modifier = modifier.padding(16.dp)) {
        Text("Expenses Report", style = MaterialTheme.typography.titleMedium)
        Row {
            Button(onClick = { showStartPicker = true }) { Text("Start Date") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { showEndPicker = true }) { Text("End Date") }
        }
        Text("From: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(startDate)) + " To: " + java.text.SimpleDateFormat("yyyy-MM-dd").format(java.util.Date(endDate)))
        if (showStartPicker) {
            val startDatePickerState = rememberDatePickerState(initialSelectedDateMillis = startDate)
            DatePickerDialog(
                onDismissRequest = { showStartPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = startDatePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        startDate = millis
                        showStartPicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showStartPicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = startDatePickerState)
            }
        }
        if (showEndPicker) {
            val endDatePickerState = rememberDatePickerState(initialSelectedDateMillis = endDate)
            DatePickerDialog(
                onDismissRequest = { showEndPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = endDatePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        endDate = millis
                        showEndPicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showEndPicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = endDatePickerState)
            }
        }
        grouped.forEach { (materialId, list) ->
            val materialName = logistics.find { m -> m.id == materialId }?.name ?: "Unknown"
            val totalAmount = list.sumOf { it.amount }
            val totalQty = list.sumOf { it.quantity }
            Text("Material: $materialName - Total Qty: $totalQty - Total Amount: $totalAmount")
        }
    }
}

@Composable
fun SalaryReportTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    val persons = dbHelper.getAllPersons()
    val attendance = dbHelper.getAllAttendance()
    val advances = dbHelper.getAllAdvances()
    Column(modifier = modifier.padding(16.dp)) {
        Text("Salary Report", style = MaterialTheme.typography.titleMedium)
        persons.forEach { person ->
            val att = attendance.filter { it.personId == person.id }
            val totalDays = att.sumOf { it.numberOfDays }
            val personAdvances = advances.filter { it.personId == person.id }
            val totalAdvance = personAdvances.sumOf { it.amount }
            val salary = totalDays * person.salaryPerDay
            Text("${person.name}: Days=$totalDays, Salary=$salary, Advance=$totalAdvance, Net=${salary-totalAdvance}")
        }
    }
}

@Composable
fun ExportTab(dbHelper: FinanceDbHelper, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var exportStatus by remember { mutableStateOf("") }
    Column(modifier = modifier.padding(16.dp)) {
        Text("Export Data", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            try {
                val persons = dbHelper.getAllPersons()
                val logistics = dbHelper.getAllLogistics()
                val attendance = dbHelper.getAllAttendance()
                val expenses = dbHelper.getAllExpenses()

                val workbook = org.apache.poi.xssf.usermodel.XSSFWorkbook()

                // Person Sheet
                val personSheet = workbook.createSheet("Person")
                val personHeader = personSheet.createRow(0)
                personHeader.createCell(0).setCellValue("ID")
                personHeader.createCell(1).setCellValue("Name")
                personHeader.createCell(2).setCellValue("Salary Per Day")
                persons.forEachIndexed { i, p ->
                    val row = personSheet.createRow(i + 1)
                    row.createCell(0).setCellValue(p.id.toDouble())
                    row.createCell(1).setCellValue(p.name)
                    row.createCell(2).setCellValue(p.salaryPerDay)
                }

                // Logistics Sheet
                val logisticsSheet = workbook.createSheet("Logistics")
                val logisticsHeader = logisticsSheet.createRow(0)
                logisticsHeader.createCell(0).setCellValue("ID")
                logisticsHeader.createCell(1).setCellValue("Name")
                logisticsHeader.createCell(2).setCellValue("Quantity")
                logisticsHeader.createCell(3).setCellValue("Amount")
                logistics.forEachIndexed { i, l ->
                    val row = logisticsSheet.createRow(i + 1)
                    row.createCell(0).setCellValue(l.id.toDouble())
                    row.createCell(1).setCellValue(l.name)
                    row.createCell(2).setCellValue(l.quantity.toDouble())
                    row.createCell(3).setCellValue(l.amount)
                }

                // Attendance Sheet
                val attendanceSheet = workbook.createSheet("Attendance")
                val attendanceHeader = attendanceSheet.createRow(0)
                attendanceHeader.createCell(0).setCellValue("ID")
                attendanceHeader.createCell(1).setCellValue("Person ID")
                attendanceHeader.createCell(2).setCellValue("Number of Days")
                attendanceHeader.createCell(3).setCellValue("Advance")
                attendance.forEachIndexed { i, a ->
                    val row = attendanceSheet.createRow(i + 1)
                    row.createCell(0).setCellValue(a.id.toDouble())
                    row.createCell(1).setCellValue(a.personId.toDouble())
                    row.createCell(2).setCellValue(a.numberOfDays.toDouble())
                }

                // Expenses Sheet
                val expensesSheet = workbook.createSheet("Expenses")
                val expensesHeader = expensesSheet.createRow(0)
                expensesHeader.createCell(0).setCellValue("ID")
                expensesHeader.createCell(1).setCellValue("Material ID")
                expensesHeader.createCell(2).setCellValue("Quantity")
                expensesHeader.createCell(3).setCellValue("Amount")
                expenses.forEachIndexed { i, e ->
                    val row = expensesSheet.createRow(i + 1)
                    row.createCell(0).setCellValue(e.id.toDouble())
                    row.createCell(1).setCellValue(e.materialId.toDouble())
                    row.createCell(2).setCellValue(e.quantity.toDouble())
                    row.createCell(3).setCellValue(e.amount)
                }

                // Advance Sheet
                val advances = dbHelper.getAllAdvances()
                val advanceSheet = workbook.createSheet("Advance")
                val advanceHeader = advanceSheet.createRow(0)
                advanceHeader.createCell(0).setCellValue("ID")
                advanceHeader.createCell(1).setCellValue("Person ID")
                advanceHeader.createCell(2).setCellValue("Amount")
                advanceHeader.createCell(3).setCellValue("Date")
                advances.forEachIndexed { i, a ->
                    val row = advanceSheet.createRow(i + 1)
                    row.createCell(0).setCellValue(a.id.toDouble())
                    row.createCell(1).setCellValue(a.personId.toDouble())
                    row.createCell(2).setCellValue(a.amount)
                    row.createCell(3).setCellValue(a.date.toDouble())
                }

                // Save file to Downloads
                val fileName = "PersonalFinanceExport.xlsx"
                val downloads = context.getExternalFilesDir(null)
                val file = java.io.File(downloads, fileName)
                val out = java.io.FileOutputStream(file)
                workbook.write(out)
                out.close()
                workbook.close()
                exportStatus = "Exported to: ${file.absolutePath}"
            } catch (e: Exception) {
                exportStatus = "Export failed: ${e.message}"
            }
        }) {
            Text("Export to Excel")
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (exportStatus.isNotEmpty()) {
            Text(exportStatus, color = Color.Green)
        }
    }
}

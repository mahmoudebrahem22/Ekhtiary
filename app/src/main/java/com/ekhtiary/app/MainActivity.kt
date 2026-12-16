package com.ekhtiary.app

import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ekhtiary.app.data.Laptop

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { EkhtiaryApp() }
    }
}

@Composable
fun EkhtiaryApp(vm: MainViewModel = viewModel()) {
    val dark = vm.darkOverride ?: isSystemInDarkTheme()
    val direction = if (vm.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            when (vm.stage) {
                Stage.Splash -> SplashScreen(vm, Str(vm.isArabic))
                Stage.Login -> LoginScreen(vm, Str(vm.isArabic))
                Stage.Main -> AppScaffold(vm, dark)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(vm: MainViewModel, dark: Boolean) {
    val s = Str(vm.isArabic)
    val laptops by vm.laptops.collectAsState()
    val detail = vm.detailId?.let { id -> laptops.firstOrNull { it.id == id } }

    BackHandler(enabled = vm.detailId != null) { vm.detailId = null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.appName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (detail != null) {
                        IconButton(onClick = { vm.detailId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
                        }
                    }
                },
                actions = {
                    TextButton(onClick = { vm.logout() }) { Text(s.logout) }
                    TextButton(onClick = { vm.isArabic = !vm.isArabic }) {
                        Text(if (vm.isArabic) "EN" else "ع")
                    }
                    TextButton(onClick = { vm.darkOverride = !dark }) {
                        Text(if (dark) "☀" else "☾")
                    }
                }
            )
        },
        bottomBar = {
            if (detail == null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = vm.tab == 0,
                        onClick = { vm.tab = 0 },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(s.home) }
                    )
                    NavigationBarItem(
                        selected = vm.tab == 1,
                        onClick = { vm.tab = 1 },
                        icon = {
                            BadgedBox(badge = {
                                if (vm.selected.isNotEmpty()) Badge { Text("${vm.selected.size}") }
                            }) {
                                Icon(Icons.Filled.Check, contentDescription = null)
                            }
                        },
                        label = { Text(s.compare) }
                    )
                    NavigationBarItem(
                        selected = vm.tab == 2,
                        onClick = { vm.tab = 2 },
                        icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                        label = { Text(s.rateApp) }
                    )
                }
            }
        }
    ) { padding ->
        when {
            detail != null -> DetailScreen(vm, s, detail, padding)
            vm.tab == 0 -> HomeScreen(vm, s, laptops, padding)
            vm.tab == 1 -> CompareScreen(vm, s, laptops, padding)
            else -> FeedbackScreen(vm, s, padding)
        }
    }
}

private fun formatPrice(price: Double, s: Str) = String.format("%,.0f %s", price, s.currency)

@Composable
fun HomeScreen(vm: MainViewModel, s: Str, laptops: List<Laptop>, padding: PaddingValues) {
    val filtered = remember(laptops, vm.query) {
        val q = vm.query.trim()
        if (q.isEmpty()) laptops
        else laptops.filter {
            it.brand.contains(q, ignoreCase = true) || it.model.contains(q, ignoreCase = true)
        }
    }
    Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = vm.query,
            onValueChange = { vm.query = it },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            singleLine = true,
            placeholder = { Text(s.searchHint) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
        )
        Text(
            s.demoNote,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        if (filtered.isEmpty()) {
            Text(s.noResults, modifier = Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(filtered, key = { it.id }) { laptop ->
                    LaptopCard(vm, s, laptop)
                }
            }
        }
    }
}

@Composable
fun LaptopCard(vm: MainViewModel, s: Str, laptop: Laptop) {
    val inCompare = vm.selected.contains(laptop.id)
    Card(onClick = { vm.detailId = laptop.id }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(laptop.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(laptop.model, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                formatPrice(laptop.price, s),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                "${laptop.cpu} • ${laptop.ram} • ${laptop.storage}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            if (inCompare) {
                OutlinedButton(onClick = { vm.toggleCompare(laptop.id) }) { Text(s.removeCompare) }
            } else {
                Button(onClick = { vm.toggleCompare(laptop.id) }) { Text(s.addCompare) }
            }
        }
    }
}

@Composable
fun CompareScreen(vm: MainViewModel, s: Str, laptops: List<Laptop>, padding: PaddingValues) {
    val chosen = vm.selected.mapNotNull { id -> laptops.firstOrNull { it.id == id } }
    Column(Modifier.padding(padding).padding(16.dp)) {
        if (chosen.isEmpty()) {
            Text(s.compareEmpty)
            return@Column
        }
        Text(s.selectedCount(chosen.size), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                Column {
                    Spacer(Modifier.height(72.dp))
                    listOf(s.price, s.cpu, s.ram, s.storage, s.gpu, s.display).forEach { label ->
                        Text(
                            label,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(90.dp).height(64.dp).padding(end = 8.dp, top = 6.dp)
                        )
                    }
                }
                chosen.forEach { l ->
                    Column(Modifier.width(150.dp).padding(end = 8.dp)) {
                        Column(Modifier.height(72.dp)) {
                            Text("${l.brand} ${l.model}", fontWeight = FontWeight.Bold, maxLines = 2)
                            TextButton(onClick = { vm.toggleCompare(l.id) }, contentPadding = PaddingValues(0.dp)) {
                                Text(s.removeCompare)
                            }
                        }
                        listOf(
                            formatPrice(l.price, s), l.cpu, l.ram, l.storage, l.gpu, l.display
                        ).forEach { value ->
                            Text(value, modifier = Modifier.height(64.dp).padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(vm: MainViewModel, s: Str, laptop: Laptop, padding: PaddingValues) {
    val context = LocalContext.current
    val reviews by remember(laptop.id) { vm.reviewsFor(laptop.id) }.collectAsState(initial = emptyList())
    var author by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(0) }
    val inCompare = vm.selected.contains(laptop.id)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(laptop.brand, color = MaterialTheme.colorScheme.primary)
                Text(laptop.model, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(formatPrice(laptop.price, s), style = MaterialTheme.typography.titleLarge)
            }
        }
        item {
            if (inCompare) {
                OutlinedButton(onClick = { vm.toggleCompare(laptop.id) }) { Text(s.removeCompare) }
            } else {
                Button(onClick = { vm.toggleCompare(laptop.id) }) { Text(s.addCompare) }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(s.specs, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    SpecRow(s.cpu, laptop.cpu)
                    SpecRow(s.ram, laptop.ram)
                    SpecRow(s.storage, laptop.storage)
                    SpecRow(s.gpu, laptop.gpu)
                    SpecRow(s.display, laptop.display)
                }
            }
        }
        item {
            Column {
                Text(s.buyFrom, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    listOf("Amazon", "Noon", "Jumia").forEach { store ->
                        OutlinedButton(
                            onClick = { Toast.makeText(context, s.demoLink, Toast.LENGTH_SHORT).show() },
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) { Text(store) }
                    }
                }
            }
        }
        item {
            Column {
                HorizontalDivider()
                val avg = if (reviews.isEmpty()) "" else "  •  ${s.average}: ${"%.1f".format(reviews.map { it.rating }.average())}"
                Text(
                    s.reviews + avg,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        if (reviews.isEmpty()) {
            item { Text(s.noReviews) }
        } else {
            items(reviews, key = { it.id }) { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.author, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Stars(r.rating)
                        }
                        Text(r.comment, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
        item {
            Column {
                HorizontalDivider()
                Text(
                    s.addReview,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text(s.yourName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text(s.yourComment) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Text(s.yourRating, modifier = Modifier.padding(top = 8.dp))
                Row {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "$i",
                                tint = if (i <= rating) Color(0xFFFFB300) else Color.Gray
                            )
                        }
                    }
                }
                Button(
                    enabled = rating in 1..5 && comment.isNotBlank(),
                    onClick = {
                        vm.addReview(
                            laptop.id,
                            author.trim().ifEmpty { s.anonymous },
                            rating,
                            comment.trim()
                        )
                        author = ""; comment = ""; rating = 0
                    }
                ) { Text(s.submit) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.4f))
        Text(value, modifier = Modifier.weight(0.6f))
    }
}

@Composable
private fun Stars(rating: Int) {
    Row {
        for (i in 1..5) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.width(18.dp),
                tint = if (i <= rating) Color(0xFFFFB300) else Color.Gray
            )
        }
    }
}

@Composable
fun SplashScreen(vm: MainViewModel, s: Str) {
    LaunchedEffect(Unit) {
        delay(2200)
        if (vm.stage == Stage.Splash) vm.stage = Stage.Login
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xFF0F1B35)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💻", fontSize = 72.sp)
            Spacer(Modifier.height(12.dp))
            Text(s.appName, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(s.tagline, color = Color(0xFFB8C4F0), textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
fun LoginScreen(vm: MainViewModel, s: Str) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun tryLogin() {
        if (user.trim() == "admin" && pass == "1234") {
            error = false
            vm.stage = Stage.Main
        } else {
            error = true
        }
    }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { vm.isArabic = !vm.isArabic }) {
                    Text(if (vm.isArabic) "EN" else "ع")
                }
            }
            Spacer(Modifier.height(32.dp))
            Text("💻", fontSize = 56.sp)
            Text(s.appName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(s.loginTitle, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = user,
                onValueChange = { user = it; error = false },
                label = { Text(s.username) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = pass,
                onValueChange = { pass = it; error = false },
                label = { Text(s.password) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            if (error) {
                Text(
                    s.wrongCreds,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = { tryLogin() }, modifier = Modifier.fillMaxWidth()) { Text(s.loginBtn) }
        }
    }
}

@Composable
fun FeedbackScreen(vm: MainViewModel, s: Str, padding: PaddingValues) {
    val context = LocalContext.current
    val items by vm.feedback.collectAsState()
    var name by remember { mutableStateOf("") }
    var device by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(s.feedbackTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.feedbackName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
                OutlinedTextField(
                    value = device,
                    onValueChange = { device = it },
                    label = { Text(s.deviceType) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Text(s.feedbackRating, modifier = Modifier.padding(top = 12.dp))
                Row {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = "$i",
                                tint = if (i <= rating) Color(0xFFFFB300) else Color.Gray
                            )
                        }
                    }
                }
                Button(
                    enabled = name.isNotBlank() && device.isNotBlank() && rating in 1..5,
                    onClick = {
                        vm.addFeedback(name.trim(), device.trim(), rating)
                        Toast.makeText(context, s.thanks, Toast.LENGTH_SHORT).show()
                        name = ""; device = ""; rating = 0
                    }
                ) { Text(s.feedbackSubmit) }
            }
        }
        item {
            Column {
                HorizontalDivider()
                val avg = if (items.isEmpty()) "" else "  •  ${s.average}: ${"%.1f".format(items.map { it.rating }.average())}"
                Text(
                    s.allFeedback + avg,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        if (items.isEmpty()) {
            item { Text(s.noFeedback) }
        } else {
            items(items, key = { it.id }) { f ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(f.name, fontWeight = FontWeight.Bold)
                            Text(f.deviceType, style = MaterialTheme.typography.bodySmall)
                        }
                        Stars(f.rating)
                    }
                }
            }
        }
    }
}

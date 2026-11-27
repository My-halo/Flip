package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.GoogleSignInManager
import com.example.data.model.LocationPrivacyChoice
import com.example.ui.CommunityViewModel
import com.example.ui.UiState
import com.example.ui.components.rusticFieldColors
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import com.example.ui.theme.rusticFonts
import com.example.util.AreaHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberProfileScreen(
    communityViewModel: CommunityViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by communityViewModel.profileState.collectAsStateWithLifecycle()
    val wishlistsState by communityViewModel.wishlistsState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val wishlists = (wishlistsState as? UiState.Success)?.data ?: emptyList()

    var displayHandle by remember(profile?.id) { mutableStateOf(profile?.displayHandle ?: "") }
    var privacyChoice by remember(profile?.id) {
        mutableStateOf(LocationPrivacyChoice.fromWire(profile?.locationPrivacyMode))
    }
    var preferredZone by remember(profile?.id) {
        mutableStateOf(profile?.preferredZone ?: "Northside Thrift District")
    }
    var alertsEnabled by remember(profile?.id) { mutableStateOf(profile?.alertsEnabled ?: true) }

    val likes = remember(profile?.id) {
        mutableStateListOf<String>().apply { addAll(profile?.likes ?: emptyList()) }
    }
    val favoriteStores = remember(profile?.id) {
        mutableStateListOf<String>().apply { addAll(profile?.favoriteStores ?: emptyList()) }
    }
    val fleaMarkets = remember(profile?.id) {
        mutableStateListOf<String>().apply { addAll(profile?.fleaMarkets ?: emptyList()) }
    }
    val linkedApps = remember(profile?.id) {
        mutableStateListOf<String>().apply { addAll(profile?.linkedApps ?: emptyList()) }
    }

    LaunchedEffect(profile) {
        if (profile != null) {
            if (likes.isEmpty() && profile.likes.isNotEmpty()) likes.addAll(profile.likes)
            if (favoriteStores.isEmpty() && profile.favoriteStores.isNotEmpty()) favoriteStores.addAll(profile.favoriteStores)
            if (fleaMarkets.isEmpty() && profile.fleaMarkets.isNotEmpty()) fleaMarkets.addAll(profile.fleaMarkets)
            if (linkedApps.isEmpty() && profile.linkedApps.isNotEmpty()) linkedApps.addAll(profile.linkedApps)
        }
    }

    var newLike by remember { mutableStateOf("") }
    var newStore by remember { mutableStateOf("") }
    var newMarket by remember { mutableStateOf("") }
    var newAppLink by remember { mutableStateOf("") }

    var wishKeyword by remember { mutableStateOf("") }
    var wishCategory by remember { mutableStateOf("All Categories") }
    var wishMaxPrice by remember { mutableStateOf("150") }

    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.88f))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("btn_profile_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text(
                        text = "Member Dossier & Wishlists",
                        fontFamily = MaterialTheme.rusticFonts.displayFont,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Personalize alerts, privacy & linked apps",
                        fontFamily = MaterialTheme.rusticFonts.headlineFont,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Member Code ID Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SaddleLeatherDark),
            border = BorderStroke(1.5.dp, AntiqueBrass),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = AntiqueBrass)
                        Column {
                            Text("DEFAULT MEMBER CODE ID", color = WarmParchmentGrey, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = profile?.memberCodeId ?: communityViewModel.currentMemberCodeId(),
                                color = AntiqueBrass,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticCharcoal,
                        border = BorderStroke(1.dp, AntiquePatina)
                    ) {
                        Text(
                            text = "P.O. BLIND READY",
                            color = AntiqueBrass,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = displayHandle,
                    onValueChange = { displayHandle = it },
                    label = { Text("Optional Guild Handle (Default uses Code ID only)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )
            }
        }

        // Notifications & Location Privacy
        Card(
            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
            border = BorderStroke(1.dp, RusticPewter),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = AntiqueBrass)
                        Column {
                            Text("Area Match Alerts", color = AntiqueParchmentText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Notify when nearby scans fit profile or wishlists", color = WarmParchmentGrey, fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = {
                            alertsEnabled = it
                            if (it && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                    OutlinedButton(
                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, AntiqueBrass)
                    ) {
                        Text("Enable Android Push Alerts", color = AntiqueBrass, fontSize = 12.sp)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                    Text("Default Location Privacy Choice", color = AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                LocationPrivacyChoice.entries.forEach { choice ->
                    val selected = privacyChoice == choice
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) SaddleLeatherDark else RusticCharcoal,
                        border = BorderStroke(1.dp, if (selected) AntiqueBrass else RusticPewter),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { privacyChoice = choice }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(choice.displayLabel, color = if (selected) AntiqueBrass else AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(choice.summary, color = WarmParchmentGrey, fontSize = 10.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = preferredZone,
                    onValueChange = { preferredZone = it },
                    label = { Text("Home District / Thrift Corridor", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )
            }
        }

        // Learned Interest Engine Readout
        Card(
            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
            border = BorderStroke(1.dp, RusticPewter),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Text("Learned Interest Profile (Adaptive)", color = AmberGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                val learned = profile?.learnedAffinities ?: emptyMap()
                if (learned.isEmpty()) {
                    Text(
                        text = "Scan, stash, or open negotiations on items to teach your adaptive alert radar.",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        learned.entries.sortedByDescending { it.value }.take(12).forEach { (topic, score) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SaddleLeatherDark,
                                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "$topic (+$score)",
                                    color = AntiqueParchmentText,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Likes, Favorite Stores & Flea Markets
        Card(
            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
            border = BorderStroke(1.dp, RusticPewter),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Personalize Discovery Signals", color = AntiqueBrass, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                EditableTagSection(
                    title = "Likes & Collecting Interests (e.g. Pyrex, Polaroid, Brass)",
                    items = likes,
                    inputValue = newLike,
                    onInputChange = { newLike = it },
                    onAdd = {
                        if (newLike.isNotBlank() && !likes.contains(newLike.trim())) {
                            likes.add(newLike.trim())
                            newLike = ""
                        }
                    },
                    onRemove = { likes.remove(it) }
                )

                EditableTagSection(
                    title = "Favorite Stores",
                    items = favoriteStores,
                    inputValue = newStore,
                    onInputChange = { newStore = it },
                    onAdd = {
                        if (newStore.isNotBlank() && !favoriteStores.contains(newStore.trim())) {
                            favoriteStores.add(newStore.trim())
                            newStore = ""
                        }
                    },
                    onRemove = { favoriteStores.remove(it) }
                )

                EditableTagSection(
                    title = "Favorite Flea Markets",
                    items = fleaMarkets,
                    inputValue = newMarket,
                    onInputChange = { newMarket = it },
                    onAdd = {
                        if (newMarket.isNotBlank() && !fleaMarkets.contains(newMarket.trim())) {
                            fleaMarkets.add(newMarket.trim())
                            newMarket = ""
                        }
                    },
                    onRemove = { fleaMarkets.remove(it) }
                )

                // Linked External Apps
                Text("Linked Selling & Marketplace Apps", color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newAppLink,
                        onValueChange = { newAppLink = it },
                        placeholder = { Text("https://ebay.com/usr/...", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        colors = rusticFieldColors()
                    )
                    Button(
                        onClick = {
                            if (newAppLink.isNotBlank() && !linkedApps.contains(newAppLink.trim())) {
                                linkedApps.add(newAppLink.trim())
                                newAppLink = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                    ) {
                        Icon(Icons.Default.Link, contentDescription = "Link App", tint = RusticEbony)
                    }
                }
                linkedApps.forEach { link ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticCharcoal,
                        border = BorderStroke(1.dp, RusticPewter),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { AreaHelper.openExternalListingUrl(context, link) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open link", tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                                Text(link, color = AntiqueParchmentText, fontSize = 12.sp)
                            }
                            IconButton(onClick = { linkedApps.remove(link) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Remove link", tint = WarmParchmentGrey, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        communityViewModel.updateMemberProfile(
                            displayHandle = displayHandle,
                            privacyChoice = privacyChoice,
                            preferredZone = preferredZone,
                            likes = likes.toList(),
                            favoriteStores = favoriteStores.toList(),
                            fleaMarkets = fleaMarkets.toList(),
                            linkedApps = linkedApps.toList(),
                            alertsEnabled = alertsEnabled
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_save_member_profile"),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                ) {
                    Text("Save Member Profile & Alert Radar", color = RusticEbony, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                }
            }
        }

        // Wishlist Rules
        Card(
            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
            border = BorderStroke(1.dp, RusticPewter),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = AntiqueBrass)
                    Text("Wishlist Alert Rules", color = AntiqueBrass, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = wishKeyword,
                    onValueChange = { wishKeyword = it },
                    label = { Text("Watch Tags (comma-separated: Pyrex, Butterprint)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_wishlist_keyword"),
                    colors = rusticFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wishCategory,
                        onValueChange = { wishCategory = it },
                        label = { Text("Category", fontSize = 12.sp) },
                        modifier = Modifier.weight(1.3f),
                        colors = rusticFieldColors()
                    )
                    OutlinedTextField(
                        value = wishMaxPrice,
                        onValueChange = { wishMaxPrice = it },
                        label = { Text("Max $", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f),
                        colors = rusticFieldColors()
                    )
                }

                Button(
                    onClick = {
                        val parsedTags = wishKeyword.split(",", ";")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                        communityViewModel.addWishlistRule(
                            keyword = parsedTags.firstOrNull() ?: wishKeyword,
                            category = wishCategory,
                            maxPrice = wishMaxPrice.toDoubleOrNull() ?: 250.0,
                            preferredFulfillment = "ANY",
                            tags = parsedTags
                        )
                        wishKeyword = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_add_wishlist_rule"),
                    colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = AntiqueParchmentText)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Wishlist Watch", color = AntiqueParchmentText, fontWeight = FontWeight.Bold)
                }

                wishlists.forEach { rule ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticCharcoal,
                        border = BorderStroke(1.dp, RusticPewter),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.effectiveTags().joinToString(" • "), color = AntiqueBrass, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${rule.category} • Max $${rule.maxPrice.toInt()}", color = WarmParchmentGrey, fontSize = 11.sp)
                            }
                            IconButton(onClick = { communityViewModel.deleteWishlistRule(rule.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "Delete Wishlist", tint = WarmParchmentGrey)
                            }
                        }
                    }
                }
            }
        }

        // Sign Out Button
        OutlinedButton(
            onClick = {
                GoogleSignInManager.signOut(credentialManager = credentialManager, scope = scope)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_sign_out"),
            border = BorderStroke(1.dp, VintageWaxSeal)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = VintageWaxSeal)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out of Guild Session", color = AntiqueParchmentText, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditableTagSection(
    title: String,
    items: List<String>,
    inputValue: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = inputValue,
                onValueChange = onInputChange,
                placeholder = { Text("Add entry...", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                colors = rusticFieldColors()
            )
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = AntiqueParchmentText)
            }
        }
        if (items.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticCharcoal,
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { onRemove(entry) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(12.dp))
                            Text(entry, color = AntiqueParchmentText, fontSize = 11.sp)
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = WarmParchmentGrey, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

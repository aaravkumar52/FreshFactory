package com.example.freshfactory.ProfileScreen

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.freshfactory.AddressScreen.AddressManagementScreen
import com.example.freshfactory.DataBase.UserProfile
import com.example.freshfactory.FreshFactoryBackground
import com.example.freshfactory.OrdersScreen.MyOrdersScreen
import com.example.freshfactory.ui.theme.FreshFactoryTheme
import coil.compose.AsyncImage

data class ProfileCategory(
    val title: String,
    val icon: ImageVector,
    val iconBgColor: Color = Color(0xFFE8F5E9),
    val iconTintColor: Color = Color(0xFF2E7D32),
    val onClick: () -> Unit = {}
)

@Composable
fun ProfileContent(
    viewModel: ProfileViewModel = viewModel(),
    initialIsViewingOrders: Boolean = false,
    onSubScreenChange: (isSubScreen: Boolean, onBack: (() -> Unit)?) -> Unit = { _, _ -> },
    onMyOrdersClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null,
    isLoggedIn: Boolean = true
) {
    var isEditing by remember { mutableStateOf(false) }
    var isViewingOrders by remember { mutableStateOf(initialIsViewingOrders) }
    var isViewingAddresses by remember { mutableStateOf(false) }
    var ordersBackAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val isSubScreen = isViewingAddresses || isViewingOrders || isEditing
    val backAction: (() -> Unit)? = when {
        isViewingAddresses -> { { isViewingAddresses = false } }
        isViewingOrders -> ordersBackAction ?: { isViewingOrders = false }
        isEditing -> { { isEditing = false } }
        else -> null
    }

    LaunchedEffect(isSubScreen, backAction) {
        onSubScreenChange(isSubScreen, backAction)
    }

    BackHandler(enabled = isSubScreen) {
        backAction?.invoke()
    }

    if (isViewingAddresses) {
        AddressManagementScreen(onBackClick = { isViewingAddresses = false })
    } else if (isViewingOrders) {
        MyOrdersScreen(
            onBackClick = { isViewingOrders = false },
            onSubBackChange = { onBack -> ordersBackAction = onBack }
        )
    } else if (isEditing) {
        EditProfileContent(
            userProfile = userProfile,
            onSave = { name, phone, email ->
                viewModel.saveProfile(name, phone, email)
                isEditing = false
            },
            onCancel = { isEditing = false }
        )
    } else {
        ProfileMainContent(
            userProfile = userProfile,
            onEditClick = { isEditing = true },
            onMyOrdersClick = {
                if (onMyOrdersClick != null) {
                    onMyOrdersClick()
                } else {
                    isViewingOrders = true
                }
            },
            onMyAddressClick = { isViewingAddresses = true },
            onLogoutClick = { onLogoutClick?.invoke() },
            isLoggedIn = isLoggedIn
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMainContent(
    userProfile: UserProfile?,
    onEditClick: () -> Unit,
    onMyOrdersClick: () -> Unit = {},
    onMyAddressClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    isLoggedIn: Boolean = true
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showImagePickerSheet by remember { mutableStateOf(false) }

    // Activity Launchers for Photo Upload
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            capturedBitmap = it
            selectedImageUri = null
        }
    }

    Scaffold(
        containerColor = FreshFactoryBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 0.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero User Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Profile Avatar Frame
                        Box(
                            modifier = Modifier.size(100.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(3.dp, Color(0xFF2E7D32), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    selectedImageUri != null -> {
                                        AsyncImage(
                                            model = selectedImageUri,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    capturedBitmap != null -> {
                                        Image(
                                            bitmap = capturedBitmap!!.asImageBitmap(),
                                            contentDescription = "Profile Photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(60.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { showImagePickerSheet = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2E7D32))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Edit Image",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // User Info
                        Text(
                            text = userProfile?.name ?: "Fresh Customer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = userProfile?.phoneNumber ?: "+91 9876543210",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        OutlinedButton(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // 2. Quick Action Shortcut Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickStatCard(
                        title = "My Orders",
                        subtitle = "Track & History",
                        icon = Icons.Default.ShoppingCart,
                        iconBg = Color(0xFFE8F5E9),
                        iconTint = Color(0xFF2E7D32),
                        onClick = onMyOrdersClick,
                        modifier = Modifier.weight(1f)
                    )

                    QuickStatCard(
                        title = "Saved Addresses",
                        subtitle = "Home / Work",
                        icon = Icons.Default.LocationOn,
                        iconBg = Color(0xFFE3F2FD),
                        iconTint = Color(0xFF1976D2),
                        onClick = onMyAddressClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Account Settings Section
            item {
                Text(
                    text = "Account Settings",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        ProfileOptionRow(
                            title = "Payment Methods",
                            subtitle = "Saved UPI & Cards",
                            icon = Icons.Default.AccountBalanceWallet,
                            iconBg = Color(0xFFFFF3E0),
                            iconTint = Color(0xFFF57C00)
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileOptionRow(
                            title = "Notifications",
                            subtitle = "Order updates & Offers",
                            icon = Icons.Default.Notifications,
                            iconBg = Color(0xFFF3E5F5),
                            iconTint = Color(0xFF7B1FA2)
                        )
                    }
                }
            }

            // 4. Support & Account Actions Section
            item {
                Text(
                    text = "Help & Account",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        ProfileOptionRow(
                            title = "Help & Customer Support",
                            subtitle = "24/7 Dairy Assistance",
                            icon = Icons.Default.HelpCenter,
                            iconBg = Color(0xFFE0F7FA),
                            iconTint = Color(0xFF0097A7)
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileOptionRow(
                            title = if (isLoggedIn) "Logout" else "Login",
                            subtitle = if (isLoggedIn) "Sign out of your account" else "Sign in to save orders",
                            icon = if (isLoggedIn) Icons.AutoMirrored.Filled.ExitToApp else Icons.AutoMirrored.Filled.Login,
                            iconBg = if (isLoggedIn) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                            iconTint = if (isLoggedIn) MaterialTheme.colorScheme.error else Color(0xFF2E7D32),
                            onClick = onLogoutClick
                        )
                    }
                }
            }
        }
    }

    // Image Picker Bottom Sheet
    if (showImagePickerSheet) {
        ImagePickerBottomSheet(
            onDismissRequest = { showImagePickerSheet = false },
            onCameraSelect = { cameraLauncher.launch(null) },
            onGallerySelect = {
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemoveSelect = { selectedImageUri = null }
        )
    }
}

@Composable
fun QuickStatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }

            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun ProfileOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit = {}
) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        },
        supportingContent = {
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
            }
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Go",
                tint = MaterialTheme.colorScheme.outline
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagePickerBottomSheet(
    onDismissRequest: () -> Unit,
    onCameraSelect: () -> Unit,
    onGallerySelect: () -> Unit,
    onRemoveSelect: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Select Profile Photo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            ListItem(
                headlineContent = { Text("Click Photo") },
                leadingContent = {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camera", tint = MaterialTheme.colorScheme.primary)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onCameraSelect()
                        onDismissRequest()
                    }
            )

            ListItem(
                headlineContent = { Text("Choose from Gallery") },
                leadingContent = {
                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = MaterialTheme.colorScheme.primary)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onGallerySelect()
                        onDismissRequest()
                    }
            )

            ListItem(
                headlineContent = { Text("Remove Photo", color = MaterialTheme.colorScheme.error) },
                leadingContent = {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onRemoveSelect()
                        onDismissRequest()
                    }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileContent(
    userProfile: UserProfile?,
    onSave: (String, String, String) -> Unit,
    onCancel: () -> Unit,
    showTopBar: Boolean = false
) {
    var name by remember { mutableStateOf(userProfile?.name ?: "") }
    var phone by remember { mutableStateOf(userProfile?.phoneNumber ?: "") }
    var email by remember { mutableStateOf(userProfile?.email ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() }
                    if (digitsOnly.length <= 10) {
                        phone = digitsOnly
                    }
                },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email ID") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onSave(name, phone, email) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileContentPreview() {
    FreshFactoryTheme {
        Surface {
            ProfileMainContent(
                userProfile = UserProfile(
                    name = "John Doe",
                    email = "username@example.com",
                    phoneNumber = "+91 9876543210"
                ),
                onEditClick = {}
            )
        }
    }
}

package com.example.freshfactory.AddressScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.freshfactory.DataBase.AddressEntity
import com.example.freshfactory.FreshFactoryBackground
import com.example.freshfactory.ui.theme.FreshFactoryTheme

import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AddressManagementScreen(
    viewModel: AddressViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    var isAddingOrEditing by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<AddressEntity?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = isAddingOrEditing) {
        isAddingOrEditing = false
    }

    if (isAddingOrEditing) {
        AddEditAddressScreen(
            initialAddress = editingAddress,
            onSave = { address ->
                viewModel.saveAddress(address)
                isAddingOrEditing = false
                scope.launch {
                    val job = launch {
                        snackbarHostState.showSnackbar("Address Saved Successfully", duration = SnackbarDuration.Indefinite)
                    }
                    delay(2000)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    job.cancel()
                }
            },
            onBackClick = { isAddingOrEditing = false }
        )
    } else {
        AddressManagementContent(
            addresses = addresses,
            onAddClick = {
                editingAddress = null
                isAddingOrEditing = true
            },
            onEditClick = { address ->
                editingAddress = address
                isAddingOrEditing = true
            },
            onSetDefault = { addressId -> viewModel.setDefaultAddress(addressId) },
            onDelete = { address -> viewModel.deleteAddress(address) },
            onBackClick = onBackClick,
            snackbarHostState = snackbarHostState
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressManagementContent(
    addresses: List<AddressEntity>,
    onAddClick: () -> Unit,
    onEditClick: (AddressEntity) -> Unit,
    onSetDefault: (Int) -> Unit,
    onDelete: (AddressEntity) -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        containerColor = FreshFactoryBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Saved Addresses",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New Address", fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        if (addresses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No saved addresses found.\nTap '+' to add one.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { address ->
                    AddressItemCard(
                        address = address,
                        onEdit = { onEditClick(address) },
                        onSetDefault = { onSetDefault(address.id) },
                        onDelete = { onDelete(address) }
                    )
                }
            }
        }
    }
}

@Composable
fun AddressItemCard(
    address: AddressEntity,
    onEdit: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (!address.isDefault) onSetDefault() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: Type Badge + Default Tag + Radio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(
                        selected = address.isDefault,
                        onClick = onSetDefault
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = address.addressType,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (address.isDefault) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "DEFAULT",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "${address.name} • ${address.phoneNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = address.fullAddress,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddressManagementContentPreview() {
    FreshFactoryTheme {
        Surface {
            AddressManagementContent(
                addresses = listOf(
                    AddressEntity(
                        id = 1,
                        name = "John Doe",
                        phoneNumber = "+91 9876543210",
                        addressLine = "123 Green Avenue, Flat 4B",
                        city = "City",
                        pincode = "110001",
                        addressType = "Home",
                        isDefault = true
                    ),
                    AddressEntity(
                        id = 2,
                        name = "John Doe",
                        phoneNumber = "+91 9876543210",
                        addressLine = "Tech Park Tower 2, Sector 5",
                        city = "City",
                        pincode = "110002",
                        addressType = "Work",
                        isDefault = false
                    )
                ),
                onAddClick = {},
                onEditClick = {},
                onSetDefault = {},
                onDelete = {},
                onBackClick = {}
            )
        }
    }
}

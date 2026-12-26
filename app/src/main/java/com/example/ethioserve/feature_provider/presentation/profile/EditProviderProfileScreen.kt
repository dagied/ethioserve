package com.example.ethioserve.feature_provider.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ethioserve.R
import com.example.ethioserve.core.ui.components.CustomTextField
import com.example.ethioserve.core.ui.components.LoadingState
import com.example.ethioserve.core.ui.components.PrimaryButton
import com.example.ethioserve.core.util.Constants
import com.example.ethioserve.feature_provider.presentation.ProviderViewModel

@Composable
fun EditProviderProfileScreen(
    viewModel: ProviderViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.profileState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProviderProfile()
    }

    if (uiState.isLoading && uiState.profile == null) {
        LoadingState()
        return
    }

    val profile = uiState.profile

    var name by remember(profile) { mutableStateOf(profile?.name ?: "") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var town by remember(profile) { mutableStateOf(profile?.town ?: Constants.ETHIOPIAN_TOWNS.first()) }
    var category by remember(profile) { mutableStateOf(profile?.category ?: Constants.SERVICE_CATEGORIES.first()) }
    var skillsInput by remember(profile) { mutableStateOf(profile?.skills?.joinToString(", ") ?: "") }
    var bio by remember(profile) { mutableStateOf(profile?.bio ?: "") }
    var hourlyRateInput by remember(profile) { mutableStateOf(profile?.hourlyRate?.toInt()?.toString() ?: "500") }

    var isTownExpanded by remember { mutableStateOf(false) }
    var isCategoryExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.edit_profile_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (message != null) {
            Text(
                text = message!!,
                color = if (uiState.isSaveSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        CustomTextField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.full_name_label),
            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = phone,
            onValueChange = { phone = it },
            label = stringResource(R.string.phone_label),
            leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Town Dropdown
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = town,
                onValueChange = {},
                readOnly = true,
                label = { Text("Town / City") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isTownExpanded = true },
                trailingIcon = {
                    IconButton(onClick = { isTownExpanded = !isTownExpanded }) {
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                },
                shape = MaterialTheme.shapes.medium
            )
            DropdownMenu(expanded = isTownExpanded, onDismissRequest = { isTownExpanded = false }) {
                Constants.ETHIOPIAN_TOWNS.forEach { t ->
                    DropdownMenuItem(text = { Text(t) }, onClick = { town = t; isTownExpanded = false })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Dropdown
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Service Category") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isCategoryExpanded = true },
                leadingIcon = { Icon(imageVector = Icons.Default.Category, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { isCategoryExpanded = !isCategoryExpanded }) {
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                },
                shape = MaterialTheme.shapes.medium
            )
            DropdownMenu(expanded = isCategoryExpanded, onDismissRequest = { isCategoryExpanded = false }) {
                Constants.SERVICE_CATEGORIES.forEach { c ->
                    DropdownMenuItem(text = { Text(c) }, onClick = { category = c; isCategoryExpanded = false })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = skillsInput,
            onValueChange = { skillsInput = it },
            label = "Skills (comma separated)",
            placeholder = "e.g. Wiring, Solar fitting, Generator fix",
            leadingIcon = { Icon(imageVector = Icons.Default.Build, contentDescription = null) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = hourlyRateInput,
            onValueChange = { hourlyRateInput = it },
            label = stringResource(R.string.hourly_rate_label),
            leadingIcon = { Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = bio,
            onValueChange = { bio = it },
            label = stringResource(R.string.bio_title),
            placeholder = "Tell customers about your experience and qualifications...",
            singleLine = false,
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryButton(
            text = stringResource(R.string.btn_save),
            isLoading = isSubmitting,
            onClick = {
                val rate = hourlyRateInput.toDoubleOrNull() ?: 500.0
                val skillsList = skillsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                isSubmitting = true
                viewModel.updateProfile(
                    name = name,
                    phone = phone,
                    town = town,
                    category = category,
                    skills = skillsList,
                    bio = bio,
                    hourlyRate = rate,
                    onSuccess = {
                        isSubmitting = false
                        message = "Profile saved successfully!"
                    }
                )
            }
        )
    }
}

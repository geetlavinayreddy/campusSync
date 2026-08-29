sed -i 's/modifier: Modifier = Modifier/modifier: Modifier = Modifier,\n    onSwitchEcosystem: () -> Unit = {}/' /app/applet/app/src/main/java/com/example/ui/CampusMainApp.kt
sed -i 's/onOpenSync = { viewModel.openSyncDialog() },/onOpenSync = { viewModel.openSyncDialog() },\n                onSwitchEcosystem = onSwitchEcosystem,/' /app/applet/app/src/main/java/com/example/ui/CampusMainApp.kt

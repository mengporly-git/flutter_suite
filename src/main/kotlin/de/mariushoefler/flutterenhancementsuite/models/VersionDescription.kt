package de.mariushoefler.flutterenhancementsuite.models

data class VersionDescription(
    val dependency: DependencyConstraint,
    val latestVersion: String
)

data class DependencyConstraint(
    val section: String,
    val name: String,
    val text: String,
    val version: String
)

package github.rugeovo.intermenu.config.yaml

import taboolib.module.configuration.Configuration
import java.io.File

internal fun File.isYaml() = extension.equals("yml", ignoreCase = true)

internal fun File.loadYaml(): Configuration = bufferedReader().use { Configuration.loadFromReader(it) }
